// Prints das telas principais do DogPrinting. Roda no GitHub Actions (prints.yml) com a loja no ar em localhost:8080
// (perfil ci: contas admin/user com senha 1234). Saída em prints/, e os erros de JavaScript em prints/erros.txt.
const { chromium, devices } = require('playwright');
const fs = require('fs');
const BASE = 'http://localhost:8080';
const OUT = 'prints';
fs.mkdirSync(OUT, { recursive: true });
const erros = [];

async function shot(page, nome, url, full = false) {
  try {
    if (url) await page.goto(BASE + url, { waitUntil: 'networkidle', timeout: 30000 });
    await page.waitForTimeout(900);
    await page.evaluate(() => document.querySelectorAll('*').forEach(e => e.classList.add('revelado', 'visivel', 'is-visible')));
    await page.screenshot({ path: `${OUT}/${nome}.png`, fullPage: full });
    console.log('ok', nome, page.url());
  } catch (e) { console.log('FALHOU', nome, e.message); erros.push(nome + ': ' + e.message); }
}

async function login(page, user, senha) {
  await page.goto(BASE + '/login');
  await page.fill('#username', user);
  await page.fill('input[name=password]', senha);
  await Promise.all([page.waitForNavigation(), page.locator('form:has(#username)').evaluate(f => f.requestSubmit())]);
}

(async () => {
  const browser = await chromium.launch();
  for (const [tipo, ctx] of [['desk', { viewport: { width: 1440, height: 900 }, locale: 'pt-BR' }],
                             ['cel', { ...devices['Pixel 7'], locale: 'pt-BR' }]]) {
    const c = await browser.newContext(ctx);
    const p = await c.newPage();
    p.on('pageerror', e => erros.push(tipo + ' ' + p.url() + ' ' + e.message));
    await shot(p, `${tipo}-01-home`, '/', true);
    await shot(p, `${tipo}-02-detalhes`, '/detalhes/1', true);
    await shot(p, `${tipo}-03-colecao-geek`, '/colecao/geek');
    await shot(p, `${tipo}-04-outlet`, '/outlet');
    await shot(p, `${tipo}-05-busca-categoria`, '/home?categoria=SUPORTE');
    await shot(p, `${tipo}-06-sobre`, '/sobre', true);
    await shot(p, `${tipo}-07-login`, '/login');
    await shot(p, `${tipo}-08-404`, '/pagina-que-nao-existe');
    // carrinho: adiciona a peça da página de detalhes e abre o checkout logado
    try {
      await login(p, 'user', '1234');
      await p.goto(BASE + '/detalhes/21', { waitUntil: 'networkidle' });
      await p.locator('.js-add-carrinho, .btn-vermelho-borda').first().click();
      await p.waitForTimeout(800);
      await shot(p, `${tipo}-09-carrinho`, null);
      await shot(p, `${tipo}-10-checkout`, '/checkout', true);
      await p.goto(BASE + '/perfil'); await p.locator('form[action="/logout"]').first().evaluate(f => f.requestSubmit()).catch(() => {});
    } catch (e) { erros.push(tipo + ' carrinho: ' + e.message); }
    await shot(p, `${tipo}-14-detalhes-dourado`, '/detalhes/5', true);
    // Admin em sessão nova (o cliente acima continua logado na outra)
    const ca = await browser.newContext(ctx);
    const pa = await ca.newPage();
    pa.on('pageerror', e => erros.push(tipo + ' admin ' + pa.url() + ' ' + e.message));
    try {
      await login(pa, 'admin', '1234');
      await shot(pa, `${tipo}-11-admin-dashboard`, '/admin/dashboard', true);
      await shot(pa, `${tipo}-12-admin-filamentos`, '/admin/filamentos', true);
      await shot(pa, `${tipo}-13-admin-produto-form`, '/admin/produto/editar/1', true);
      await shot(pa, `${tipo}-15-separacao`, '/admin/separacao');
    } catch (e) { erros.push(tipo + ' admin: ' + e.message); }
    await ca.close();
    await c.close();
  }
  await browser.close();
  fs.writeFileSync(`${OUT}/erros.txt`, erros.join('\n') + '\n');
  console.log('erros JS:', erros.length);
})();
