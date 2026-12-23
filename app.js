// Monta o site a partir de dados.js. Não precisa mexer aqui para mudar textos.

const REPO = "schifta/sumeryy_";

function esc(texto) {
  return String(texto).replace(/[&<>"']/g, (c) => (
    { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]
  ));
}

function imagemDaArma(arma) {
  const simbolo = `<span class="simbolo" aria-hidden="true">${esc(arma.simbolo || "✦")}</span>`;
  if (arma.img) {
    // Se a imagem não carregar, mostra o símbolo da arma no lugar
    return `<img src="${esc(arma.img)}" alt="${esc(arma.nome)}" class="${arma.pixel ? "pixel" : ""}" loading="lazy"
      onerror="this.outerHTML=this.dataset.reserva" data-reserva="${esc(simbolo)}">`;
  }
  return simbolo;
}

// ------------------------------------------------------------ Downloads
// Procura a release mais nova do repositório e liga os botões aos arquivos.
// Arquivo com "server" ou "servidor" no nome vai para o botão do servidor;
// o primeiro .mrpack ou .zip que sobrar vai para o botão do modpack.
async function carregarDownloads() {
  const aviso = document.getElementById("versao");
  try {
    const resp = await fetch(`https://api.github.com/repos/${REPO}/releases/latest`);
    if (!resp.ok) throw new Error("sem release");
    const release = await resp.json();
    aviso.textContent = `Versão mais nova: ${release.name || release.tag_name}`;

    const arquivos = release.assets || [];
    const ehServidor = (a) => /server|servidor/i.test(a.name);
    const servidor = arquivos.find(ehServidor);
    const cliente = arquivos.find((a) => !ehServidor(a) && /\.(mrpack|zip)$/i.test(a.name));

    ligarBotao("dl-cliente", cliente);
    ligarBotao("dl-servidor", servidor);
  } catch (e) {
    aviso.textContent = "Os arquivos ainda não foram publicados. Volte em breve!";
  }
}

function ligarBotao(id, arquivo) {
  if (!arquivo) return;
  const botao = document.getElementById(id);
  const mb = (arquivo.size / 1024 / 1024).toFixed(0);
  botao.href = arquivo.browser_download_url;
  botao.textContent = `Baixar (${mb} MB)`;
  botao.classList.remove("desativado");
  botao.removeAttribute("aria-disabled");
}

// ------------------------------------------------------------ Mapa mental
function montarMapa() {
  const area = document.getElementById("mapa-nos");
  const porId = Object.fromEntries(LORE_NOVA_AURORA.nos.map((n) => [n.id, n]));

  // Linhas primeiro, para ficarem atrás dos nós
  const ns = "http://www.w3.org/2000/svg";
  const svg = document.createElementNS(ns, "svg");
  svg.setAttribute("aria-hidden", "true");
  for (const [de, para] of LORE_NOVA_AURORA.ligacoes) {
    const a = porId[de], b = porId[para];
    const linha = document.createElementNS(ns, "line");
    linha.setAttribute("x1", a.x + "%"); linha.setAttribute("y1", a.y + "%");
    linha.setAttribute("x2", b.x + "%"); linha.setAttribute("y2", b.y + "%");
    linha.dataset.de = de; linha.dataset.para = para;
    svg.appendChild(linha);
  }
  area.appendChild(svg);

  for (const no of LORE_NOVA_AURORA.nos) {
    const botao = document.createElement("button");
    botao.className = `no ${no.tipo}`;
    botao.style.left = no.x + "%";
    botao.style.top = Math.min(no.y, 94) + "%";
    botao.dataset.id = no.id;
    botao.innerHTML = esc(no.titulo) + (no.subtitulo ? `<small>${esc(no.subtitulo)}</small>` : "");
    botao.addEventListener("click", () => mostrarNo(no));
    area.appendChild(botao);
  }

  mostrarNo(porId.nova_aurora);
}

