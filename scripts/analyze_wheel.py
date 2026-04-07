from PIL import Image
import math

img = Image.open('/tmp/wheel4_crop.png')
w, h = img.size
print(f'Wheel image size: {w}x{h}')

# The wheel is centered in the image
cx, cy = w // 2, h // 2
r = min(w, h) // 2 - 20  # approximate sector radius

# Check 8 sectors - text should be at r*0.6 from center along each sector's midline
count = 8
for i in range(count):
    angle = (2 * math.pi / count) * i - math.pi / 2 + (math.pi / count)
    text_r = r * 0.6
    x = int(cx + text_r * math.cos(angle))
    y = int(cy + text_r * math.sin(angle))
    if 0 <= x < w and 0 <= y < h:
        pixel = img.getpixel((x, y))
        print(f'Sector {i}: pos=({x},{y}), pixel={pixel[:3]}')
        # Check if there's white text nearby (sample a small area)
        white_count = 0
        total = 0
        for dx in range(-15, 16):
            for dy in range(-15, 16):
                px, py = x + dx, y + dy
                if 0 <= px < w and 0 <= py < h:
                    p = img.getpixel((px, py))
                    total += 1
                    if p[0] > 200 and p[1] > 200 and p[2] > 200:
                        white_count += 1
        print(f'  White pixels in 30x30 area: {white_count}/{total} ({100*white_count//total}%)')
