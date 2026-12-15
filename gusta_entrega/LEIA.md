# Entrega 15/12: grimório do Gusta com a escola Pacto (Iron's Spells)

## O que tem aqui
- `aurora_magias-1.0.0.jar`: addon novo "Magias de Aurora" (modid `aurora_magias`). Precisa do Iron's Spells. Compilado contra Iron's 1.21.1-3.16.4 e NeoForge 21.1.200.
- `blacklilysword_arquivos/assets/blacklilysword/...`: modelos e texturas novos do grimório (512 px, 5 quadros) para trocar na fonte do blacklilysword.
- `addon_fonte/`: código do addon (gradle, ModDevGradle). `gradle build` gera o jar.

## Instalar (PC)
1. Jogo fechado. Copiar `aurora_magias-1.0.0.jar` para `mods` dos perfis **testando** e **Modpack dos Subs** (e do servidor).
2. Na fonte do blacklilysword (`scratch\black-lily-sword\src\main\resources\assets\blacklilysword\`):
   - substituir em `models/item/`: grimorio_gusta, grimorio_gusta_divida, grimorio_gusta_fechado, grimorio_gusta_mana0..3, vela_gusta, vela_gusta_divida (.json)
   - substituir em `textures/item/`: grimorio_gusta, grimorio_gusta_divida, grimorio_gusta_fechado, vela_gusta, vela_gusta_divida (.png e .png.mcmeta)
   - APAGAR `textures/item/grimorio_gusta_mana0..3.png` e `.png.mcmeta` (as variantes de mana agora usam a textura do grimorio_gusta)
   - `.\gradlew build` e instalar o jar nos dois perfis (backup `.antes-pacto.bak`).
3. Conferir a versão do Iron's no pack (`mods\irons_spellbooks-*.jar`). Se for bem mais antiga que 3.16, recompilar o addon com `irons_version` igual à do pack.

## Testar
- `/give @s blacklilysword:grimorio_gusta[blacklilysword:edge_level=5]` (nível 5 libera as 9 magias).
- Botão esquerdo com o livro na mão = Chama das Almas (segurar continua atirando).
- Com o livro na mão, a roda de magias do Iron's (mesmas teclas de sempre) mostra as magias do Pacto.
- Barra da Dívida ao lado direito da hotbar; com Dívida cheia o olho e as velas ficam vermelhos.
- Velas girando: 1 a cada 20% de mana, com o livro em qualquer lugar do inventário.
- Config: `serverconfig/aurora_magias-server.toml` no mundo (dano da Chama, nível que libera cada magia, Dívida). Mana/recarga/poder: config do Iron's.
