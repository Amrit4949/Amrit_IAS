import numpy as np
from numba import njit, prange
from core import *
from core import _h

# Sky by elevation above the horizon, sunward side and opposite side.
PHASES = {
 'night':    dict(el=-24, sun=[(0,'#16303F'),(4,'#122638'),(12,'#0C1B2E'),(30,'#08121F'),(90,'#040A14')],
                  away=[(0,'#132A3A'),(6,'#0F2032'),(20,'#0A1626'),(90,'#040A14')], glow=('#1C4450',0.10), stars=1.0, moon=1.25),
 'first':    dict(el=-11, sun=[(0,'#E07A3A'),(1.6,'#B5694A'),(4,'#6D6460'),(8,'#33596B'),(16,'#173F58'),(32,'#0C2440'),(90,'#050F20')],
                  away=[(0,'#23465A'),(6,'#1A384F'),(18,'#112842'),(40,'#0A1B33'),(90,'#050F20')], glow=('#E9803C',0.42), stars=0.75, moon=0.0),
 'civil':    dict(el=-4.5, sun=[(0,'#FFB35C'),(3,'#F8A068'),(7,'#E6A088'),(12,'#B9AFA6'),(20,'#74A0AC'),(34,'#38718F'),(58,'#1D476C'),(90,'#112E50')],
                  away=[(0,'#5E7C95'),(5,'#B08C98'),(10,'#A491A4'),(18,'#6E8CA6'),(36,'#386A8C'),(90,'#122F52')], glow=('#FFA552',0.62), stars=0.12, moon=0.0),
 'sunrise':  dict(el=7.4, sun=[(0,'#FFCF8C'),(4,'#FFC394'),(9,'#F5C8AE'),(16,'#D0D2C6'),(28,'#93BCCB'),(46,'#5795BA'),(70,'#32719F'),(90,'#2A648F')],
                  away=[(0,'#C9B7B4'),(5,'#D9BDBA'),(12,'#B9C3CC'),(28,'#82AFC8'),(90,'#2C6791')], glow=('#FFB765',0.80), stars=0.0, moon=0.0),
 'morning':  dict(el=16, sun=[(0,'#FFF1D2'),(5,'#F3EBDC'),(12,'#D2E3E8'),(24,'#A2CBE0'),(44,'#6AACD4'),(80,'#3F88BE')],
                  away=[(0,'#DDE6E8'),(8,'#C8DEE8'),(24,'#98C5DE'),(80,'#3F88BE')], glow=('#FFE7B0',0.85), stars=0.0, moon=0.0),
 'day':      dict(el=42, sun=[(0,'#E2EEF2'),(8,'#C2DFEC'),(22,'#8FC4E4'),(46,'#559FD6'),(85,'#2F78BC')],
                  away=[(0,'#DCEAF0'),(8,'#BCDBEA'),(22,'#8AC0E2'),(85,'#2F78BC')], glow=('#FFFFFF',0.10), stars=0.0, moon=0.0),
 'monsoon':  dict(el=9, sun=[(0,'#F3D9B4'),(4,'#E6D3B8'),(10,'#C9CDBF'),(20,'#A3B8B4'),(38,'#7D9BA0'),(90,'#5B7D88')],
                  away=[(0,'#C2CDC6'),(8,'#A9BDB9'),(24,'#8AA6A9'),(90,'#5B7D88')], glow=('#FFD9A0',0.55), stars=0.0, moon=0.0),
 'dusk':     dict(el=-3.2, sun=[(0,'#FF8A5C'),(3,'#F0776B'),(7,'#C76F88'),(13,'#8A6A95'),(22,'#54608F'),(40,'#2C416F'),(90,'#142347')],
                  away=[(0,'#51607F'),(6,'#8B728F'),(14,'#69698F'),(30,'#3C4F7C'),(90,'#152549')], glow=('#FF7A50',0.55), stars=0.20, moon=0.0),
}

