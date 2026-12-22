// node mshots.js outdir scale from to step   (or: outdir scale at t1,t2,...)
const { chromium } = require('playwright'); const path = require('path');
(async () => {
  const [,, out, scale, a, b, c] = process.argv; const fps = 30;
  const list = a === 'at' ? b.split(',').map((t, i) => [+t, `k${String(i).padStart(2,'0')}`]) : [];
  if (a !== 'at') for (let f = +a; f < +b; f++) list.push([f / fps, `f${String(f).padStart(4,'0')}`]);
  const br = await chromium.launch(); const p = await br.newPage({ viewport:{ width:360, height:800 }, deviceScaleFactor:+scale });
  p.on('pageerror', e => console.log('PAGE ERROR', e.message)); p.on('requestfailed', r => console.log('MISSING', r.url().slice(-70)));
  await p.goto('file://' + path.resolve('motion.html')); await p.evaluate(() => window.ready);
  const t0 = Date.now();
  for (const [t, n] of list) { await p.evaluate(t => render(t), t); await p.screenshot({ path:`${out}/${n}.jpg`, type:'jpeg', quality:96 }); }
  console.log(`${list.length} frames, ${((Date.now()-t0)/list.length).toFixed(0)} ms each`); await br.close();
})();