function mostrarNo(no) {
  document.querySelectorAll(".no").forEach((b) => b.classList.toggle("ativo", b.dataset.id === no.id));
  document.querySelectorAll(".mapa line").forEach((l) =>
    l.classList.toggle("ativa", l.dataset.de === no.id || l.dataset.para === no.id));

  const tipos = { centro: "Lugar", lugar: "Lugar", personagem: "Personagem", grupo: "Grupo", armas: "Armas" };
  let html = `<p class="tipo">${tipos[no.tipo] || ""}</p><h3>${esc(no.titulo)}</h3><p>${esc(no.texto)}</p>`;

  if (no.arma) {
    const arma = ARMAS.find((a) => a.id === no.arma);
    html += `<p><a href="#armas" class="ligacao" data-arma="${esc(arma.id)}">Arma: ${esc(arma.nome)} →</a></p>`;
  }
  if (no.link) html += `<p><a href="${esc(no.link)}">${esc(no.linkTexto)} →</a></p>`;

  const painel = document.getElementById("mapa-painel");
  painel.innerHTML = html;
  const link = painel.querySelector("[data-arma]");
  if (link) link.addEventListener("click", (e) => { e.preventDefault(); abrirWiki(link.dataset.arma); });
}

// ------------------------------------------------------------ Armas
function montarArmas() {
  const grade = document.getElementById("grade-armas");
  for (const arma of ARMAS) {
    const cartao = document.createElement("button");
    cartao.className = "arma";
    cartao.style.setProperty("--cor", arma.cor);
    cartao.innerHTML = `
      <div class="imagem">${imagemDaArma(arma)}</div>
      <h3>${esc(arma.nome)}</h3>
      <p class="tipo">${esc(arma.tipo)}</p>`;
    cartao.addEventListener("click", () => abrirWiki(arma.id));
    grade.appendChild(cartao);
  }
}

let wikiNivel = 5;

function abrirWiki(id) {
  const arma = ARMAS.find((a) => a.id === id);
  if (!arma) return;
  const wiki = document.getElementById("wiki");
  wiki.style.setProperty("--cor", arma.cor);


  let html = `
    <div class="wiki-topo">
      <div class="imagem">${imagemDaArma(arma)}</div>
      <div>
        <p class="tipo">${esc(arma.tipo)}${arma.dono ? " · de " + esc(arma.dono) : ""}</p>
        <h2>${esc(arma.nome)}</h2>
        <p>${esc(arma.resumo)}</p>
      </div>
    </div>`;

  if (arma.descricao) html += `<p class="descricao">${esc(arma.descricao)}</p>`;

  html += `<h4>História</h4>`;
  html += arma.lore
    ? arma.lore.map((p) => `<p>${esc(p)}</p>`).join("")
    : `<p class="vazio">História ainda não escrita.</p>`;

  if (arma.partes) {
    html += `<h4>Partes</h4><table>` +
      arma.partes.map(([n, d]) => `<tr><th>${esc(n)}</th><td>${esc(d)}</td></tr>`).join("") +
      `</table>`;
  }

  const bal = typeof BAL !== "undefined" && BAL.porId[arma.id];
  const nivel = wikiNivel;
  if (arma.habilidades.length) {
    html += `<h4>Habilidades</h4>` + arma.habilidades.map((h) =>
      `<div class="habilidade"><b>${esc(h.nome)}</b><span>${esc(h.desc)}</span></div>`).join("");
  } else if (bal) {
    html += `<h4>Habilidades (nível ${nivel})</h4>` + bal.ab.map((a) =>
      `<div class="habilidade"><b>${esc(a[0])}</b><span>${esc(BAL.T(a[1], nivel))}</span></div>`).join("");
  }

  if (bal) {
    const lv = [1, 2, 3, 4, 5];
    html += `<h4>Balanceamento</h4><div class="niveis" role="group" aria-label="Nível">Nível ${lv.map((l) =>
      `<button type="button" data-nivel="${l}" aria-pressed="${l === nivel}">${l}</button>`).join("")}</div>`;
    html += `<div class="rolagem"><table><tr><th></th>${lv.map((l) => `<th class="num${l === nivel ? " on" : ""}">Nv ${l}</th>`).join("")}</tr>` +
      bal.st.map((r) => `<tr><td>${esc(r[1])}</td>${lv.map((l) => `<td class="num${l === nivel ? " on" : ""}">${BAL.unit(BAL.v(r[0], l), r[2])}</td>`).join("")}</tr>`).join("") +
      (bal.fx.length ? `<tr><th colspan="6" class="fixo">Iguais em todo nível</th></tr>` + bal.fx.map((r) =>
        `<tr><td>${esc(r[1])}</td><td class="num" colspan="5">${BAL.unit(BAL.v(r[0], 1), r[2])}</td></tr>`).join("") : "") +
      `</table></div><p class="nota">Valores atuais da configuração do mod (11/12). O admin pode mudar em jogo com /schiftaswords.</p>`;
    html += `<h4>Como sobe de nível</h4><p>${esc(bal.how)}</p>`;
  } else if (arma.numeros.length) {
    html += `<h4>Números</h4><table><tr><th></th><th class="num">Nível 1</th><th class="num">Nível 5</th></tr>` +
      arma.numeros.map(([n, a, b]) => `<tr><td>${esc(n)}</td><td class="num">${esc(a)}</td><td class="num">${esc(b)}</td></tr>`).join("") +
      `</table><p class="nota">Valores da configuração do mod. Podem mudar com o balanceamento.</p>`;
  }

  if (!bal) html += `<h4>Evolução</h4><p>${esc(arma.evolucao)}</p>`;

  document.getElementById("wiki-conteudo").innerHTML = html;
  document.querySelectorAll("#wiki-conteudo [data-nivel]").forEach((b) => b.addEventListener("click", () => {
    wikiNivel = +b.dataset.nivel;
    const topo = document.getElementById("wiki").scrollTop;
    abrirWiki(id);
    document.getElementById("wiki").scrollTop = topo;
  }));
  if (!wiki.open) { wiki.showModal(); wiki.scrollTop = 0; }
}

