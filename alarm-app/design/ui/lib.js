// fit numerals: fixed height, width axis does the fitting (what the app will do with the variable font)
window.fitNum = (el, target, size, wght) => {
  el.style.paddingRight = '14px'; target += 14;
  el.style.fontSize = size + 'px'; el.style.fontWeight = wght;
  let lo = 25, hi = 151;
  for (let i = 0; i < 18; i++) { const m = (lo + hi) / 2; el.style.fontVariationSettings = `'ROND' 100,'opsz' 144,'wdth' ${m}`; (el.getBoundingClientRect().width > target) ? hi = m : lo = m; }
  el.dataset.wdth = lo.toFixed(1);
};
window.statusbar = (t='10:48', b=84, c) => `<div class="sb" ${c?`style="color:${c}"`:''}><span>${t}</span><span class="r"><i class="ic f">alarm</i><i class="ic f">signal_cellular_alt</i><span>${b}%</span><i class="ic f">${b>80?'battery_6_bar':'battery_5_bar'}</i></span></div>`;
