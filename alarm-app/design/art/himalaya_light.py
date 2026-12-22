import sys, numpy as np
from core import *; from relight import *; import himalaya
from PIL import Image
scale = float(sys.argv[1]); phases = sys.argv[2].split(',')
W, H = int(1080*scale), int(2400*scale); f, hz = himalaya.F*W, himalaya.HZ*H
g = np.load('himalaya_%g.npz' % scale); T, P, N, K = g['T'], g['P'], g['N'], g['K']
dx, dy, dz = view(W, H, f, hz); saz = -3.2
tiles = []
for ph in phases:
    el = PHASES[ph]['el']
    sky, s, ang, e, d = make_sky(ph, dx, dy, dz, saz, W, H, f, hz, seed=3.0)
    L = light_dir(ph, saz); S = himalaya.shadows(T, P.astype(np.float32), float(L[0]), float(L[1]), float(L[2])) if ph != 'night' else np.ones_like(T)
    land = light_terrain(ph, T, P, N, S, dx, dy, dz, saz, K=K)
    m = (T > 0)[..., None]
    img = np.where(m, land, sky)
    save('t_%s.png' % ph, img); tiles.append(Image.open('t_%s.png' % ph))
sheet = Image.new('RGB', (sum(t.width for t in tiles)+8*(len(tiles)-1), tiles[0].height), (20, 20, 20)); x = 0
for t in tiles: sheet.paste(t, (x, 0)); x += t.width+8
sheet.save('sheet.png'); print(sheet.size)
