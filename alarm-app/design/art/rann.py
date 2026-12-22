"""White Rann under a full moon: salt polygons, a skin of water, the moon's path."""
import sys, numpy as np
from numba import njit, prange
from core import *; from relight import *
from core import _h
from PIL import Image

@njit(fastmath=True)
def cracks(x, z):
    """distance to the nearest edge of an irregular polygon mesh"""
    ix = int(np.floor(x)); iz = int(np.floor(z)); d1 = 9.0; bx = 0.0; bz = 0.0
    for a in range(-1, 2):
        for b in range(-1, 2):
            px = ix+a+0.12+0.76*_h(ix+a, iz+b); pz = iz+b+0.12+0.76*_h(ix+a+57, iz+b+113)
            d = (px-x)**2+(pz-z)**2
            if d < d1: d1 = d; bx = px; bz = pz
    e = 9.0
    for a in range(-2, 3):
        for b in range(-2, 3):
            px = ix+a+0.12+0.76*_h(ix+a, iz+b); pz = iz+b+0.12+0.76*_h(ix+a+57, iz+b+113)
            qx = px-bx; qz = pz-bz; l = np.sqrt(qx*qx+qz*qz)
            if l > 1e-4:
                v = ((0.5*(px+bx)-x)*qx+(0.5*(pz+bz)-z)*qz)/l
                if v < e: e = v
    return e

