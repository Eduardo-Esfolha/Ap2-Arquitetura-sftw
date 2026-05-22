const { chromium } = require('playwright-extra');
const stealth = require('puppeteer-extra-plugin-stealth');

// Ativa o plugin stealth (remove todas as flags de bot)
chromium.use(stealth());

const url = process.argv[2];

if (!url) {
    console.error('USO: node crawler.js <url>');
    process.exit(1);
}

async function extractPrice(url) {
    const browser = await chromium.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-setuid-sandbox'],
    });

    const context = await browser.newContext({
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36',
        locale: 'pt-BR',
        viewport: { width: 1366, height: 768 },
        extraHTTPHeaders: {
            'Accept-Language': 'pt-BR,pt;q=0.9,en;q=0.8',
        },
    });

    const page = await context.newPage();

    try {
        await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 30000 });

        let price = null;

        if (url.includes('mercadolivre.com') || url.includes('mercadopago.com')) {
            price = await extractMercadoLivre(page);
        } else if (url.includes('kabum.com')) {
            price = await extractKabum(page);
        } else {
            price = await extractGeneric(page);
        }

        if (price !== null && !isNaN(price) && price > 0) {
            console.log(price.toFixed(2));
        } else {
            console.error('PRECO_NAO_ENCONTRADO');
            process.exit(2);
        }

    } finally {
        await browser.close();
    }
}

async function extractMercadoLivre(page) {
    try {
        // Aguarda o preço principal (inteiro + centavos separados por spans)
        await page.waitForSelector('.andes-money-amount__fraction', { timeout: 15000 });

        // Pega TODOS os elementos de fração — o primeiro é o preço riscado, o segundo é o real
        const fracoes = await page.$$('.andes-money-amount__fraction');
        const centavosEls = await page.$$('.andes-money-amount__cents');

        // Usa o segundo elemento se houver preço riscado, senão usa o primeiro
        const idx = fracoes.length >= 2 ? 1 : 0;
        const reais = await fracoes[idx].innerText().then(t => t.replace(/\D/g, ''));

        let centavos = '00';
        if (centavosEls[idx]) {
            centavos = await centavosEls[idx].innerText();
            centavos = centavos.replace(/\D/g, '').padEnd(2, '0').substring(0, 2);
        }

        const preco = parseFloat(`${reais}.${centavos}`);
        return isNaN(preco) ? null : preco;
    } catch (e) {
        // Fallback: extrai qualquer padrão R$ do texto
        try {
            const bodyText = await page.evaluate(() => document.body.innerText);
            const match = bodyText.match(/R\$\s*\n?([\d.]+)[,\n]([\d]{2})/);
            if (match) {
                const valor = parseFloat(match[1].replace(/\./g, '') + '.' + match[2]);
                return isNaN(valor) ? null : valor;
            }
        } catch (_) {}
        console.error('[ML] Erro:', e.message);
        return null;
    }
}

async function extractKabum(page) {
    try {
        // Seletor real da Kabum: H4 com classe text-secondary-500 (preço à vista no Pix)
        await page.waitForSelector(
            'h4.text-secondary-500, h4[class*="text-secondary"], [class*="finalPrice"]',
            { timeout: 15000 }
        );

        const selectors = [
            'h4.text-secondary-500',
            'h4[class*="text-secondary"]',
            'h4[class*="text-4xl"]',
            '[class*="finalPrice"]',
        ];

        for (const sel of selectors) {
            const el = await page.$(sel);
            if (el) {
                const text = await el.innerText();
                // Extrai número: "R$ 4.091,07" → 4091.07
                const match = text.match(/R\$\s*([\d.]+),([\d]{2})/);
                if (match) {
                    return parseFloat(match[1].replace(/\./g, '') + '.' + match[2]);
                }
            }
        }

        // Fallback texto da página
        const bodyText = await page.evaluate(() => document.body.innerText);
        const match = bodyText.match(/R\$\s*([\d.]+),([\d]{2})/);
        if (match) {
            return parseFloat(match[1].replace(/\./g, '') + '.' + match[2]);
        }

        return null;
    } catch (e) {
        console.error('[Kabum] Erro:', e.message);
        return null;
    }
}

async function extractGeneric(page) {
    try {
        await page.waitForTimeout(3000);
        const bodyText = await page.evaluate(() => document.body.innerText);
        const matches = bodyText.match(/R\$\s*([\d.]+),([\d]{2})/g);
        if (matches && matches.length > 0) {
            const first = matches[0].replace('R$', '').trim();
            return parseFloat(first.replace(/\./g, '').replace(',', '.'));
        }
        return null;
    } catch (e) {
        return null;
    }
}

extractPrice(url).catch(err => {
    console.error('ERRO FATAL:', err.message);
    process.exit(1);
});
