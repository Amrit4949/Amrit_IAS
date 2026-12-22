import sys, numpy as np
from numba import njit, prange
from core import *; from relight import *
from PIL import Image

@njit(fastmath=True, inline='always')
def dune(u, sharp):
    u = u-np.floor(u)
    a = 0.72
    if u < a:
        t = u/a; return (0.5-0.5*np.cos(np.pi*t))**1.05
    t = (u-a)/(1-a); return (1-t)**1.25*(1.0)

@njit(fastmath=True)
def height(x, z, octs):
    w = fbm(x*0.16+2.0, z*0.16+5.0, 3); w2 = fbm(x*0.45+8.0, z*0.45, 3)
    a = 0.30
    u = (x*np.cos(a)+z*np.sin(a))*0.235+1.55*w+0.22*w2
    env = 0.45+0.95*fbm(x*0.11+7.3, z*0.13+1.0, 3)
    h = 1.10*dune(u, 1.0)*env
    u2 = (x*np.cos(-0.35)+z*np.sin(-0.35))*0.62+0.9*w2+3.1*w
    h += 0.17*dune(u2, 1.0)*(1.15-env*0.6)
    h += 0.55*fbm(x*0.10, z*0.10+9.0, 2)-0.25
    return h

@njit(parallel=True, fastmath=True)
def geometry(W, H, f, horizon, cam):
    T = np.full((H, W), -1.0, np.float32); P = np.zeros((H, W, 3), np.float32); N = np.zeros((H, W, 3), np.float32)
    for j in prange(H):
        for i in range(W):
            dx = (i+0.5-W/2)/f; dy = (horizon-(j+0.5))/f; dz = 1.0
            l = np.sqrt(dx*dx+dy*dy+1.0); dx /= l; dy /= l; dz /= l
            t = 0.4; prev = t; hit = False
            for s in range(600):
                y = cam+dy*t
                if y > 2.6 and dy > 0: break
                d = y-height(dx*t, dz*t, 5)
                if d < 0.0006*t: hit = True; break
                prev = t; t += max(0.40*d, 0.0022*t)
                if t > 60: break
            if hit:
                a = prev; b = t
                for _ in range(9):
                    m = 0.5*(a+b)
                    if cam+dy*m-height(dx*m, dz*m, 6) < 0: b = m
                    else: a = m
                t = b; x = dx*t; z = dz*t; e = 0.0016*t
                nx = height(x-e, z, 6)-height(x+e, z, 6); nz = height(x, z-e, 6)-height(x, z+e, 6); ny = 2*e
                # wind ripples
                k = np.exp(-t*0.24)
                w = fbm(x*1.3, z*1.3, 3); ph = (x*0.93+z*0.36)*46+w*17
                r = np.cos(ph)*0.115*k*(2*e)
                nx += r*0.93; nz += r*0.36
                q = np.sqrt(nx*nx+ny*ny+nz*nz)
                T[j, i] = t; P[j, i, 0] = x; P[j, i, 1] = height(x, z, 6); P[j, i, 2] = z
                N[j, i, 0] = nx/q; N[j, i, 1] = ny/q; N[j, i, 2] = nz/q
    return T, P, N

@njit(parallel=True, fastmath=True)
def shadows(T, P, sx, sy, sz):
    H, W = T.shape; S = np.ones((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            if T[j, i] < 0: continue
            x = P[j, i, 0]; y = P[j, i, 1]+0.004; z = P[j, i, 2]; r = 1.0; t = 0.02
            for _ in range(70):
                yy = y+sy*t
                if yy > 2.6: break
                d = yy-height(x+sx*t, z+sz*t, 4)
                r = min(r, 16*d/t)
                if r < 0.01: r = 0.0; break
                t += max(0.02, 0.5*d)
                if t > 16: break
            S[j, i] = sstep(0.0, 1.0, r)
    return S

if __name__ == '__main__':
    scale = float(sys.argv[1]); phases = sys.argv[2].split(','); tag = sys.argv[3] if len(sys.argv) > 3 else 'thar'
    ss2 = 1.35 if scale >= 1 else 1.0
    W, H = int(1080*scale*ss2), int(2400*scale*ss2); f, hz = 1.36*W, 0.47*H
    T, P, N = geometry(W, H, f, hz, 1.75); dx, dy, dz = view(W, H, f, hz); saz = 7.0
    tiles = []
    sand = lambda alt, ny, n1, n2: (np.array([0.60, 0.345, 0.165])*(0.86+0.28*n1[..., None])*(0.94+0.12*n2[..., None]))
    for ph in phases:
        el = {'sunrise':6.4,'dusk':-3,'civil':-4,'morning':15,'night':-24,'first':-11}[ph]
        sky, s, ang, e, d = make_sky(ph, dx, dy, dz, saz, W, H, f, hz, sun_el=el, seed=21.0, clouds=1.2, disc_size=1.35)
        L = light_dir(ph, saz, laz=saz-70); S = shadows(T, P, float(L[0]), float(L[1]), float(L[2])) if ph != 'night' else np.ones_like(T)
        land = light_terrain(ph, T, P, N, S, dx, dy, dz, saz, laz=saz-70, albedo=sand, lit_from=(-3, -2), fog_k=0.030, mist=0.0, exposure=1.08)
        img = np.where((T > 0)[..., None], land, sky)
        if ss2 > 1:
            a = np.clip(lin2srgb(tone(img)), 0, 1); im = Image.fromarray((a*255+.5).astype(np.uint8)).resize((1080, 2400), Image.LANCZOS); a = np.asarray(im, np.float32)/255
            r = np.random.default_rng(3); a = a+r.normal(0, 1, a.shape[:2])[..., None]*0.009+(r.random(a.shape)-.5)/255
            Image.fromarray((np.clip(a, 0, 1)*255+.5).astype(np.uint8)).save('%s_%s.png' % (tag, ph))
        else: save('%s_%s.png' % (tag, ph), img)
        tiles.append(Image.open('%s_%s.png' % (tag, ph)))
    sheet = Image.new('RGB', (sum(t.width for t in tiles)+8*(len(tiles)-1), tiles[0].height), (20, 20, 20)); x = 0
    for t in tiles: sheet.paste(t, (x, 0)); x += t.width+8
    if scale < 1: sheet.save('%s_sheet.png' % tag)
