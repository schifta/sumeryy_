# NanoBo's: código do Claude (metade dele)

Pacote novo e isolado `com.schifta.blacklilysword.nanobos` (não mexe em nenhuma arma existente).
Compilado na nuvem contra NeoForge 21.1.200 (playerAnimator só com stubs; a compilação de verdade é no PC).

## Instalar na fonte do PC (`scratch\black-lily-sword`)
1. Copiar `src/main/java/com/schifta/blacklilysword/nanobos/` (com `client/`) para a mesma pasta da fonte.
2. Copiar `src/main/resources/...` por cima: `models/item/nanobos*.json`, `textures/item/nanobos*.png`,
   `data/blacklilysword/weapon_attributes/nanobos.json` e `nanobos_mecha.json`.
   (Os modelos aqui são os mesmos de `nanobos_entrega/modelos`, mas o `nanobos.json` agora tem os `overrides` das formas e existe o `nanobos_mecha.json` do item dos punhos.)
3. Juntar as chaves de `lang_pt_br_adicionar.json` e `lang_en_us_adicionar.json` nos `lang/pt_br.json` e `lang/en_us.json` (só adicionar).
4. No construtor de `BlackLilySwordMod`, junto dos outros registros, UMA linha:
   `com.schifta.blacklilysword.nanobos.NanoBosRegistry.register(modEventBus);`
5. Opcional, mas recomendado: colar as linhas de `weaponconfig_colar.txt` no `WeaponConfig.java` (grupo novo na tela /schiftaswords). Sem isso a arma usa os mesmos padrões (classe `NanoBosCfg`).
6. Pôr `blacklilysword:nanobos` e `blacklilysword:nanobos_mecha` na lista de itens sem gemas do Apotheosis (`ModpackSubs_Balance/data/apotheosis/data_maps/item/loot_category_overrides.json` -> `apotheosis:none`).
7. Jogo fechado, `.\gradlew build`, instalar nos dois perfis e na pasta do servidor `Desktop\subs` (backup `.antes-nanobos.bak`, fora da pasta do servidor).

## O que está pronto (código)
- **Item `nanobos`**: dano 18→36 e velocidade 1,0→1,2 (nível 1→5). DPS nível 5 ≈ 36 × 1,2 × 1,04 (média dos multiplicadores do combo) ≈ **45**, mais a área do bloco.
- **Combo (5)**: escudo (0,8x, empurra, Resistência curta) → chave (1,0x) → escudo (0,8x, empurra mais, Resistência mais longa) → pistão (1,1x, empurrão forte) → bloco (1,5x, área de 2,5 blocos com 50% do dano, Lentidão). Multiplicadores no `weapon_attributes/nanobos.json`; efeitos no `NanoBosCombat`.
- O modelo troca para a forma do golpe no momento do acerto, com os 3 quadros de montagem (2 tiques cada).
- **Qual golpe é**: lê `getComboCount()` do Better Combat por reflexão. **Testar**: se a forma/efeito ficar um golpe atrasado ou adiantado em relação à animação, mude `nanobos.bc_offset` para -1 ou 1 no config.
- **Emperrar**: 0,5% por golpe. O golpe falha, trava 1 s (não ataca nem defende), forma `emperrado`, som e fumaça, animação `nanobos_emperrou`.
- **Volta ao bracelete**: 3 s sem golpear -> forma base + animação `nanobos_desmontar`.
- **Defesa**: segurar o botão direito (bloqueio de escudo do jogo, só pela frente). Bloqueia 70%→100% do dano. O modelo mostra o escudo enquanto segura.
- **Energia**: 0..1000 no componente `blacklilysword:nanobos_energy`; enche em 120 s com sol (dia, sem chuva, céu aberto) em qualquer lugar do inventário. Item novo vem cheio. As 5 células do modelo acendem pelo `tintindex` 1..5.
- **HUD**: 5 células ao lado direito da hotbar + "73% ☀" / "MECHA PRONTO" / "MECHA 42s".
- **Mecha** (agachado + botão direito com 100%): gasta toda a energia; o bracelete vai guardado dentro do item `nanobos_mecha` (punhos), que entra no lugar dele. Escala `generic.scale` sobe até 1,3 em 2 s, dura 60 s, encolhe em 2 s e devolve o bracelete (sem energia). Dano ×1,3→1,5, recebe 40%→60% menos dano, sem empurrão, 10% mais lento, sobe degrau de 1 bloco. Combo de 4: soco D, soco E, escudo (empurra + Resistência II), soco duplo (1,6x + área de 3 blocos). Botão direito = escudo-torre (bloqueia 100%).
- Segurança: se o jogador sair, morrer, jogar os punhos fora ou o mecha acabar com os punhos num baú, os punhos viram o bracelete de novo.

## Para a outra IA (render layer, animações)
- Estado do mecha no cliente: `NanoBosClient.mechaAmount(player, partialTick)` (0..1; sobe no crescer, desce no encolher) e `NanoBosClient.isMecha(player)`. Cor das células do peito: `NanoBosClient.cellColor(fração, tintIndex)`.
- O item `nanobos_mecha` fica **invisível na mão** (display com escala 0): a render layer desenha os punhos. **Falta a 1ª pessoa**: desenhar os punhos `nanobos_mecha_braco_d/_e` na tela em 1ª pessoa (RenderHandEvent ou similar).
- Animações que o Better Combat procura (`weapon_attributes`): `nanobos_golpe_escudo`, `nanobos_golpe_chave`, `nanobos_golpe_escudo2`, `nanobos_golpe_pistao`, `nanobos_golpe_bloco`, `nanobos_mecha_golpe_escudo`. O mecha usa `cores_do_monge_golpe_jab`, `_direto` e `_duplo` do Wosm (trocar por versões mais pesadas quando existirem).
- Animações tocadas pelo código (camada 3000; nomes em `NanoBosAnims.java`): `nanobos_emperrou`, `nanobos_desmontar`, `nanobos_mecha_crescer`, `nanobos_mecha_encolher`. Se já usaram outros nomes, é só mudar ali.
- O piscar de tela e a câmera no fim do crescer ficam com a render layer/cliente da outra IA (o momento é quando `mechaAmount` chega em 1).

## Testar
- `/give @s blacklilysword:nanobos`
- `/give @s blacklilysword:nanobos[blacklilysword:edge_level=5]`
- Sem energia (para ver encher no sol): `/give @s blacklilysword:nanobos[blacklilysword:nanobos_energy=0]`
- Conferir no jogo: posição na mão (F5), se as formas trocam no golpe certo (`bc_offset`), defesa, mecha crescendo e voltando, e se o bracelete volta mesmo ao relogar durante o mecha.
