"""Landscape renderer for Arise: ray-marched terrain relit at any hour of the day."""
import numpy as np
from numba import njit, prange
from PIL import Image

# ---------------------------------------------------------------- noise ----
@njit(fastmath=True, inline='always')
def _h(ix, iz):
    n = (ix * 374761393 + iz * 668265263) & 0xffffffff
    n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
    return ((n ^ (n >> 16)) & 0xffffffff) / 4294967295.0

@njit(fastmath=True, inline='always')
def noised(x, z):
    ix = int(np.floor(x)); iz = int(np.floor(z))
    fx = x - ix; fz = z - iz
    ux = fx*fx*fx*(fx*(fx*6-15)+10); uz = fz*fz*fz*(fz*(fz*6-15)+10)
    dux = 30*fx*fx*(fx*(fx-2)+1); duz = 30*fz*fz*(fz*(fz-2)+1)
    a = _h(ix, iz); b = _h(ix+1, iz); c = _h(ix, iz+1); d = _h(ix+1, iz+1)
    k1 = b-a; k2 = c-a; k4 = a-b-c+d
    return a + k1*ux + k2*uz + k4*ux*uz, dux*(k1 + k4*uz), duz*(k2 + k4*ux)

@njit(fastmath=True)
def eroded(x, z, octs):
    """fbm damped by its own slope, which carves valleys the way water does"""
    a = 0.0; b = 1.0; dx = 0.0; dz = 0.0
    for _ in range(octs):
        n, nx, nz = noised(x, z)
        dx += nx; dz += nz
        a += b*n/(1.0 + dx*dx + dz*dz)
        b *= 0.5
        x, z = 2.0*(0.8*x - 0.6*z), 2.0*(0.6*x + 0.8*z)
    return a

@njit(fastmath=True)
def fbm(x, z, octs):
    a = 0.0; b = 0.5
    for _ in range(octs):
        n, _, _ = noised(x, z)
        a += b*n; b *= 0.5
        x, z = 2.02*(0.8*x - 0.6*z), 2.02*(0.6*x + 0.8*z)
    return a

@njit(fastmath=True)
def ridged(x, z, octs):
    a = 0.0; b = 0.5; w = 1.0
    for _ in range(octs):
        n, _, _ = noised(x, z)
        r = 1.0 - abs(2*n-1); r = r*r*w
        w = min(1.0, max(0.0, r*1.8))
        a += b*r; b *= 0.5
        x, z = 2.05*(0.8*x - 0.6*z)+3.1, 2.05*(0.6*x + 0.8*z)+1.7
    return a

@njit(fastmath=True, inline='always')
def sstep(a, b, x):
    t = (x-a)/(b-a)
    t = 0.0 if t < 0 else (1.0 if t > 1 else t)
    return t*t*(3-2*t)

# --------------------------------------------------------------- colour ----
def hex2lin(h):
    h = h.lstrip('#'); c = np.array([int(h[i:i+2], 16) for i in (0, 2, 4)])/255.0
    return np.where(c <= 0.04045, c/12.92, ((c+0.055)/1.055)**2.4)

def lin2srgb(c):
    c = np.clip(c, 0, None)
    return np.where(c <= 0.0031308, 12.92*c, 1.055*np.power(np.maximum(c, 1e-9), 1/2.4)-0.055)

M1 = np.array([[0.4122214708,0.5363325363,0.0514459929],[0.2119034982,0.6806995451,0.1073969566],[0.0883024619,0.2817188376,0.6299787005]])
M2 = np.array([[0.2104542553,0.7936177850,-0.0040720468],[1.9779984951,-2.4285922050,0.4505937099],[0.0259040371,0.0721888,-0.0980]])
M2[2] = [0.0259040371, 0.7827717662, -0.8086757660]
def lin2oklab(c): return np.cbrt(c@M1.T)@M2.T
def oklab2lin(l): return ((l@np.linalg.inv(M2).T)**3)@np.linalg.inv(M1).T

def sky_lut(stops, n=720):
    """stops: [(elevation_deg, '#hex'), ...] -> linear rgb for 0..90 degrees, blended in OKLab"""
    e = np.array([s[0] for s in stops], float); c = np.array([lin2oklab(hex2lin(s[1])) for s in stops])
    # smooth interpolation: resample then blur, so no visible bands at the stops
    x = np.linspace(0, 90, n)
    lab = np.stack([np.interp(x, e, c[:, i]) for i in range(3)], 1)
    k = np.array([1, 4, 6, 4, 1.0]); k /= k.sum()
    for _ in range(10):
        p = np.pad(lab, ((2, 2), (0, 0)), 'edge'); lab = sum(k[j]*p[j:j+n] for j in range(5))
    return np.clip(oklab2lin(lab), 0, None)

def tone(c, knee=0.78):
    """roll highlights off without shifting their hue"""
    c = np.clip(c, 0, None); m = c.max(-1, keepdims=True)
    r = np.where(m > knee, knee+(1-knee)*(1-np.exp(-(m-knee)/(1-knee))), m)
    o = c*(r/np.maximum(m, 1e-6)); w = np.clip((m-1.0)*0.32, 0, 0.85)
    return o*(1-w)+w

def save(path, rgb_lin, alpha=None, grain=0.010, seed=1):
    rng = np.random.default_rng(seed)
    s = lin2srgb(tone(rgb_lin))
    g = rng.normal(0, 1, s.shape[:2])[..., None]
    s = s + g*grain*(0.35 + 0.65*(1-np.clip(s.mean(-1, keepdims=True), 0, 1)))
    s = s + (rng.random(s.shape)-0.5)/255
    a = (np.clip(s, 0, 1)*255+0.5).astype(np.uint8)
    if alpha is not None:
        a = np.dstack([a, (np.clip(alpha, 0, 1)*255+0.5).astype(np.uint8)])
    Image.fromarray(a).save(path)
