import sys, time, numpy as np
from core import *; from relight import *; from sea import *
from PIL import Image
from scipy.ndimage import map_coordinates, gaussian_filter
scale = float(sys.argv[1]); phases = sys.argv[2].split(','); tag = sys.argv[3] if len(sys.argv) > 3 else 'kan'
W, H = int(1080*scale), int(2400*scale); f, hz = 1.36*W, 0.475*H
dx, dy, dz = view(W, H, f, hz); saz = 2.6
sil = Image.open('kanya_sil.png').split()[-1]
sw = int(W*0.90); sh = int(sw*0.64); sil = sil.resize((sw, sh), Image.LANCZOS)
mask = np.zeros((H, W), np.float32); wl = int(sh*604/640); x0 = int(W*0.055); y0 = int(hz+0.0085*H)-wl
a = np.asarray(sil, np.float32)/255; a[wl:] = 0
mask[y0:y0+sh, x0:x0+sw] = a[:, :W-x0]
tiles = []
for ph in phases:
    el = {'sunrise':4.6,'morning':14,'civil':-3.5,'first':-11,'night':-24,'dusk':-3}[ph]
    sky, s, ang, e, d = make_sky(ph, dx, dy, dz, saz, W, H, f, hz, sun_el=el, seed=8.4, clouds=1.15, disc_size=1.25)
    water, sx, sz, v, t = sea(ph, dx, dy, dz, f, saz, el, amp=0.0165)
    below = (dy < 0)
    # blend the horizon into haze
    haze = np.exp(-np.maximum(-dy, 0)*f/(0.012*H))[..., None]
    hzc = sky[int(hz)-2][None]
    img = np.where(below[..., None], water*(1-0.75*haze)+hzc*0.75*haze, sky)
    # reflection of the silhouettes, broken by the waves
    jj, ii = np.mgrid[0:H, 0:W].astype(np.float32)
    base = int(hz+0.0085*H)
    rough = np.sqrt(v)*0.10+0.0
    rj = 2*base-jj+(sz*0.42*f*0.12); ri = ii+(sx*0.9*f*0.12)
    refl = map_coordinates(gaussian_filter(mask, (0.0035*H, 0.0012*H)), [np.clip(rj, 0, H-1), np.clip(ri, 0, W-1)], order=1)
    refl = refl*(jj > base)*np.exp(-np.maximum(jj-base, 0)/(0.105*H))
    dark = {'sunrise':'#5A4550','morning':'#5C7684','civil':'#3A3E5A','first':'#131F33','night':'#07121D','dusk':'#352F50'}[ph]
    dc = hex2lin(dark)
    img = img*(1-0.62*refl[..., None])+dc*0.62*refl[..., None]
    # silhouettes with a warm rim of haze low down
    yy = (jj-y0)/sh
    hzmix = np.clip(0.02+0.20*np.clip(yy, 0, 1)**2.2, 0, 1)[..., None]
    glow = np.exp(-ang/9)[..., None]*hex2lin(PHASES[ph]['glow'][0])*PHASES[ph]['glow'][1]*0.55
    sc = dc*0.52*(1-hzmix)+hzc*0.45*hzmix+glow*{'sunrise':0.26,'morning':0.2,'first':0.05}.get(ph, 0.12)
    img = img*(1-mask[..., None])+sc*mask[..., None]
    if scale >= 1: Image.fromarray((np.clip(np.maximum(mask, below*1.0), 0, 1)*255).astype(np.uint8)).save('%s_mask.png' % tag)
    save('%s_%s.png' % (tag, ph), img, grain=0.010); tiles.append(Image.open('%s_%s.png' % (tag, ph)))
if len(tiles) > 1:
    sheet = Image.new('RGB', (sum(t.width for t in tiles)+8*(len(tiles)-1), tiles[0].height), (20, 20, 20)); x = 0
    for t in tiles: sheet.paste(t, (x, 0)); x += t.width+8
    sheet.save('kan_sheet.png')
