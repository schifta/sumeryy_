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
    dono: "Schifta", id: "black_lily", nome: "Black Lily, Réquiem da Alma Vinculada", tipo: "Rapieira", cor: "#a77bff",
    img: "assets/img/armas/black_lily.png", simbolo: "✦",
    lore: [
      "Schifta, o bardo, teve de tocar uma música alegre para os assassinos de sua família para sobreviver.",
      "Depois de ser resgatado por uma patrulha do rei de seu reino, ficou tão triste que suas músicas viraram sofrimento. Para se vingar dos assassinos, tocou a pior e mais dolorosa música por horas, amaldiçoando todos eles.",
      "Mas isso veio com um custo: as maldições deixaram Schifta sem felicidade e vincularam sua alma à Black Lily, uma rapieira que dá a habilidade de ultra velocidade e tem uma lâmina tão afiada que penetra armadura."
    ],
    descricao: "Envolta na capa, a lâmina é negra e espera. Quando a faixa cai, a White Lily, o Réquiem Desvelado, mostra a forma pura: branca, brilhante e com pétalas em volta do fio. Quem a empunha troca a proteção da armadura pela chance de nunca ser tocado.",
    resumo: "Rapieira rápida que fica enrolada numa capa. As habilidades só aparecem quando a capa sai e ela vira a White Lily.",
    habilidades: [
      { nome: "Com a capa (Black Lily)", desc: "Metade do dano é físico e metade é mágico. Nenhuma habilidade da Lily funciona enquanto ela está enrolada." },
      { nome: "Tirar e pôr a capa", desc: "Botão direito tira a faixa devagar e revela a White Lily. Para enrolar de volta: capa na mão direita, White Lily na esquerda e botão direito." },
      { nome: "Corte Absoluto (White Lily)", desc: "Cada golpe causa de 20% a 55% do dano a mais como dano verdadeiro, que ignora armadura e derruba escudos." },
      { nome: "Sangramento (White Lily)", desc: "O alvo perde 10% do dano da espada por segundo, durante 3 segundos." },
      { nome: "Florescer Fatal (White Lily)", desc: "Botão direito: teleporta entre os inimigos numa área de 10 blocos (35% do dano em cada corte) e fecha com uma tempestade de cortes de 80% do dano. Recarga de 60 s." },
      { nome: "Depois do Florescer", desc: "Por 10 segundos você fica invisível e com 90% de chance de esquiva, mas sem os efeitos da armadura. Cada golpe aumenta a velocidade de ataque, até +1,5." }
    ],
    numeros: [
      ["Dano", "5,25", "10,5"],
      ["Velocidade de ataque", "1,8", "2,6"],
      ["Dano verdadeiro extra", "20%", "55%"],
      ["Teleportes do Florescer Fatal", "7", "11"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Cornélia", id: "tridente_abissal", nome: "Tridente Abissal, Domínio do Leviatã", tipo: "Tridente", cor: "#3fc7e8",
    img: "assets/img/armas/tridente_abissal.png", simbolo: "♆",
    lore: [
      "Cornélia controlava o Leviatã com este tridente.",
      "Ele guarda magias de água e o controle dos animais marinhos."
    ],
    descricao: "Diamante, ouro gasto pelo mar e uma gema que pulsa presa por garras douradas. Na base, uma cabeça de leviatã morde o cabo. Uma fita de água sobe em espiral até as pontas, onde um pequeno leviatã de água nada em círculos, como se obedecesse à arma.",
    resumo: "Tridente de diamante cercado por gotas de água animadas, que solta mini leviatãs.",
    habilidades: [
      { nome: "Mordida Abissal (passiva)", desc: "Cada golpe corpo a corpo aumenta o dano em 5%, acumulando até 5 vezes, e deixa o alvo encharcado e lento." },
      { nome: "Leviatãs (ativa)", desc: "Tem 5 cargas em vez de recarga: cada aperto do botão solta um mini leviatã na direção do inimigo. Ao acertar, ele morde, causa dano em área e aumenta sua velocidade de ataque. Cada carga volta em 5 segundos." }
    ],
    numeros: [
      ["Dano", "8", "14,5"],
      ["Velocidade de ataque", "1,3", "1,6"],
      ["Mordida do leviatã", "3,2", "6,4"],
      ["Dano em área do leviatã", "1,6", "4"]
    ],
    evolucao: "Evolui com Escamas de Leviatã. Elas têm 10% de chance de cair quando alguém mata a Cornélia usando o tridente (não precisa dar o último golpe)."
  },
  {
    dono: "Gabriel", id: "foice_ancestral", nome: "Foice Ancestral, Colheita da Guerra", tipo: "Foice", cor: "#5fd38a",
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
    dono: "Kaleu", id: "cajado_sangue", nome: "Cajado de Sangue, Herança Escarlate", tipo: "Cajado / Foice", cor: "#c42a2a",
    img: "assets/img/armas/cajado_sangue.png", simbolo: "♦",
    lore: ["Herança de uma linhagem que bebe a própria vida. O maior tesouro da família de Kaleu, uma espécie de orbe parasita de sangue, entrou no olho dele. Na fuga, dentro do velho barco, o sangue subiu do olho, endureceu e virou o cajado."],
    descricao: "Uma arma que não se decide, e é por isso que é perigosa. Como cajado, alimenta a magia de sangue e enche a reserva de mana. Num piscar a pedra se liquefaz e vira foice, e aí cada golpe devolve um pouco de vida a quem a empunha.",
    resumo: "Uma arma com duas formas: cajado, para a magia de sangue, e foice, para lutar de perto.",
    habilidades: [
      { nome: "Herança de Sangue", desc: "Segurando o cajado, magias de sangue do Iron's Spells causam o dobro do dano. As de outras escolas não ferem ninguém." },
      { nome: "Forma Cajado", desc: "Aumenta o poder de magia de sangue, o poder mágico e a mana máxima, e reduz a recarga das magias." },
      { nome: "Forma Foice", desc: "Forma de combate: parte do dano dos golpes volta como vida." },
      { nome: "Remodelar", desc: "Agachar + botão direito troca entre as duas formas (na Foice basta o botão direito)." }
    ],
    numeros: [
      ["Dano (cajado)", "7", "14"],
      ["Dano (foice)", "18", "36"],
      ["Poder de magia de sangue", "+15%", "+30%"],
      ["Mana máxima", "+100", "+200"],
      ["Roubo de vida (foice)", "4%", "8%"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Suetam", id: "arco_lua", nome: "Arco da Lua, Arauto das Fases", tipo: "Arco", cor: "#b9b4ff",
    img: "assets/img/arco_lua.png", simbolo: "☽",
    lore: [
      "Suetam sobe o monte toda noite para ver, na lua, a amiga que perdeu. Uma noite ela caiu de lá, trazendo um arco.",
      "Para devolvê-la ao céu, ele puxou a corda e atirou na lua. Ela voltou para o seu lugar, e o poder ficou com ele."
    ],
    descricao: "Fino como um raio de luar, com uma lua crescente e estrelas presas na ponta. O Arco da Lua muda com o céu: na lua cheia as flechas pesam mais, na lua nova atravessam o que estiver no caminho. A Constelação marca os inimigos como estrelas num mapa e depois apaga todas de uma vez.",
    resumo: "Arco fino e longo, com uma lua crescente e estrelas na ponta. Muda de efeito com a fase da lua.",
    habilidades: [
      { nome: "Fases da lua", desc: "Na lua cheia as flechas causam 30% a mais de dano. Na lua nova cada flecha atravessa 2 inimigos." },
      { nome: "Constelação (ativa)", desc: "Marca até 5 inimigos num raio de 20 blocos e depois detona as marcas, causando dano em área." },
      { nome: "Espelhos", desc: "Se só houver um alvo, espelhos aparecem em volta dele e disparam feixes de luz por 4 segundos." }
    ],
    numeros: [
      ["Recarga da Constelação", "18 s", "12 s"],
      ["Dano de cada marca", "4", "8"],
      ["Dano da detonação", "11", "22"],
      ["Dano por feixe dos espelhos", "2,5", "5"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    id: "martelo_oldcat", nome: "Coração Estelar, Martelo de OldCat", tipo: "Martelo", cor: "#ffb347",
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
      { nome: "Forja Estelar", desc: "Um combo de 4 marteladas. Na terceira, o martelo é arremessado no alvo e volta para a mão. Na quarta, cai um raio." },
      { nome: "Golpe no ar", desc: "Se o golpe não acerta ninguém, mas há um inimigo na mira a até 10 blocos, o martelo voa nele." },
      { nome: "Queda da Estrela (ativa)", desc: "Um martelo espectral aparece girando e solta 6 raios em volta." },
      { nome: "Lágrima de Fenna", desc: "Com 20% de vida ou menos, a runa desperta e os raios ficam violeta, curando você." }
    ],
    numeros: [
      ["Dano", "12", "24"],
      ["Velocidade de ataque", "0,9", "1,12"],
      ["Recarga da Queda da Estrela", "25 s", "17 s"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    id: "cores_do_monge", nome: "As Cores de um Monge, Punhos da Serenidade", tipo: "Punhos", cor: "#f2c94c",
    img: "assets/img/armas/cores_do_monge.png", simbolo: "☯",
    dono: "Wosm",
    lore: [
      "Duas faixas, uma azul e outra amarela: as cores concedidas a Wosm pelo seu mestre, como a representação do seu espírito. A amarela fica na mão direita e a azul na esquerda, porque as mãos são as suas armas.",
      "Sua vida sempre foi movimentada. Seu pai, Morth, era um artífice, e sua mãe, professora, ensinava aos pequenos as coisas básicas do mundo, assim como ensinou o filho. O pai, mesmo um pouco distante em personalidade, sempre esteve presente: as memórias dele são calorosas, protetoras e de confiança. Não muito velho, Wosm começou a trabalhar com Morth e aprendeu um bocado de tudo o que precisava para sobreviver.",
      "Um dia, um grupo de artistas marciais passou pela vila e se assentou por um tempo. Wosm se apaixonou pela luta com chutes e golpes rápidos, tentou aprender sozinho enquanto observava, e logo quis dedicar a vida a essa arte de defesa pessoal. Despediu-se dos pais e seguiu com o grupo, que voltava para sua base nas montanhas.",
      "Anos se passaram, e Wosm se tornou oficialmente monge da arte da Ca'ahp-Oei'rah. Agora, com 28 anos, vaga pelo mundo para fazer sua própria montanha-lar, onde fará base para ensinar seus discípulos."
    ],
    descricao: "Duas faixas enroladas nas mãos, uma amarela e uma azul. Não têm fio nem peso, mas nas mãos certas viram a arma mais paciente que existe: seis golpes calmos em sequência e, quando a paciência acaba, uma chuva de socos tão rápida que parece ter seis braços.",
    resumo: "Luta com as mãos, num estilo calmo e paciente.",
    habilidades: [
      { nome: "Combo de 6 golpes", desc: "Os ataques seguem uma sequência de seis golpes de mão, num ritmo calmo e preciso." },
      { nome: "Barragem (botão direito)", desc: "Uma chuva de socos com seis braços fantasmas translúcidos e uma rajada de vento em volta. Enquanto ela dura, você recebe 70% menos dano." },
      { nome: "Meia Lua", desc: "O fim da Barragem: um golpe forte que empurra o alvo para o lado e o deixa tonto e lento." },
      { nome: "Fervor da Roda", desc: "Golpes seguidos e pacientes aumentam a força da Barragem e da Meia Lua, até 1,3 vez. Zera depois de 4 segundos sem acertar." }
    ],
    numeros: [
      ["Dano", "8,5", "17"],
      ["Velocidade de ataque", "2,2", "2,6"],
      ["Recarga da barragem", "18 s", "14 s"]
    ],
    evolucao: "Níveis 1 a 5."
  },
  {
    dono: "VCP", id: "espada_vcp", nome: "Coração de Magma e Baluarte Inabalável, Obra-Prima do Pai", tipo: "Espada e escudo", cor: "#ff6a2a",
    img: "assets/img/armas/espada_vcp.png", simbolo: "🗡",
    descricao: "A obra-prima do pai do VCP: uma espada pesada rachada por dentro, onde o magma dorme, e um escudo que aguenta tudo.",
    lore: ["A obra-prima do pai: um metal desconhecido, comprado de um mercador viajante. Estranhamente afiada, nunca perde o fio."],
    resumo: "Espada pesada com escudo que nunca quebra. Sem o escudo ela fica mais rápida; com ele, abre uma cratera de magma.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Biruta", id: "ultima_ruina", nome: "Última Ruína, Lâmina da Bênção Restante", tipo: "Espada", cor: "#9b5cff",
    img: "assets/img/armas/ultima_ruina.png", simbolo: "✠",
    descricao: "A cicatriz dourada de uma espada profanada.",
    lore: ["Foi uma espada abençoada, feita para enfrentar criaturas das trevas. A energia do espírito estilhaçou sua luz e corrompeu o metal."],
    resumo: "Espada corrompida que avança como um vulto, lê o combate em runas e desperta quando o dono está quase caindo.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "C4RN3S", id: "atlas_polvora", nome: "Atlas de Pólvora, Bússola do Horizonte", tipo: "Pistolas / Rifle / Lançador", cor: "#ffb13a",
    img: "assets/img/armas/atlas_polvora.png", simbolo: "✹",
    descricao: "Uma só arma que se monta em três formas: Gêmeas, Horizonte e Farol.",
    lore: ["Feita para quem quer conhecer cada canto do mundo. Atlas é o nome do cientista que criou o C4RN3S, e a arma leva o nome dele."],
    resumo: "Arma de fogo com três formas: duas pistolas, um rifle de longa distância e um lançador explosivo que revela inimigos e minérios.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Luminus", id: "machado_corvina", nome: "Machado da Alma Corvina, Arauto do Eclipse", tipo: "Machado / foice", cor: "#4fa8ff",
    img: "assets/img/armas/machado_corvina.png", simbolo: "🪶",
    descricao: "Penas negras, energia azul e uma cabeça de corvo de asas abertas que acende os olhos conforme desperta.",
    lore: ["Tomado de uma criatura colossal nas ruínas de Aurora e transformado pelo espírito de corvo astral que vive em Luminus."],
    resumo: "Golpes trazem um corvo que voa na cara do alvo; plana segurando o machado; segurar o botão direito ergue um escudo de corvos e solta um enxame em cone.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Xynolote", id: "sais_glacier", nome: "Sais de Glacier", tipo: "Sais / katana", cor: "#b58cff",
    img: "assets/img/armas/sais_glacier.png", simbolo: "❄",
    descricao: "Sais pequenas, como kunais, que voltam sozinhas para a mão certa.",
    lore: ["Uma coisa viva não dá sem receber. Na estrada de Glacier, Xynolote foi cercado por lobos no meio da nevasca. Os cristais que ele carrega no corpo rasgaram os seus braços e viraram as sais."],
    resumo: "Meditando, as duas se juntam numa katana por 30 s. A Troca Equivalente rouba vida no primeiro golpe, mas a dívida é cobrada depois.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Berreta", id: "risada_final", nome: "Risada Final, Presas do Sorriso Costurado", tipo: "Adagas gêmeas", cor: "#e85aa8",
    img: "assets/img/armas/risada_final.png", simbolo: "🗡",
    descricao: "Lâminas curvas e finas, com ranhuras para guardar veneno, presas a correntes.",
    lore: ["O VCP forjou as duas adagas. De madrugada, estudando, Berreta pôs veneno nelas, e o veneno virou algo pior.", "Quem não sabe disso diz que foram banhadas em toxinas extraídas nas ruínas de Undercity."],
    resumo: "Arremessa as adagas nas correntes e gira tudo em volta; os ataques envenenam.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Gusta", id: "grimorio_gusta", nome: "Grimório Vivo do Pacto", tipo: "Grimório", cor: "#4f7dff",
    img: "assets/img/armas/grimorio_gusta.png", simbolo: "👁",
    descricao: "O caderno de rituais de Gusta, que escureceu, rachou e agora pulsa. Tem um olho na capa e uma vela azul na lombada.",
    lore: ["Era só o velho caderno de rituais de Gusta. Na noite do pacto, a energia da entidade tomou conta dele: o couro escureceu, rachou e começou a pulsar."],
    resumo: "Magias da escola Pacto na roda do Iron's Spells, liberadas pelo nível do livro. Toda ajuda do outro lado vira dívida.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Pietro", id: "grimorio_dois_ceus", nome: "Grimório dos Dois Céus", tipo: "Grimório", cor: "#f2c94c",
    img: "assets/img/armas/grimorio_dois_ceus.png", simbolo: "☀",
    descricao: "Um grimório com dois modos: Sol e Lua.",
    lore: ["\"O Sol concede sua luz, e a Lua a guarda para aqueles que caminham na escuridão.\" (Antiga Escritura de Solaria)", "Os pais de Pietro lhe entregaram o livro adormecido, na oficina da família. Ele só acordou durante um eclipse, num templo em ruínas de Aurora."],
    resumo: "Magias que mudam conforme o céu escolhido.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Capy", id: "capy_alquimia", nome: "Bracelete e Bolsa Alquímica do Capy", tipo: "Bracelete + bolsa de tanques", cor: "#7ad36b",
    img: "assets/img/armas/capy_bracelete.png", simbolo: "⚗",
    descricao: "Um bracelete com líquido da cor do tanque escolhido e uma bolsa de frascos nas costas.",
    lore: ["O kit nasceu no dia em que a máscara de alquimista do Capy explodiu."],
    resumo: "Respira as próprias poções como buff, envenena a lâmina e faz chover poções numa área: as boas nos aliados, as ruins nos outros.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Lumen", id: "nanobos", nome: "NanoBo's", tipo: "Bracelete de nanotecnologia", cor: "#5fd3ff",
    img: "assets/img/armas/nanobos.png", simbolo: "⚙",
    descricao: "Um bracelete de outra realidade, onde essa arma já foi inventada. Os nanobots montam escudo, chave, pistão e bloco.",
    lore: ["Uma arma de outra realidade, remendada com o que havia à mão: metade dos nanobots ficou do outro lado."],
    resumo: "Combo defensivo que troca de forma (e às vezes emperra). Com energia cheia vira um mecha grande por 60 s.",
    habilidades: [], numeros: [], evolucao: "Níveis 1 a 5."
  },
  {
    dono: "Aurel Veyr", id: "vesper", nome: "Vesper, a Lâmina do Último Limiar", tipo: "Foice de duas formas", cor: "#b9a3e8",
    img: "assets/img/armas/vesper.png", simbolo: "⚘",
    descricao: "Uma foice de lâmina violeta, com espinhos e flores pálidas subindo pelo cabo.",
    lore: [
      "Para Aurel, a carta XIII não é crueldade nem destruição: ela representa as mudanças inevitáveis. Quando A Vigília, a sua rapieira, quebrou, a Vesper nasceu dela."
    ],
    resumo: "Foice com duas formas: uma rápida, contra um inimigo só, e outra larga e pesada, contra grupos.",
    habilidades: [
      { nome: "Forma I, O Silêncio", desc: "Estocadas rápidas, melhor contra um alvo só." },
      { nome: "Forma II, O Último Limiar", desc: "Golpes largos e pesados, melhor contra grupos. Abre no nível 5, com um corte em volta." },
      { nome: "Flor do Último Adeus (passiva)", desc: "Golpes seguidos no mesmo alvo abrem nele uma flor branca que causa dano mágico." },
      { nome: "Toque do Crepúsculo", desc: "Uma estocada longa que atravessa todos na linha e mostra o contorno de quem foi ferido." },
      { nome: "Véu Pálido", desc: "Por alguns segundos você leva menos dano mágico. Ao usar, desfaz um efeito negativo." }
    ],
    numeros: [], evolucao: "Níveis 1 a 5. Ainda em teste: chega ao servidor numa próxima atualização."
  },
  {
    dono: "Slime San", id: "grimorio_slime", nome: "Grimório do Saber Entre Mundos", tipo: "Grimório", cor: "#38c7ff",
    img: "assets/img/armas/grimorio_slime.png", simbolo: "📖",
    descricao: "O livro de um professor, com o rosto de slime espiando por cima das páginas.",
    lore: [
      "Quando Slime perdeu o conhecimento de séculos, Deus guardou o que restava dele neste livro. As páginas começam apagadas e voltam a se escrever conforme ele encontra as coisas do mundo. Só ele consegue abrir."
    ],
    resumo: "Livro de magias do professor: ajuda o grupo com aulas e protege contra o que já foi estudado.",
    habilidades: [
      { nome: "Magia Pressurizada", desc: "Botão esquerdo: seis blocos de slime atiram na mira." },
      { nome: "Escudo de blocos", desc: "Agachado com os seis blocos ativos, leva menos dano vindo da frente. Gasta mana." },
      { nome: "Lição Aprendida (passiva)", desc: "Menos dano dos monstros que já estão escritos no livro. Estudar também é proteção." },
      { nome: "Aula", desc: "Antes da luta, deixa os magos com menos gasto e recarga, os guerreiros com golpes mais rápidos e todos com uma Casca de Gel." }
    ],
    numeros: [], evolucao: "Níveis 1 a 5. Ainda em teste: chega ao servidor numa próxima atualização."
  },
  {
    dono: "Samanta", id: "relicario_verdejante", nome: "Relicário Verdejante, Cajado da Generosidade", tipo: "Cajado de cura", cor: "#8fe0a0",
    img: "assets/img/armas/relicario_verdejante.png", simbolo: "❀",
    descricao: "Um cajado com uma pequena estufa de vidro na ponta. Dentro do vidro cabe um jardim inteiro, e ele floresce mais quando é dividido.",
    lore: [
      "Samanta tinha uma única flor, e a usou para curar um desconhecido. Na estufa morta nasceu um broto, e o broto virou o cajado."
    ],
    resumo: "Cajado de cura: pétalas que voam em volta dos aliados, vinhas que prendem e um jardim que levanta quem caiu.",
    habilidades: [
      { nome: "Pétala Generosa (botão direito)", desc: "Uma pétala voa em volta do aliado na mira, ou de você, e cura enquanto voa." },
      { nome: "Vinhas da Redoma", desc: "Prendem os inimigos de uma área e causam dano. Bosses só levam o dano." },
      { nome: "Jardim da Generosidade", desc: "Só abre com a mana cheia e gasta toda ela. Samanta se prende ao chão, e o jardim cura os aliados em volta e levanta quem cair." }
    ],
    numeros: [], evolucao: "Níveis 1 a 5. Ainda em teste: chega ao servidor numa próxima atualização."
  },
  {
    dono: "Bibi Altruísta", id: "kaede_no_omoi", nome: "Kaede no Omoi, Os Sentimentos de Kaede", tipo: "Katana", cor: "#ff9ec4",
    img: "assets/img/armas/kaede_no_omoi.png", simbolo: "🌸",
    descricao: "Uma katana de lâmina rosada, coberta de flores, com cabo de madeira viva.",
    lore: [
      "\"Uma semente não conhece a árvore que se tornará, assim como uma árvore não conhece a lâmina que dela nascerá.\"",
      "A lâmina é feita dos minerais que a árvore Flora absorveu da terra de Nova Aurora, e o cabo é da madeira que ela ofereceu. Não guarda a alma de Kaede: é uma homenagem ao amor e aos ensinamentos que ela deixou."
    ],
    resumo: "A katana grande do Bibi, usada na mão direita junto com a Tsugikage.",
    habilidades: [
      { nome: "Serenidade do Florescer (botão direito)", desc: "No instante exato, anula o golpe inteiro e fortalece o próximo. Segurando, reduz o dano recebido." },
      { nome: "Jardim das Mil Lâminas", desc: "A lâmina se desfaz em pétalas que giram em volta do Bibi e cortam quem chega perto." },
      { nome: "Tríade do Florescer", desc: "Precisa das duas espadas. Três golpes: um quebra a armadura, um faz sangrar e o último devolve vida." }
    ],
    numeros: [], evolucao: "Níveis 1 a 5. Ainda em teste: chega ao servidor numa próxima atualização."
  },
  {
    dono: "Bibi Altruísta", id: "tsugikage", nome: "Tsugikage, Sombra do Legado", tipo: "Wakizashi", cor: "#7f8ab8",
    img: "assets/img/armas/tsugikage.png", simbolo: "⚔",
    descricao: "Uma lâmina curta e escura, segurada para trás na mão esquerda.",
    lore: [
      "\"Uma espada não se torna importante por causa de quem a empunhou antes. Ela se torna importante pelas decisões daquele que a carrega.\"",
      "Foi confiada a Bibi por Miyamoto Musashi, seu mestre, quando chegou a hora de partir para resgatar Kaede. Foi Bibi quem lhe deu o nome."
    ],
    resumo: "A lâmina curta do Bibi, par da Kaede no Omoi.",
    habilidades: [
      { nome: "Serenidade do Florescer (botão direito)", desc: "O mesmo parry da Kaede no Omoi." },
      { nome: "Corte do Legado", desc: "Avança sobre o inimigo e o prende numa série de cortes que se fecha no fim. Bosses só levam o dano." }
    ],
    numeros: [], evolucao: "Níveis 1 a 5. Ainda em teste: chega ao servidor numa próxima atualização."
  },
  {
    dono: "Arquimago", id: "orbes_destino", nome: "Orbes do Destino", tipo: "Colar com três orbes", cor: "#6fd0ff",
    img: "assets/img/armas/orbes_destino.png", simbolo: "✺",
    descricao: "Um colar de metal negro que guarda três orbes: Algor, o gelo; Fulgor, o raio; e Ardor, o fogo. Na mão, elas se erguem e giram em volta do Arquimago.",
    lore: [
      "Num vale de Nova Aurora, o Arquimago encontrou o gelo, o raio e o fogo brigando por território. Com muita magia, selou os três no colar que levava no pescoço."
    ],
    resumo: "Misture as três orbes para criar fórmulas de gelo, raio e fogo. Só ataque: não cura nem protege.",
    habilidades: [
      { nome: "As três orbes", desc: "Escolha a ordem de Algor, Fulgor e Ardor e conjure: cada mistura é uma fórmula diferente." },
      { nome: "Fórmulas prontas", desc: "Ao subir de nível, algumas fórmulas podem ser usadas direto, sem misturar." },
      { nome: "Um só dono", desc: "As orbes só obedecem ao Arquimago. Se o colar sair do pescoço, elas se apagam até voltar para ele." }
    ],
    numeros: [], evolucao: "Níveis 1 a 5. Ainda em teste: chega ao servidor numa próxima atualização."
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
      { ficha: "deus", nome: "Deus", cor: "ouro", sub: "O criador", linhas: ["Amor, bondade e paciência. O senso de humor é outra história."] },
      { ficha: "summer", nome: "Summer", cor: "amarelo", sub: "A líder", linhas: ["Enviada por Deus para ressuscitar Aurora."] },
      { ficha: "cornelia", nome: "Cornélia", cor: "vermelho", sub: "???", linhas: ["Quando pisou em Aurora, os habitantes sumiram."] },
      { ficha: "luminus", nome: "Luminus", cor: "azul", sub: "Caçador de relíquias", linhas: ["Perdeu as memórias e acordou num barco a caminho de Aurora."] },
      { ficha: "slime_san", nome: "Slime San", cor: "verde", sub: "F. Arcano", img: "assets/img/personagens/slime_san.png", linhas: ["Antigo Rei do Conhecimento, hoje professor de Nova Aurora."] },
      { ficha: "berreta", nome: "Berreta", cor: "rosa", sub: "O Sorriso Costurado", linhas: ["Morto-vivo da Horda que mata pela reação."] },
      { ficha: "schifta", nome: "Schifta", cor: "roxo", sub: "O bardo",
        linhas: ["Sua alma está vinculada à Black Lily."] },
      { ficha: "suetam", nome: "Suetam", cor: "azul", sub: "suetam7w7", img: "assets/img/personagens/suetam.png", linhas: ["O homem fadado a morrer todos os dias para continuar vivendo."] },
      { ficha: "c4rn3s", nome: "C4RN3S", cor: "laranja", sub: "Constructo explorador", img: "assets/img/personagens/c4rn3s.png",
        linhas: ["Não sei se sou humano. Mas sei que quero conhecer este mundo."] },
      { ficha: "biruta", nome: "Biruta", cor: "amarelo", sub: "Mercador das Ruínas", img: "assets/img/personagens/biruta.png",
        linhas: ["Um homem feliz, até libertar o que não devia. Hoje carrega a corrupção num corpo de pato."] },
      { ficha: "kaleu", nome: "Kaleu", cor: "vermelho", sub: "0_foco", img: "assets/img/personagens/0_foco.png",
        linhas: ["De linhagem vampírica, fugiu do reino levando um orbe de sangue no olho."] },
      { ficha: "aurel_veyr", nome: "Aurel Veyr", cor: "roxo", sub: "O Cavalheiro do Último Limiar",
        linhas: ["Feiticeiro ligado ao Arcano XIII que atravessou um ritual para este mundo."] },
      { ficha: "draco", nome: "Drago", cor: "azul", sub: "Dragão do mar abissal", img: "assets/img/personagens/draco.png",
        linhas: ["Veio do reino de Drakomar, apaixonado pela cozinha dos humanos."] },
      { ficha: "gabriel", nome: "Gabriel", cor: "laranja", sub: "Anão fazendeiro (diz ele)", img: "assets/img/personagens/gabriel.png",
        linhas: ["Filho de um guerreiro anão. Carrega a foice de guerra do pai."] },
      { ficha: "vcp", nome: "VCP", cor: "vermelho", sub: "Ferreiro de fogo", img: "assets/img/personagens/vcp.png",
        linhas: ["Ferreiro da capital. Forjou as armas de uma revolução."] },
      { ficha: "xynolote", nome: "Xynolote", cor: "roxo", sub: "Meio axolote, alquimista", linhas: ["Leva Noelle, sua amada, num jarro."] },
      { ficha: "gusta", nome: "Gusta", cor: "azul", sub: "Tiefling, bruxo ritualístico", linhas: ["Algo respondeu do outro lado do véu."] },
      { ficha: "capy", nome: "Capy", cor: "verde", sub: "Capivara alquimista", linhas: ["Respira as próprias poções. A história dele ainda não foi escrita."] },
      { ficha: "pietro", nome: "Pietro", cor: "amarelo", sub: "Taumaturgo de Solaria", linhas: ["Ganhou dos pais um livro que só acordou num eclipse."] },
      { ficha: "lumen", nome: "Lumen", cor: "azul", sub: "Engenheiro", linhas: ["Veio de outra realidade."] },
      { ficha: "samanta", nome: "Samanta", cor: "verde", sub: "Botanista", img: "assets/img/armas/relicario_verdejante.png", linhas: ["Atravessou mundos para ajudar Nova Aurora."] },
      { ficha: "bibi", nome: "Bibi Altruísta", cor: "rosa", sub: "O Samurai das Flores", img: "assets/img/armas/kaede_no_omoi.png", linhas: ["Aprendeu a lutar porque amava."] },
      { ficha: "arquimago", nome: "Arquimago", cor: "azul", sub: "O portador das três orbes", img: "assets/img/armas/orbes_destino.png", linhas: ["Carrega no pescoço o gelo, o raio e o fogo."] },
      { ficha: "wosm", nome: "Wosm", cor: "amarelo", sub: "Monge", img: "assets/img/armas/cores_do_monge.png",
        linhas: ["Monge da Ca'ahp-Oei'rah, 28 anos."] },
      { ficha: "oldcat", nome: "OldCat", cor: "laranja", sub: "Ferreiro arcano", img: "assets/img/martelo_oldcat.png",
        linhas: ["Dono do martelo de mithril e coração de estrela."] },
      { ficha: "morth", nome: "Morth", cor: "laranja", sub: "Artífice", linhas: ["Pai de Wosm."] },
      { ficha: "fenna", nome: "Fenna", cor: "roxo", sub: "Falecida", linhas: ["Esposa de OldCat. Dá nome à runa do martelo."] }
    ],
    vazias: 1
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
    vazias: 1
  },
  {
    id: "bancadas", titulo: "Bancadas", tipo: "bancadas", largura: "cheia"
  }
];

// ---------------------------------------------------------------------
//  FICHAS DOS PERSONAGENS (abrem ao clicar na carta do mapa grande)
//  Só o que o Schifter e os jogadores escreveram.
//  info: [rótulo, valor]. secoes: { titulo, paragrafos | lista }.
//  arma: id da lista ARMAS, se a arma estiver no mod.
// ---------------------------------------------------------------------
// Registros de Aurel Veyr (texto completo enviado pelo jogador)
const CAPITULOS_AUREL = [
  {
    titulo: "I — O Mundo de Onde Veio",
    paragrafos: [
      "Aurel nasceu em um mundo antigo, de cidades cercadas por muralhas, ruas estreitas iluminadas por lampiões, igrejas de pedra, universidades tradicionais e famílias que preservavam seus nomes havia gerações. Era um lugar de aparência gótica, no qual a magia era conhecida por estudiosos e círculos restritos, mas continuava cercada de dúvidas, medo e interpretações conflitantes.",
      "Nesse mundo, existiam ocultistas que dedicavam a vida ao estudo da alma, dos fenômenos espirituais, dos rituais e dos símbolos. Entre os estudiosos, havia quem acreditasse que os vinte e dois Arcanos Maiores não eram apenas cartas ou instrumentos de adivinhação, mas representações de princípios capazes de se manifestar na realidade.",
      "Essa interpretação nunca foi aceita por todos. Para alguns, era filosofia; para outros, superstição. Aurel cresceu ouvindo essas discussões e aprendeu cedo que, no estudo do oculto, uma resposta quase sempre abria outras perguntas."
    ]
  },
  {
    titulo: "II — A Família Veyr",
    paragrafos: [
      "A família Veyr não era uma das mais poderosas de sua região, tampouco possuía grande influência política. Era, porém, respeitada por sua dedicação à preservação de documentos, manuscritos, livros raros e objetos antigos. Durante gerações, seus membros trabalharam como arquivistas, restauradores e estudiosos.",
      "Aurel cresceu em uma mansão antiga, cercado por estantes, documentos e histórias de pessoas que já haviam desaparecido havia muito tempo. Recebeu uma educação rigorosa: estudou idiomas, história, filosofia, literatura, música, etiqueta e esgrima. Aprendeu a falar com cuidado, observar antes de agir e manter a compostura mesmo em situações desconfortáveis.",
      "Sua mãe tinha interesse particular por símbolos e tradições antigas. Foi ela quem lhe apresentou o Tarot, não como uma brincadeira ou simples método de previsão, mas como um conjunto de imagens carregadas de significados. Entre todas as cartas, havia uma que ela guardava com cuidado especial: a décima terceira.",
      "Aurel nunca compreendeu completamente por que aquela carta era tão importante para ela. Ainda assim, lembrava-se de sua imagem: o cavaleiro, o cavalo branco, a rosa e o sol ao fundo."
    ]
  },
  {
    titulo: "III — A Perda",
    paragrafos: [
      "Durante a juventude de Aurel, uma doença desconhecida atingiu sua família. Os médicos tentaram encontrar uma causa, buscaram tratamentos e consultaram especialistas, mas nada parecia deter o avanço da enfermidade. Primeiro, seu pai morreu. Pouco tempo depois, sua mãe também não resistiu.",
      "Antes de morrer, ela entregou a Aurel uma pequena caixa de madeira. Dentro estava a carta XIII, cuidadosamente preservada. Não deixou uma explicação definitiva, apenas pediu que ele não a descartasse e que, um dia, tentasse compreender o que aquela imagem significava.",
      "A perda não transformou Aurel em alguém cruel, nem fez com que passasse a desprezar a vida. O efeito foi outro: ele começou a questionar o que significa terminar, o que permanece depois que alguém parte e se existe alguma diferença entre aceitar a morte e simplesmente não compreendê-la.",
      "A partir daquele momento, o Arcano XIII deixou de ser apenas uma lembrança de sua mãe. Tornou-se uma pergunta que Aurel carregaria por muitos anos."
    ]
  },
  {
    titulo: "IV — O Círculo da Última Vigília",
    paragrafos: [
      "A busca por respostas levou Aurel a manuscritos incomuns, relatos de aparições e registros de rituais antigos. Foi assim que encontrou referências ao Círculo da Última Vigília, uma sociedade discreta formada por estudiosos de fenômenos espirituais e tradições ocultas.",
      "O Círculo não era uma ordem de heróis, nem uma instituição que oferecia respostas prontas. Seus integrantes discordavam entre si, escondiam informações e tratavam certos conhecimentos com extrema cautela. Aurel passou a frequentar seus encontros e encontrou ali um mentor chamado Elias, um estudioso experiente que se interessava especialmente pelos limites entre o mundo material e o espiritual.",
      "Elias percebeu o interesse de Aurel pela carta XIII e lhe apresentou uma interpretação diferente daquela que ele conhecia. Os Arcanos, explicou, poderiam ser entendidos como princípios de existência. A décima terceira carta não representava somente a morte física: falava também de encerramento, transformação e passagem entre estados.",
      "\"Não confunda compreender um princípio com possuir autoridade sobre ele. Há uma diferença entre conhecer o significado de uma porta e ser capaz de atravessá-la.\"",
      "Aurel guardou essa frase. Ela se tornou uma espécie de advertência que o acompanharia durante seus estudos."
    ]
  },
  {
    titulo: "V — A Primeira Manifestação",
    paragrafos: [
      "Anos depois, durante uma investigação em uma propriedade abandonada, Aurel encontrou sinais de uma presença espiritual presa ao local. Não parecia agir por vontade própria. Repetia os mesmos movimentos, como se estivesse presa a um instante que já havia terminado.",
      "Aurel não sabia se estava diante de uma alma, de um resíduo espiritual ou de algum fenômeno que ainda não compreendia. Seguindo os poucos ensinamentos que havia recebido, colocou a carta XIII no chão e permaneceu em silêncio.",
      "Uma pequena flor branca surgiu próxima à carta. A presença pareceu perder a força, e os movimentos repetitivos cessaram. Não houve explosão, combate ou demonstração grandiosa de poder. Apenas silêncio.",
      "Aurel não interpretou aquilo como se tivesse destruído a presença. A impressão que ficou foi a de que algo incompleto finalmente havia encontrado um encerramento. Pela primeira vez, ele sentiu que a carta talvez não fosse apenas um símbolo.",
      "Ainda assim, não sabia explicar o que havia acontecido. E, fiel aos ensinamentos de Elias, não confundiu uma experiência com domínio sobre o fenômeno."
    ]
  },
  {
    titulo: "VI — O Significado do Arcano XIII",
    paragrafos: [
      "Com o tempo, Aurel desenvolveu sua própria interpretação da carta. Não a via como um símbolo de crueldade ou destruição, mas como uma representação de mudanças inevitáveis.",
      "Encerramento: reconhecer quando algo chegou ao fim. Um ciclo, uma maldição, uma manifestação ou uma situação que já não pode continuar da mesma forma.",
      "Transição: compreender a passagem entre estados. O fim de uma condição pode significar o início de outra; uma presença pode deixar de permanecer presa ao mundo material.",
      "Renovação: aceitar que o encerramento também pode abrir espaço para algo novo. Nem tudo precisa ser restaurado ou trazido de volta.",
      "A imagem tradicional da carta também passou a ter importância para ele. O cavaleiro esquelético representava a inevitabilidade; o cavalo branco, a continuidade da passagem; a armadura negra, aquilo que não pode ser evitado; a rosa branca, a transformação; o rei caído, a igualdade diante da mortalidade; o sacerdote, a aceitação; e o sol nascente, a possibilidade de continuidade depois do fim.",
      "\"Não cabe a mim decidir quanto tempo uma chama deve permanecer acesa. Mas, se ela estiver prestes a se apagar, talvez eu possa impedir que sua última luz seja desperdiçada.\""
    ]
  },
  {
    titulo: "VII — Estudos e Disciplina",
    paragrafos: [
      "Aurel passou a estudar cemitérios antigos, tradições funerárias, relatos de desaparecimentos e registros de manifestações sobrenaturais. Frequentava bibliotecas e arquivos, comparava versões de um mesmo acontecimento e mantinha anotações sobre tudo o que não conseguia explicar.",
      "Elias insistia que o estudo do oculto exigia paciência. Um ritual mal compreendido podia ser mais perigoso do que uma criatura desconhecida. Aurel aprendeu a preparar materiais, registrar observações e reconhecer quando não possuía conhecimento suficiente para continuar.",
      "Ao mesmo tempo, manteve o treinamento de esgrima iniciado na infância. Não acreditava que o conhecimento sobrenatural o protegeria de todo perigo. Uma lâmina, a distância correta e a capacidade de perceber o movimento de um adversário ainda poderiam ser decisivas."
    ]
  },
  {
    titulo: "VIII — A Vigília",
    paragrafos: [
      "Em uma das investigações ligadas ao Círculo, Aurel encontrou uma rapieira que havia pertencido a um integrante desconhecido. A arma possuía uma lâmina fina e prateada, com uma guarda ornamentada, mas não apresentava encantamentos ou propriedades sobrenaturais aparentes.",
      "Aurel passou a utilizá-la e a chamou de A Vigília. Para ele, o nome não significava que a arma fosse capaz de vencer a morte ou proteger seu portador de qualquer ameaça. Era uma lembrança de que alguém precisava permanecer atento, especialmente quando todos os outros sinais indicavam que algo estava prestes a terminar.",
      "Em combate, Aurel prefere precisão, distância e leitura dos movimentos. Utiliza estocadas e ações calculadas, evitando confrontos baseados apenas em força bruta. A rapieira é uma ferramenta de defesa e disciplina, não uma garantia de vitória."
    ]
  },
  {
    titulo: "IX — A Última Travessia",
    paragrafos: [
      "Durante seus estudos, Aurel encontrou referências a um manuscrito antigo que descrevia um procedimento chamado A Última Travessia. Segundo o texto, o ritual poderia estabelecer contato com uma região desconhecida da existência quando a fronteira entre o mundo material e o espiritual se encontrasse fragilizada.",
      "Elias considerou o manuscrito incompleto e perigoso. Alertou Aurel de que os registros não explicavam com clareza o que existia do outro lado, nem garantiam que alguém pudesse retornar. Aurel compreendia o risco, mas a possibilidade de encontrar respostas sobre a natureza das passagens se tornou difícil de ignorar.",
      "O ritual exigia uma rosa branca, cinzas de uma cerimônia funerária, água recolhida sob a luz da lua cheia, uma vela negra e a carta XIII. Aurel preparou os materiais em uma câmara subterrânea, seguindo as instruções do manuscrito com o máximo de cuidado que conseguiu.",
      "Quando o ritual começou, as chamas das velas se inclinaram na mesma direção. A rosa perdeu lentamente a cor, enquanto as cinzas começaram a flutuar. A carta XIII virou-se sozinha. Por um instante, a ilustração pareceu diferente: onde antes havia um sol ao fundo, Aurel enxergou algo semelhante a uma porta escura.",
      "Então ouviu uma voz, baixa e distante: \"Todo fim é uma passagem.\"",
      "O chão desapareceu sob seus pés. Aurel sentiu que atravessava um vazio no qual imagens surgiam e desapareciam: um campo de flores brancas, um cavalo sem cavaleiro, uma cidade desconhecida e um sol entre torres que não reconhecia. Em seguida, viu novamente a carta XIII. Tudo ficou em silêncio."
    ]
  },
  {
    titulo: "X — O Despertar",
    paragrafos: [
      "Aurel despertou sobre um terreno úmido, sob um céu que não reconhecia. A vegetação, o relevo e as montanhas ao redor eram diferentes de tudo que conhecia. Por alguns instantes, permaneceu imóvel, tentando compreender se ainda estava dentro do ritual ou se havia realmente atravessado para outro lugar.",
      "Sua rapieira, sua bolsa e a carta XIII estavam com ele. Isso era, ao menos, alguma certeza. Mas havia algo estranho: o ambiente parecia responder de maneira diferente àquilo que ele conhecia como sobrenatural. As leis que estudara talvez não se aplicassem ali, ou talvez precisassem ser compreendidas novamente.",
      "Ao longe, avistou sinais de uma civilização. Guardou a carta, verificou seus pertences e começou a caminhar em direção ao horizonte. Não sabia onde estava, por que havia sido trazido até aquele mundo ou se existia alguma maneira de voltar.",
      "\"Compreendo... Parece que minha investigação tomou um rumo inesperado.\""
    ]
  },
  {
    titulo: "XI — Personalidade",
    paragrafos: [
      "Aurel é reservado, mas não é incapaz de conversar. Costuma observar antes de falar e prefere escolher as palavras com cuidado. Sua educação é genuína, embora possa parecer distante para quem não o conhece. Tem interesse por pessoas inteligentes, histórias incomuns e conhecimentos que desafiem suas convicções.",
      "É disciplinado e prudente, mas sua curiosidade pode levá-lo a situações perigosas. Não é emocionalmente vazio: pode criar amizades, sentir compaixão, amar e sofrer. Apenas não costuma demonstrar tudo o que sente de imediato. Também não trata funerais, sofrimento ou morte como espetáculo.",
      "Entre seus hábitos estão ler livros antigos, estudar história, tomar chá, cuidar da aparência, observar monumentos e cemitérios e registrar descobertas em seu grimório. Em momentos de reflexão, costuma olhar a carta XIII que herdou da mãe.",
      "\"Não confunda minha tranquilidade com ausência de julgamento.\"",
      "\"Existem portas que não devem ser abertas. E existem portas que já deveriam ter sido fechadas.\"",
      "\"Não tenho interesse em tirar sua vida. Mas aconselho que não desperdice a sua.\"",
      "\"Não temo o fim. Temo apenas chegar até ele sem jamais ter compreendido o que significava viver.\""
    ]
  },
  {
    titulo: "XII — Objetivos no Novo Mundo",
    paragrafos: [
      "Aurel não sabe se o ritual funcionou como deveria, se foi interrompido ou se alguma força desconhecida o desviou de seu destino. Seu primeiro objetivo é compreender o mundo em que despertou: suas regiões, povos, religiões, organizações e formas de magia.",
      "Também deseja descobrir por que foi trazido até ali e se existe alguma possibilidade de retornar. Não pretende impor suas crenças ou sua interpretação do Arcano XIII aos habitantes desse mundo. Pelo contrário, sabe que precisará aprender como as coisas funcionam antes de tirar conclusões.",
      "Com o tempo, poderá construir relações, encontrar mestres, rivais, aliados e novos conhecimentos. Sua trajetória não está pronta. O que acontecerá com Aurel dependerá das experiências que viver e das pessoas que encontrar."
    ]
  }
];

// Livro do Suetam (texto completo escrito pelo jogador suetam7w7)
const CAPITULOS_SUETAM = [
  {
    "titulo": "Prólogo",
    "paragrafos": [
      "Se eu pudesse me descrever em uma frase seria; O homem fadado a morrer todos os dias para continuar vivendo...",
      "Bom, se você tem o menor interesse em ler um livro velho de um escritor no mínimo problemático, você está prestes a ler uma das histórias mais melancólicas que o destino poderia criar."
    ]
  },
  {
    "titulo": "Capítulo 1",
    "paragrafos": [
      "Tudo começou onde tudo começa, uma pequena luz no escuro, em um lugar bem estreito, e uma sensação que parecia como se algo estivesse me empurrando para fora, como se quisesse me tirar dali.",
      "Ao sair deste lugar eu encontrei um mundo inteiro, parecia ser um lugar colorido, um lugar gentil e com ar fresco. Mas eu estava errado...",
      "Eu ainda não tinha vivido o suficiente para entender o que acontecia a minha volta, passei anos da primeira metade da minha vida em um lugar longe de tudo, longe do mundo, era meu pequeno lugar, mas era onde eu me sentia bem, e também onde eu nunca mais poderia voltar, pois o passado jamais poderá ser recuperado."
    ]
  },
  {
    "titulo": "Capítulo 2",
    "paragrafos": [
      "Embora eu não conhecesse ninguém neste pequeno lugar, ainda não estava totalmente sozinho.",
      "Existiam por ali criaturas chamadas de vivaris, tinham a pele de cores diferentes, algumas tinham escamas, outras chifres enormes, algumas tinham caldas que podiam partir facilmente rochas enormes em duas partes, umas tinham asas articuladas e outras tinham braços extras, mas sempre que eu encontrava alguma, rapidamente elas fugiam da minha presença e se escondiam. Eu adorava sair para procurar vivaris e tentar me comunicar, mas todos fugiam de mim, o que era até divertido e me distraia um pouco do tédio.",
      "Em uma certa noite enquanto eu colhia alguns frutos e ervas para fazer alimentos que aprendi vendo algumas imagens em livros, eu encontrei uma vivari entre os arbustos que estava presa e parecia machucada, ao perceber a minha aproximação ela entrou em profunda agitação e se debatia com força, que nada adiantava e a deixava cada vez mais enrolada nas vinhas e arranhada entre os espinhos do arbusto.",
      "Ela não parecia disposta a aceitar ajuda de estranhos, ainda assim, eu cheguei perto e falei que a ajudaria, pedi para que ela se acalmasse, e ela cessou um pouco e olhou para mim com olhar de receio tremendamente assustada sem dizer nada, foi quando eu percebi que ela sequer podia falar.",
      "Então eu puxei minha bolsa com broche de lua que encontrei na casinha que eu vivia, que havia um significado mas eu ainda não sabia qual, e de lá eu puxei uma tesoura e comecei a cortar cuidadosamente as vinhas, e reparava nela enquanto isso, ela parecia tão jovem, fraca e pequena quanto eu era.",
      "Logo após cortar a última vinha que a mantinha presa naquele arbusto, ela se levantou e rapidamente saltou sobre as árvores com um salto que eu não podia acompanhar, e desapareceu entre as folhas sem se despedir ou ao menos agradecer, eu não entendia o porquê mas aceitei mesmo assim, e após esse evento eu fiquei bastante pensativo sobre aquela vivari durante os próximos dias."
    ]
  },
  {
    "titulo": "Capítulo 3",
    "paragrafos": [
      "Se passaram por volta de 4 dias até que algo inusitado aconteceu, ouvi um som vindo de fora da minha casa, soava como uma flauta, então eu fui até lá para ver, e ao chegar até o som, lá estava ela, a vivari que eu havia ajudado 4 noites atrás, eu fiquei surpreso por ela não ter fugido de mim assim que me viu, na verdade parecia que ela estava ali por mim.",
      "Quando me viu ela sorriu para mim, e carregava uma cesta de frutas, que logo ergueu em minha direção, sim, ela estava me agradecendo pela ajuda. E eu fiquei muito feliz por finalmente ter feito uma amiga.",
      "E daquele dia em diante, ela vinha até minha casa todos os dias e passávamos muito tempo juntos, corríamos pelos campos e comíamos lanchinhos que ela preparava para nós, era tudo tão simples mas ao mesmo tempo tudo tão mágico..."
    ]
  },
  {
    "titulo": "Capítulo 4",
    "paragrafos": [
      "Um dia, eu não recebi a visita da minha nova amiga, fiquei triste pois já tinha me acostumado com a presença dela, então eu passei o dia inteiro vendo imagens naqueles livros velhos que tinham na minha casa, e algo me chamou atenção, vi ali algumas imagens de vivaris, eu estava aprendendo a ler, e não sabia exatamente o que tinha escrito, porém as imagens diziam muita coisa, as artes eram medonhas, como se demonizavam os vivaris, eu ficava me perguntando o porquê daquilo, para mim os vivaris não pareciam tão assustadores quanto pareciam nas imagens do livro, eu decidi ignorar aquilo e fui dormir.",
      "No dia seguinte eu também não recebi a visita dela e nem nos dias seguintes, aquilo me preocupou e me fez pensar que talvez ela não quisesse mais a minha amizade.",
      "Uma vez eu saí para coletar alguns frutos na floresta e me deparei com luzes e sons de carruagens, ao me aproximar vi pessoas, pessoas como eu e não vivaris, tinham na frente alguns homens de armaduras segurando tochas e cavalos carregando atrás uma carruagem. Ao me verem eles acenaram para mim e me perguntaram se eu precisava de carona até a cidade, mas peraí, cidade? eu não sabia que tinha uma cidade próximo dalí, então eu aceitei a carona e fomos até essa tal cidade.",
      "E ao chegar lá era tudo tão bonito, tão mais bonito que a minha casinha na floresta. Haviam muros de pedra, lanternas no céu, uma praça com uma fonte d'água no meio, e bastante pessoas de todos os tipos. Eu me senti tão feliz que tinha encontrado essa cidade, e caminhei por todas as partes e vi tanta coisa divertida, e tinham também outras crianças, que brincavam e corriam por todas as partes, também tinha música e uma feira cheia de comidas, infelizmente eu não podia sair pegando tudo pois eles cobravam uma coisa redonda de ouro chamado moedas, por sorte eu já tinha visto algumas daquelas coisas na minha casa e carregava na minha bolsa com broche de lua, então eu comprei algumas comidas para viagem e eram tão deliciosas, muito mais do que as frutas que eu encontrava na floresta, e alguns livros mais didáticos para aperfeiçoar minha leitura."
    ]
  },
  {
    "titulo": "Capítulo 5",
    "paragrafos": [
      "Aquilo tudo me encantou, mas nem tudo são flores. Enquanto voltava para casa me deparei com outra carruagem a caminho da cidade, mas logo atrás da carrugem haviam celas, celas de ferro e nelas aprisionadas algumas vivaris.",
      "Quando eu vi aquilo meu extinto só conseguiu me dizer para reagir, e eu obedeci, rapidamente corri até as celas e gritei desesperado para que soltassem os vivaris, o que não adiantou muito, por ser apenas uma criança os guardas somente me empurraram para trás e zombaram da minha cara, simplesmente não ligaram, decidiram me ignorar e eu não podia fazer nada, fiquei no chão, frustrado e me sentindo incapaz de ajudar.",
      "Quando chego em casa me deparo com minha amiga, ela estava no chão da sala de estar, mas ela estava diferente, chorava desesperada, quando me viu ela correu até mim e chorou no meu ombro, ela não precisou dizer nada, pois eu já tinha visto com meus próprios olhos o motivo, e sem saber o que fazer só olhei pro chão deprimido por ela e os outros vivaris."
    ]
  },
  {
    "titulo": "Capítulo 6",
    "paragrafos": [
      "Naquela noite minha amiga vivari adormeceu na minha casa de tanto chorar, e eu não consegui dormir com a sensação de cobrança, como se eu sentisse que devia fazer alguma coisa, e passei horas pensando no que eu poderia fazer para ajudar minha amiga e os outros vivaris. Então eu pus na minha cabeça que eu podia certamente salvar os vivaris aprisionados, então eu passei aquela madrugada me preparando para uma expedição de resgate, eu pus em minha bolsa tudo que pensei que poderia precisar, peguei uma foice de colher plantação pois era o mais próximo que eu teria de uma arma de verdade, e olhando alguns baús empoeirados na minha casa a procura de algo que pudesse cerrar aquelas barras encontrei um serrote meio enferrujado, porém ainda útil. Peguei a minha bolsa e saí antes mesmo do amanhecer.",
      "Ao chegar ao redor da cidade, não poderia ser avistado, então eu não atravessei pelo portão da muralha, e sim escalei com uma corda pelo muro, não havia um pé de pessoa pelas ruas, mesmo assim tomei cuidado e segui pelas vielas até encontrar um caminho que pudesse me levar até o castelo.",
      "Ao chegar na estrada que levava ao castela haviam mais alguns guardas, mas não faziam o menor esforço por assegurar a passagem de alguém até o castelo, apenas conversavam e mastigavam pedaços de cana de açucar, esperei atentamente alguma brecha na atenção ineficiente dos guardas e passei por eles sem perceberem, não foi tão difícil, e graças a minha baixa estatura consegui atravessar para dentro do castelo por onde corria a água da cidade, então me apressei para procurar as celas pelos corredores, até que achei uma escadaria que levava até o subsolo, lá embaixo ficava o calabouço do castelo.",
      "Lá haviam dois guardas em frente um portão de ferro onde provavelmente estariam os vivaris capturados, não me viram e eu arremessei por debaixo das suas cadeiras de madeira alguns cogumelos peculiares que só podiam ser colhidas na floresta onde vivíamos, cuja funcionalidade seria expelir um pó sonífero, eram extremamente frágeis e só podiam ser carregadas dentro de potes de vidro pois o mínimo contato causava uma pequena explosão desse pó sonífero, o que ocasionou no guardas um ataque de tosse e logo adormeceram ali mesmo.",
      "Revistando os guardas recolhi a chave que dava acesso ao portão de ferro atrás deles, e entrando lá encontrei os vivaris, completamente desanimados e sem esperança, ao me verem logo recuaram de perto das barras, a fechadura da cela era diferente do portão, então me apressei em puxar o serrote e logo comecei a cerrar as barras, porém não tinha força suficiente, então pedi para que confiassem em mim e passei o serrote para dentro da cela, um vivari de aspecto bruto logo tomou o serrote e começou a serrar as barras com mais eficiência, ao observar o lado de fora vi que um guarda estava despertando, e logo acudiu o seu parceiro, senti que o plano tinha falhado, então parti para a segunda opção e puxei minha foice, eu estava preparado para enfrentar dois guardas com o dobro da minha força, não seria fácil mas eu teria que ganhar tempo para que os vivaris pudessem escapar, e por eles eu estava disposto para dar a minha vida, quando um vivari de dentro da cela começou a berrar algo inaudível, apontou para minha bolsa e outros vivaris ao perceberem começaram a cantarolar uma melódia que por algum motivo me era familiar.",
      "Quando os guardas se aproximaram, aquela melodia parecia interagir diretamente com o broche de lua da minha bolsa, que começou a brilhar com uma aura branca fluorescente. Minha bolsa começou a levitar como uma reação mágica ao cântico dos vivaris, e atirou um feixe de luz na direção dos guardas desacordando-os novamente, aquilo foi inesperado e ao mesmo tempo satisfatório.",
      "Agora com os guardas devidamente inoperantes, os vivaris puderam serrar completamente as barras e escaparem da cela porém de alguma forma, aquela magia toda me deixou muito enfraquecido, que não podia sequer me manter de pé, só pude ver alguns vavaris vindo na minha direção e então apaguei."
    ]
  },
  {
    "titulo": "Capítulo 7",
    "paragrafos": [
      "Ao recobrar a consciência estava novamente na floresta, porém não estava na minha casa, estava em um lugar cercado de flores e paredes de madeira bruta, deitado sobre uma cama de folhas enormes, eu não me lembrava de muita coisa, até que vejo uma silhueta familiar se aproximando na minha direção, era minha amiga vivari, e ela parecia contente ao me ver despertar, segurava um jarro e me serviu um pouco de um líquido doce e transparente, eu tomei um gole e tentei me levantar, mas minhas pernas já não me obedeciam, ela fez um gesto com a mão, como quem pedisse para que eu não me esforçasse tanto.",
      "Ao entender o recado eu cessei as tentativas inefetivas, após isso surgiram da entrada dois vivaris, um tinha o aspecto adulto e maduro, e se assemelhava um tanto com a minha amiga, a outra tinha um aspecto adulta e sensível, porém nada lembrava minha amiga a não ser seus trejeitos e comportamento.",
      "Foi quando lembrei do que acontecera na noite passada pois aqueles eram dois dos vivaris que estavam naquela cela. Se aproximaram de mim e me ofereceram algumas frutas de tipos variados.",
      "Minha amiga deu um pequeno pulinho e correu até a entrada como se tivesse lembrado de fazer algo, eu apenas permaneci encamado sob o olhar atento dos dois vivaris, que pareciam curiosos e encantados comigo, minha amiga voltou carregando em suas mãos uma máscara de raposa, ela estendeu a máscara na minha direção, e eu peguei como quem aceitava um presente, e agradeci muito animado, falei que achei incrível e ela sorriu com um brilho de felicidade sobre seus olhos.",
      "Me senti muito bem cuidado por aqueles vivaris, que pareciam super agradecidos pela minha ajuda, e ali eu passei os próximos 20 dias sem poder me mover, mas me recuperando aos poucos."
    ]
  },
  {
    "titulo": "Capítulo 8",
    "paragrafos": [
      "Durante o meu repouso de 20 dias eu eu conheci vários dos vivaris que ali habitavam, todos foram super gentis comigo e alguns até me traziam flores e saladas, lá pelo décimo sétimo dia eu já me sentia bem melhor, e sentia que podia ficar de pé, mesmo assim, os vivaris ficavam receosos quando eu o fazia, então eu esperava um momento que pudesse ficar sozinho para poder me exercitar.",
      "E com a chegada do vigésimo primeiro dia também chegou o inferno. ó maldito dia...",
      "Deitado sobre a cama de folhas eu sonhava com o dia que poderia sair dali e voltar para os meus livros e meus velhos hábitos. Foi quando ouvi barulhos vindo de fora, mas não eram barulhos qualquer, então peguei minha máscara de raposa e saí para ver e me deparei com o cenário mais terrível que eu poderia ver.",
      "Havia ali muita fumaça, chamas queimavam as paredes e o teto desabava aos poucos, cinzas fluiam pelo ar, sangue e corpos espalhados por toda parte e homens de armaduras e vivaris guerreavam entrei si.",
      "Desesperado procurei minha amiga por toda parte, porém em todo lugar que eu ia só encontrava mais e mais corpos.",
      "Eu falava para mim mesmo que aquilo não poderia ser verdade, estava tudo depedaçando diante dos meus olhos, então eu apenas cai de joelhos no chão diante de todos aqueles corpos fumaça e guerra, e deixei o vazio me consumir, eu simplesmente não entendia, e continuo não entendendo, por que... o porquê de essa guerra toda?",
      "Diante daquela cena inexplicável, totalmente abalado e destruído, alguém segura minha mão, é ela, minha querida amiga, rapidamente ela me puxa e sem pensar muito eu apenas começo a correr juntamente dela, e corríamos para fora daquele lugar, atravessando por toda aquelas chamas, sangue e cinzas, então eu olhei para ela, também estava assustada, mas nela havia mais coragem do que em mim. E finalmente chegávamos na saída, até que... Ela solta a minha mão, alguém a puxou de mim, era um soldado da cidade do reino, ele a ergueu pelo pescoço, e atravessou a espada em seu ventre...",
      "p... or quê?",
      "...",
      "Deus criou o mundo em sete dias...",
      "... E em vinte e um dias...",
      "...o meu mundo acabou.",
      "Prostrado em seu corpo no chão, não conseguia acreditar no que tinha acontecido. A pessoa que me salvou agora estava sem vida bem na minha frente...",
      "Tudo acontecia freneticamente ao meu redor, mas para mim, o mundo parou naquele instante.",
      "Senti aquele momento como uma eternidade de sofrimento, e naquele dia eu também morri, morri e continuo morrendo todos os dias...",
      "Aquele mundo colorido e gentil já não existia, e o ar tomado pelas fumaças e cinzas já não era mais fresco.",
      "O meu pequeno lugar, agora era só um lugar qualquer, tudo perdeu o sentido, e tudo que restou do meu mundo, foi somente uma máscara, a máscara que esconde as lágrimas de uma história inteira.",
      "FIM"
    ]
  }
];

const FICHAS = {
  deus: {
    rpg: { raca: "Divindade", idade: "?", profissao: "Criador" },
    nome: "Deus", sub: "O criador", cor: "ouro",
    frase: "Nenhuma criatura é pequena demais para ser amada. Nem a galinha que atravessa a rua sem motivo.",
    info: [["Natureza", "Criador de todas as coisas"], ["Arma", "Ainda não revelada"]],
    secoes: [
      { titulo: "Quem é", paragrafos: [
        "Deus é amor, bondade e paciência. É o criador de cada pedra, de cada folha e de cada coisa que respira, e conhece todas elas pelo nome: do dragão mais antigo dos mares abissais ao último slime perdido numa caverna.",
        "Ele ama cada animal e cada criatura viva sem exceção. Para ele, não existe bicho feio, inútil ou pequeno demais. Dizem que ainda sabe quantas penas tem cada galinha de Nova Aurora e que fica de olho em quem maltrata os animais da vila."
      ] },
      { titulo: "A paciência de um Criador", paragrafos: [
        "Sua paciência não tem fim. Ele espera séculos para uma semente virar floresta e espera, com o mesmo sorriso, que cada pessoa encontre o próprio caminho. Raramente interfere de forma direta: prefere mandar alguém, abrir uma porta ou empurrar um barco na direção certa.",
        "Foi assim com Aurora. Viu a cidade nascer, crescer e se tornar renomada, viu seus habitantes sumirem quando Cornélia pisou naquelas terras, e não a apagou do mundo. Esperou. E, quando chegou a hora, mandou Summer, uma líder impressionante, para ressuscitá-la."
      ] },
      { titulo: "O barco para Nova Aurora", paragrafos: [
        "Muitos dos habitantes de Nova Aurora não sabem direito como foram parar no barco que os trouxe até a ilha. Acordaram a bordo, uns sem memória, outros só confusos. Não sabem quem os trouxe, mas todos sentem que foi alguém muito poderoso.",
        "Foi ele. Cada passageiro foi escolhido a dedo, com suas dores, histórias e manias, porque Deus acredita que uma cidade só renasce de verdade quando é feita de gente que também precisa recomeçar."
      ] },
      { titulo: "O senso de humor quebrado", paragrafos: [
        "Deus tem um senso de humor completamente quebrado. Ri das próprias piadas antes de terminar de contá-las, acha trocadilho a forma mais alta de arte e já criou criaturas só porque achou engraçado. Ninguém sabe se o ornitorrinco foi um plano ou uma piada que deu certo demais.",
        "Muitos dos acasos estranhos de Nova Aurora (o ferreiro que tropeça num minério raro, o anão fazendeiro que só colhe prejuízo, o dragão que aprendeu a cozinhar com um vendedor da superfície) têm, segundo os mais desconfiados, a assinatura dele. Quando alguém reclama, ele só responde: \"Confia, vai ficar engraçado no final.\""
      ] },
      { titulo: "Arma", paragrafos: ["Ainda não revelada. Quem já tentou adivinhar ouviu só uma risada vinda do céu."] }
    ]
  },
  summer: {
    rpg: { raca: "?", idade: "?", profissao: "Líder" },
    nome: "Summer", sub: "A líder", cor: "amarelo",
    secoes: [{ titulo: "História", paragrafos: [
      "Uma líder impressionante, enviada por Deus para ressuscitar Aurora, essa cidade tão poderosa.",
      "Junto a ela vieram seus habitantes, que desconhecem a origem de quem os trouxe, mas sabem que ele é poderoso."
    ] }]
  },
  cornelia: {
    rpg: { raca: "?", idade: "?", profissao: "?" },
    nome: "Cornélia", sub: "???", cor: "vermelho", arma: "tridente_abissal",
    secoes: [{ titulo: "História", paragrafos: [
      "Assim que Cornélia pisou nas terras de Aurora, a cidade sumiu. Ela continuou no mesmo lugar, mas seus habitantes desapareceram, deixando qualquer coisa para trás.",
      "Ela controlava o Leviatã com o Tridente Abissal."
    ] }]
  },
  luminus: {
    rpg: { raca: "Criatura-corvo (era humano)", idade: "?", profissao: "Caçador de relíquias" },
    nome: "Luminus", sub: "Caçador de relíquias", cor: "azul", arma: "machado_corvina",
    frase: "Seu passado está perdido, mas suas habilidades parecem lembrar de tudo.",
    secoes: [
      { titulo: "História", paragrafos: [
        "Antes de chegar a Aurora, Luminus era um viajante e caçador de relíquias que explorava terras distantes em busca de artefatos esquecidos. Acostumado a enfrentar perigos, aprendeu a sobreviver usando sua força e habilidade em combate.",
        "Após um acontecimento misterioso, perdeu suas memórias e despertou em um barco, acompanhado de outras pessoas. Sem saber de onde vinha ou o que havia acontecido, desembarcou em Aurora e decidiu recomeçar sua vida explorando os mistérios da ilha.",
        "Durante uma de suas explorações, encontrou uma criatura poderosa que empunhava um enorme machado. Após derrotá-la, tomou a arma para si. Estranhamente, ao segurá-la, sentiu uma familiaridade inexplicável, como se já tivesse passado boa parte da vida empunhando aquele tipo de arma.",
        "Agora, Luminus segue explorando Aurora em busca de relíquias e respostas sobre seu passado. É reservado e observador, mas extremamente leal àqueles que considera amigos."
      ] },
      { titulo: "O espírito de corvo", paragrafos: ["Era um guerreiro humano com um espírito de corvo astral. Morreu numa batalha, e o espírito tomou o corpo: virou uma criatura-corvo com traços humanos, perdeu as memórias e acordou num barco rumo a Aurora."] },
      { titulo: "Arma", paragrafos: ["O Machado da Alma Corvina: tomado de uma criatura colossal nas ruínas de Aurora e transformado pelo espírito."] }
    ]
  },
  slime_san: {
    rpg: { raca: "Slime", idade: "Séculos", profissao: "Professor (F. Arcano)" },
    nome: "Slime San", sub: "F. Arcano", cor: "verde", arma: "grimorio_slime", img: "assets/img/personagens/slime_san.png",
    secoes: [
      { titulo: "História", paragrafos: [
        "Slime nem sempre foi um slime, e nem mesmo pertence a este universo. Originalmente era uma entidade que poderia ser chamada de Rei do Conhecimento: um dos seres mais poderosos do universo, que dominava toda a essência da magia, das runas, dos feitiços e dos encantamentos. Por sua enorme fome por conhecimento, os antigos o apelidaram de Ghoul of Knowledge.",
        "No auge de sua existência, juntou-se aos maiores artesãos, ferreiros e artífices para criar a obra mágica mais poderosa de todos os tempos. Algo deu errado: explosões e ondas mágicas catastróficas transformaram o local num deserto cheio de tornados e raios mágicos. Para salvar a região, Slime conteve aquele poder com seu corpo e sua alma. Conseguiu, mas seu corpo foi transmutado em um slime, fraco demais para qualquer coisa.",
        "Os governantes daquela era, que o odiavam por seus feitos e conhecimentos, aproveitaram para matá-lo. Slime já esperava por isso e havia deixado pronto um feitiço que o levaria para longe quando sua energia vital ficasse baixa. Mas alguém tinha mexido na sua base de magia, e ele foi teleportado para outro universo, preso numa masmorra de monstros.",
        "Lá encontrou um Ghoul faminto, quase morrendo. Os dois perceberam que o lugar corroía suas almas aos poucos. Slime propôs um feitiço ousado: fundir seu corpo de slime ao do Ghoul para escaparem juntos, com o risco de um dos dois sumir para sempre. O Ghoul aceitou na hora e prometeu que, se um dos dois sumisse, viveria da melhor forma possível para honrar o amigo Slime. A fusão funcionou, com muita dor, mas o novo corpo trouxe uma fome insaciável por vida e uma enorme sensibilidade ao Sol.",
        "Anos depois, vagando pelas montanhas sob a lua e as estrelas, Slime seguiu uma melodia de flauta até um ser de terno elegante, com a cabeça rodeada de estrelas e uma pequena lua. Ele disse ser um dos deuses daquele mundo, que sabia o que tinha acontecido com Slime e o Ghoul, e que tentaria ajudar com a parte Ghoul dominante. Ao se despedir, disse que com certeza iriam se esbarrar de novo. Slime pediu que, na próxima vez, ele tocasse algo mais alegre.",
        "Mas a fome por conhecimento nunca passou, e Slime continuou viajando por dimensões atrás de mais. Num pacto, tentou ganhar um corpo, e o preço foi alto: perdeu o corpo do Ghoul e, com ele, todo o conhecimento que tinha juntado em séculos.",
        "Quem o salvou foi alguém que ele já conhecia. O ser da flauta, de terno elegante e cabeça de estrelas, era um disfarce: era Deus o tempo todo, e o reencontro prometido tinha chegado. Deus lhe deu um corpo novo e guardou o que restava dele num livro. Hoje Slime carrega esse livro, reescreve aos poucos o que perdeu e virou professor de todos em Nova Aurora."
      ] },
      { titulo: "Habilidades", lista: [
        "Slime-pédia: um conhecimento enorme de séculos, forte em magia e arqueologia, vindo de ruínas e mausoléus esquecidos ou apagados da história.",
        "Corpo Gelatinoso: o corpo borrachudo de slime não leva dano de queda."
      ] },
      { titulo: "Arma: Grimório do Saber Entre Mundos", paragrafos: [
        "O livro de um professor. Começa com as páginas apagadas, e elas voltam a se escrever conforme ele encontra as coisas do mundo. Só ele consegue abrir."
      ] }
    ]
  },
  berreta: {
    rpg: { raca: "Morto-vivo", idade: "41 (morreu aos 28)", profissao: "Ladino assassino" },
    nome: "Berreta", sub: "O Sorriso Costurado", cor: "rosa", arma: "risada_final",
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
        "Lâminas curvas e finas, com ranhuras para guardar veneno. Foram forjadas pelo VCP. De madrugada, estudando, Berreta pôs veneno nelas, e o veneno virou algo pior."
      ] },
      { titulo: "Habilidades", lista: [
        "Dano Distorcido (passiva): 20% do dano vira dano mágico. Ele não corta só carne, corta percepção.",
        "Véu do Truque (ainda fora do jogo): some por um instante, e o ataque ao reaparecer é mais forte.",
        "Caixa do Pavor: armadilha grotesca que fere e aterroriza (até 2 ativas).",
        "Lâmina Envenenada (ainda fora do jogo): arremessa uma adaga com toxina concentrada.",
        "Reflexo Distorcido: um clone imperfeito, com quem pode trocar de lugar, que explode em agulhas venenosas ao morrer.",
        "Espetáculo Macabro: com 4 cargas de veneno, todo ataque envenena e inimigos com medo sofrem muito mais. Depois, o corpo dele \"ri\" e se desfaz um pouco."
      ] }
    ]
  },
  schifta: {
    rpg: { raca: "?", idade: "?", profissao: "Bardo" },
    nome: "Schifta", sub: "O bardo", cor: "roxo", arma: "black_lily",
    downloads: [["Skin CPM (Schifta_Bardo.cpmmodel)", "assets/downloads/Schifta_Bardo.cpmmodel"]],
    secoes: [{ titulo: "História", paragrafos: null, daArma: true }]
  },
  suetam: {
    rpg: { raca: "?", idade: "?", profissao: "?" },
    nome: "Suetam", sub: "suetam7w7", cor: "azul", arma: "arco_lua", img: "assets/img/personagens/suetam.png",
    frase: "O homem fadado a morrer todos os dias para continuar vivendo...",
    secoes: [
      { titulo: "Resumo", paragrafos: [
        "Passou a primeira metade da vida sozinho numa casinha na floresta, longe de tudo, com uma bolsa de broche de lua cujo significado ainda não conhecia. Ali viviam os vivaris, criaturas que fugiam dele, até que ele libertou uma jovem vivari presa num arbusto de espinhos. Ela voltou dias depois para agradecer, e os dois viraram amigos.",
        "Ao conhecer a cidade do reino, viu vivaris presos em celas de ferro. Invadiu o castelo de madrugada para libertá-los e, quando os guardas o cercaram, o cântico dos vivaris despertou o broche de lua, que derrubou os guardas com um feixe de luz. A magia o deixou fraco, e ele acordou na aldeia dos vivaris, onde a amiga lhe deu uma máscara de raposa.",
        "No vigésimo primeiro dia, soldados do reino atacaram a aldeia. Fugindo de mãos dadas com ele, a amiga foi morta por um soldado. Naquele dia ele também morreu, e continua morrendo todos os dias. Do seu mundo restou só a máscara, que esconde as lágrimas de uma história inteira."
      ] },
      { titulo: "Arma: Arco da Lua", paragrafos: [
        "Toda noite ele sobe o monte para ver, na lua, a amiga que perdeu. Uma noite ela caiu de lá com um arco. Ele atirou na lua para devolvê-la ao céu, e o poder ficou com ele."
      ] },
      { titulo: "Livro 1", livro: CAPITULOS_SUETAM }
    ]
  },
  c4rn3s: {
    rpg: { raca: "Constructo", idade: "?", profissao: "Explorador" },
    arma: "atlas_polvora", "nome": "C4RN3S",
    "sub": "C.4.R.N.3.S",
    "cor": "laranja",
    "img": "assets/img/personagens/c4rn3s.png",
    "frase": "Não sei se sou humano. Mas sei que quero conhecer este mundo.",
    "info": [
      [
        "Nome completo",
        "Constructo Altamente Racional de Navegação Exploratória SLAM (Simultaneous Localization And Mapping)"
      ]
    ],
    "secoes": [
      {
        "titulo": "Lore",
        "paragrafos": [
          "Há muitos anos, um cientista brilhante dedicou a sua vida a criar algo que pudesse mudar o mundo: uma inteligência artificial capaz de aprender e sentir. Mas havia algo que ele valorizava mais do que qualquer descoberta científica, o seu filho.",
          "Ele era curioso e tinha uma paixão enorme por explorar. Desde pequeno, passava horas a observar mapas, desenhar lugares que nunca tinha visitado e imaginar o que existia para lá das montanhas, oceanos e florestas. O seu maior sonho: conhecer cada canto do mundo.",
          "No entanto, esse sonho nunca chegou a se concretizar. Uma doença misteriosa, incurável e extremamente agressiva começou a consumir a sua saúde. Apesar de todos os esforços do pai, de todos os tratamentos e de todas as noites passadas no laboratório, o rapaz não sobreviveu.",
          "O cientista ficou completamente destruído. Durante meses, abandonou as suas pesquisas, deixou de falar com os colegas e isolou-se do resto da sociedade. Porém, uma ideia começou a crescer na sua mente: se não conseguia salvar o corpo do filho, talvez conseguisse preservar aquilo que o tornava único. A sua mente."
        ]
      },
      {
        "titulo": "Projeto C.4.R.N.3.S",
        "paragrafos": [
          "Utilizando tecnologia experimental, conseguiu preservar o cérebro do rapaz e ajustá-lo num sistema mecânico avançado. Assim nasceu o C.4.R.N.3.S.",
          "C4RN3S demonstrava uma vontade insaciável de descobrir coisas novas. Queria conhecer as florestas. Queria escalar montanhas. Queria atravessar oceanos. Queria descobrir tudo aquilo que antes só podia imaginar.",
          "O cientista percebeu que tinha conseguido preservar o sonho do seu filho, mas também que não o poderia manter preso naquele laboratório para sempre. Então, numa noite, deu-lhe uma mochila com alguns mantimentos, um mapa antigo e uma pequena mensagem:",
          "\"Não sei se és realmente o meu filho. Não sei se o que fiz foi o suficiente para te trazer de volta. Mas sei que tens o mesmo brilho nos olhos quando falava do mundo. Por isso, vai. Explora. Descobre. Vive a vida que ele nunca conseguiu viver. E se algum dia encontrares algo nunca antes visto, lembra-te de mim.\""
        ]
      }
    ]
  },
  biruta: {
    rpg: { raca: "Eonir (era humano)", idade: "?", profissao: "Mercador das Ruínas" },
    arma: "ultima_ruina", nome: "Biruta", sub: "Mercador das Ruínas", cor: "amarelo", img: "assets/img/personagens/biruta.png",
    info: [["Classe", "Profanado"]],
    secoes: [
      { titulo: "O sorriso antes da tempestade", paragrafos: [
        "Nascido sob tempestades ancestrais, Biruta sempre carregou no sangue o destino silencioso dos Eonir, uma raça antiga moldada para servir de receptáculo às maiores calamidades que o mundo ousava temer. Mas, durante muito tempo, nenhuma profecia pesou sobre seus ombros mais do que a própria vontade de viver.",
        "Antes da maldição, antes das runas e do silêncio dos escombros, Biruta era, acima de tudo, uma pessoa profundamente feliz. Daquelas que entravam em qualquer lugar iluminando o ambiente, com o sorriso fácil, o raciocínio rápido e uma curiosidade quase infantil por tudo que o mundo tinha a oferecer. Ainda humano, ganhou a vida como detetive e mercador de relíquias, percorrendo estradas empoeiradas, bibliotecas antigas e feiras esquecidas, sempre com seu chapéu bem ajustado, o cachecol balançando ao vento e um bom humor que desarmava até os clientes mais desconfiados.",
        "Ele não caminhava sozinho. Tinha ao seu lado companheiros leais, parceiros de estrada que riam das suas tiradas e dividiam o calor da fogueira depois de cada descoberta. Além deles, carregava no peito o amor da mulher que amava, razão de muitos dos seus planos para o futuro. O mundo era grande, cheio de enigmas, e Biruta acreditava de verdade que estava apenas começando a aproveitar cada pedaço dele."
      ] },
      { titulo: "O Profanado", paragrafos: [
        "Em uma expedição a um templo antigo na selva, ele libertou uma entidade. Invadido e controlado por ela, foi forçado a assistir ao massacre dos seus companheiros e da sua amada pelas próprias mãos, enquanto sua antiga espada era corrompida e se tornava a Última Ruína.",
        "Não teve direito ao descanso da morte. Após anos de tortura e fusão forçada, teve seu poder comprimido no corpo de um pato amaldiçoado: uma jaula viva, criada para impedir que a entidade consumisse o mundo.",
        "Soterrado por anos na escuridão, emergiu sozinho como O Profanado, carregando no corpo a dualidade entre o antigo mercador (sobretudo, óculos e equipamento de explorador) e a corrupção violeta que tenta vazar de seu lado esquerdo."
      ] },
      { titulo: "Habilidades", lista: [
        "Investida da Ruína (Ativa): Biruta concentra a energia da entidade no corpo e avança rápido como um vulto sombrio na direção do alvo. O primeiro golpe logo depois do avanço causa dano crítico pesado, ignora parte da armadura do inimigo e solta uma onda de choque roxa que empurra quem estiver por perto para trás.",
        "Faro de Detetive (Passiva, ainda fora do jogo): Aumenta a sorte (Luck) ao abrir baús de estruturas, melhorando a chance de encontrar artefatos e relíquias raras.",
        "Alma Entrelaçada (Passiva): Garante imunidade ao efeito de Wither (menos o do Wither chefe), reflexo direto da fusão com a entidade.",
        "Leitura de Combate (Passiva): O olhar atento que sobrou dos tempos de detetive encontra brechas na guarda do oponente. Acertar golpes seguidos no mesmo alvo aumenta aos poucos o dano causado e a chance de acerto crítico.",
        "Sobrevivente dos Escombros (Passiva): Quando a vida cai abaixo de 30%, a luz que restou na espada desperta por alguns segundos, dando Resistência e Força para virar a luta."
      ] }
    ]
  },
  kaleu: {
    rpg: { raca: "Linhagem vampírica", idade: "?", profissao: "?" },
    nome: "Kaleu", sub: "0_foco", cor: "vermelho", img: "assets/img/personagens/0_foco.png", arma: "cajado_sangue",
    info: [["Linhagem", "Vampírica"], ["Apelido", "0_foco"]],
    secoes: [
      { titulo: "História", paragrafos: [
        "Nascido em uma família de linhagem vampírica, conhecida pelo orgulho de seus ancestrais e pela tradição de formar grandes guerreiros espadachins, Kaleu sempre foi considerado uma vergonha para sua linhagem. Desde pequeno, foi tratado como um inútil, chegando ao ponto de nunca chamarem ele pelo nome, sendo chamado apenas de \"0_foco\" como forma de humilhação.",
        "Durante sua infância, foi submetido a um treinamento rigoroso por alguém que deveria ser seu mentor, mas que, na realidade, agia muito mais como um carcereiro. Com o passar dos anos, desenvolveu um profundo ódio por sua família, especialmente por ele.",
        "Movido pela vontade de contrariar tudo o que sua linhagem representava, decidiu seguir justamente o caminho que mais desprezavam: a magia. Utilizando livros e os poucos conhecimentos que conseguia encontrar, começou a estudar e treinar escondido, até que acabou sendo descoberto e condenado à morte pelos próprios pais.",
        "Sem outra alternativa, decidiu fugir do reino. Antes de partir foi visitar o maior tesouro de sua família, uma espécie de orbe/parasita de sangue que entrou em seu olho.",
        "Sem tempo para compreender o que havia acontecido, fugiu e encontrou um velho barco, utilizando-o para escapar. Após uma viagem inesperada, acabou chegando em Nova Aurora."
      ] },
      { titulo: "Arma: Cajado de Sangue", paragrafos: [
        "Nasceu na fuga, dentro do velho barco: o sangue subiu do olho, endureceu e virou o cajado."
      ] }
    ]
  },
  aurel_veyr: {
    rpg: { raca: "?", idade: "?", profissao: "Feiticeiro" },
    nome: "Aurel Veyr", sub: "O Cavalheiro do Último Limiar", cor: "roxo", arma: "vesper",
    frase: "Toda história merece um encerramento. Nem toda história recebe um digno.",
    info: [
      ["Classe", "Feiticeiro"],
      ["Afinidade", "Arcano XIII — A Morte (mundo de origem)"],
      ["Arma", "Vesper, a Lâmina do Último Limiar"],
      ["Foco ritualístico", "Carta XIII herdada de sua mãe"],
      ["Personalidade", "Reservado, elegante, observador, educado, disciplinado, curioso e pragmático"]
    ],
    secoes: [
      { titulo: "Pertences", lista: [
        "A Vigília: a rapieira comum com que ele chegou, sem encantamento extraordinário conhecido. Quando ela quebrou, nasceu a Vesper.",
        "Carta XIII: a carta herdada de sua mãe, guardada como lembrança e foco ritualístico.",
        "Grimório pessoal: caderno de anotações, interpretações, registros de fenômenos e observações.",
        "Kit ritualístico: pequenos frascos, velas, materiais de escrita e componentes simples usados em seus estudos."
      ] },
      { titulo: "Afinidade (referências narrativas)", lista: [
        "Visão do Limiar: perceber resíduos espirituais ou alterações sobrenaturais próximas, sem ler pensamentos ou enxergar perfeitamente o passado.",
        "Flor do Último Adeus: manifestação de uma pequena flor branca associada a memória, despedida ou encerramento.",
        "Toque do Crepúsculo: ao tocar uma manifestação espiritual, sentir uma impressão vaga de sua instabilidade ou natureza, sem obter respostas completas.",
        "Véu Pálido: resistência limitada a determinadas influências sobrenaturais, sem invulnerabilidade ou imunidade geral."
      ] },
      { titulo: "Dos Registros da Última Vigília", livro: CAPITULOS_AUREL }
    ]
  },
  draco: {
    rpg: { raca: "Dragão do mar abissal", idade: "?", profissao: "Cozinheiro" },
    nome: "Drago", sub: "Dragão do mar abissal", cor: "azul", img: "assets/img/personagens/draco.png",
    info: [["Origem", "Reino de Drakomar"]],
    secoes: [{ titulo: "O Dragão do Abismo", paragrafos: [
      "\"Sou um dragão do mar abissal e vivo nos fundos do mar, no reino de Drakomar. Um certo dia, apareceu um humano na minha vila: um vendedor de comida da superfície. Desde então, fiquei apaixonado por cozinhar. Testei muitas receitas e comecei a sonhar em explorar a superfície para aprender mais sobre os humanos e a comida deles.",
      "Assim, parti para a superfície e cheguei a uma vila costeira chamada Nova Aurora. Carrego o meu próprio desejo: aprender os segredos da cozinha humana.\""
    ] }]
  },
  gabriel: {
    rpg: { raca: "Anão", idade: "?", profissao: "Fazendeiro (diz ele)" },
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
  vcp: {
    rpg: { raca: "?", idade: "?", profissao: "Ferreiro" },
    arma: "espada_vcp", nome: "VCP", sub: "Ferreiro de fogo", cor: "vermelho", img: "assets/img/personagens/vcp.png",
    frase: "Sem saber se foi salvo ou exilado.",
    secoes: [
      { titulo: "Quem é", paragrafos: [
        "Um ferreiro com magias de fogo. Sua espada pode emitir magma, e ele é forte o suficiente para carregar essa espada pesada e um escudo que aguenta tudo."
      ] },
      { titulo: "História", paragrafos: [
        "Vem de uma família de ferreiros da capital. Nunca se destacaram por terem os equipamentos mais poderosos ou os mais bonitos, porém todos eles eram feitos com todo esforço possível, pelo amor à forja que era passado de geração em geração, tornando incontestável a qualidade de cada equipamento.",
        "O VCP cresceu nessa família e foi ensinado desde pequeno a transformar um pedaço de metal em um equipamento de qualidade. Quando se tornou adulto, sucedeu a forja da família e criava equipamentos para qualquer um que pagasse pelo serviço, seja nobre, civil ou criminoso.",
        "Um dia, pessoas insatisfeitas com o rei o procuraram para forjar as armas da revolução. O pagamento era bom, então ele aceitou sem pensar duas vezes. Mas a revolução não durou muito: a organização foi descoberta pelo império e todos os seus integrantes foram presos, inclusive ele.",
        "\"Quando eu estava na prisão, esperando meu julgamento e minha provável execução, repentinamente acordei dentro de um navio junto de pessoas desconhecidas, sem saber para onde estava indo e sem saber se fui salvo ou exilado.\""
      ] },
      { titulo: "Arma: espada e escudo", paragrafos: [
        "Uma espada pesada que emite magma e um escudo que aguenta tudo."
      ] }
    ]
  },
  xynolote: {
    rpg: { raca: "Meio axolote, meio humano", idade: "?", profissao: "Alquimista" },
    nome: "Xynolote", sub: "Meio axolote, alquimista", cor: "roxo", arma: "sais_glacier",
    secoes: [
      { titulo: "História", paragrafos: [
        "Xynolote nasceu de um ovo, numa lagoa seca. Meio axolote e meio humano, cresceu escondido perto de uma vila, vivendo do que encontrava à noite pelos becos, e achava que essa era a sua natureza.",
        "Tudo mudou numa noite de lua cheia, quando conheceu Noelle à beira de um riacho. Ela também era meio axolote e vivia escondida, mas sonhava em ser humana e viver de verdade. Procurou o alquimista da vila atrás disso e acabou transformada num pequeno axolote pálido.",
        "Xynolote fugiu com os grimórios do alquimista e com Noelle num jarro às costas, decidido a aprender alquimia para trazê-la de volta. Quase morreu na neve, mas foi acolhido em Glacier por Baltazar, o Fulgurante, Senhor dos Sete Flocos, que lhe ensinou o que sabia em troca de casa limpa, roupa lavada e comida pronta.",
        "Vendo Noelle envelhecer, aceitou um ritual antigo: pôr no próprio corpo os cristais que nascem em Glacier, para que a magia da cidade vivesse nele. Levou cinco semanas para conseguir se levantar.",
        "Baltazar já não tinha como ensinar o resto e o mandou para uma cidade mais especializada em seres como ele: Nova Aurora. Xynolote partiu com os grimórios e com Noelle, contando a ela sobre um lugar que nenhum dos dois conhecia."
      ] }
    ]
  },
  gusta: {
    rpg: { raca: "Tiefling", idade: "?", profissao: "Bruxo ritualístico" },
    nome: "Gusta", sub: "Tiefling, bruxo ritualístico", cor: "azul", arma: "grimorio_gusta",
    info: [["Origem", "Pinho-Torto, um vilarejo pequeno e afastado"]],
    secoes: [{ titulo: "Sobre", paragrafos: [
      "Fez um pacto com uma entidade que não sabe identificar: num ritual incompleto, algo respondeu do outro lado do véu. Naquela noite, a energia da entidade tomou conta do seu velho caderno de rituais: o couro escureceu, rachou e começou a pulsar. Hoje ele é o Grimório Vivo do Pacto.",
      "Foi para Aurora atrás de materiais raros, segredos esquecidos e pistas de quem está do outro lado da dívida."
    ] }]
  },
  capy: {
    rpg: { raca: "Capivara", idade: "?", profissao: "Alquimista" },
    nome: "Capy", sub: "Capivara alquimista", cor: "verde", arma: "capy_alquimia",
    secoes: [{ titulo: "Sobre", paragrafos: ["Alquimista. As poções dele forçam o organismo de quem respira, e a exaustão vem no fim. Nos outros, não nele.", "O bracelete e a bolsa nasceram no dia em que a máscara dele explodiu. O resto da história ainda não foi escrito."] }]
  },
  pietro: {
    rpg: { raca: "?", idade: "?", profissao: "Taumaturgo" },
    nome: "Pietro", sub: "Taumaturgo de Solaria", cor: "amarelo", arma: "grimorio_dois_ceus",
    secoes: [{ titulo: "Sobre", paragrafos: ["Constrói máquinas movidas a mana.", "Cresceu na oficina dos pais, em Solaria. Foi lá que eles lhe entregaram um livro adormecido, que só acordou durante um eclipse, num templo em ruínas de Aurora: o Grimório dos Dois Céus."] }]
  },
  lumen: {
    rpg: { raca: "?", idade: "?", profissao: "Engenheiro" },
    nome: "Lumen", sub: "Engenheiro", cor: "azul", arma: "nanobos",
    secoes: [{ titulo: "Sobre", paragrafos: ["Veio de outra realidade, onde o NanoBo's já foi inventado. Não sabe lutar, então a arma luta de um jeito mais defensivo."] }]
  },
  samanta: {
    rpg: { raca: "Humana (desde a travessia)", idade: "?", profissao: "Botanista" },
    nome: "Samanta", sub: "Botanista", cor: "verde", arma: "relicario_verdejante", img: "assets/img/armas/relicario_verdejante.png",
    secoes: [
      { titulo: "História", paragrafos: [
        "Samanta veio de outro mundo, onde era conhecida pela generosidade. Quando soube do período delicado que Nova Aurora vivia, decidiu ir ajudar. A travessia entre os mundos a deixou humana.",
        "Em Nova Aurora, estuda plantas, alquimia e artes mágicas. Cuida da própria estufa, prepara poções medicinais e faz encantamentos de cura."
      ] },
      { titulo: "Arma: Relicário Verdejante", paragrafos: [
        "Ela tinha uma única flor, e a usou para curar um desconhecido. Na estufa morta nasceu um broto, e o broto virou o cajado."
      ] }
    ]
  },
  bibi: {
    rpg: { raca: "Humano", idade: "Aparenta 40 a 50", profissao: "Samurai" },
    nome: "Bibi Altruísta", sub: "O Samurai das Flores", cor: "rosa", arma: "kaede_no_omoi", img: "assets/img/armas/kaede_no_omoi.png",
    frase: "A jornada de Bibi não é recuperar o passado, e sim descobrir o que ainda pode florescer.",
    info: [["Origem", "Shizunami, uma província costeira"], ["Mestre", "Miyamoto Musashi"]],
    secoes: [
      { titulo: "Shizunami e Kaede", paragrafos: [
        "Bibi nunca desejou ser guerreiro. Em Shizunami, vivia da terra e do mar, e foi perto da floresta que conheceu Kaede, um espírito da natureza. Os dois se casaram e dividiram uma vida simples.",
        "Essa paz acabou quando os capangas de Cornélia tomaram a região, descobriram quem Kaede era e a levaram. Bibi tentou reagir, mas não sabia lutar."
      ] },
      { titulo: "O discípulo de Musashi", paragrafos: [
        "Quase morto e ainda agarrado à espada, foi encontrado por Miyamoto Musashi, que o ensinou a lutar e a não deixar a dor decidir quem ele se tornaria. Bibi treinava em segredo com duas lâminas: \"Porque talvez uma não seja suficiente para proteger tudo aquilo que amo.\"",
        "Na hora da partida, o mestre lhe confiou uma antiga espada sua, que Bibi chamou de Tsugikage, a Sombra do Legado."
      ] },
      { titulo: "Kaede e Flora", paragrafos: [
        "Anos depois, Bibi resgatou Kaede, mas o cativeiro e o veneno já a tinham enfraquecido. Viveram juntos o tempo que restava. Antes de morrer, ela lhe deu uma semente e um pedido: que a vida que nascesse dali fosse livre para ser ela mesma.",
        "Da semente nasceu Flora. Ela não é Kaede que voltou, e sim uma nova existência. Foi Flora quem guiou Bibi até Nova Aurora."
      ] },
      { titulo: "Nova Aurora", paragrafos: [
        "Bibi tinha deixado a guerra para trás, mas voltou a erguer a espada para proteger as pessoas que começavam a construir um lar ali. Com a madeira e os minerais que Flora oferecia, criou a Kaede no Omoi, Os Sentimentos de Kaede.",
        "O tempo perto da essência de Kaede parou o seu envelhecimento: viveu muito mais do que aparenta, mas continua podendo se ferir, adoecer e morrer."
      ] },
      { titulo: "Armas", lista: [
        "Kaede no Omoi, Os Sentimentos de Kaede: a katana rosada, na mão direita.",
        "Tsugikage, Sombra do Legado: a lâmina curta e escura, segurada para trás na mão esquerda."
      ] }
    ]
  },
  arquimago: {
    rpg: { raca: "?", idade: "?", profissao: "Arquimago" },
    nome: "Arquimago", sub: "O portador das três orbes", cor: "azul", arma: "orbes_destino", img: "assets/img/armas/orbes_destino.png",
    secoes: [
      { titulo: "História", paragrafos: [
        "Antes de as eras atuais começarem, os antigos círculos de magia dividiam o conhecimento em escolas separadas, por medo do que aconteceria se uma única mente reunisse todas elas. Os poucos que tentaram fundir o frio, o raio e o fogo tiveram o corpo partido pela própria energia.",
        "Num vale de Nova Aurora, o Arquimago encontrou os três brigando por território e, com muita magia, selou todos no colar de metal negro que levava no pescoço. Desde então as três orbes giram em volta dele: Algor, o gelo que paralisa; Fulgor, a tempestade que rasga o céu; e Ardor, o fogo que reduz tudo a cinzas. Elas reconheceram nele o único portador capaz de suportar o peso da conjuração completa.",
        "Cada vez que as esferas mudam de posição no ar, uma nova fórmula nasce, sem depender de preces ou aliados. O arsenal dele não existe para curar ou proteger ninguém na retaguarda, mas para apagar qualquer ameaça do mapa.",
        "O preço desse domínio é o próprio vínculo: se um dia o colar for arrancado do seu pescoço, as três orbes se apagam e o silêncio retorna aos grimórios até que a relíquia volte às mãos de seu único dono."
      ] }
    ]
  },
  wosm: {
    rpg: { raca: "?", idade: "28", profissao: "Monge" },
    nome: "Wosm", sub: "Monge da Ca'ahp-Oei'rah", cor: "amarelo", arma: "cores_do_monge",
    info: [["Idade", "28 anos"]],
    secoes: [
      { titulo: "História", paragrafos: null, daArma: true },
      { titulo: "Habilidades (da ficha)", lista: [
        "A Arte Reativa: passiva com tempo de carga; prestando atenção no inimigo, esquiva e nega o 2º golpe. Pode ser ensinada.",
        "Ginga: posição de defesa que aumenta a defesa e o alcance, mas reduz o movimento pela metade.",
        "Meia Lua: giro com chute na têmpora, crítico, que joga o alvo para o lado com tontura e lentidão.",
        "Fervor da Roda: quanto mais golpes seguidos, maior o dano do golpe especial, até 1,3x."
      ] }
    ]
  },
  oldcat: {
    rpg: { raca: "?", idade: "?", profissao: "Ferreiro arcano" },
    nome: "OldCat", sub: "Ferreiro arcano", cor: "laranja", arma: "martelo_oldcat",
    secoes: [{ titulo: "Sobre", paragrafos: ["Ferreiro arcano. A runa do seu martelo leva o nome de Fenna, sua falecida esposa."] }]
  },
  morth: {
    rpg: { raca: "?", idade: "?", profissao: "Artífice" },
    nome: "Morth", sub: "Artífice", cor: "laranja",
    secoes: [{ titulo: "Sobre", paragrafos: ["Pai de Wosm. Um pouco distante em personalidade, mas sempre presente na infância do filho, que guarda dele memórias calorosas, protetoras e de confiança. Wosm trabalhou com ele desde cedo."] }]
  },
  fenna: {
    rpg: { raca: "?", idade: "?", profissao: "?" },
    nome: "Fenna", sub: "Falecida", cor: "roxo", arma: "martelo_oldcat",
    secoes: [{ titulo: "Sobre", paragrafos: ["Falecida esposa de OldCat. A Runa da Lágrima de Fenna, no topo do martelo, leva o seu nome."] }]
  }
};
