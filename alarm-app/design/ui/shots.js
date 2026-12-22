// node shots.js page.html outdir scale id1,id2,...
const { chromium } = require('playwright'); const path = require('path');
(async () => {
  const [,, page, out, scale='3', ids] = process.argv;
  const b = await chromium.launch(); const p = await b.newPage({ viewport:{ width:1600, height:900 }, deviceScaleFactor:+scale });
  p.on('pageerror', e => console.log('PAGE ERROR', e.message)); p.on('requestfailed', r => console.log('MISSING', r.url().slice(-70)));
  await p.goto('file://' + path.resolve(page)); await p.evaluate(() => document.fonts.ready); await p.waitForTimeout(500);
  const list = ids ? ids.split(',') : await p.$$eval('.scr', e => e.map(x => x.id));
  for (const id of list) { const el = await p.$('#' + id); if (!el) { console.log('no', id); continue; } await el.screenshot({ path: `${out}/${id}.png` }); }
  await b.close(); console.log('shot', list.join(' '));
})();
