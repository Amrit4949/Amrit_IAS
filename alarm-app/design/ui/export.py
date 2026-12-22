# final boards: PNG (2x) -> numbered JPEG pictures
import sys, os
from PIL import Image
src, dst = sys.argv[1], sys.argv[2]
N = ['the-idea','home','set-an-alarm','twelve-missions','missions-up-close','when-it-rings','good-morning','night','your-mornings','six-places','it-will-ring','compared-with-alarmy','how-we-build-it']
tot = 0
for i, n in enumerate(N, 1):
    im = Image.open(f'{src}/b{i}.png').convert('RGB')
    p = f'{dst}/{i:02d}-{n}.jpg'
    im.save(p, quality=90, subsampling=0, optimize=True, progressive=True)
    k = os.path.getsize(p) / 1024; tot += k
    print(f'{i:02d}-{n}.jpg  {im.width}x{im.height}  {k:.0f} KB')
print(f'total {tot/1024:.1f} MB')