// Ficha de personagem (mapa grande): usa a mesma janela da wiki
function abrirFicha(id) {
  const f = FICHAS[id];
  if (!f) return;
  const corF = (typeof CORES !== "undefined" && CORES[f.cor]) || f.cor;
  const arma = f.arma && ARMAS.find((a) => a.id === f.arma);
  const wiki = document.getElementById("wiki");
  wiki.style.setProperty("--cor", corF);

  const retrato = f.img
    ? `<img src="${esc(f.img)}" alt="${esc(f.nome)}" style="object-fit:cover">`
    : `<span class="simbolo" style="--cor:${esc(corF)}">${esc(f.nome[0])}</span>`;
  let html = `<div class="wiki-topo"><div class="imagem">${retrato}</div>
    <div><p class="tipo">Personagem</p><h2>${esc(f.nome)}</h2><p>${esc(f.sub || "")}</p></div></div>`;
  if (f.frase) html += `<p class="descricao">“${esc(f.frase)}”</p>`;
  if (f.rpg) {
    const r = f.rpg, at = r.atributos || {};
    const nomes = ["Força", "Destreza", "Constituição", "Intelecto", "Sabedoria", "Carisma"];
    html += `<table class="ficha-rpg"><tr><th>Raça</th><td>${esc(r.raca || "?")}</td></tr><tr><th>Idade</th><td>${esc(r.idade || "?")}</td></tr><tr><th>Profissão</th><td>${esc(r.profissao || "?")}</td></tr></table>`;
    html += `<div class="atributos">${nomes.map((n) => `<div><span>${n}</span><b>${esc(at[n] ?? "?")}</b></div>`).join("")}</div>`;
  }
  if (f.info) html += `<table>${f.info.filter(([k]) => !(f.rpg && k === "Idade")).map(([k, v]) => `<tr><th>${esc(k)}</th><td>${esc(v)}</td></tr>`).join("")}</table>`;
  for (const s of f.secoes) {
    html += `<h4>${esc(s.titulo)}</h4>`;
    const paragrafos = s.daArma && arma ? arma.lore : s.paragrafos;
    if (paragrafos) html += paragrafos.map((p) => `<p>${esc(p)}</p>`).join("");
    if (s.lista) html += `<ul>${s.lista.map((l) => `<li>${esc(l)}</li>`).join("")}</ul>`;
    if (s.livro) {
      html += `<details class="livro"><summary>Ler o livro completo</summary>` +
        s.livro.map((c) => `<h5>${esc(c.titulo)}</h5>` + c.paragrafos.map((p) => `<p>${esc(p)}</p>`).join("")).join("") +
        `</details>`;
    }
  }
  if (f.downloads) {
    html += `<h4>Downloads</h4>` + f.downloads.map(([nome, url]) =>
      `<p><a class="botao" href="${esc(url)}" download>⬇ ${esc(nome)}</a></p>`).join("") +
      `<p class="nota">Coloque o arquivo na pasta <code>player_models</code> da instância e escolha o modelo no menu do Customizable Player Models.</p>`;
  }
  if (arma) html += `<p style="margin-top:20px"><button class="botao" data-abrir-arma="${esc(arma.id)}">Ver a arma: ${esc(arma.nome)}</button></p>`;

  document.getElementById("wiki-conteudo").innerHTML = html;
  const botao = wiki.querySelector("[data-abrir-arma]");
  if (botao) botao.addEventListener("click", () => abrirWiki(botao.dataset.abrirArma));
  if (!wiki.open) wiki.showModal();
  wiki.scrollTop = 0;
}

