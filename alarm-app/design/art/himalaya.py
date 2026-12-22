import sys, time, numpy as np
from numba import njit, prange
from core import *
from core import _h

@njit(fastmath=True)
def base(x, z, octs):
    h = eroded(x*0.62+11.3, z*0.62+4.7, octs)*0.98
    h += 0.045*z*sstep(0.0, 9.0, z)
    wx = 0.34*(fbm(x*0.8+3.0, z*0.8, 4)-0.47); wz = 0.34*(fbm(x*0.8+9.0, z*0.8+5, 4)-0.47)
    rg = ridged(x*1.05+2.0, z*1.05, min(octs, 7))
    # the summit: four faces meeting in a point, slightly leaning
    px = x-1.02+wx; pz = z-9.2+wz
    r = max(max(px*0.96+pz*0.28, (-px*0.83+pz*0.56)*0.86), max((px*0.22-pz*0.975)*0.90, (-px*0.62-pz*0.785)*0.98))
    k = 3.62-1.42*r
    if k > 0: h = max(h, h*0.45+k*(0.86+0.16*rg*sstep(3.5, 1.0, k)+0.10*(rg-0.4)))
    # its companion to the left
    px = x+2.55+wx; pz = z-11.0+wz
    r = max(max(px*0.90+pz*0.43, (-px*0.88+pz*0.47)*0.92), max((px*0.36-pz*0.93)*0.88, (-px*0.5-pz*0.866)*0.95))
    k = 3.05-1.18*r
    if k > 0: h = max(h, h*0.45+k*(0.84+0.30*(rg-0.25)))
    px = x-4.9+wx; pz = z-12.4+wz
    r = max(max(px*0.90+pz*0.43, (-px*0.88+pz*0.47)*0.92), max((px*0.36-pz*0.93)*0.88, (-px*0.5-pz*0.866)*0.95))
    k = 2.75-1.02*r
    if k > 0: h = max(h, h*0.45+k*(0.84+0.30*(rg-0.25)))
    # open valley in front, shoulders either side
    n = sstep(6.4, 2.4, z)
    h -= n*0.26
    h += n*0.55*sstep(0.35, 2.1, abs(x+0.12*z))*sstep(0.4, 1.5, z)
    return h

@njit(fastmath=True)
def trees(x, z, alt):
    """conifers: one cone per grid cell, thinning out with altitude"""
    c = 0.047
    gx = x/c; gz = z/c; ix = int(np.floor(gx)); iz = int(np.floor(gz)); best = 0.0
    dens = sstep(1.34, 0.98, alt)
    if dens <= 0: return 0.0
    for a in range(-1, 2):
        for b in range(-1, 2):
            q = _h(ix+a+37, iz+b+91)
            if q > 0.86*dens: continue
            tx = ix+a+0.15+0.7*_h(ix+a+3, iz+b+8); tz = iz+b+0.15+0.7*_h(ix+a+71, iz+b+17)
            d = np.sqrt((gx-tx)**2+(gz-tz)**2)
            hh = 0.055+0.070*_h(ix+a+5, iz+b+55)
            rr = 0.27+0.14*_h(ix+a+15, iz+b+5)
            v = hh*(1.0-d/rr)
            if v > best: best = v
    return best

@njit(fastmath=True, inline='always')
def full(x, z, octs, wood):
    h = base(x, z, octs)
    if wood: h += trees(x, z, h)
    return h

@njit(parallel=True, fastmath=True)
def geometry(W, H, f, horizon, cam):
    T = np.full((H, W), -1.0, np.float32)
    P = np.zeros((H, W, 3), np.float32); N = np.zeros((H, W, 3), np.float32); K = np.zeros((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            dx = (i+0.5-W/2)/f; dy = (horizon-(j+0.5))/f; dz = 1.0
            l = np.sqrt(dx*dx+dy*dy+1.0); dx /= l; dy /= l; dz /= l
            t = 0.45; prev = t; hit = False
            for s in range(900):
                x = dx*t; y = cam+dy*t; z = dz*t
                if y > 4.6 and dy > 0: break
                b = base(x, z, 7 if t < 6 else 6)
                d = y-b
                if t < 6.5 and d < 0.16:
                    d2 = d-trees(x, z, b)
                    if d2 < 0.0006*t: hit = True; break
                    prev = t; t += max(0.22*d2, 0.0030*t if t > 2 else 0.0045)
                else:
                    if d < 0.0007*t: hit = True; break
                    prev = t
                    t += max(0.32*(d if t >= 6.5 else d-0.13), 0.0018*t)
                if t > 27: break
            if hit:
                a = prev; b2 = t; wood = t < 6.5
                for _ in range(7):
                    m = 0.5*(a+b2)
                    if cam+dy*m-full(dx*m, dz*m, 9, wood) < 0: b2 = m
                    else: a = m
                t = b2; x = dx*t; z = dz*t; e = 0.0011*t
                hb = base(x, z, 11); tr = trees(x, z, hb) if wood else 0.0
                if tr > 0.006:
                    K[j, i] = 1.0; nx = 0.0; nz = -0.5; ny = 0.85
                    nx = trees(x-0.004, z, hb)-trees(x+0.004, z, hb); nz = trees(x, z-0.004, hb)-trees(x, z+0.004, hb); ny = 0.008
                else:
                    nx = base(x-e, z, 11)-base(x+e, z, 11); nz = base(x, z-e, 11)-base(x, z+e, 11); ny = 2*e
                q = np.sqrt(nx*nx+ny*ny+nz*nz)
                T[j, i] = t; P[j, i, 0] = x; P[j, i, 1] = hb; P[j, i, 2] = z
                N[j, i, 0] = nx/q; N[j, i, 1] = ny/q; N[j, i, 2] = nz/q
    return T, P, N, K

@njit(parallel=True, fastmath=True)
def shadows(T, P, sx, sy, sz):
    H, W = T.shape; S = np.ones((H, W), np.float32)
    for j in prange(H):
        for i in range(W):
            if T[j, i] < 0: continue
            x = P[j, i, 0]; y = P[j, i, 1]+0.008; z = P[j, i, 2]
            r = 1.0; t = 0.03
            for _ in range(50):
                yy = y+sy*t
                if yy > 4.6: break
                d = yy-base(x+sx*t, z+sz*t, 5)
                r = min(r, 10*d/t)
                if r < 0.01: r = 0.0; break
                t += max(0.035, 0.55*d)
                if t > 14: break
            S[j, i] = sstep(0.0, 1.0, r)
    return S

CAM = 1.50; F = 1.36; HZ = 0.505
if __name__ == '__main__':
    scale = float(sys.argv[1]) if len(sys.argv) > 1 else 0.25
    W, H = int(1080*scale), int(2400*scale); t0 = time.time()
    T, P, N, K = geometry(W, H, F*W, HZ*H, CAM)
    print('geometry', T.shape, round(time.time()-t0, 1), 's')
    np.savez('himalaya_%g.npz' % scale, T=T, P=P, N=N, K=K)
