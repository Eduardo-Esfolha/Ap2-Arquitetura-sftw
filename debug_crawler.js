const { chromium } = require('playwright-extra');
const stealth = require('puppeteer-extra-plugin-stealth');
chromium.use(stealth());

(async () => {
    const browser = await chromium.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-setuid-sandbox'],
    });
    const context = await browser.newContext({
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36',
        locale: 'pt-BR',
        viewport: { width: 1366, height: 768 },
        extraHTTPHeaders: { 'Accept-Language': 'pt-BR,pt;q=0.9' },
    });
    const page = await context.newPage();

    // Define cookie de localização Brasil antes de navegar
    await context.addCookies([
        { name: 'shipping_region', value: 'BR', domain: '.mercadolivre.com.br', path: '/' },
    ]);

    await page.goto(
        'https://www.mercadolivre.com.br/mouse-gamer-logitech-g502-x-plus-hero-25k-dpi-11-botoes-preto/MLB3902469629',
        { waitUntil: 'domcontentloaded', timeout: 30000 }
    );

    await page.waitForTimeout(5000);

    const title = await page.title();
    console.log('TITULO:', title);

    const bodyText = await page.evaluate(() => document.body.innerText);
    const matches = bodyText.match(/R\$\s*[\d.,]+/g);
    console.log('Precos no texto:', matches ? matches.slice(0, 10) : 'nenhum');

    const selectors = [
        '.andes-money-amount__fraction',
        '[class*="price"]',
        '[class*="Price"]',
        '[class*="amount"]',
        'meta[property="product:price:amount"]',
    ];
    for (const sel of selectors) {
        const el = await page.$(sel);
        if (el) {
            const txt = await el.innerText().catch(() => el.getAttribute('content'));
            if (txt) console.log(`[${sel}] => "${txt}"`);
        }
    }

    await page.screenshot({ path: 'debug_screenshot.png' });
    console.log('Screenshot salvo.');
    await browser.close();
})().catch(e => console.error('ERRO:', e.message));
