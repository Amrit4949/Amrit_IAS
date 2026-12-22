"""Milky Way over the observatory at Hanle, Ladakh."""
import sys, numpy as np
from numba import njit, prange
from core import *; from relight import *
from core import _h
from PIL import Image, ImageDraw

@njit(parallel=True, fastmath=True)
def galaxy(U, V):
    H, W = U.shape; L = np.zeros((H, W), np.float32); D = np.zeros((H, W), np.float32); C = np.zeros((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            u = U[j, i]; v = V[j, i]
            wx = fbm(u*0.06+3, v*0.06+1, 6)-0.47; wy = fbm(u*0.06+13, v*0.06+7, 6)-0.47
            v2 = v+7.5*wy; core = np.exp(-((u+13)/19)**2)
            sg = 6.6+5.4*core
            b = np.exp(-(v2/sg)**2)*(0.36+1.05*core)+0.26*np.exp(-(v2/(sg*2.2))**2)
            n = fbm(u*0.22+1.5*wx+2, v*0.22+1.5*wy, 8)
            b *= 0.45+1.20*n
            # dust: broken, grainy, strongest just above the plane
            q = fbm(u*0.10+1.3*wx+8, v2*0.24+1.2*wy+5, 9)
            q2 = fbm(u*0.34+20, v2*0.44+2*wx, 8)
            env = np.exp(-((v2-0.4)/(sg*0.52))**2)
            lane = sstep(0.43, 0.63, q*0.72+q2*0.28+0.10*env-0.02)*env
            # one long rift that splits the band
            rf = np.exp(-((v2-0.3+3.2*(fbm(u*0.09+40, 2.0, 5)-0.47))/(0.9+1.5*q2))**2)
            lane = min(1.0, max(lane, 0.80*rf*sstep(0.30, 0.52, q2)))
            L[j, i] = b; D[j, i] = lane; C[j, i] = core
    return L, D, C

if __name__ == '__main__':
    scale = float(sys.argv[1]); tag = sys.argv[2] if len(sys.argv) > 2 else 'hanle'
    k = 1.3 if scale >= 1 else 1.0; W, H = int(1080*scale*k), int(2400*scale*k); f, hz = 1.20*W, 0.80*H
    x = (np.arange(W)+0.5-W/2)/f; y = (hz-(np.arange(H)+0.5))/f; X, Y = np.meshgrid(x, y)
    az = np.degrees(np.arctan(X)); el = np.degrees(np.arctan(Y/np.sqrt(1+X*X)))
    a = np.radians(63); px, py = 1.5, 16.0
    U = ((az-px)*np.cos(a)+(el-py)*np.sin(a)).astype(np.float32); V = (-(az-px)*np.sin(a)+(el-py)*np.cos(a)).astype(np.float32)
    L, D, C = galaxy(U, V)
    e = np.maximum(el, 0)
    base = sky_lut([(0,'#2B4A4E'),(4,'#213F4B'),(10,'#172F41'),(22,'#0F2134'),(45,'#0A1728'),(90,'#070F1D')])
    idx = np.clip(e, 0, 89.9)/90*719; i0 = idx.astype(int); fr = (idx-i0)[..., None]
    sky = base[i0]*(1-fr)+base[np.minimum(i0+1, 719)]*fr
    ext = np.clip(1-np.exp(-(e+1.0)/7.0), 0, 1)
    warm = hex2lin('#F0C79A'); cool = hex2lin('#9DBBE0'); w = np.clip(C*1.15+0.10*np.exp(-(V/7)**2), 0, 1)[..., None]
    mw = (cool*(1-w)+warm*w)*(L*(1-0.80*D)*0.36*ext)[..., None]
    mw = mw+hex2lin('#C5607A')*(0.05*np.clip(L-0.45, 0, 1)*(1-D)*ext)[..., None]
    sky = sky+mw
    # three star layers; density follows the band
    dens = np.clip(0.35+1.5*L*(1-0.8*D), 0, 1.9)
    s1 = stars_layer(W, H, f, hz, 0.16)
    big = np.zeros((H, W, 3), np.float32)
    r = np.random.default_rng(12); n = int(9000)
    yy, xx = r.uniform(0, hz, n), r.uniform(0, W, n); keep = r.uniform(0, 1.9, n) < dens[yy.astype(int), xx.astype(int)]
    yy, xx = yy[keep], xx[keep]; m = (r.pareto(1.55, len(yy))+0.25)*0.13; m = np.minimum(m, 3.4); tt = r.normal(0, 1, len(yy))
    u = W/1080.0
    for a_, b_, mm, t in zip(yy, xx, m, tt):
        sg = (0.62+0.42*min(mm, 2.2))*u*1.15; R = int(4*sg)+1; j0, i1 = int(a_), int(b_)
        ja, jb, ia, ib = max(0, j0-R), min(H, j0+R+1), max(0, i1-R), min(W, i1+R+1)
        gy, gx = np.mgrid[ja:jb, ia:ib]; g = np.exp(-((gy-a_)**2+(gx-b_)**2)/(2*sg*sg))*mm
        big[ja:jb, ia:ib] += g[..., None]*np.array([1+0.13*t, 0.97, 1-0.15*t])
    sky = sky+(s1*0.55*dens[..., None]+big*0.60)*ext[..., None]
    # ground: two ridges and the dome
    def ridge(seed, amp, base_y, fq): return np.array([base_y-amp*(fbm(seed+v*fq, seed*0.7, 6)-0.45) for v in np.linspace(0, 6, W)])
    far = ridge(4.0, 0.115*H, 0.795*H, 1.1); near = ridge(9.0, 0.10*H, 0.885*H, 0.62)
    peak = np.exp(-((np.linspace(0, 1, W)-0.71)/0.24)**2)*0.070*H; near = near-peak
    yyy = np.arange(H)[:, None]
    fa = ss(-0.7, 0.7, yyy-far[None]); na = ss(-0.7, 0.7, yyy-near[None])
    jj, ii = np.mgrid[0:H, 0:W]
    tex = np.asarray(Image.fromarray((np.array([[fbm(a*0.9, b*2.2, 5) for a in np.linspace(0, 16, 270)] for b in np.linspace(0, 16, 300)])*255).astype(np.uint8)).resize((W, H), Image.BICUBIC), np.float32)/255
    fc = hex2lin('#1B3340')*(0.62+0.55*tex)[..., None]; nc = hex2lin('#0B1820')*(0.62+0.80*tex)[..., None]*np.clip(1.15-(jj-near[None])/(0.30*H), 0.25, 1.15)[..., None]
    img = sky*(1-fa[..., None])+fc*fa[..., None]; img = img*(1-na[..., None])+nc*na[..., None]
    S = 4; cx = 0.71*W; gy = near[int(cx)]+0.004*H; u = W/1080*1.0
    dm = Image.new('L', (W, H), 0)
    big_ = Image.new('L', (int(260*u*S), int(230*u*S)), 0); dr = ImageDraw.Draw(big_); q = u*S
    dr.rectangle([70*q, 96*q, 170*q, 230*q], fill=255); dr.rectangle([62*q, 92*q, 178*q, 101*q], fill=255)
    dr.pieslice([66*q, 38*q, 174*q, 146*q], 180, 360, fill=255); dr.rectangle([150*q, 150*q, 244*q, 230*q], fill=255); dr.rectangle([146*q, 146*q, 248*q, 153*q], fill=255)
    dr.rectangle([205*q, 112*q, 207*q, 150*q], fill=255)
    sm = big_.resize((int(260*u), int(230*u)), Image.LANCZOS); dm.paste(sm, (int(cx-120*u), int(gy-176*u)))
    da = np.asarray(dm, np.float32)/255; da = da*(1-na)
    dome = hex2lin('#12242E')*np.ones(3); shade = np.clip(0.75+0.95*(cx-ii)/(90*u), 0.55, 1.9)[..., None]
    img = img*(1-da[..., None])+dome*shade*da[..., None]
    sl = Image.new('L', (W, H), 0); d2 = ImageDraw.Draw(sl); d2.polygon([(cx-5*u, gy-137*u), (cx+4*u, gy-137*u), (cx+6*u, gy-98*u), (cx-7*u, gy-98*u)], fill=255)
    sa = np.asarray(sl, np.float32)/255*da; img = img*(1-sa[..., None])+hex2lin('#E8A35C')*0.55*sa[..., None]
    if k > 1:
        a = np.clip(lin2srgb(tone(img)), 0, 1); a = np.asarray(Image.fromarray((a*255+.5).astype(np.uint8)).resize((1080, 2400), Image.LANCZOS), np.float32)/255
        q = np.random.default_rng(3); a = a+q.normal(0, 1, a.shape[:2])[..., None]*0.008+(q.random(a.shape)-.5)/255
        Image.fromarray((np.clip(a, 0, 1)*255+.5).astype(np.uint8)).save('%s.png' % tag)
    else: save('%s.png' % tag, img, grain=0.008)