@njit(parallel=True, fastmath=True)
def ground(dx, dy, dz, f, cam):
    H, W = dx.shape; T = np.full((H, W), -1.0, np.float32); R = np.zeros((H, W), np.float32); NX = np.zeros((H, W), np.float32); NZ = np.zeros((H, W), np.float32); G = np.zeros((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            if dy[j, i] >= -1e-5: continue
            t = cam/(-dy[j, i]); x = dx[j, i]*t+31.0; z = dz[j, i]*t+11.0; T[j, i] = t
            w = fbm(x*0.8, z*0.8, 4); u = x*1.9+0.42*w; v = z*1.9+0.42*fbm(x*0.8+9, z*0.8, 4)
            foot = min(t/f*3, 1.0); fz = t*t/(cam*f)
            e0 = cracks(u, v); wd = 0.060+0.030*fbm(x*3, z*3, 3)+fz*0.45
            amp = 0.05/(0.05+fz*0.45)
            r = np.exp(-(e0/wd)**2)*amp
            h = 0.004
            ex = np.exp(-(cracks(u+h*3, v)/wd)**2)*amp; ez = np.exp(-(cracks(u, v+h*3)/wd)**2)*amp
            g = fbm(x*14, z*14, 4); att = np.exp(-t*0.5)
            NX[j, i] = (r-ex)/(h*3)*0.040+0.30*(noised(x*30, z*30)[1])*0.10*att; NZ[j, i] = (r-ez)/(h*3)*0.040+0.30*(noised(x*30, z*30)[2])*0.10*att
            R[j, i] = r; G[j, i] = g
    return T, R, NX, NZ, G

if __name__ == '__main__':
    scale = float(sys.argv[1]); tag = sys.argv[2] if len(sys.argv) > 2 else 'rann'
    k = 1.3 if scale >= 1 else 1.0; W, H = int(1080*scale*k), int(2400*scale*k); f, hz = 1.36*W, 0.50*H
    dx, dy, dz = view(W, H, f, hz)
    # moonlit blue sky with a warm band where the sun has just gone
    PHASES['moon'] = dict(el=13.5, sun=[(0,'#C88F86'),(2.5,'#A8808F'),(6,'#747499'),(12,'#48608F'),(24,'#274570'),(50,'#142B50'),(90,'#0B1A35')],
        away=[(0,'#8E7C90'),(5,'#67709A'),(14,'#3C5583'),(34,'#1E3963'),(90,'#0B1A35')], glow=('#CFE0F5',0.14), stars=0.55, moon=0.0)
    saz, el = 5.5, 13.5
    sky, s, ang, e, d = make_sky('moon' if False else 'night', dx, dy, dz, saz, W, H, f, hz, clouds=0, disc=False) if False else (None,)*5
    p = PHASES['moon']; A = sky_lut(p['sun']); B = sky_lut(p['away'])
    ee = np.degrees(np.arcsin(np.clip(dy, -1, 1))); az = np.degrees(np.arctan2(dx, dz))
    def skyc(ee, az):
        idx = np.clip(ee, 0, 89.9)/90*719; i0 = idx.astype(int); fr = (idx-i0)[..., None]; i1 = np.minimum(i0+1, 719)
        side = np.exp(-(np.abs(az-saz)/40.0)**2)[..., None]
        return (B[i0]*(1-fr)+B[i1]*fr)*(1-side)+(A[i0]*(1-fr)+A[i1]*fr)*side
    sky = skyc(ee, az)
    s = np.array([np.sin(np.radians(saz))*np.cos(np.radians(el)), np.sin(np.radians(el)), np.cos(np.radians(saz))*np.cos(np.radians(el))])
    ang = np.degrees(np.arccos(np.clip(dx*s[0]+dy*s[1]+dz*s[2], -1, 1)))
    st = stars_layer(W, H, f, hz, 0.12); sky = sky+st*(0.55*ss(10, 34, ee)*ss(3.5, 9, ang))[..., None]
    sky = sky+hex2lin('#CFE0F5')*(0.20*np.exp(-ang/5.0)+0.10*np.exp(-ang/15))[..., None]
    # the moon, with maria
    R = 3.0; m = ss(R+0.05, R-0.05, ang); mx = (az-saz)/R; my = (ee-el)/R
    mm = np.vectorize(lambda a, b: 0.0)(0, 0)
    face = np.zeros_like(ang); jj, ii = np.where(m > 0)
    face[jj, ii] = [fbm(6.3+1.15*a, 2.4+1.15*b, 5) for a, b in zip(mx[jj, ii], my[jj, ii])]
    limb = np.sqrt(np.clip(1-(ang/R)**2, 0, 1))
    mc = hex2lin('#FBF4E2')*(1.05-0.42*ss(0.42, 0.60, face))[..., None]*(0.80+0.20*limb)[..., None]
    sky = sky*(1-m[..., None])+mc*m[..., None]
    # low mountains far away (Kala Dungar)
    prof = np.array([fbm(3+a*0.10, 1.0, 5) for a in az[0]]); prof = hz-H*(0.004+0.020*np.clip((prof-0.40)*3.2, 0, 1))
    yy = np.arange(H)[:, None]; hill = ss(-0.6, 0.6, yy-prof[None])*(yy < hz)
    sky = sky*(1-hill[..., None]*0.62)+hex2lin('#4C5278')*0.62*hill[..., None]
    T, RR, nx, nz, G = ground(dx, dy, dz, f, 0.62)
    n = np.stack([nx, np.ones_like(nx), nz], -1); n /= np.linalg.norm(n, axis=-1, keepdims=True)
    ml = np.array([s[0]*0.4-0.52, 0.42, s[2]*0.75]); ml /= np.linalg.norm(ml)
    nd = np.clip((n*ml).sum(-1), 0, 1)
    salt = hex2lin('#DDE6F0')*(0.72+0.42*G[..., None])
    base = salt*(hex2lin('#5D7199')*0.52+hex2lin('#BFD2EA')*0.42*(nd**1.2)[..., None])
    # thin water inside some polygons mirrors the sky and the moon
    dv = np.stack([dx, dy, dz], -1); wn = np.stack([nx*0.10, np.ones_like(nx), nz*0.10], -1); wn /= np.linalg.norm(wn, axis=-1, keepdims=True)
    dn = (dv*wn).sum(-1); r = dv-2*dn[..., None]*wn; r[..., 1] = np.abs(r[..., 1])
    re = np.degrees(np.arcsin(np.clip(r[..., 1], -1, 1))); ra = np.degrees(np.arctan2(r[..., 0], r[..., 2]))
    refl = skyc(re, ra); ra2 = np.degrees(np.arccos(np.clip(r@s, -1, 1)))
    refl = refl+hex2lin('#FBF4E2')*(1.0*ss(R+0.9, R-0.7, ra2)+0.30*np.exp(-ra2/3.2)+0.10*np.exp(-ra2/9))[..., None]
    F = np.clip(0.16+0.84*(1-np.clip(-dn, 0, 1))**3.2, 0, 0.92)*(1-0.80*np.clip(RR*1.3, 0, 1))
    wet = np.clip(F, 0, 1)[..., None]
    g = base*(1-wet)+refl*wet
    fade = np.exp(-np.maximum(-dy, 0)*f/(0.010*H))[..., None]
    g = g*(1-0.8*fade)+skyc(np.zeros_like(ee), az)*0.8*fade
    img = np.where((dy < 0)[..., None], g, sky)
    if k > 1:
        a = np.clip(lin2srgb(tone(img)), 0, 1); a = np.asarray(Image.fromarray((a*255+.5).astype(np.uint8)).resize((1080, 2400), Image.LANCZOS), np.float32)/255
        q = np.random.default_rng(3); a = a+q.normal(0, 1, a.shape[:2])[..., None]*0.009+(q.random(a.shape)-.5)/255
        Image.fromarray((np.clip(a, 0, 1)*255+.5).astype(np.uint8)).save('%s.png' % tag)
    else: save('%s.png' % tag, img)
