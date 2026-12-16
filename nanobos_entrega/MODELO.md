# NanoBo's (Lumen/Miguel): modelos v1 (etapa 1)

Bracelete de "nanotecnologia" rústica, no estilo do Atlas de Pólvora do C4RN3S: latão, aço escuro com ferrugem, cobre, couro e madeira, com cristal ciano. As placas se soltam e se remontam numa forma nova a cada golpe do combo. Ele veio de outra realidade onde esse tipo de arma já existia.

## Convenções
- Eixo do antebraço = Z. **Frente do punho (direção do soco) = -Z.** Costas da mão = +Y.
- As 5 **células de energia** (âmbar, no trilho do lado de fora) usam `tintindex` 1 a 5. O código pinta branco (0xFFFFFF) quando a célula está acesa e cinza escuro (ex.: 0x303030) quando está apagada.
- O display na mão foi copiado do bracelete do Capy (3ª pessoa: rotação [70,0,0], escala 0,5), mas é **estimado**. Ajustar com F5 no jogo.
- Limites -16..32 e ângulos (só 0, ±22,5 e ±45) foram conferidos pelo gerador.

## Bracelete e formas (`blacklilysword:item/...`)
| Modelo | O que é | Textura |
|---|---|---|
| `nanobos` | Bracelete base: 3 faixas de placas (latão/aço/latão) com frestas ciano, forro de couro, reator de cristal em cima, 2 painéis solares, trilho com 5 células, manômetro do lado de dentro, placa nas costas da mão, protetores dos dedos e mangueiras de cobre | `nanobos.png` 512 |
| `nanobos_escudo` | Escudo octogonal de 8 pétalas de latão sobrepostas (um pouco desalinhadas), costura ciano, bossa com cristal e uma placa torta solta | 1024 |
| `nanobos_chave` | Chave inglesa enorme e torta: cabo com couro, junta remendada desalinhada, mandíbula ajustável com rosca e mola solta pendurada | 512 |
| `nanobos_pistao` | Soco de pistão: camisa de aço com janela ciano, haste, cabeça de madeira com aro de latão, 4 molas e escape de vapor torto | 512 |
| `nanobos_bloco` | Bloco de mão: cubo de aço de 13 px com placas de latão, 4 nós dos dedos e polegar na frente, arestas ciano e canos de cobre | 1024 |
| `nanobos_emperrado` | Montagem que deu errado: placas tortas espetadas, mola pulando do reator, placa pendurada por um fio e cristal fora do lugar | 512 |
| `nanobos_<forma>_m1..m3` | Quadros da montagem (escudo, chave, pistão, bloco): as peças da forma saem espalhadas e pequenas (acesas) e vão para o lugar. Usam a textura da própria forma | (da forma) |

Sequência sugerida de troca: forma atual → `nanobos` → `_m1` → `_m2` → `_m3` → forma nova (cerca de 1 tick por quadro).

## Mecha (habilidade de 60 s)
Peças para uma render layer no jogador. 1 unidade = 1 pixel do modelo do jogador. Modelo em pé (Y para cima), frente = -Z, **centro da caixa vanilla do membro = (8, 8, 8)**. O lado direito do jogador fica em +X.

| Modelo | Membro |
|---|---|
| `nanobos_mecha_cabeca` | cabeça: elmo vazado, visor ciano, grade no queixo, "orelhas" de manômetro, antena torta |
| `nanobos_mecha_peito` | tronco: placas, reator octogonal no peito, 5 células nas costelas (tintindex 1..5), caldeira de cobre, 2 chaminés e 2 painéis solares abertos nas costas |
| `nanobos_mecha_braco_d` / `_e` | braços: ombreira em camadas, braço com aros, pistão no cotovelo e punho gigante com nós de aço |
| `nanobos_mecha_escudo` | escudo-torre do braço esquerdo (lado de fora, -X), aparece nos golpes de escudo |
| `nanobos_mecha_perna_d` / `_e` | pernas: coxa, joelho com cristal, canela e bota grande com sola de madeira e pistão no calcanhar |

## Arquivos
- `modelos/`: .json e .png no formato do jogo, mais .bbmodel com textura embutida para o Blockbench.
- `previa/`: `todas.png`, uma imagem por forma, `montagem_<forma>.png` e `mecha_montado.png`.
- `gerador/`: `nanobos.py`, `mecha.py`, `prev.py`, `prev_mecha.py` (core.py e render.py vêm do gerador do Capy).
- Para gerar: `cd gerador && python3 nanobos.py ../modelos && python3 mecha.py ../modelos && python3 prev.py ../modelos ../previa && python3 prev_mecha.py ../previa`
