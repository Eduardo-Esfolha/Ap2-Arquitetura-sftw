const { chromium } = require('playwright-extra');
const stealth = require('puppeteer-extra-plugin-stealth');
chromium.use(stealth());

(async () => {
    const browser = await chromium.launch({ headless: true, args: ['--no-sandbox'] });
    const ctx = await browser.newContext({
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36',
        locale: 'pt-BR',
        viewport: { width: 1366, height: 768 },
    });
    const page = await ctx.newPage();

    // --- Kabum: busca PS5 ---
    console.log('\n=== KABUM ===');
    await page.goto('https://www.kabum.com.br/busca/ps5', { waitUntil: 'domcontentloaded', timeout: 30000 });
    await page.waitForTimeout(4000);
    const kabumLinks = await page.$$eval('a[href*="/produto/"]', els =>
        [...new Set(els.map(e => e.href))].filter(h => h.includes('/produto/')).slice(0, 5)
    );
    kabumLinks.forEach(l => console.log(l));

    // --- Mercado Livre: busca PS5 ---
    console.log('\n=== MERCADO LIVRE ===');
    await page.goto('https://lista.mercadolivre.com.br/playstation-5#D[A:playstation-5]', { waitUntil: 'domcontentloaded', timeout: 30000 });
    await page.waitForTimeout(4000);
    const mlLinks = await page.$$eval('a.poly-component__title', els =>
        els.slice(0, 5).map(e => e.href)
    );
    mlLinks.forEach(l => console.log(l));

    await browser.close();
})().catch(e => console.error('ERRO:', e.message));
