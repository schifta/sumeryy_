# Prompt: NanoBo's (bracelete do Lumen) + classe Engenheiro (metade do trabalho)

> Cole tudo abaixo da linha no Antigravity (orquestrador). A outra metade do trabalho está com o Claude (nuvem).
> Itens marcados **[EM ABERTO]** ainda não foram decididos pelo dono do projeto: **PERGUNTE, não escolha sozinho.**

---

## 0. Seu papel e regras

Você vai fazer as **animações** e uma parte do **código** de uma arma nova (NanoBo's) e de uma classe nova (Engenheiro) num modpack de Minecraft chamado **Nova Aurora**. Eu sou o dono do projeto e falo português. Outra IA (Claude) já fez os modelos 3D e vai fazer a outra metade do código. Vocês trabalham na mesma pasta, então **respeite a divisão da seção 4**.

Regras:
1. **Pergunte tudo o que não estiver 100% claro.** Tudo marcado [EM ABERTO] precisa da minha resposta antes de virar código.
2. **Não invente lore.** Use só o que está na seção 2.
3. **Não altere os modelos 3D** (.json/.png de `nanobos*`). Se precisar mudar, me diga o quê e por quê. Ajustar o bloco `display` (posição na mão) pode, depois de testar com F5.
4. Todo número (dano, duração, chance, recarga, energia) vai para o **config** do mod (`WeaponConfig.java` → `config\schiftaswords.json`). Lembre que mudar o padrão no `WeaponConfig` não muda o json já salvo nos perfis: ajuste os dois.
5. Trabalhe por etapas (seção 6) e me mostre cada etapa antes de seguir.
6. Explique em português simples o que cada arquivo faz. Estou aprendendo programação.
7. **Backup antes de sobrescrever qualquer jar ou config.** Instalar sempre nos DOIS perfis e na pasta do servidor (seção 1).

### Como trabalhar (sugestões para o orquestrador)
- Comece com um **plano** curto (modo de planejamento) e me mostre antes de escrever código.
- Separe em subtarefas paralelas: (a) animações JSON, (b) render layer do mecha, (c) levantamento dos mods, (d) subclasses. Junte tudo num build só no final.
- Antes de animar, **abra os modelos no Blockbench** (os .bbmodel) para entender o tamanho e a frente de cada forma.
- Depois de cada mudança de código: `.\gradlew build`. Se falhar, leia o erro inteiro antes de tentar de novo, e não mude coisas fora da sua parte para "consertar".
- Ao terminar, faça uma lista do que **não deu para testar** e do que precisa de teste meu no jogo, com os comandos `/give`.

## 1. Ambiente e caminhos (exatos)

| Coisa | Valor |
|---|---|
| Minecraft / Loader | 1.21.1 / NeoForge 21.1.200 (Java 21), Gradle + ModDevGradle |
| Mod da arma | **blacklilysword** ("Schifta's Swords"), pacote `com.schifta.blacklilysword` |
| Fonte da arma | `C:\Users\Schifta\.gemini\antigravity\scratch\black-lily-sword` |
| Mod de classes | **classforge** ("Schifta's Classes"), fonte `C:\Users\Schifta\.gemini\antigravity\scratch\classforge` |
| Combate | Better Combat 2.4.0 + **playerAnimator 2.0.4 (KosmX)** |
| Perfil principal | `C:\Users\Schifta\AppData\Roaming\ModrinthApp\profiles\Modpack dos Subs` |
| Perfil de teste | `C:\Users\Schifta\AppData\Roaming\ModrinthApp\profiles\testando` |
| Pasta do servidor | `C:\Users\Schifta\Desktop\subs` (`mods\`, `config\`, `world\datapacks\`). Backup do que for sobrescrito fica FORA dela, ex. `Desktop\subs_backup_<data>`. Eu mando essa pasta por SFTP. |

- Antes de instalar, confira se o jogo está fechado (`logs\latest.log` do perfil sendo escrito = jogo aberto).
- Se o `blacklilysword` estiver `.disabled` num perfil, instale a versão nova mantendo `.disabled`.

### Animações (o que já aprendemos neste mod)
- Arquivos em `src\main\resources\assets\blacklilysword\player_animations\`. A chave da animação = namespace + campo `"name"` do JSON.
- No playerAnimator, `body` x/y/z é em **blocos**, não em pixels. Valores grandes jogam o jogador para frente.
- O impacto do golpe no Better Combat acontece em `endTick/2`. Golpes do combo vão no `weapon_attributes` (`data\blacklilysword\weapon_attributes\nanobos.json`).
- Animações tocadas pelo nosso código usam camada própria (ex.: VCP usa 1500 para descanso e 3000 para habilidade, via `AnimPayload` do `VcpNetwork`). Reaproveite esse caminho.

## 2. Lore (só isto)
- **Nova Aurora:** lugar de magia antiga. Aurora era uma cidade grande e renomada. Quando Cornélia pisou lá, os habitantes sumiram e deixaram tudo para trás, inclusive armas poderosas. Deus enviou Summer para ressuscitar a cidade. Vieram com ela habitantes que não sabem a origem de quem os trouxe.
- **Lumen (personagem do Miguel):** veio de outra realidade, onde esse tipo de arma já tinha sido inventado. **Não sabe lutar.** A arma é rústica, com "nanotecnologia" improvisada.
- A arma e a classe só se complementam: **qualquer um pode usar o NanoBo's** (eu mesmo entrego), e a classe Engenheiro é aberta a todos.

## 3. Arquivos dos modelos (já prontos)
Baixe a pasta `nanobos_entrega` da branch `claude/project-thread-df0u7y` do repositório `schifta/sumeryy_`:
`https://github.com/schifta/sumeryy_/tree/claude/project-thread-df0u7y/nanobos_entrega`

- `modelos\*.json` → `src\main\resources\assets\blacklilysword\models\item\`
- `modelos\*.png` → `src\main\resources\assets\blacklilysword\textures\item\`
- `modelos\*.bbmodel` → só para abrir no Blockbench (não vai no jar)
- `MODELO.md` explica cada modelo e as convenções. `previa\` tem imagens.

Convenções principais (detalhes no MODELO.md):
- Bracelete: antebraço no eixo Z, **frente do soco = -Z**, costas da mão = +Y. Display na mão é estimado.
- Formas: `nanobos` (base), `nanobos_escudo`, `nanobos_chave`, `nanobos_pistao`, `nanobos_bloco`, `nanobos_emperrado`, mais quadros de montagem `nanobos_<forma>_m1..m3`.
- Células de energia com `tintindex` 1..5 (o código do Claude pinta acesa/apagada).
- Mecha (v2, estilo Hulkbuster, ~3 blocos de altura e 2 de largura com `generic.scale` 1,3): `nanobos_mecha_cabeca`, `_peito`, `_braco_d`, `_braco_e`, `_escudo`, `_perna_d`, `_perna_e`. Em cada peça, o centro da caixa vanilla do membro fica em (8,8,8), 1 unidade = 1 pixel do jogador, Y para cima, frente -Z, lado direito do jogador em +X.

## 4. Divisão do trabalho (50% cada)

### Claude (nuvem) faz — NÃO crie estes arquivos
Tudo no pacote novo `com.schifta.blacklilysword.nanobos` (exceto a render layer, que é sua):
- `NanoBosRegistry` (item `blacklilysword:nanobos`, componentes `nanobos_form`, `nanobos_morph_at`, `nanobos_energy`, `nanobos_mecha_until`), `NanoBosItem`.
- Lógica do combo: forma do próximo golpe, efeito de cada golpe (empurrão, resistência, área), chance de emperrar, volta ao bracelete após ~3 s sem golpear, defesa no botão direito (bloquear com o escudo), energia (recarrega no sol), HUD de energia.
- Lógica do mecha no servidor: gastar a energia, 60 s, resistência e dano aumentados, aumentar o tamanho (atributo `minecraft:generic.scale`, padrão 1,3, subindo aos poucos durante a transformação), o combo de socos e escudo no modo mecha, e sincronizar o estado com os clientes.
- Predicates do modelo e `ItemColor` (tint das células), entradas no `WeaponConfig`, lang pt_br/en_us, `weapon_attributes` base.
- Classe Engenheiro no classforge: definição da classe, as 3 subclasses, buffs passivos e fontes de XP simples.
- O Claude entrega o código na mesma branch, pasta `nanobos_entrega\codigo_claude\`, com um LEIA-ME dizendo onde cada arquivo entra. Uma linha em `BlackLilySwordMod.java` (chamar `NanoBosRegistry.register(bus)`) fica para você colar.

### Você (Antigravity) faz
1. **Levantamento dos mods** (faça primeiro e me mande a lista): pasta `mods\` do "Modpack dos Subs". Quero saber quais mods de tecnologia/engenharia existem (Create e addons, Mekanism, energia, etc.) e as versões. Também confirme se GeckoLib está no pack.
2. **Animações do NanoBo's** (playerAnimator, ver seção 5): um golpe para cada forma do combo, a troca de forma, a defesa com escudo (botão direito), o emperrar, o crescer/encolher do mecha com os nanobots e o piscar de tela, e o combo do mecha (reaproveitando os socos do Wosm).
3. **Render layer do mecha** (cliente): desenhar as peças `nanobos_mecha_*` nos membros do jogador (cabeça, tronco, braços, pernas) seguindo as poses e animações do jogador, com o escudo só nos golpes de escudo. Esconder a armadura vanilla durante o mecha. O estado vem do componente/pacote que o Claude define (`nanobos_mecha_until`).
4. **Subclasses do Engenheiro que dependem de outros mods ou de entidades novas:**
   - **Mecânico (Create):** bônus ligados ao Create, depois de ver quais mods temos. **[EM ABERTO]** quais bônus exatamente (me proponha 3 opções).
   - **Torretas:** entidade de torreta de sucata (montar, durar X segundos, atirar em monstros, nunca em jogadores). **[EM ABERTO]** quantas torretas, dano, duração, custo.
   - **Taumaturgo:** **[EM ABERTO]** ainda não sei exatamente o que é. Não comece antes da minha resposta.
5. **Build e instalação:** juntar o código do Claude, `.\gradlew build`, instalar nos dois perfis e na pasta do servidor, com backups.

## 5. O que cada animação precisa mostrar
Ele **não sabe lutar**: golpes desajeitados, defensivos, meio desequilibrados (nada de pose de mestre).

Combo (5 golpes, sempre na mesma ordem, mais defensivo):
1. **Escudo:** empurrão curto com o escudo na frente do corpo, o outro braço protegendo o rosto.
2. **Chave inglesa:** golpe torto de cima para baixo, quase perde o equilíbrio.
3. **Escudo de novo:** empurrão mais forte, dá um passo para trás depois.
4. **Pistão:** soco reto com o braço travado, o coice joga o corpo para trás.
5. **Bloco:** pancada pesada de cima para baixo com as duas mãos ajudando, "afunda" o corpo.

Outras:
- **Troca de forma:** sacudida rápida do pulso (cerca de 5 ticks), como quem destrava o mecanismo.
- **Emperrou:** olha para o bracelete, dá dois tapas nele com a outra mão (cerca de 20 ticks).
- **Virar mecha:** braços abertos, as placas "sobem" pelo corpo (cerca de 40 ticks).
- **Combo do mecha:** soco direito, soco esquerdo, golpe de escudo (braço esquerdo), soco duplo final. Movimentos mais pesados e lentos que o combo normal.

Pedidos do dono sobre o mecha e o combo (obrigatórios):
- **Mecha estilo Hulkbuster**, com uns **3 blocos de altura e 2 de largura**. O código do Claude aumenta o jogador com `generic.scale` (padrão 1,3). Ele deve ser detalhado, mas **sem lagar**: renderize só os 7 modelos de item, sem entidades extras por frame.
- **Animação de crescer:** os "nanobots" (placas pequenas de latão e faíscas ciano) saem do bracelete, se espalham pelo corpo (braço → peito → pernas → cabeça) e cada peça do mecha aparece crescendo no lugar, enquanto a escala do jogador sobe aos poucos até 1,3 (cerca de 40 ticks). Na saída, o contrário.
- **A tela pisca** (flash branco/ciano rápido no cliente) no momento em que a escala termina de mudar, para a câmera ir para a distância certa sem dar para ver o pulo. Se precisar, afaste a câmera em 3ª pessoa conforme a escala.
- **Reaproveite os socos do Wosm** (arma `cores_do_monge`, animações em `player_animations`, prévias em `caahp_oeirah\previa\proposta_json`) no combo do mecha, deixando mais pesados e lentos.
- **Defesa no botão direito:** segurar o botão direito levanta o escudo e bloqueia, tanto no bracelete (forma escudo) quanto no mecha (escudo-torre do braço esquerdo). Faça a pose de defesa para os dois.
- **Volta ao bracelete:** quando o jogador para o combo, depois de **uns 3 segundos** sem golpear a arma volta para o bracelete padrão (com a animação de desmontar). O código do Claude controla o tempo; você faz a animação.

Se uma animação precisar de algo no código do Claude (por exemplo, um evento para disparar), anote e me diga.

## 6. Etapas
1. Plano + levantamento dos mods → me mostrar.
2. Animações do combo normal (com prévias, se der) → me mostrar.
3. Render layer do mecha + animações do mecha.
4. Juntar o código do Claude, build, instalar no **testando** para eu testar.
5. Subclasses (depois das minhas respostas aos [EM ABERTO]).
6. Instalar no Modpack dos Subs e na pasta do servidor.

## 7. Comandos de teste
- `/give @s blacklilysword:nanobos`
- `/give @s blacklilysword:nanobos[blacklilysword:edge_level=5]`
- Energia cheia para testar o mecha: o Claude vai deixar um comando (veja o LEIA-ME dele).
