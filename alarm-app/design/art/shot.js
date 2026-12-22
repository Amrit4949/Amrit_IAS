// node shot.js in.html out.png width height [scale] [transparent]
const { chromium } = require('playwright');
(async () => {
  const [,, inp, out, w, h, s='1', tr] = process.argv;
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width:+w, height:+h }, deviceScaleFactor:+s });
  await p.goto('file://' + require('path').resolve(inp)); await p.waitForTimeout(300);
  await p.evaluate(() => document.fonts.ready);
  await p.screenshot({ path: out, omitBackground: !!tr }); await b.close();
})();
