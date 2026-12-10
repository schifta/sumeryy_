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
    id: "black_lily", nome: "Black Lily", tipo: "Espada", cor: "#a77bff",
    img: null, simbolo: "✦",
    lore: null,
    resumo: "Espada rápida com duas formas: a preta, que parece sugar a luz, e a branca, que emite luz.",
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
    id: "tridente_abissal", nome: "Tridente Abissal", tipo: "Tridente", cor: "#3fc7e8",
    img: null, simbolo: "♆",
    lore: null,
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
    id: "foice_ancestral", nome: "Foice Ancestral", tipo: "Foice", cor: "#5fd38a",
    img: null, simbolo: "☾",
    lore: null,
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
    img: null, simbolo: "⚔",
    lore: null,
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
    img: null, simbolo: "♦",
    lore: null,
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
    dono: "oldcat",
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
    dono: "wosm",
    lore: [
      "Duas faixas, uma azul e outra amarela: as cores concedidas a Wosm pelo seu mestre, como a representação do seu espírito. A amarela fica na mão direita e a azul na esquerda, porque as mãos são as suas armas.",
      "Sua vida sempre foi movimentada. Seu pai, Morth, era um artífice, e sua mãe, professora, ensinava aos pequenos as coisas básicas do mundo, assim como ensinou o filho. O pai, mesmo um pouco distante em personalidade, sempre esteve presente: as memórias dele são calorosas, protetoras e de confiança. Não muito velho, Wosm começou a trabalhar com Morth e aprendeu um bocado de tudo o que precisava para sobreviver.",
      "Um dia, um grupo de artistas marciais passou pela vila e se assentou por um tempo. Wosm se apaixonou pela luta com chutes e golpes rápidos, tentou aprender sozinho enquanto observava, e logo quis dedicar a vida a essa arte de defesa pessoal. Despediu-se dos pais e seguiu com o grupo, que voltava para sua base nas montanhas.",
      "Anos se passaram, e Wosm se tornou oficialmente monge da arte da Ca'ahp-Oei'rah. Agora, com 28 anos, vaga pelo mundo para fazer sua própria montanha-lar, onde fará base para ensinar seus discípulos."
    ],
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
//  MAPA GRANDE (página mapa.html)
//  Cada cartão tem posição x/y em pixels no quadro (centro do cartão).
//  ramo: define a cor. tipo: "centro", "hub", "nota" ou "arma".
//  Para uma arma, use arma: "<id da lista ARMAS>" e o cartão abre a mini wiki.
// ---------------------------------------------------------------------
const RAMOS = {
  centro:      { nome: "Nova Aurora", cor: "#8a7dff" },
  passado:     { nome: "O passado",   cor: "#5ab8ff" },
  presente:    { nome: "O presente",  cor: "#ffc857" },
  personagens: { nome: "Personagens", cor: "#6ef3c5" },
  arsenal:     { nome: "Arsenal",     cor: "#ff8ad8" }
};

