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

## Mecha v2 (pedido do usuário: maior, estilo Hulkbuster, ~3 blocos de altura e 2 de largura)
Peças para uma render layer no jogador. 1 unidade = 1 pixel do modelo do jogador. Modelo em pé (Y para cima), frente = -Z, **centro da caixa vanilla do membro = (8, 8, 8)**. O lado direito do jogador fica em +X.
O mecha montado mede cerca de 25 x 38 px. Com `minecraft:generic.scale` = **1,3**, ele fica com uns 3 blocos de altura e 2 de largura. A hitbox também cresce (1,8 × 1,3 = 2,34 blocos). Ajustável no config.
Peças com 23 a 65 cubos e textura de 512, para não pesar.

| Modelo | Membro |
|---|---|
| `nanobos_mecha_cabeca` | elmo baixo e largo (a gola do tronco esconde o pescoço): visor duplo ciano, nariz, grade no queixo, aletas laterais e antena torta |
| `nanobos_mecha_peito` | tronco em barril: peitoral duplo, reator octogonal, barriga em faixas, cinto, gola alta, respiros, 5 células (tintindex 1..5), caldeira de cobre com manômetro, 2 chaminés, painéis solares e mangueiras |
| `nanobos_mecha_braco_d` / `_e` | ombreira enorme em 3 camadas, bíceps, cotovelo com pistão, antebraço com fresta ciano e punho gigante com 4 dedos dobrados, polegar e cristal |
| `nanobos_mecha_escudo` | escudo-torre preso por fora do antebraço esquerdo (-X), só nos golpes de escudo e na defesa |
| `nanobos_mecha_perna_d` / `_e` | quadril, coxa, joelho com cristal, canela com pistão e bota grande com 3 dedos e sola de madeira |

A v1 (menor) está guardada em `v1_mecha/`.

## Arquivos
- `modelos/`: .json e .png no formato do jogo, mais .bbmodel com textura embutida para o Blockbench.
- `previa/`: `todas.png`, uma imagem por forma, `montagem_<forma>.png` e `mecha_montado.png`.
- `gerador/`: `nanobos.py`, `mecha.py`, `prev.py`, `prev_mecha.py` (core.py e render.py vêm do gerador do Capy).
- Para gerar: `cd gerador && python3 nanobos.py ../modelos && python3 mecha.py ../modelos && python3 prev.py ../modelos ../previa && python3 prev_mecha.py ../previa`
