import sys, time, numpy as np
from core import *; from relight import *; import himalaya
from PIL import Image
SS = 1.4
W, H = int(1080*SS), int(2400*SS); f, hz = himalaya.F*W, himalaya.HZ*H
import os
fn = 'himalaya_%g.npz' % SS
if not os.path.exists(fn):
    t0 = time.time(); T, P, N, K = himalaya.geometry(W, H, f, hz, himalaya.CAM)
    np.savez(fn, T=T, P=P, N=N, K=K); print('geometry', round(time.time()-t0), 's', flush=True)
g = np.load(fn); T, P, N, K = g['T'], g['P'], g['N'], g['K']
dx, dy, dz = view(W, H, f, hz); saz = -3.2
def down(a, mode):
    return Image.fromarray(a, mode).resize((1080, 2400), Image.LANCZOS)
rng = np.random.default_rng(4); grain = rng.normal(0, 1, (2400, 1080, 1))
def finish(lin, alpha=None, amt=0.010):
    s = np.clip(lin2srgb(tone(lin)), 0, 1)
    a8 = (s*255+0.5).astype(np.uint8)
    im = np.asarray(down(a8, 'RGB'), np.float32)/255
    im = im+grain*amt*(0.35+0.65*(1-im.mean(-1, keepdims=True)))+(rng.random(im.shape)-0.5)/255
    im = (np.clip(im, 0, 1)*255+0.5).astype(np.uint8)
    if alpha is None: return Image.fromarray(im)
    al = np.asarray(down((alpha*255).astype(np.uint8), 'L'))
    return Image.fromarray(np.dstack([im, al]))
phases = sys.argv[1].split(',')
for ph in phases:
    t0 = time.time()
    sky, s, ang, e, d = make_sky(ph, dx, dy, dz, saz, W, H, f, hz, seed=3.0, disc=(ph != 'morning'))
    if ph != 'night':
        L = light_dir(ph, saz); S = himalaya.shadows(T, P.astype(np.float32), float(L[0]), float(L[1]), float(L[2]))
    else: S = np.ones_like(T)
    land = light_terrain(ph, T, P, N, S, dx, dy, dz, saz, K=K)
    m = T > 0
    # fill land colour a little above the ridge so the soft edge never picks up sky colour
    filled = np.where(m[..., None], land, 0)
    top = np.argmax(m, 0); idx = np.arange(W)
    edge = land[np.minimum(top+2, H-1), idx]
    yy = np.arange(H)[:, None]
    filled = np.where((yy < top[None, :])[..., None], edge[None], filled)
    finish(sky).save('him_sky_%s.png' % ph); finish(filled, m.astype(np.float32)).save('him_land_%s.png' % ph)
    print(ph, round(time.time()-t0), 's', flush=True)
