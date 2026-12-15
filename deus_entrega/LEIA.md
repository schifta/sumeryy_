# Kit do Deus (15/12): Cetro do Firmamento, Relógio do Criador e A Própria Terra

Ferramentas de moderador: só quem é OP (nível 2) usa. Ficam fora da regra de DPS.
Código novo e isolado no pacote `com.schifta.blacklilysword.deus` (não mexe em nenhuma arma existente).
Compilado na nuvem contra NeoForge 21.1.200 (playerAnimator só com stubs; a compilação de verdade é no PC).

## Instalar na fonte do PC (`scratch\black-lily-sword`)
1. Copiar `entrega/src/main/java/com/schifta/blacklilysword/deus/` para a mesma pasta da fonte.
2. Copiar `entrega/src/main/resources/...` por cima (só arquivos novos `deus_*`):
   models/item, textures/item, player_animations, data/blacklilysword/weapon_attributes/deus_bengala.json.
3. Juntar as chaves de `entrega/lang_pt_br_adicionar.json` e `entrega/lang_en_us_adicionar.json` nos `lang/pt_br.json` e `lang/en_us.json` (só adicionar, não apagar nada).
4. No construtor de `BlackLilySwordMod`, junto dos outros registros, adicionar UMA linha:
   `com.schifta.blacklilysword.deus.DeusRegistry.register(modEventBus);`
   (os itens entram sozinhos na aba Combate do criativo).
5. Jogo fechado, `.\gradlew build`, instalar o jar nos DOIS perfis (testando e Modpack dos Subs) com backup `.antes-deus.bak`, mantendo `.disabled` se estiver assim. Subir também no servidor (o servidor precisa do jar novo para as armas funcionarem).

## Controles
- Tecla **J** (muda em Controles > Kit do Deus): abre a tela de ajuste da arma do Deus que está na mão.
- **Bengala**: shift + direito num jogador marca/desmarca; qualquer teleporte seu (/tp, Xaero's, pérola, troca de dimensão) leva os marcados junto (renascer não conta). Partícula sobre os marcados só você vê. Shift + direito no ar desmarca todos. Direito = floreio (estende a mão, a bengala levita em pé na frente dela girando devagar 1 volta e volta para a mão; 3 s). Globo sem rosto. Dano = barra da tela (0, 5, 10, 20, 50, 100, 200, 500, 1000, 5000, 10000), físico ou mágico; 0 = não fere. Andando: anda elegante plantando a bengala, outra mão nas costas. Parado 3 s: apoia, balança de um lado pro outro e gira pelo cabo (loop de 6 s). Better Combat: preset de espada.
- **Relógio**: aparece no bolso do colete com corrente de ouro sempre que está no inventário (todos veem). Na mão: direito = tira do bolso, olha, ajusta a coroa e guarda (3 s; efeito no meio). Shift + direito troca o modo. Tela: modo, área (3 a 64 blocos), segundos de volta (1 a 60), duração (1 a 60 s). Área fixa onde você estava ao usar.
  - Parar: tudo na área congela (mobs, jogadores, flechas, TNT), menos você; congelado não ataca.
  - Acelerar: andar +150% para todos na área menos você (não acelera ataque nem pavio de creeper), plantações e filhotes crescem rápido.
  - Voltar: quem está na área rebobina até onde estava N segundos antes (só posição, a vida não volta). O histórico só é gravado perto (64 blocos) de um OP com o relógio no inventário.
- **Pedra**: direito = abaixa, pega a pedra, joga no próprio rosto (some num brilho de portal) e ela cai do céu como meteoro onde você mira (até 256 blocos), 1,5 s depois. Explosão do jogo SEM quebrar blocos (mod de explosão bonita deve enfeitar), dano da barra (físico ou mágico) num raio de 1 a 10 blocos. Você não leva dano.

## Testar
`/give @s blacklilysword:deus_bengala`, `/give @s blacklilysword:deus_relogio`, `/give @s blacklilysword:deus_pedra`.
Conferir no jogo (não deu para testar na nuvem): posição da bengala na mão em 3ª pessoa (escala 0.48, globo acima da mão), lado do giro, posição do relógio no colete (RelogioLayer: POCKET_X/Y, BUTTON_X/Y) e se o relógio/pedra somem da mão nas horas certas.

## Arquivos
- `gerador/`: deus.py (modelos e texturas), anims.py (animações + GIFs), stick.py, core.py, render.py, .bbmodel.
- `previa/`: armas_deus.png e GIFs das animações.
