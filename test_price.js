const { chromium } = require('playwright-extra');
const stealth = require('puppeteer-extra-plugin-stealth');
chromium.use(stealth());

const url = process.argv[2] || 'https://www.kabum.com.br/produto/989702';

(async () => {
    const browser = await chromium.launch({ headless: true, args: ['--no-sandbox'] });
    const ctx = await browser.newContext({
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36',
        locale: 'pt-BR',
        viewport: { width: 1366, height: 768 },
    });
    const page = await ctx.newPage();

    console.log('Acessando:', url);
    await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 30000 });
    await page.waitForTimeout(5000);

    await page.screenshot({ path: 'test_price.png' });

    // Mostra trecho do texto da página
    const bodyText = await page.evaluate(() => document.body.innerText.substring(0, 1000));
    console.log('\n--- TEXTO DA PAGINA ---');
    console.log(bodyText);

    // Procura padrões de preço R$
    const precos = await page.evaluate(() => {
        const text = document.body.innerText;
        return (text.match(/R\$\s*[\d.,]+/g) || []).slice(0, 10);
    });
    console.log('\n--- PRECOS ENCONTRADOS ---');
    console.log(precos);

    // Lista classes dos elementos que contêm preço
    const classesComPreco = await page.evaluate(() => {
        const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
        const result = [];
        let node;
        while ((node = walker.nextNode())) {
            if (/R\$\s*[\d.,]+/.test(node.textContent) && node.parentElement) {
                const el = node.parentElement;
                result.push({ tag: el.tagName, class: el.className, text: node.textContent.trim().substring(0, 50) });
            }
        }
        return result.slice(0, 10);
    });
    console.log('\n--- ELEMENTOS COM PRECO ---');
    classesComPreco.forEach(e => console.log(e));

    await browser.close();
})().catch(e => console.error('ERRO:', e.message));