const MAPA_GRANDE = {
  cartoes: [
    { id: "c", ramo: "centro", tipo: "centro", x: 1600, y: 1100, titulo: "Nova Aurora",
      texto: ["Um local com uma concentração grande de magia antiga.", "Até os mais fracos sentem que ali não era uma vila normal."] },

    // O passado
    { id: "passado", ramo: "passado", tipo: "hub", x: 1150, y: 760, titulo: "O passado" },
    { id: "aurora", ramo: "passado", x: 760, y: 560, titulo: "Aurora",
      texto: ["Antigamente, Aurora era uma cidade renomada, grande e populosa."] },
    { id: "cornelia", ramo: "passado", x: 360, y: 760, titulo: "Cornélia",
      texto: ["Assim que Cornélia pisou nas terras de Aurora, a cidade sumiu."] },
    { id: "cornelia_jogo", ramo: "passado", tipo: "nota", x: 300, y: 420, titulo: "No jogo",
      texto: ["Quem derrota Cornélia usando o Tridente Abissal tem 10% de chance de ganhar uma Escama de Leviatã."] },
    { id: "sumico", ramo: "passado", x: 430, y: 1120, titulo: "O sumiço",
      texto: ["A cidade continuou no mesmo lugar, mas seus habitantes desapareceram, deixando qualquer coisa para trás."] },
    { id: "armas_deixadas", ramo: "passado", x: 840, y: 1240, titulo: "Armas deixadas",
      texto: ["Armas poderosas ficaram para trás, dentro das casas."] },

    // O presente
    { id: "presente", ramo: "presente", tipo: "hub", x: 2050, y: 760, titulo: "O presente" },
    { id: "deus", ramo: "presente", x: 2450, y: 380, titulo: "Deus",
      texto: ["Mandou Summer para ressuscitar Aurora."] },
    { id: "summer", ramo: "presente", x: 2500, y: 720, titulo: "Summer",
      texto: ["Uma líder impressionante, enviada por Deus para ressuscitar essa cidade tão poderosa."] },
    { id: "habitantes", ramo: "presente", x: 2900, y: 1000, titulo: "Os novos habitantes",
      texto: ["Vieram junto com Summer.", "Desconhecem a origem de quem os trouxe, mas sabem que ele é poderoso."] },

    // Personagens
    { id: "personagens", ramo: "personagens", tipo: "hub", x: 2000, y: 1450, titulo: "Personagens" },
    { id: "wosm", ramo: "personagens", x: 2450, y: 1450, titulo: "Wosm",
      texto: ["Monge da arte Ca'ahp-Oei'rah, com 28 anos."] },
    { id: "wosm_origem", ramo: "personagens", tipo: "nota", x: 2950, y: 1320, titulo: "Origem",
      texto: ["Filho de Morth, um artífice, e de uma professora que ensinava aos pequenos as coisas básicas do mundo.", "Trabalhou com o pai desde cedo e aprendeu um bocado de tudo para sobreviver."] },
    { id: "wosm_caminho", ramo: "personagens", tipo: "nota", x: 3000, y: 1680, titulo: "O caminho",
      texto: ["Um grupo de artistas marciais passou pela vila. Apaixonado pela luta com chutes e golpes rápidos, Wosm se despediu dos pais e seguiu com eles para a base nas montanhas."] },
    { id: "wosm_hoje", ramo: "personagens", tipo: "nota", x: 2850, y: 2020, titulo: "Hoje",
      texto: ["Vaga pelo mundo para fazer sua própria montanha-lar, onde fará base para ensinar seus discípulos."] },
    { id: "wosm_hab", ramo: "personagens", tipo: "nota", x: 2400, y: 1880, titulo: "Habilidades",
      lista: ["A Arte Reativa", "Ginga", "Meia Lua", "Fervor da Roda"] },
    { id: "cores", ramo: "personagens", tipo: "arma", arma: "cores_do_monge", x: 2350, y: 2200 },
    { id: "oldcat", ramo: "personagens", x: 1750, y: 1800, titulo: "OldCat",
      texto: ["Ferreiro arcano."] },
    { id: "fenna", ramo: "personagens", tipo: "nota", x: 1400, y: 2060, titulo: "Fenna",
      texto: ["Falecida esposa de OldCat. A runa do martelo leva o nome dela: a Lágrima de Fenna."] },
    { id: "martelo", ramo: "personagens", tipo: "arma", arma: "martelo_oldcat", x: 1900, y: 2200 },

    // Arsenal
    { id: "arsenal", ramo: "arsenal", tipo: "hub", x: 1150, y: 1500, titulo: "Arsenal",
      texto: ["As armas do mod Schifta's Swords. Clique numa arma para abrir a wiki."] },
    { id: "a_lily", ramo: "arsenal", tipo: "arma", arma: "black_lily", x: 300, y: 1560 },
    { id: "a_tridente", ramo: "arsenal", tipo: "arma", arma: "tridente_abissal", x: 560, y: 1560 },
    { id: "a_foice", ramo: "arsenal", tipo: "arma", arma: "foice_ancestral", x: 300, y: 1880 },
    { id: "a_katana", ramo: "arsenal", tipo: "arma", arma: "katana_nichirin", x: 560, y: 1880 },
    { id: "a_cajado", ramo: "arsenal", tipo: "arma", arma: "cajado_sangue", x: 820, y: 1880 },
    { id: "a_arco", ramo: "arsenal", tipo: "arma", arma: "arco_lua", x: 1080, y: 1880 }
  ],
  ligacoes: [
    ["c", "passado"], ["passado", "aurora"], ["aurora", "cornelia"], ["cornelia", "cornelia_jogo"],
    ["cornelia", "sumico"], ["sumico", "armas_deixadas"],
    ["c", "presente"], ["presente", "deus"], ["deus", "summer"], ["presente", "summer"], ["summer", "habitantes"],
    ["c", "personagens"], ["personagens", "wosm"], ["wosm", "wosm_origem"], ["wosm", "wosm_caminho"],
    ["wosm", "wosm_hoje"], ["wosm", "wosm_hab"], ["wosm", "cores"],
    ["personagens", "oldcat"], ["oldcat", "fenna"], ["oldcat", "martelo"],
    ["c", "arsenal"], ["arsenal", "a_lily"], ["arsenal", "a_tridente"], ["arsenal", "a_foice"],
    ["arsenal", "a_katana"], ["arsenal", "a_cajado"], ["arsenal", "a_arco"]
  ]
};