@njit(parallel=True, fastmath=True)
def stars_layer(W, H, f, horizon, density):
    out = np.zeros((H, W, 3), np.float32)
    cells = 7.0*W/1080.0
    for j in prange(H):
        for i in range(W):
            cx = i/cells; cy = j/cells
            ix = int(np.floor(cx)); iy = int(np.floor(cy))
            v = 0.0; tint = 0.5
            for a in range(-1, 2):
                for b in range(-1, 2):
                    r = _h(ix+a+911, iy+b+77)
                    if r > 1.0-density:
                        q = (r-(1.0-density))/density
                        sx = ix+a+_h(ix+a+5, iy+b+31); sy = iy+b+_h(ix+a+97, iy+b+3)
                        d2 = (cx-sx)**2+(cy-sy)**2
                        m = 0.05+1.7*q**14
                        s = 0.028+0.070*q**10
                        v += m*np.exp(-d2/(2*s*s*2.2))
                        tint = _h(ix+a+7, iy+b+13)
            out[j, i, 0] = v*(0.86+0.24*tint); out[j, i, 1] = v*0.95; out[j, i, 2] = v*(1.12-0.22*tint)
    return out

@njit(parallel=True, fastmath=True)
def cirrus(dx, dy, dz, seed):
    H, W = dx.shape; out = np.zeros((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            y = dy[j, i]
            if y < 0.012: continue
            u = dx[j, i]/(y+0.055); v = dz[j, i]/(y+0.055)
            w = fbm(u*0.9+seed, v*0.35+seed*0.7, 5)
            n = fbm(u*0.75+1.6*w+seed, v*2.1+0.9*w, 7)
            m = fbm(u*0.42-seed, v*0.55+3.3, 4)
            c = sstep(0.47, 0.74, n)*sstep(0.47, 0.66, m)
            out[j, i] = c*sstep(0.02, 0.12, y)*sstep(0.80, 0.30, y)
    return out

@njit(parallel=True, fastmath=True)
def detail(P, T, fx, fz, octs, seed):
    H, W = T.shape; out = np.zeros((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            if T[j, i] > 0: out[j, i] = fbm(P[j, i, 0]*fx+seed, P[j, i, 2]*fz+seed*1.7, octs)
    return out

def view(W, H, f, horizon):
    x = (np.arange(W)+0.5-W/2)/f; y = (horizon-(np.arange(H)+0.5))/f
    dx, dy = np.meshgrid(x, y); l = np.sqrt(dx*dx+dy*dy+1)
    return (dx/l).astype(np.float32), (dy/l).astype(np.float32), (1/l).astype(np.float32)

def lerp(a, b, t): return a+(b-a)*t
def ss(a, b, x):
    t = np.clip((x-a)/(b-a), 0, 1); return t*t*(3-2*t)

def make_sky(ph, dx, dy, dz, saz, W, H, f, horizon, sun_el=None, clouds=1.0, seed=3.0, disc=True, star_density=0.13, disc_size=1.0):
    p = PHASES[ph]; el = p['el'] if sun_el is None else sun_el
    A = sky_lut(p['sun']); B = sky_lut(p['away'])
    e = np.degrees(np.arcsin(np.clip(dy, -1, 1))); idx = np.clip(e, 0, 89.9)/90*719
    i0 = idx.astype(int); fr = (idx-i0)[..., None]
    sA = A[i0]*(1-fr)+A[np.minimum(i0+1, 719)]*fr; sB = B[i0]*(1-fr)+B[np.minimum(i0+1, 719)]*fr
    az = np.degrees(np.arctan2(dx, dz)); d = np.abs(az-saz)
    side = np.exp(-(d/46.0)**2)[..., None]
    col = sB*(1-side)+sA*side
    s = np.array([np.sin(np.radians(saz))*np.cos(np.radians(el)), np.sin(np.radians(el)), np.cos(np.radians(saz))*np.cos(np.radians(el))])
    mu = np.clip(dx*s[0]+dy*s[1]+dz*s[2], -1, 1); ang = np.degrees(np.arccos(mu))
    gc, ga = p['glow']; g = hex2lin(gc)
    # broad low glow hugging the horizon, then a tight aureole
    col = col + g*ga*0.42*(np.exp(-(d/30)**2)*np.exp(-np.maximum(e, 0)/6.5))[..., None]
    if el > -2:
        col = col + g*ga*(0.55*np.exp(-ang/7.5)+0.55*np.exp(-ang/2.4))[..., None]
    if clouds > 0:
        c = cirrus(dx.astype(np.float32), dy.astype(np.float32), dz.astype(np.float32), seed)*clouds
        lowlit = hex2lin({'night':'#16283A','first':'#7A5550','civil':'#FFB48A','sunrise':'#FFE2BE','morning':'#FFFFFF','day':'#FFFFFF','dusk':'#F58C86','monsoon':'#EDEBE0'}[ph])
        k = (0.45+0.55*np.exp(-(d/55)**2))
        col = lerp(col, lowlit*1.02, (c*k*{'night':.25,'first':.40,'civil':.62,'sunrise':.62,'morning':.55,'day':.60,'dusk':.60,'monsoon':.85}[ph])[..., None])
    if p['stars'] > 0:
        st = stars_layer(W, H, f, horizon, star_density)
        col = col + st*(p['stars']*ss(4, 26, e)*0.85)[..., None]
    if disc and el > -1.2:
        r = 1.55*disc_size
        m = ss(r+0.10, r-0.10, ang)
        sc = hex2lin('#FFF3CF')*1.35 if el > 4 else hex2lin('#FFE3A0')*1.30
        col = lerp(col, sc, m[..., None])
    return col, s, ang, e, d

POOL_BASE = [0.35, 2.1]
def light_dir(ph, saz, laz=None, sun_el=None):
    el = PHASES[ph]['el'] if sun_el is None else sun_el
    el = max(el, {'civil':5.0,'dusk':5.0,'sunrise':11.0,'morning':24.0,'first':4.0,'monsoon':20.0}.get(ph, el)); a = saz-64 if laz is None else laz
    return np.array([np.sin(np.radians(a))*np.cos(np.radians(el)), np.sin(np.radians(el)), np.cos(np.radians(a))*np.cos(np.radians(el))])

def light_terrain(ph, T, P, N, S, dx, dy, dz, saz, alt_snow=(1.25, 2.05), sun_el=None, mist=1.0, lit_from=None, albedo='alpine', fog_k=0.055, exposure=1.0, seed=2.0, K=None, laz=None):
    p = PHASES[ph]; el = p['el'] if sun_el is None else sun_el
    A = sky_lut(p['sun']); B = sky_lut(p['away'])
    alt = P[..., 1]; ny = N[..., 1]
    s = np.array([np.sin(np.radians(saz))*np.cos(np.radians(el)), np.sin(np.radians(el)), np.cos(np.radians(saz))*np.cos(np.radians(el))])
    n1 = detail(P.astype(np.float32), T, 1.9, 1.9, 5, seed)
    n2 = detail(P.astype(np.float32), T, 9.0, 9.0, 4, seed+5)
    if albedo == 'alpine':
        snow = ss(0.40, 0.66, ny+0.16*(alt-alt_snow[0])+0.55*(n1-0.48))*ss(alt_snow[0], alt_snow[1], alt+1.3*(n1-0.48))
        rock = lerp(np.array([0.085, 0.082, 0.090]), np.array([0.175, 0.160, 0.150]), n2[..., None])
        low = np.array([0.026, 0.036, 0.034])*(0.6+0.9*n2[..., None])
        base = lerp(low, rock, ss(0.7, 1.35, alt+0.6*(n1-.5))[..., None])
        alb = lerp(base, np.array([0.80, 0.85, 0.93]), snow[..., None])
    else:
        alb = albedo(alt, ny, n1, n2)
    if K is not None: alb = lerp(alb, np.array([0.020, 0.030, 0.026]), K[..., None])
    zen = 0.55*A[300]+0.45*B[300]; hs = A[14]; ha = B[30]
    nh = N[..., 0]*s[0]+N[..., 2]*s[2]
    amb = zen*(0.55+0.55*ny)[..., None]*1.15 + hs*(np.clip(nh*0.5+0.35, 0, 1)**1.4)[..., None]*0.62 + ha*(np.clip(-nh*0.6+0.30, 0, 1))[..., None]*0.55
    col = alb*amb
    if ph != 'night':
        L = light_dir(ph, saz, laz, sun_el)
        sc = hex2lin({'first':'#7E6A86','civil':'#FF8E6E','dusk':'#FF7E72','sunrise':'#FFB676','morning':'#FFE9C8','day':'#FFF8EC','monsoon':'#FFE3B4'}[ph])*{'first':0.16,'civil':1.05,'dusk':0.95,'sunrise':1.85,'morning':1.75,'day':2.1,'monsoon':1.35}[ph]
        nd = np.clip(N[..., 0]*L[0]+N[..., 1]*L[1]+N[..., 2]*L[2], 0, 1)
        lf = lit_from if lit_from is not None else {'civil':(1.55, 2.35),'dusk':(1.4, 2.3),'sunrise':(0.75, 1.75),'first':(1.8, 2.6)}.get(ph)
        high = 1.0 if lf is None else ss(lf[0], lf[1], alt)
        col = col + alb*sc*(nd*S*high)[..., None]
    if p['moon'] > 0:
        ml = np.array([-0.45, 0.62, -0.64]); nd = np.clip(N@ml, 0, 1)
        col = col + alb*hex2lin('#A9C6DA')*(nd*p['moon']*0.30)[..., None]
    # air: distance haze plus mist that pools in the valleys
    az = np.degrees(np.arctan2(dx, dz)); d = np.abs(az-saz); side = np.exp(-(d/42.0)**2)[..., None]
    far = (B[10]*(1-side)+A[10]*side)*0.96
    cool = {'night':(B[60]*0.6+A[60]*0.4)*0.95,'first':(B[90]*0.75+A[120]*0.25)*1.05,'civil':hex2lin('#5C6F96')*0.92,'sunrise':hex2lin('#9FA9C2')*0.95,'morning':hex2lin('#B9CCDA')*0.98,'monsoon':hex2lin('#B7C8C4')*0.98,'dusk':(B[110]*0.7+A[100]*0.3)*0.72}.get(ph, (B[70]*0.5+A[70]*0.5)*0.92)
    w = ss(5.5, 17.0, np.maximum(T, 0))[..., None]*{'night':1,'first':.22,'civil':.50,'dusk':.50,'sunrise':.72}.get(ph, .9)
    fogc = cool*(1-w)+far*w
    gc, ga = p['glow']; mu = np.clip(dx*s[0]+dy*s[1]+dz*s[2], -1, 1); ang = np.degrees(np.arccos(mu))
    fogc = fogc + hex2lin(gc)*ga*(0.26*np.exp(-ang/9)*ss(5.0, 14.0, np.maximum(T, 0)))[..., None]
    tt = np.maximum(T, 0)
    haze = 1-np.exp(-(tt*fog_k)**1.35)
    pool = mist*(1-np.exp(-np.maximum(tt-1.6, 0)*0.20))*np.exp(-np.maximum(alt-POOL_BASE[0], 0)*POOL_BASE[1])*(0.55+0.9*n1)
    fog = np.clip(1-(1-haze)*(1-np.clip(pool, 0, 0.93)), 0, 0.985)
    col = lerp(col, fogc, fog[..., None])
    return col*exposure
