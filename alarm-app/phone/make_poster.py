"""Makes the two pictures that hang in front of the camera of the emulated phone.

arise.png is the barcode of a toothpaste. cup.png is a cup of coffee on a table: a
photograph by Rachel Michetti, given to everybody (CC0) with scikit-image.

Usage: python3 make_poster.py OUT_FOLDER
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

CODE = "8901234567890"  # the toothpaste of try_it.py

LEFT = "0001101 0011001 0010011 0111101 0100011 0110001 0101111 0111011 0110111 0001011".split()
PARITY = "LLLLLL LLGLGG LLGGLG LLGGGL LGLLGG LGGLLG LGGGLL LGLGLG LGLGGL LGGLGL".split()


def right(digit):
    return "".join("10"[int(bar)] for bar in LEFT[digit])


def ean13(code):
    """The bars of a product code: 95 modules, 1 is black."""
    d = [int(c) for c in code]
    assert len(d) == 13 and (sum(d[0:12:2]) + 3 * sum(d[1:12:2]) + d[12]) % 10 == 0, "not a product code"
    first = "".join(LEFT[n] if side == "L" else right(n)[::-1] for n, side in zip(d[1:7], PARITY[d[0]]))
    return "101" + first + "01010" + "".join(right(n) for n in d[7:]) + "101"


picture = Image.new("RGB", (1024, 1024), "white")
pen = ImageDraw.Draw(picture)
module = 8
x = (1024 - 95 * module) // 2
for bar in ean13(CODE):
    if bar == "1":
        pen.rectangle((x, 280, x + module - 1, 740), fill="black")
    x += module
out = Path(sys.argv[1])
picture.save(out / "arise.png")
Image.open(Path(__file__).with_name("cup.jpg")).resize((1024, 1024), Image.LANCZOS).save(out / "cup.png")
