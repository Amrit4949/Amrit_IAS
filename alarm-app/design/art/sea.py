"""Open sea with physically shaped glitter, seen from the shore. Silhouettes and their reflections are composited in."""
import sys, time, numpy as np
from numba import njit, prange
from core import *; from relight import *
from PIL import Image

@njit(parallel=True, fastmath=True)
def waves(dx, dy, dz, f, cam, K, A, D, PH):
    H, W = dx.shape
    SX = np.zeros((H, W), np.float32); SZ = np.zeros((H, W), np.float32); V = np.zeros((H, W), np.float32); TT = np.full((H, W), -1.0, np.float32)
    for j in prange(H):
        for i in range(W):
            if dy[j, i] >= -1e-5: continue
            t = cam/(-dy[j, i]); x = dx[j, i]*t; z = dz[j, i]*t; TT[j, i] = t
            fx = t/f; fz = t*t/(cam*f)
            sx = 0.0; sz = 0.0; v = 0.0
            for k in range(len(K)):
                cx = np.sin(D[k]); cz = np.cos(D[k])
                foot = K[k]*np.sqrt((cx*fx)**2+(cz*fz)**2)
                w = np.exp(-foot*foot*0.11)
                a = A[k]*K[k]
                p = K[k]*(x*cx+z*cz)+PH[k]
                # sharpened crests
                c = np.cos(p+0.55*np.sin(p))
                sx += w*a*cx*c; sz += w*a*cz*c
                v += (1-w*w)*a*a*0.5
            SX[j, i] = sx; SZ[j, i] = sz; V[j, i] = v
    return SX, SZ, V, TT

def spectrum(n=120, lo=1.6, hi=95.0, wind=0.35, seed=5, amp=0.0165):
    r = np.random.default_rng(seed)
    K = np.exp(np.linspace(np.log(lo), np.log(hi), n))*(1+0.1*r.normal(size=n))
    A = amp*K**-1.02; D = np.pi+wind+r.normal(0, 0.62, n); PH = r.uniform(0, 6.283, n)
    return K.astype(np.float64), A.astype(np.float64), D.astype(np.float64), PH.astype(np.float64)

def sky_at(p, az, e, saz):
    A = sky_lut(p['sun']); B = sky_lut(p['away'])
    idx = np.clip(e, 0, 89.9)/90*719; i0 = idx.astype(int); fr = (idx-i0)[..., None]; i1 = np.minimum(i0+1, 719)
    sA = A[i0]*(1-fr)+A[i1]*fr; sB = B[i0]*(1-fr)+B[i1]*fr
    d = np.abs(az-saz); side = np.exp(-(d/46.0)**2)[..., None]
    gc, ga = p['glow']
    return sB*(1-side)+sA*side + hex2lin(gc)*ga*0.42*(np.exp(-(d/30)**2)*np.exp(-np.maximum(e, 0)/6.5))[..., None]

def sea(ph, dx, dy, dz, f, saz, el, cam=1.0, amp=0.030, deep='#0A2A38', seed=5, glit=1.0, wind=0.35):
    p = PHASES[ph]; K, A, D, PHs = spectrum(seed=seed, amp=amp, wind=wind)
    sx, sz, v, t = waves(dx.astype(np.float32), dy.astype(np.float32), dz.astype(np.float32), f, cam, K, A, D, PHs)
    n = np.stack([-sx, np.ones_like(sx), -sz], -1); n /= np.linalg.norm(n, axis=-1, keepdims=True)
    dv = np.stack([dx, dy, dz], -1)
    dn = (dv*n).sum(-1); dn = np.minimum(dn, -0.002)
    r = dv-2*dn[..., None]*n; r[..., 1] = np.abs(r[..., 1])+0.35*np.sqrt(v+1e-6)
    r /= np.linalg.norm(r, axis=-1, keepdims=True)
    e = np.degrees(np.arcsin(np.clip(r[..., 1], -1, 1))); az = np.degrees(np.arctan2(r[..., 0], r[..., 2]))
    F = 0.02+0.98*np.power(1-np.clip(-dn, 0, 1), 5)
    F = np.clip(F*0.86+0.13, 0, 0.94)
    col = sky_at(p, az, e, saz)*F[..., None]+hex2lin(deep)*(1-F)[..., None]
    s = np.array([np.sin(np.radians(saz))*np.cos(np.radians(el)), np.sin(np.radians(el)), np.cos(np.radians(saz))*np.cos(np.radians(el))])
    if el > -2:
        h = s-dv; hx = -h[..., 0]/np.maximum(h[..., 1], 1e-3); hz = -h[..., 2]/np.maximum(h[..., 1], 1e-3)
        s2 = v+0.0022
        q = ((hx-sx)**2*0.85+(hz-sz)**2)/(2*s2)
        g = np.exp(-q)/(6.283*s2)*0.075*glit
        far = np.exp(-np.maximum(-dy, 0)*3.0)
        tint = hex2lin(p['glow'][0])
        g = np.minimum(g, 3.0)*(0.22+0.78*far)*np.sqrt(F)*1.5
        col = col+tint*g[..., None]*1.25+np.maximum(g-1.0, 0)[..., None]*np.array([0.9, 0.62, 0.34])
    return col, sx, sz, v, t
