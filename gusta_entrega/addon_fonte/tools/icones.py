"""Ícones 16x16 das magias do Pacto (desenhados em 64x64 e reduzidos)."""
import math, sys, os
from PIL import Image, ImageDraw, ImageFilter
OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
S = 64
AZUL = (76, 155, 255); AZUL_C = (200, 235, 255); ROXO = (40, 18, 60); PRETO = (12, 6, 16)

def fundo(c1=(26, 12, 36), c2=(6, 3, 10)):
    im = Image.new("RGB", (S, S))
    px = im.load()
    for y in range(S):
        for x in range(S):
            d = math.hypot(x - S / 2, y - S / 2) / (S / 1.4)
            t = min(1, d)
            px[x, y] = tuple(int(c1[i] * (1 - t) + c2[i] * t) for i in range(3))
    return im

def brilho(im, desenho, cor=AZUL, raio=5):
    g = Image.new("RGB", (S, S)); d = ImageDraw.Draw(g); desenho(d, cor)
    g = g.filter(ImageFilter.GaussianBlur(raio))
    from PIL import ImageChops
    return ImageChops.add(im, g)

def fim(im, nome):
    from PIL import ImageEnhance
    im = ImageEnhance.Contrast(ImageEnhance.Brightness(im).enhance(1.4)).enhance(1.25)
    im.resize((16, 16), Image.BOX).save(f"{OUT}/{nome}.png")
    im.save(f"{OUT}/_{nome}_64.png")

# Correntes do Pacto: correntes subindo do chão
im = fundo()
def corr(d, cor):
    for cx in (20, 44):
        for k in range(5):
            y = 56 - k * 10
            if k % 2 == 0: d.ellipse([cx - 5, y - 7, cx + 5, y + 3], outline=cor, width=3)
            else: d.rectangle([cx - 1, y - 8, cx + 1, y + 4], fill=cor)
    d.line([(20, 14), (32, 8), (44, 14)], fill=cor, width=3)
im = brilho(im, lambda d, c: corr(d, AZUL), AZUL, 4)
d = ImageDraw.Draw(im); corr(d, (150, 150, 170))
d.rectangle([0, 58, 64, 64], fill=(30, 50, 90))
fim(im, "correntes_do_pacto")

# Escudo Rúnico: 3 selos em círculo
im = fundo()
def selos(d, cor):
    d.ellipse([12, 12, 52, 52], outline=cor, width=2)
    for k in range(3):
        a = -math.pi / 2 + k * 2 * math.pi / 3
        x, y = 32 + 20 * math.cos(a), 32 + 20 * math.sin(a)
        d.ellipse([x - 8, y - 8, x + 8, y + 8], fill=PRETO, outline=cor, width=3)
        d.line([(x - 4, y), (x + 4, y)], fill=cor, width=2); d.line([(x, y - 4), (x, y + 4)], fill=cor, width=2)
im = brilho(im, selos, AZUL, 5)
selos(ImageDraw.Draw(im), AZUL_C)
fim(im, "escudo_runico")

# Vela Votiva: vela com chama azul explodindo
im = fundo((30, 14, 30))
im = brilho(im, lambda d, c: d.ellipse([18, 2, 46, 34], fill=c), AZUL, 8)
d = ImageDraw.Draw(im)
d.rectangle([25, 30, 39, 58], fill=(200, 190, 168)); d.rectangle([25, 30, 28, 58], fill=(160, 150, 130))
d.ellipse([22, 54, 42, 62], fill=(180, 170, 150))
d.polygon([(32, 6), (39, 22), (32, 30), (25, 22)], fill=AZUL); d.polygon([(32, 13), (35, 22), (32, 27), (29, 22)], fill=AZUL_C)
for a in range(0, 360, 45):
    r = math.radians(a); d.line([(32 + 14 * math.cos(r), 18 + 14 * math.sin(r)), (32 + 20 * math.cos(r), 18 + 20 * math.sin(r))], fill=AZUL, width=2)
fim(im, "vela_votiva")

# Pagamento: gota de sangue virando chama azul
im = fundo((36, 8, 14))
d = ImageDraw.Draw(im)
d.polygon([(20, 14), (30, 34), (20, 44), (10, 34)], fill=(150, 16, 30)); d.ellipse([10, 26, 30, 46], fill=(150, 16, 30))
d.ellipse([14, 32, 20, 38], fill=(230, 90, 100))
im = brilho(im, lambda d, c: d.polygon([(46, 12), (56, 34), (46, 48), (36, 34)], fill=c), AZUL, 6)
d = ImageDraw.Draw(im)
d.polygon([(46, 12), (56, 34), (46, 48), (36, 34)], fill=AZUL); d.polygon([(46, 22), (51, 34), (46, 42), (41, 34)], fill=AZUL_C)
d.line([(28, 40), (38, 40)], fill=(230, 220, 200), width=3); d.polygon([(38, 35), (44, 40), (38, 45)], fill=(230, 220, 200))
fim(im, "pagamento")

