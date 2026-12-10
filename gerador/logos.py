"""Gera os títulos pixelados (pedra com musgo sobre uma placa de madeira) do mapa grande.
Uso: python gerador/logos.py   -> grava assets/img/logo_*.png
"""
import random
from PIL import Image

# Fonte 5x7 desenhada à mão (1 = pixel cheio)
FONTE = {
 "A": ["01110","10001","10001","11111","10001","10001","10001"],
 "B": ["11110","10001","11110","10001","10001","10001","11110"],
 "D": ["11110","10001","10001","10001","10001","10001","11110"],
 "E": ["11111","10000","11110","10000","10000","10000","11111"],
 "G": ["01111","10000","10000","10011","10001","10001","01111"],
 "H": ["10001","10001","11111","10001","10001","10001","10001"],
 "I": ["11111","00100","00100","00100","00100","00100","11111"],
 "L": ["10000","10000","10000","10000","10000","10000","11111"],
 "N": ["10001","11001","10101","10011","10001","10001","10001"],
 "O": ["01110","10001","10001","10001","10001","10001","01110"],
 "P": ["11110","10001","10001","11110","10000","10000","10000"],
 "R": ["11110","10001","10001","11110","10100","10010","10001"],
 "S": ["01111","10000","10000","01110","00001","00001","11110"],
 "T": ["11111","00100","00100","00100","00100","00100","00100"],
 "U": ["10001","10001","10001","10001","10001","10001","01110"],
 "V": ["10001","10001","10001","10001","01010","01010","00100"],
 " ": ["000","000","000","000","000","000","000"],
}

PEDRA = [(128,128,128),(112,112,112),(140,140,138),(100,100,100),(150,150,148)]
MUSGO = [(82,140,52),(64,118,40),(104,164,66),(48,96,32)]
MADEIRA = [(84,56,30),(74,48,26),(94,62,34),(66,42,22)]
CONTORNO = (30,30,34)

def titulo(texto, arquivo, semente=7, escala=4):
    random.seed(semente)
    # monta a máscara das letras (cada pixel da fonte vira 2x2 "texels" para dar textura)
    cols = []
    for ch in texto:
        g = FONTE[ch]
        cols.append(g)
    larg = sum(len(g[0]) + 1 for g in cols) - 1
    alt = 7
    T = 3  # texels por pixel da fonte
    W, H = larg * T, alt * T
    mascara = [[0]*W for _ in range(H)]
    x0 = 0
    for g in cols:
        for y, linha in enumerate(g):
            for x, v in enumerate(linha):
                if v == "1":
                    for dy in range(T):
                        for dx in range(T):
                            mascara[y*T+dy][(x0+x)*T+dx] = 1
        x0 += len(g[0]) + 1

    M = 6  # margem para placa e contorno
    CW, CH = W + 2*M, H + 2*M
    img = Image.new("RGBA", (CW, CH), (0,0,0,0))
    px = img.load()

    # placa de madeira atrás do texto
    for y in range(2, CH-2):
        for x in range(1, CW-1):
            veio = MADEIRA[(y // 2 + random.randint(0,1)) % len(MADEIRA)]
            px[x, y] = veio + (255,)
    for x in range(1, CW-1):
        px[x, 2] = (60,40,22,255); px[x, CH-3] = (60,40,22,255)
    for y in range(2, CH-2):
        px[1, y] = (60,40,22,255); px[CW-2, y] = (60,40,22,255)
    # musgo pendurado na placa
    for x in range(1, CW-1):
        if random.random() < 0.55:
            for k in range(random.randint(1, 3)):
                if 2+k < CH: px[x, 2+k] = random.choice(MUSGO) + (255,)
        if random.random() < 0.12:
            for k in range(random.randint(2, 5)):
                if CH-3+k < CH: px[x, CH-3+k] = random.choice(MUSGO) + (255,)
    # lanternas nas pontas
    for lx in (0, CW-3):
        for y in range(CH//2-2, CH//2+2):
            for x in range(lx, lx+3):
                if 0 <= x < CW: px[x, y] = (255, 190, 70, 255) if y in (CH//2-1, CH//2) else (40,40,40,255)

    # contorno escuro das letras
    for y in range(H):
        for x in range(W):
            if mascara[y][x]:
                for dy in (-1,0,1):
                    for dx in (-1,0,1):
                        px[x+M+dx, y+M+dy+1] = CONTORNO + (255,)
    # letras de pedra com musgo no topo
    for y in range(H):
        for x in range(W):
            if mascara[y][x]:
                topo = y == 0 or not mascara[y-1][x]
                esq = x == 0 or not mascara[y][x-1]
                baixo = y == H-1 or not mascara[y+1][x]
                dir_ = x == W-1 or not mascara[y][x+1]
                if topo or (y > 0 and not mascara[y-1][x] if y > 0 else False) or (y < 4 and random.random() < 0.3):
                    cor = random.choice(MUSGO)
                else:
                    cor = random.choice(PEDRA)
                    if esq: cor = tuple(min(255, int(c*1.18)) for c in cor)
                    if baixo or dir_: cor = tuple(int(c*0.68) for c in cor)
                px[x+M, y+M] = cor + (255,)

    img = img.resize((CW*escala, CH*escala), Image.NEAREST)
    img.save(arquivo)

if __name__ == "__main__":
    import os
    destino = os.path.join(os.path.dirname(__file__), "..", "assets", "img")
    for nome, texto, s in [("nova_aurora","NOVA AURORA",3),("personagens","PERSONAGENS",5),
                           ("lugares","LUGARES",8),("arsenal","ARSENAL",11)]:
        titulo(texto, os.path.join(destino, f"logo_{nome}.png"), s)
        print("ok", nome)
