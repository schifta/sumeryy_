// =====================================================================
//  DADOS DO SITE
//  Tudo o que aparece no site sai daqui. Para mudar um texto, um número
//  ou adicionar uma arma nova, edite só este arquivo.
//
//  Regra combinada: a história (campo "lore") só leva o que o Schifter
//  escreveu. Arma sem história escrita fica com lore: null e o site mostra
//  "história ainda não escrita".
// =====================================================================

const LORE_NOVA_AURORA = {
  // Nós do mapa mental. x e y vão de 0 a 100 (porcentagem da área do mapa).
  nos: [
    {
      id: "nova_aurora", titulo: "Nova Aurora", tipo: "centro", x: 50, y: 48,
      texto: "Um local com uma concentração grande de magia antiga. Até os mais fracos sentem que ali não era uma vila normal."
    },
    {
      id: "aurora", titulo: "Aurora", subtitulo: "o passado", tipo: "lugar", x: 20, y: 20,
      texto: "Antigamente, Aurora era uma cidade renomada, grande e populosa."
    },
    {
      id: "cornelia", titulo: "Cornélia", tipo: "personagem", x: 12, y: 52,
      texto: "Assim que Cornélia pisou nas terras de Aurora, a cidade sumiu. Ela continuou no mesmo lugar, mas seus habitantes desapareceram, deixando qualquer coisa para trás."
    },
    {
      id: "armas_deixadas", titulo: "Armas deixadas", tipo: "armas", x: 28, y: 82,
      texto: "Quando os habitantes de Aurora sumiram, armas poderosas ficaram para trás, dentro das casas.",
      link: "#armas", linkTexto: "Ver as armas"
    },
    {
      id: "summer", titulo: "Summer", subtitulo: "a líder", tipo: "personagem", x: 80, y: 20,
      texto: "Uma líder impressionante, enviada por Deus para ressuscitar essa cidade tão poderosa."
    },
    {
      id: "habitantes", titulo: "Os novos habitantes", tipo: "grupo", x: 88, y: 52,
      texto: "Vieram junto com Summer. Desconhecem a origem de quem os trouxe, mas sabem que ele é poderoso."
    },
    {
      id: "personagens", titulo: "Personagens", tipo: "grupo", x: 72, y: 82,
      texto: "Personagens com história escrita até agora. Clique neles para ler."
    },
    {
      id: "wosm", titulo: "Wosm", subtitulo: "monge", tipo: "personagem", x: 58, y: 96,
      texto: "Monge da arte Ca'ahp-Oei'rah, com 28 anos. Vaga pelo mundo para fazer sua própria montanha-lar, onde vai ensinar seus discípulos.",
      arma: "cores_do_monge"
    },
    {
      id: "oldcat", titulo: "OldCat", subtitulo: "ferreiro arcano", tipo: "personagem", x: 88, y: 94,
      texto: "Ferreiro arcano. A runa do seu martelo leva o nome de Fenna, sua falecida esposa.",
      arma: "martelo_oldcat"
    }
  ],
  // Ligações do mapa: [de, para]
  ligacoes: [
    ["nova_aurora", "aurora"],
    ["aurora", "cornelia"],
    ["cornelia", "armas_deixadas"],
    ["nova_aurora", "armas_deixadas"],
    ["nova_aurora", "summer"],
    ["summer", "habitantes"],
    ["nova_aurora", "personagens"],
    ["personagens", "wosm"],
    ["personagens", "oldcat"]
  ]
};

