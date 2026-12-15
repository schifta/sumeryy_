# Efeito Protegido (sombra do Schifta) — como juntar no blacklilysword

Código novo: `mod/src/main/java/com/schifta/blacklilysword/sombra/` (copiar a pasta inteira para a fonte do PC).
Compilado na nuvem contra NeoForge 21.1.77 com stubs (WeaponConfig/ModItems/classe do mod): sem erros.

## 1. BlackLilySwordMod.java (uma linha, junto dos outros Registry)
    com.schifta.blacklilysword.sombra.SombraRegistry.register(modEventBus);

Comando e eventos se registram sozinhos (@EventBusSubscriber), não precisa mexer no ModCommands.

## 2. WeaponConfig.java
Constante do grupo:
    public static final String G_SOMBRA = "Sombra (Protegido)";
No bloco static:
    add(G_SOMBRA, "sombra.ticks", "Tiques que a sombra fica visível (20 = 1 s)", 2, 1, 40);
    add(G_SOMBRA, "sombra.distance", "Distância da sombra à frente do protegido (blocos)", 0.7, 0.2, 3);
    add(G_SOMBRA, "sombra.alpha", "Opacidade da sombra (0-1)", 0.55, 0.05, 1);
    add(G_SOMBRA, "sombra.brightness", "Claridade da skin (0 preto, 1 skin normal)", 0.15, 0, 1);
    add(G_SOMBRA, "sombra.slim", "Skin com braço fino (1 sim, 0 não)", 0, 0, 1);
    add(G_SOMBRA, "sombra.effects", "Som baixo e fumaça escura (1 sim, 0 não)", 1, 0, 1);
(lembrar: também colocar as chaves no config\schiftaswords.json dos dois perfis)

## 3. Lang (pt_br e en_us)
    "entity.blacklilysword.sombra_schifta": "Sombra"

## 4. Textura
`assets/blacklilysword/textures/entity/sombra_schifta.png` = skin 64x64 do Schifta,
tirada do skin.png dentro do .cpmproject dela (player_models do perfil). Conferir se é braço fino
(slim) e acertar sombra.slim.

## Uso
    /protegido <jogadores>             até ser usado
    /protegido <jogadores> <segundos>  até ser usado ou o tempo acabar
    /protegido remover <jogadores>
Só admin (nível 2). Só quem deu o comando vê a confirmação. Escondido (sem ícone).
Ativa só em golpe fatal (conta vida + absorção) vindo de mob ou jogador (inclui projétil deles).
Anula o golpe, some depois de 1 uso, sombra olha para o atacante com a Black Lily na mão direita.
A pose do braço/espada é chute: ajustar no teste (SombraRenderer.posar).
