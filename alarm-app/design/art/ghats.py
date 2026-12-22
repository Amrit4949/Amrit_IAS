import sys, numpy as np
from numba import njit, prange
from core import *; from relight import *
from core import _h
from PIL import Image

@njit(fastmath=True)
def base(x, z, octs):
    w = fbm(x*0.35+4.0, z*0.35, 3)
    h = 1.75*(ridged(x*0.21+0.55*w+1.0, z*0.21+3.3, 4)**1.10)*sstep(3.0, 9.0, z)
    # rolling ridges that overlap each other, near to far
    u = z*0.95+1.5*fbm(x*0.33+1.0, z*0.20+2.0, 3)*2.0+0.25*x
    r = 0.5+0.5*np.sin(u*1.9)
    h += (0.16+0.52*r**1.6)*(0.55+0.9*fbm(x*0.55+8.0, z*0.3, 3))*sstep(0.8, 2.6, z)
    h += 0.42*fbm(x*0.8+2.0, z*0.8+6.0, min(octs, 5))+0.050*z*sstep(0, 10, z)
    n = sstep(3.4, 0.9, z)
    h += n*(0.62*sstep(-0.1, 1.7, x+0.10)*sstep(0.2, 1.1, z)-0.10)
    return h

@njit(fastmath=True)
def canopy(x, z):
    """rounded crowns of an evergreen forest"""
    best = 0.0
    for lv in range(2):
        c = 0.0235 if lv == 0 else 0.0125
        gx = x/c+lv*7.7; gz = z/c+lv*3.1; ix = int(np.floor(gx)); iz = int(np.floor(gz))
        for a in range(-1, 2):
            for b in range(-1, 2):
                tx = ix+a+_h(ix+a+3, iz+b+8+lv); tz = iz+b+_h(ix+a+71, iz+b+17+lv)
                r = 0.55+0.40*_h(ix+a+15, iz+b+5); d2 = ((gx-tx)**2+(gz-tz)**2)/(r*r)
                if d2 < 1:
                    v = c*(0.55+0.65*_h(ix+a+5, iz+b+55))*np.sqrt(1-d2)
                    if v > best: best = v
    return best

@njit(parallel=True, fastmath=True)
def geometry(W, H, f, horizon, cam):
    T = np.full((H, W), -1.0, np.float32); P = np.zeros((H, W, 3), np.float32); N = np.zeros((H, W, 3), np.float32); C = np.zeros((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            dx = (i+0.5-W/2)/f; dy = (horizon-(j+0.5))/f; dz = 1.0
            l = np.sqrt(dx*dx+dy*dy+1.0); dx /= l; dy /= l; dz /= l
            t = 0.5; prev = t; hit = False
            for s in range(700):
                x = dx*t; y = cam+dy*t; z = dz*t
                if y > 3.8 and dy > 0: break
                b = base(x, z, 5); d = y-b
                if d < 0.036 and t < 6:
                    d -= canopy(x, z)
                    if d < 0.0006*t: hit = True; break
                    prev = t; t += max(0.35*d, 0.0024*t)
                else:
                    if d < 0.0008*t: hit = True; break
                    prev = t; t += max(0.36*(d-0.032 if t < 6 else d), 0.0024*t)
                if t > 30: break
            if hit:
                a = prev; b2 = t; near = t < 6
                for _ in range(7):
                    m = 0.5*(a+b2); xx = dx*m; zz = dz*m
                    hh = base(xx, zz, 5)+(canopy(xx, zz) if near else 0.0)
                    if cam+dy*m-hh < 0: b2 = m
                    else: a = m
                t = b2; x = dx*t; z = dz*t; e = max(0.0011*t, 0.0016)
                if near:
                    h1 = base(x-e, z, 5)+canopy(x-e, z); h2 = base(x+e, z, 5)+canopy(x+e, z)
                    h3 = base(x, z-e, 5)+canopy(x, z-e); h4 = base(x, z+e, 5)+canopy(x, z+e); C[j, i] = (canopy(x, z)/0.026)*(0.55+0.9*fbm(x*60, z*60, 3))
                else:
                    h1 = base(x-e, z, 5); h2 = base(x+e, z, 5); h3 = base(x, z-e, 5); h4 = base(x, z+e, 5); C[j, i] = 0.6
                nx = h1-h2; nz = h3-h4; ny = 2*e; q = np.sqrt(nx*nx+ny*ny+nz*nz)
                T[j, i] = t; P[j, i, 0] = x; P[j, i, 1] = base(x, z, 5); P[j, i, 2] = z
                N[j, i, 0] = nx/q; N[j, i, 1] = ny/q; N[j, i, 2] = nz/q
    return T, P, N, C

if __name__ == '__main__':
    scale = float(sys.argv[1]); phases = sys.argv[2].split(','); tag = sys.argv[3] if len(sys.argv) > 3 else 'ghats'
    k = 1.35 if scale >= 1 else 1.0; W, H = int(1080*scale*k), int(2400*scale*k); f, hz = 1.36*W, 0.45*H
    T, P, N, C = geometry(W, H, f, hz, 1.80); dx, dy, dz = view(W, H, f, hz); saz = -9.0; tiles = []
    green = lambda alt, ny, n1, n2: (np.array([0.046, 0.082, 0.036])*(0.20+1.15*np.clip(C, 0, 1.2)[..., None]**1.6)*(0.55+0.95*n1[..., None])+np.array([0.03, 0.03, 0.0])*n2[..., None])
    import relight; relight.POOL_BASE[:] = [0.42, 3.4]
    for ph in phases:
        sky, s, ang, e, d = make_sky(ph, dx, dy, dz, saz, W, H, f, hz, seed=33.0, clouds=1.5, disc=(ph != 'monsoon'))
        L = light_dir(ph, saz, laz=saz-60)
        land = light_terrain(ph, T, P, N, np.ones_like(T), dx, dy, dz, saz, laz=saz-60, albedo=green, lit_from=(-3, -2), fog_k=0.066, mist=1.75)
        img = np.where((T > 0)[..., None], land, sky)
        if k > 1:
            a = np.clip(lin2srgb(tone(img)), 0, 1); a = np.asarray(Image.fromarray((a*255+.5).astype(np.uint8)).resize((1080, 2400), Image.LANCZOS), np.float32)/255
            r = np.random.default_rng(3); a = a+r.normal(0, 1, a.shape[:2])[..., None]*0.009+(r.random(a.shape)-.5)/255
            Image.fromarray((np.clip(a, 0, 1)*255+.5).astype(np.uint8)).save('%s_%s.png' % (tag, ph))
        else: save('%s_%s.png' % (tag, ph), img)
        tiles.append(Image.open('%s_%s.png' % (tag, ph)))
    if scale < 1:
        sheet = Image.new('RGB', (sum(t.width for t in tiles)+8*(len(tiles)-1), tiles[0].height), (20, 20, 20)); x = 0
        for t in tiles: sheet.paste(t, (x, 0)); x += t.width+8
        sheet.save('%s_sheet.png' % tag)