// ---------------------------------------------------------------------
//  ARMAS (mod Schifta's Swords / blacklilysword)
//  numeros: [nome, nível 1, nível 5]. Valores da config do mod em 10/12,
//  podem mudar com o balanceamento.
// ---------------------------------------------------------------------
const ARMAS = [
  {
    dono: "Schifta", id: "black_lily", nome: "Black Lily", tipo: "Rapieira", cor: "#a77bff",
    img: "assets/img/armas/black_lily.png", simbolo: "✦",
    lore: [
      "Schifta, o bardo, teve de tocar uma música alegre para os assassinos de sua família para sobreviver.",
      "Depois de ser resgatado por uma patrulha do rei de seu reino, ficou tão triste que suas músicas viraram sofrimento. Para se vingar dos assassinos, tocou a pior e mais dolorosa música por horas, amaldiçoando todos eles.",
      "Mas isso veio com um custo: as maldições deixaram Schifta sem felicidade e vincularam sua alma à Black Lily, uma rapieira que dá a habilidade de ultra velocidade e tem uma lâmina tão afiada que penetra armadura."
    ],
    descricao: "Uma lâmina tão negra que parece beber a luz ao redor. Na forma negra, o lírio da guarda dorme fechado em botão. Quando a espada floresce, as pétalas se abrem, a lâmina embranquece e passa a brilhar. Pétalas flutuam em espiral em volta do fio, e cada corte deixa um rastro violeta. Quem a empunha troca a proteção da armadura pela chance de nunca ser tocado.",
    resumo: "Rapieira rápida com duas formas: a preta, que parece sugar a luz, e a branca, que emite luz.",
    habilidades: [
      { nome: "Sangramento", desc: "Os golpes fazem o inimigo sangrar: 10% do dano da arma por segundo, durante 3 segundos." },
      { nome: "Habilidade ativa", desc: "Por 10 segundos você perde os efeitos da armadura (ela continua no corpo), mas ganha 90% de chance de esquiva e uma aura de invisibilidade. A cada golpe a velocidade de ataque sobe, até +1,5. Recarga de 60 s." },
      { nome: "Florescer Fatal", desc: "Teleporta várias vezes numa área de 10 blocos, cortando a cada salto (35% do dano por teleporte) e fechando com um golpe final de 80% do dano." },
      { nome: "Forma branca", desc: "Causa dano verdadeiro extra, que ignora armadura." }
    ],
    numeros: [
      ["Dano", "10", "20"],
      ["Velocidade de ataque", "1,8", "2,6"],
      ["Dano verdadeiro extra", "20%", "55%"],
      ["Teleportes do Florescer Fatal", "7", "11"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Cornélia", id: "tridente_abissal", nome: "Tridente Abissal", tipo: "Tridente", cor: "#3fc7e8",
    img: "assets/img/armas/tridente_abissal.png", simbolo: "♆",
    lore: [
      "Cornélia controlava o Leviatã com este tridente.",
      "Ele guarda magias de água e o controle dos animais marinhos."
    ],
    descricao: "Diamante, ouro gasto pelo mar e uma gema que pulsa presa por garras douradas. Na base, uma cabeça de leviatã morde o cabo. Uma fita de água sobe em espiral até as pontas, onde um pequeno leviatã de água nada em círculos, como se obedecesse à arma.",
    resumo: "Tridente de diamante cercado por gotas de água animadas, que solta mini leviatãs.",
    habilidades: [
      { nome: "Mordida Abissal (passiva)", desc: "Cada golpe corpo a corpo aumenta o dano em 5%, acumulando até 5 vezes." },
      { nome: "Leviatãs (ativa)", desc: "Tem 5 cargas em vez de recarga: cada aperto do botão solta um mini leviatã na direção do inimigo. Ao acertar, ele morde, causa dano em área e aumenta sua velocidade de ataque. Cada carga volta em 5 segundos." }
    ],
    numeros: [
      ["Dano", "10", "18"],
      ["Velocidade de ataque", "1,3", "1,6"],
      ["Mordida do leviatã", "4", "8"],
      ["Dano em área do leviatã", "2", "5"]
    ],
    evolucao: "Evolui com Escamas de Leviatã. Elas têm 10% de chance de cair quando alguém mata a Cornélia usando o tridente (não precisa dar o último golpe)."
  },
  {
    dono: "Gabriel", id: "foice_ancestral", nome: "Foice Ancestral", tipo: "Foice", cor: "#5fd38a",
    img: "assets/img/armas/foice_ancestral.png", simbolo: "☾",
    lore: [
      "A gigantesca foice de guerra que Gabriel herdou do pai, um grande guerreiro da linha de frente do reino anão.",
      "O velho guerreiro a forjou na tentativa desajeitada de fazer uma ferramenta de roça para o filho. Saiu pesada demais para a lavoura e marcada por uma runa de colheita que, por ironia, só funciona na hora da briga."
    ],
    descricao: "Maior que quem a carrega e pesada como uma árvore antiga. Ela não só corta: gira, arrasta e prende. Quando a lâmina dá a volta completa, vinhas sobem do chão, envolvem os inimigos da cabeça aos pés e brotam em espinhos venenosos. E quanto mais ferido estiver quem a empunha, mais difícil é derrubá-lo.",
    resumo: "Foice grande, maior que um jogador. Se você ficar parado por 5 segundos, o personagem a apoia ao lado do corpo.",
    habilidades: [
      { nome: "Passiva", desc: "Com ela equipada você ganha 50% de resistência a repulsão. A cada 10% de vida perdida ganha +4% de resistência a dano, até 32% (com 20% de vida ou menos)." },
      { nome: "Giro (ativa)", desc: "Gira a foice 360° com 5,5 blocos de alcance, puxa quem está longe e aplica fraqueza e lentidão por 4 segundos." },
      { nome: "Vinhas", desc: "Junto com o giro, vinhas mágicas prendem os mobs numa área grande. Depois nascem espinhos que envenenam. As vinhas duram 3 s e o veneno 5 s." }
    ],
    numeros: [
      ["Dano", "16", "32"],
      ["Velocidade de ataque", "0,95", "1,15"],
      ["Recarga do giro", "20 s", "14 s"],
      ["Dano do giro", "100%", "140%"],
      ["Raio das vinhas", "10 blocos", "14 blocos"],
      ["Nível do veneno", "II", "III"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    id: "katana_nichirin", nome: "Katana Nichirin", tipo: "Katana", cor: "#e2506b",
    img: "assets/img/armas/katana_nichirin.png", simbolo: "⚔",
    lore: null,
    descricao: "Corte limpo e detalhes roxos que brilham ao longo da lâmina. Cada corte duplo desperta uma energia arcana que acelera quem a empunha: feitiços mais fortes, recargas mais curtas e conjuração mais rápida. É a ponte entre a espada e o feitiço.",
    resumo: "Katana com detalhes roxos, que mistura corte e magia.",
    habilidades: [
      { nome: "Corte duplo (ativa)", desc: "Dois cortes seguidos e, depois, um bônus mágico por 10 segundos: mais poder mágico, recarga menor e conjuração mais rápida." }
    ],
    numeros: [
      ["Dano", "11", "22"],
      ["Velocidade de ataque", "1,6", "2,0"],
      ["Dano de cada corte", "90%", "130%"],
      ["Recarga", "10 s", "7 s"],
      ["Bônus de poder mágico", "+15%", "+35%"],
      ["Redução de recarga", "10%", "25%"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    id: "cajado_sangue", nome: "Cajado de Sangue", tipo: "Cajado / Foice / Lança", cor: "#c42a2a",
    img: "assets/img/armas/cajado_sangue.png", simbolo: "♦",
    lore: null,
    descricao: "Uma arma que não se decide, e é por isso que é perigosa. Como cajado, alimenta a magia de sangue e enche a reserva de mana. Num piscar vira foice, no outro vira lança, e nas formas de lâmina cada golpe devolve um pouco de vida a quem a empunha.",
    resumo: "Uma arma com três formas: cajado, foice e lança.",
    habilidades: [
      { nome: "Transformar", desc: "Troca entre as três formas. Os bônus de magia só valem na forma de cajado." },
      { nome: "Cajado", desc: "Aumenta o poder de magia de sangue, o poder mágico, a mana máxima e reduz a recarga das magias." },
      { nome: "Foice e Lança", desc: "Formas corpo a corpo que roubam vida a cada golpe." }
    ],
    numeros: [
      ["Dano (cajado)", "7", "14"],
      ["Dano (foice)", "13", "26"],
      ["Dano (lança)", "10", "19"],
      ["Poder de magia de sangue", "+15%", "+30%"],
      ["Mana máxima", "+100", "+200"],
      ["Roubo de vida", "4%", "8%"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    id: "arco_lua", nome: "Arco da Lua", tipo: "Arco", cor: "#b9b4ff",
    img: "assets/img/arco_lua.png", simbolo: "☽",
    lore: null,
    descricao: "Fino como um raio de luar, com uma lua crescente e estrelas presas na ponta. O Arco da Lua muda com o céu: na lua cheia as flechas pesam mais, na lua nova atravessam o que estiver no caminho. A Constelação marca os inimigos como estrelas num mapa e depois apaga todas de uma vez.",
    resumo: "Arco fino e longo, com uma lua crescente e estrelas na ponta. Muda de efeito com a fase da lua.",
    habilidades: [
      { nome: "Fases da lua", desc: "Na lua cheia as flechas causam 30% a mais de dano. Na lua nova cada flecha atravessa 2 inimigos." },
      { nome: "Constelação (ativa)", desc: "Marca até 5 inimigos num raio de 20 blocos e depois detona as marcas, causando dano em área." },
      { nome: "Espelhos", desc: "Se só houver um alvo, espelhos aparecem em volta dele e disparam feixes de luz por 3 segundos." }
    ],
    numeros: [
      ["Recarga da Constelação", "18 s", "12 s"],
      ["Dano de cada marca", "3", "6"],
      ["Dano da detonação", "8", "16"],
      ["Dano por feixe dos espelhos", "2", "4"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    id: "martelo_oldcat", nome: "Martelo de OldCat", tipo: "Martelo", cor: "#ffb347",
    img: "assets/img/martelo_oldcat.png", simbolo: "⚒",
    dono: "OldCat",
    lore: [
      "O martelo de OldCat, o ferreiro arcano.",
      "No topo da cabeça fica a Runa da Lágrima de Fenna, com o nome de sua falecida esposa. Por fora é uma lágrima de cristal azul-pálido, calma. Por dentro tem um coração violeta-escuro com veias carmesim, e uma aura mais sinistra do que aparenta."
    ],
    partes: [
      ["Ponta de mithril", "Prateada-azulada, com um círculo de runas na face de golpe."],
      ["Coração de estrela", "Crosta de basalto com rachaduras de magma e um núcleo de estrela incandescente. Brilha no escuro."],
      ["Runa da Lágrima de Fenna", "Lágrima de cristal com um coração violeta por dentro."],
      ["Cabo de madeira rúnica", "Madeira escura com runas que brilham azul-gelo."]
    ],
    descricao: "Mithril de um lado, coração de estrela do outro. Cada martelada soa como uma forja trabalhando, e a quarta chama um raio do céu. No topo, uma lágrima de cristal guarda um coração violeta que só desperta quando o portador está à beira da morte.",
    resumo: "Martelo pesado de mithril e coração de estrela, que chama raios.",
    habilidades: [
      { nome: "Forja Estelar", desc: "Um combo de 4 marteladas. A última solta um raio." },
      { nome: "Queda da Estrela (ativa)", desc: "Um martelo espectral aparece girando e solta 6 raios em volta." },
      { nome: "Lágrima de Fenna", desc: "Com 20% de vida ou menos, a runa desperta e os raios ficam violeta, curando você." }
    ],
    numeros: [
      ["Dano", "15", "30"],
      ["Velocidade de ataque", "0,9", "1,12"],
      ["Recarga da Queda da Estrela", "25 s", "17 s"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    id: "cores_do_monge", nome: "As Cores de um Monge", tipo: "Punhos", cor: "#f2c94c",
    img: "assets/img/cores_do_monge.png", pixel: true, simbolo: "☯",
    dono: "Wosm",
    lore: [
      "Duas faixas, uma azul e outra amarela: as cores concedidas a Wosm pelo seu mestre, como a representação do seu espírito. A amarela fica na mão direita e a azul na esquerda, porque as mãos são as suas armas.",
      "Sua vida sempre foi movimentada. Seu pai, Morth, era um artífice, e sua mãe, professora, ensinava aos pequenos as coisas básicas do mundo, assim como ensinou o filho. O pai, mesmo um pouco distante em personalidade, sempre esteve presente: as memórias dele são calorosas, protetoras e de confiança. Não muito velho, Wosm começou a trabalhar com Morth e aprendeu um bocado de tudo o que precisava para sobreviver.",
      "Um dia, um grupo de artistas marciais passou pela vila e se assentou por um tempo. Wosm se apaixonou pela luta com chutes e golpes rápidos, tentou aprender sozinho enquanto observava, e logo quis dedicar a vida a essa arte de defesa pessoal. Despediu-se dos pais e seguiu com o grupo, que voltava para sua base nas montanhas.",
      "Anos se passaram, e Wosm se tornou oficialmente monge da arte da Ca'ahp-Oei'rah. Agora, com 28 anos, vaga pelo mundo para fazer sua própria montanha-lar, onde fará base para ensinar seus discípulos."
    ],
    descricao: "Duas faixas enroladas nas mãos, uma amarela e uma azul. Não têm fio nem peso, mas nas mãos certas viram a arma mais paciente que existe: golpes calmos que se somam até a Meia Lua girar com o dobro da força.",
    resumo: "Luta com as mãos, num estilo calmo e paciente.",
    habilidades: [
      { nome: "A Arte Reativa", desc: "Passiva com tempo de carga: prestando atenção no inimigo, Wosm esquiva e nega o 2º golpe. Pode ser ensinada." },
      { nome: "Ginga", desc: "Posição de defesa: aumenta a defesa e o alcance, mas o movimento cai pela metade (como mirar com um arco)." },
      { nome: "Meia Lua", desc: "Golpe especial com dano crítico: um giro que joga o inimigo alguns blocos para o lado, com tontura e lentidão." },
      { nome: "Fervor da Roda", desc: "Quanto mais golpes seguidos, maior o dano da Meia Lua, até 2x." }
    ],
    numeros: [],
    evolucao: "Níveis 1 a 5."
  }
];

// ---------------------------------------------------------------------
//  MODS MANUAIS: não podem ir dentro do .mrpack (licença não permite).
//  Cada jogador baixa estes à mão e coloca na pasta mods.
//  lado: "ambos" = obrigatório no jogo e no servidor; "cliente" = opcional, só no jogo.
// ---------------------------------------------------------------------
const MODS_MANUAIS = [
  { nome: "Living Wind", versao: "1.4.1", lado: "ambos" },
  { nome: "Alshanex's Familiars", versao: "5.1", lado: "ambos" },
  { nome: "Better FPS Dist", versao: "6.1", lado: "ambos" },
  { nome: "Cosmetic Armor Reworked", versao: "1.21.1-v1", lado: "ambos" },
  { nome: "Cupboard", versao: "4.2", lado: "ambos" },
  { nome: "FamiliarsLib", versao: "2.1", lado: "ambos" },
  { nome: "FastLeafDecay", versao: "35", lado: "ambos" },
  { nome: "GameTechBC's Spellbooks", versao: "3.0.0", lado: "ambos" },
  { nome: "GTBC's Geomancy Plus", versao: "1.1.0", lado: "ambos" },
  { nome: "Create High Seas", versao: "0.2.2", lado: "ambos" },
  { nome: "Lootr More Compat", versao: "1.1.0", lado: "ambos" },
  { nome: "Reliquary Reincarnations", versao: "2.0.87", lado: "ambos" },
  { nome: "Sophisticated Storage", versao: "1.6.24", lado: "ambos" },
  { nome: "Twilight Spellbooks", versao: "1.2.0", lado: "ambos" },
  { nome: "Weather Glass", versao: "0.6.2", lado: "ambos" },
  { nome: "Create: FPS Optimizer", versao: "4.0.4", lado: "cliente" },
];

// ---------------------------------------------------------------------
//  MAPA GRANDE (página mapa.html), no estilo de quadro com molduras douradas.
//
//  Texto colorido: escreva [[palavra|cor]] e ela aparece colorida.
//  Cartas: img é a skin/retrato (ex.: "assets/skins/summer.png"); sem img,
//  aparece a inicial. arma: id da lista ARMAS (clicar abre a mini wiki).
//  "vazias" é quantas cartas "?" (ainda não revelado) aparecem no fim.
// ---------------------------------------------------------------------
const CORES = { ouro: "#ffc23a", vermelho: "#ff4a4a", roxo: "#b98bff", azul: "#5ab8ff", verde: "#5ee07a", amarelo: "#ffe14d", laranja: "#ff9a3a", rosa: "#ff8ad8" };

const SECOES_MAPA = [
  {
    id: "historia", logo: "assets/img/logo_nova_aurora.png", titulo: "Nova Aurora", tipo: "texto", largura: "cheia",
    paragrafos: [
      "[[Nova Aurora|roxo]] é um local com uma concentração grande de [[magia antiga|azul]], onde se sente, até mesmo pelos mais fracos, que não era uma vila normal.",
      "Antigamente, [[Aurora|azul]] era uma cidade renomada, grande e populosa. Mas, de repente, assim que [[Cornélia|vermelho]] pisou nas suas terras, Aurora sumiu: ela continuou no mesmo lugar, mas seus habitantes sumiram, deixando qualquer coisa para trás, assim como [[armas poderosas|laranja]] em suas casas.",
      "Agora, [[Deus|ouro]] mandou [[Summer|amarelo]], uma líder impressionante, para ressuscitar essa cidade tão poderosa. Junto a ela vieram seus [[habitantes|verde]], que desconhecem a origem de quem os trouxe, mas sabem que ele é poderoso."
    ]
  },
  {
    id: "personagens", logo: "assets/img/logo_personagens.png", titulo: "Personagens", tipo: "cartas",
    cartas: [
      { ficha: "summer", nome: "Summer", cor: "amarelo", sub: "A líder", linhas: ["Enviada por Deus para ressuscitar Aurora."] },
      { ficha: "cornelia", nome: "Cornélia", cor: "vermelho", sub: "???", linhas: ["Quando pisou em Aurora, os habitantes sumiram."] },
      { ficha: "luminus", nome: "Luminus", cor: "azul", sub: "Caçador de relíquias", linhas: ["Perdeu as memórias e acordou num barco a caminho de Aurora."] },
      { ficha: "slime_san", nome: "Slime San", cor: "verde", sub: "F. Arcano", linhas: ["Antigo Rei do Conhecimento, hoje metade slime, metade ghoul."] },
      { ficha: "berreta", nome: "Berreta", cor: "rosa", sub: "O Sorriso Costurado", linhas: ["Morto-vivo da Horda que mata pela reação."] },
      { ficha: "schifta", nome: "Schifta", cor: "roxo", sub: "O bardo",
        linhas: ["Sua alma está vinculada à Black Lily."] },
      { ficha: "draco", nome: "Draco", cor: "azul", sub: "Dragão do mar abissal", img: "assets/img/personagens/draco.png",
        linhas: ["Cozinheiro apaixonado, detentor do tridente de Poseidon."] },
      { ficha: "gabriel", nome: "Gabriel", cor: "laranja", sub: "Anão fazendeiro (diz ele)", img: "assets/img/personagens/gabriel.png",
        linhas: ["Filho de um guerreiro anão. Carrega a foice de guerra do pai."] },
      { ficha: "wosm", nome: "Wosm", cor: "amarelo", sub: "Monge", img: "assets/img/cores_do_monge.png", pixel: true,
        linhas: ["Monge da Ca'ahp-Oei'rah, 28 anos."] },
      { ficha: "oldcat", nome: "OldCat", cor: "laranja", sub: "Ferreiro arcano", img: "assets/img/martelo_oldcat.png",
        linhas: ["Dono do martelo de mithril e coração de estrela."] },
      { ficha: "morth", nome: "Morth", cor: "laranja", sub: "Artífice", linhas: ["Pai de Wosm."] },
      { ficha: "fenna", nome: "Fenna", cor: "roxo", sub: "Falecida", linhas: ["Esposa de OldCat. Dá nome à runa do martelo."] }
    ],
    vazias: 0
  },
  {
    id: "lugares", logo: "assets/img/logo_lugares.png", titulo: "Lugares", tipo: "lugares",
    cartas: [
      { nome: "Nova Aurora", cor: "roxo", linhas: ["A antiga Aurora, uma ilha, agora sendo ressuscitada."] },
      { nome: "Casas de Aurora", cor: "laranja", linhas: ["Onde ficaram as armas poderosas."] },
      { nome: "Base nas montanhas", cor: "verde", linhas: ["Onde Wosm treinou a Ca'ahp-Oei'rah."] }
    ],
    vazias: 9
  },
  {
    id: "arsenal", logo: "assets/img/logo_arsenal.png", titulo: "Arsenal", tipo: "armas", largura: "cheia",
    vazias: 4
  }
];

// ---------------------------------------------------------------------
//  FICHAS DOS PERSONAGENS (abrem ao clicar na carta do mapa grande)
//  Só o que o Schifter e os jogadores escreveram.
//  info: [rótulo, valor]. secoes: { titulo, paragrafos | lista }.
//  arma: id da lista ARMAS, se a arma estiver no mod.
// ---------------------------------------------------------------------
const FICHAS = {
  summer: {
    nome: "Summer", sub: "A líder", cor: "amarelo",
    secoes: [{ titulo: "História", paragrafos: [
      "Uma líder impressionante, enviada por Deus para ressuscitar Aurora, essa cidade tão poderosa.",
      "Junto a ela vieram seus habitantes, que desconhecem a origem de quem os trouxe, mas sabem que ele é poderoso."
    ] }]
  },
  cornelia: {
    nome: "Cornélia", sub: "???", cor: "vermelho", arma: "tridente_abissal",
    secoes: [{ titulo: "História", paragrafos: [
      "Assim que Cornélia pisou nas terras de Aurora, a cidade sumiu. Ela continuou no mesmo lugar, mas seus habitantes desapareceram, deixando qualquer coisa para trás.",
      "Ela controlava o Leviatã com o Tridente Abissal."
    ] }]
  },
  luminus: {
    nome: "Luminus", sub: "Caçador de relíquias", cor: "azul",
    frase: "Seu passado está perdido, mas suas habilidades parecem lembrar de tudo.",
    secoes: [
      { titulo: "História", paragrafos: [
        "Antes de chegar a Aurora, Luminus era um viajante e caçador de relíquias que explorava terras distantes em busca de artefatos esquecidos. Acostumado a enfrentar perigos, aprendeu a sobreviver usando sua força e habilidade em combate.",
        "Após um acontecimento misterioso, perdeu suas memórias e despertou em um barco, acompanhado de outras pessoas. Sem saber de onde vinha ou o que havia acontecido, desembarcou em Aurora e decidiu recomeçar sua vida explorando os mistérios da ilha.",
        "Durante uma de suas explorações, encontrou uma criatura poderosa que empunhava um enorme machado. Após derrotá-la, tomou a arma para si. Estranhamente, ao segurá-la, sentiu uma familiaridade inexplicável, como se já tivesse passado boa parte da vida empunhando aquele tipo de arma.",
        "Agora, Luminus segue explorando Aurora em busca de relíquias e respostas sobre seu passado. É reservado e observador, mas extremamente leal àqueles que considera amigos."
      ] },
      { titulo: "Arma", paragrafos: ["Um enorme machado, tomado da criatura poderosa que ele derrotou em Aurora."] }
    ]
  },
  slime_san: {
    nome: "Slime San", sub: "F. Arcano", cor: "verde",
    secoes: [
      { titulo: "História", paragrafos: [
        "Slime nem sempre foi um slime, e nem mesmo pertence a este universo. Originalmente era uma entidade que poderia ser chamada de Rei do Conhecimento: um dos seres mais poderosos do universo, que dominava toda a essência da magia, das runas, dos feitiços e dos encantamentos. Por sua enorme fome por conhecimento, os antigos o apelidaram de Ghoul of Knowledge.",
        "No auge de sua existência, juntou-se aos maiores artesãos, ferreiros e artífices para criar o cajado mais poderoso de todos os tempos. Algo deu errado: explosões e ondas mágicas catastróficas transformaram o local num deserto cheio de tornados e raios mágicos. Para salvar a região, Slime conteve o poder do cajado com seu corpo e sua alma. Conseguiu, mas seu corpo foi transmutado em um slime, fraco demais para qualquer coisa.",
        "Os governantes daquela era, que o odiavam por seus feitos e conhecimentos, aproveitaram para matá-lo. Slime já esperava por isso e havia deixado pronto um feitiço que o levaria para longe quando sua energia vital ficasse baixa. Mas alguém tinha mexido na sua base de magia, e ele foi teleportado para outro universo, preso numa masmorra de monstros.",
        "Lá encontrou um Ghoul faminto, quase morrendo. Os dois perceberam que o lugar corroía suas almas aos poucos. Slime propôs um feitiço ousado: fundir seu corpo de slime ao do Ghoul para escaparem juntos, com o risco de um dos dois sumir para sempre. O Ghoul aceitou na hora, dizendo que, se sumisse, Slime deveria viver da melhor forma possível para honrá-lo. A fusão funcionou, com muita dor, mas o novo corpo trouxe uma fome insaciável por vida e uma enorme sensibilidade ao Sol.",
        "Anos depois, vagando pelas montanhas sob a lua e as estrelas, Slime seguiu uma melodia de flauta até um ser de terno elegante, com a cabeça rodeada de estrelas e uma pequena lua. Ele disse ser um dos deuses daquele mundo, que sabia o que tinha acontecido com Slime e o Ghoul, e que tentaria ajudar com a parte Ghoul dominante. Ao se despedir, disse que com certeza iriam se esbarrar de novo. Slime pediu que, na próxima vez, ele tocasse algo mais alegre."
      ] },
      { titulo: "Habilidades", lista: [
        "Slime-pédia: um conhecimento enorme de séculos, forte em magia e arqueologia, vindo de ruínas e mausoléus esquecidos ou apagados da história.",
        "Fúria Ghoul: com pouca vida, a parte Ghoul entra em jogo e o deixa mais forte e resistente, mas completamente faminto.",
        "Corpo Gelatinoso: o corpo borrachudo de slime não leva dano de queda."
      ] },
      { titulo: "Arma única: Cajado de 2 Mundos", paragrafos: [
        "Um cajado de pura magia, ligado à sua alma, feito no lugar chamado O Véu do Multiverso pelos maiores artesãos, ferreiros e artífices. Por ser portado por um ser que divide corpo e alma com outra criatura, carrega a essência dos dois mundos."
      ], lista: ["Eficiência ao lançar feitiços", "Armazenamento de mana imenso", "Bônus em magia de Ender", "Bônus em magia de sangue"] }
    ]
  },
  berreta: {
    nome: "Berreta", sub: "O Sorriso Costurado", cor: "rosa",
    frase: "Ele não é só rápido. Ele é imprevisível.",
    info: [["Classe", "Ladino (Assassinato)"], ["Raça / facção", "Morto-vivo, Horda"], ["Idade", "41 anos (morreu aos 28)"]],
    secoes: [
      { titulo: "História", paragrafos: [
        "Ninguém sabe quem Berreta foi antes. Nem ele. Sua memória é fragmentada, como se alguém tivesse embaralhado sua vida antes de devolvê-la.",
        "Foi reanimado em territórios ligados à influência de Undercity. Algo deu errado. Ou certo demais. Diferente de outros mortos-vivos, ele não perdeu só a humanidade: perdeu a linearidade. Ri em momentos errados, fica em silêncio em momentos críticos e às vezes fala com pessoas que não estão ali.",
        "Quando chega perto de Icecrown, ele para de rir. Fica imóvel. E sussurra: \"Ah… então você está contando a piada…\""
      ] },
      { titulo: "Obsessão: a piada perfeita", paragrafos: [
        "Berreta não mata por dinheiro nem por vingança. Ele mata pela reação. Acredita que existe uma piada perfeita: o momento em que medo, surpresa e dor se alinham de forma artística. Prepara mortes como encenações e quer ver o exato instante em que alguém percebe que vai morrer. E sorri."
      ] },
      { titulo: "Arma: Adagas Gêmeas \"Risada Final\"", paragrafos: [
        "Lâminas curvas e finas, com ranhuras para guardar veneno. Dizem que foram banhadas em toxinas extraídas nas ruínas de Undercity. Os ataques aplicam veneno."
      ] },
      { titulo: "Habilidades", lista: [
        "Dano Distorcido (passiva): metade do dano vira dano mágico. Ele não corta só carne, corta percepção.",
        "Véu do Truque: some por um instante, e o ataque ao reaparecer é mais forte.",
        "Caixa do Pavor: armadilha grotesca que fere e aterroriza (até 2 ativas).",
        "Lâmina Envenenada: arremessa uma adaga com toxina concentrada.",
        "Reflexo Distorcido: um clone imperfeito, com quem pode trocar de lugar, que explode em agulhas venenosas ao morrer.",
        "Espetáculo Macabro: com 4 cargas de veneno, todo ataque envenena e inimigos com medo sofrem muito mais. Depois, o corpo dele \"ri\" e se desfaz um pouco."
      ] }
    ]
  },
  schifta: {
    nome: "Schifta", sub: "O bardo", cor: "roxo", arma: "black_lily",
    downloads: [["Skin CPM (Schifta_Bardo.cpmmodel)", "assets/downloads/Schifta_Bardo.cpmmodel"]],
    secoes: [{ titulo: "História", paragrafos: null, daArma: true }]
  },
  draco: {
    nome: "Draco", sub: "Dragão do mar abissal", cor: "azul", img: "assets/img/personagens/draco.png",
    info: [["Detentor de", "Tridente de Poseidon"]],
    secoes: [{ titulo: "História", paragrafos: [
      "\"Sou um dragão do mar abissal que vive nos fundos do mar. Um certo dia apareceu um humano na minha vila: um vendedor de comida da superfície. Desde então fiquei apaixonado por cozinhar, testei muitas receitas e decidi explorar a superfície para aprender mais sobre os humanos e a comida. Fui principalmente para uma vila chamada Nova Aurora.\""
    ] }]
  },
  gabriel: {
    nome: "Gabriel", sub: "Anão fazendeiro (diz ele)", cor: "laranja", img: "assets/img/personagens/gabriel.png", arma: "foice_ancestral",
    downloads: [["Skin CPM (Gabriel_Anao.cpmmodel)", "assets/downloads/Gabriel_Anao.cpmmodel"]],
    secoes: [
      { titulo: "História", paragrafos: [
        "Filho de um grande guerreiro da linha de frente do reino anão, ele chegou a se aventurar quando jovem, mas decidiu largar as aventuras de lado para provar que conseguia viver só da terra. Passou quinze anos insistindo numa fazenda que só deu prejuízo, embora jure até hoje que a culpa foi da seca, dos impostos ou de praga, dependendo de quem pergunta.",
        "Orgulhoso demais para voltar pra casa e ouvir que anão não presta pra enxada, tirou do baú a gigantesca foice de guerra que herdou do pai e partiu em busca de um recomeço. Ainda não sabe direito como foi parar naquele barco até Nova Aurora.",
        "Depois de tanto tempo parado, está completamente enferrujado, mas não larga a pose nem a teimosia de se dizer fazendeiro."
      ] },
      { titulo: "Arma: a foice de guerra do pai", paragrafos: [
        "Forjada pelo velho guerreiro na tentativa desajeitada de fazer uma ferramenta de roça para o filho. Pesada demais para a lavoura e marcada por uma runa de colheita que, por ironia, só funciona na hora da briga."
      ] }
    ]
  },
  wosm: {
    nome: "Wosm", sub: "Monge da Ca'ahp-Oei'rah", cor: "amarelo", arma: "cores_do_monge",
    info: [["Idade", "28 anos"]],
    secoes: [{ titulo: "História", paragrafos: null, daArma: true }]
  },
  oldcat: {
    nome: "OldCat", sub: "Ferreiro arcano", cor: "laranja", arma: "martelo_oldcat",
    secoes: [{ titulo: "Sobre", paragrafos: ["Ferreiro arcano. A runa do seu martelo leva o nome de Fenna, sua falecida esposa."] }]
  },
  morth: {
    nome: "Morth", sub: "Artífice", cor: "laranja",
    secoes: [{ titulo: "Sobre", paragrafos: ["Pai de Wosm. Um pouco distante em personalidade, mas sempre presente na infância do filho, que guarda dele memórias calorosas, protetoras e de confiança. Wosm trabalhou com ele desde cedo."] }]
  },
  fenna: {
    nome: "Fenna", sub: "Falecida", cor: "roxo", arma: "martelo_oldcat",
    secoes: [{ titulo: "Sobre", paragrafos: ["Falecida esposa de OldCat. A Runa da Lágrima de Fenna, no topo do martelo, leva o seu nome."] }]
  }
};