# Braço do Outro Lado: mão de sombra saindo do chão
im = fundo((20, 14, 34))
def mao(d, cor):
    d.rectangle([26, 34, 38, 60], fill=cor)
    d.ellipse([20, 22, 44, 42], fill=cor)
    for k, (x, h) in enumerate(((20, 10), (26, 4), (32, 2), (38, 4), (44, 12))):
        d.rectangle([x - 2, 16 + h - 8, x + 2, 32], fill=cor)
        d.polygon([(x - 2, 16 + h - 8), (x, 16 + h - 13), (x + 2, 16 + h - 8)], fill=cor)
im = brilho(im, mao, AZUL, 5)
mao(ImageDraw.Draw(im), (14, 8, 22))
d = ImageDraw.Draw(im); d.rectangle([0, 56, 64, 64], fill=(50, 40, 40)); d.line([(8, 57), (56, 57)], fill=AZUL, width=1)
fim(im, "braco_do_outro_lado")

# Passo pelo Véu: silhueta em fumaça azul com rastro
im = fundo()
def passo(d, cor):
    for k in range(4):
        x = 12 + k * 9
        d.ellipse([x - 4, 26 - k, x + 4, 46 + k], fill=tuple(int(c * (0.3 + 0.2 * k)) for c in cor))
    d.ellipse([44, 14, 54, 24], fill=cor); d.rectangle([44, 24, 54, 46], fill=cor); d.rectangle([44, 46, 48, 58], fill=cor); d.rectangle([50, 46, 54, 58], fill=cor)
im = brilho(im, passo, AZUL, 4)
passo(ImageDraw.Draw(im), AZUL_C)
fim(im, "passo_pelo_veu")

# Olho do Véu: o olho da capa arregalado
im = fundo((20, 14, 20))
im = brilho(im, lambda d, c: d.ellipse([14, 20, 50, 44], fill=c), AZUL, 7)
d = ImageDraw.Draw(im)
d.polygon([(4, 32), (20, 18), (44, 18), (60, 32), (44, 46), (20, 46)], fill=(50, 32, 36))
d.ellipse([12, 20, 52, 44], fill=(228, 216, 200))
d.ellipse([22, 20, 42, 44], fill=AZUL); d.ellipse([26, 24, 38, 40], fill=AZUL_C)
d.rectangle([30, 21, 34, 43], fill=PRETO)
d.rectangle([36, 25, 39, 28], fill=(255, 255, 255))
fim(im, "olho_do_veu")

# Cobrança: marca sobre o alvo com fio de almas
im = fundo((30, 10, 20))
def cob(d, cor):
    d.ellipse([10, 30, 34, 54], outline=cor, width=3)
    d.line([(14, 42), (30, 42)], fill=cor, width=2); d.line([(22, 34), (22, 50)], fill=cor, width=2)
    pts = [(34, 36), (40, 28), (46, 30), (50, 20), (56, 12)]
    d.line(pts, fill=cor, width=2)
im = brilho(im, cob, (150, 30, 50), 4)
cob(ImageDraw.Draw(im), (230, 70, 90))
d = ImageDraw.Draw(im); d.ellipse([50, 6, 60, 16], fill=AZUL)
fim(im, "cobranca")

# Abertura do Véu: fenda no chão com braços
im = fundo((10, 6, 20), (2, 1, 4))
im = brilho(im, lambda d, c: d.ellipse([6, 34, 58, 52], fill=c), AZUL, 8)
d = ImageDraw.Draw(im)
d.ellipse([10, 37, 54, 49], fill=PRETO, outline=AZUL_C, width=2)
for x, h in ((16, 18), (26, 26), (38, 24), (48, 16)):
    d.line([(x, 42), (x + 2, 42 - h)], fill=(30, 16, 44), width=4)
    d.line([(x + 2, 42 - h), (x - 2, 38 - h)], fill=(30, 16, 44), width=2); d.line([(x + 2, 42 - h), (x + 6, 38 - h)], fill=(30, 16, 44), width=2)
fim(im, "abertura_do_veu")