function prepararWiki() {
  const wiki = document.getElementById("wiki");
  wiki.querySelector(".fechar").addEventListener("click", () => wiki.close());
  // Clicar fora da caixa fecha
  wiki.addEventListener("click", (e) => { if (e.target === wiki) wiki.close(); });
}

// ------------------------------------------------------------ Skins CPM (das fichas)
function montarSkins() {
  const lista = document.getElementById("lista-skins");
  for (const f of Object.values(FICHAS)) {
    for (const [nome, url] of f.downloads || []) {
      const item = document.createElement("li");
      item.innerHTML = `<a href="${esc(url)}" download>${esc(f.nome)}</a><span class="versao-mod">${esc(nome)}</span>`;
      lista.appendChild(item);
    }
  }
}

// ------------------------------------------------------------ Mods manuais
function montarManuais() {
  const lista = document.getElementById("lista-manuais");
  const ordenados = [...MODS_MANUAIS].sort((x, y) => (x.lado === y.lado ? x.nome.localeCompare(y.nome) : x.lado === "ambos" ? -1 : 1));
  for (const mod of ordenados) {
    const busca = "https://www.curseforge.com/minecraft/search?class=mc-mods&search=" + encodeURIComponent(mod.nome);
    const item = document.createElement("li");
    item.innerHTML = `<a href="${busca}" target="_blank" rel="noopener">${esc(mod.nome)}</a>
      <span class="versao-mod">${esc(mod.versao)}</span>
      <span class="selo ${mod.lado === "ambos" ? "obrigatorio" : ""}">${mod.lado === "ambos" ? "obrigatório" : "opcional"}</span>`;
    lista.appendChild(item);
  }
}

// Cada página só tem algumas partes: monta só o que existe nela.
const existe = (id) => document.getElementById(id);
if (existe("lista-manuais")) montarManuais();
if (existe("lista-skins")) montarSkins();
if (existe("mapa-nos")) montarMapa();
if (existe("grade-armas")) montarArmas();
if (existe("wiki")) prepararWiki();
if (existe("versao")) carregarDownloads();

// ------------------------------------------------------------ Bancadas (mapa grande)
function abrirBancada(id) {
  const wiki = document.getElementById("wiki");
  wiki.style.setProperty("--cor", "#ff9a3a");
  let html;
  if (id === "petala") {
    html = `<div class="bancada-topo">${BAL.craft(["W","N","E","N","Ns","N","E","N","W"])}<div><p class="tipo">Item de evolução</p><h2>Pétala de Lírio Negro</h2>
      <p>Receita na bancada de trabalho comum. Cada pétala sobe a Black Lily um nível: segure a espada, ponha a pétala na mão secundária, agache e clique com o botão direito.</p></div></div>`;
  } else {
    const s = BAL.S.find((x) => x.id === id);
    if (!s) return;
    html = `<div class="bancada-topo">${s.g ? BAL.craft(s.g) : ""}<div><p class="tipo">Bancada</p><h2>${s.n}</h2><p>${s.who}</p></div></div>
      <ul>${s.facts.map((x) => `<li>${x}</li>`).join("")}</ul>${s.more()}`;
  }
  document.getElementById("wiki-conteudo").innerHTML = `<div class="bancada">${html}</div>`;
  if (!wiki.open) wiki.showModal();
  wiki.scrollTop = 0;
}
