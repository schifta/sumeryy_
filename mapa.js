// Mapa grande: monta as seções de SECOES_MAPA (dados.js) num quadro que arrasta e dá zoom.

const quadro = document.getElementById("quadro");
const mundo = document.getElementById("mundo");

const vista = { x: 0, y: 0, zoom: 1 };
const ZOOM_MIN = 0.2, ZOOM_MAX = 2.5;

function aplicarVista() {
  mundo.style.transform = `translate(${vista.x}px, ${vista.y}px) scale(${vista.zoom})`;
  // O pontilhado do fundo acompanha o movimento, como no Miro
  const passo = 48 * vista.zoom;
  quadro.style.backgroundSize = `${passo}px ${passo}px`;
  quadro.style.backgroundPosition = `${vista.x}px ${vista.y}px`;
}

// Zoom mantendo fixo o ponto (px, py) da tela
function zoomEm(fator, px, py) {
  const novo = Math.min(ZOOM_MAX, Math.max(ZOOM_MIN, vista.zoom * fator));
  const real = novo / vista.zoom;
  vista.x = px - (px - vista.x) * real;
  vista.y = py - (py - vista.y) * real;
  vista.zoom = novo;
  aplicarVista();
}

// ------------------------------------------------------------ Seções
const cor = (nome) => CORES[nome] || nome || "#ffffff";

// [[palavra|cor]] vira palavra colorida
function colorir(texto) {
  return esc(texto).replace(/\[\[(.+?)\|(.+?)\]\]/g, (_, p, c) => `<mark style="--c:${cor(c)}">${p}</mark>`);
}

function cartaHtml(c) {
  const retrato = c.img
    ? `<img src="${esc(c.img)}" alt="" class="${c.pixel ? "pixel" : c.arma ? "" : "foto"}" onerror="this.outerHTML='<span class=inicial>${esc(c.simbolo || c.nome[0])}</span>'">`
    : `<span class="inicial">${esc(c.nome[0])}</span>`;
  const linhas = (c.linhas || []).map((l) => `<p>${esc(l)}</p>`).join("");
  const abre = c.ficha ? `data-ficha="${esc(c.ficha)}"` : c.arma ? `data-arma="${esc(c.arma)}"` : "";
  return `<div class="carta ${abre ? "clicavel" : ""}" style="--c:${cor(c.cor)}" ${abre}>
    <div class="retrato">${retrato}</div>
    <div class="nome">${esc(c.nome)}</div>
    ${c.sub ? `<div class="sub">${esc(c.sub)}</div>` : ""}
    <div class="linhas">${linhas}</div>
    ${abre ? `<span class="selo-wiki">${c.ficha ? "ver ficha" : "abrir wiki"}</span>` : ""}
  </div>`;
}

function cartaOculta(texto) {
  return `<div class="carta oculta" style="--c:#888">
    <div class="retrato"><span class="interrogacao">?</span></div>
    <div class="nome">${esc(texto)}</div>
  </div>`;
}

function montarSecoes() {
  for (const s of SECOES_MAPA) {
    let corpo = "";
    if (s.tipo === "texto") {
      corpo = `<div class="historia">${s.paragrafos.map((p) => `<p>${colorir(p)}</p>`).join("")}</div>`;
    } else if (s.tipo === "cartas") {
      corpo = `<div class="cartas">${s.cartas.map(cartaHtml).join("")}${cartaOculta("?????").repeat(s.vazias || 0)}</div>`;
    } else if (s.tipo === "lugares") {
      const revelados = s.cartas.map((l) => `<div class="lugar revelado" style="--c:${cor(l.cor)}">
          <div class="quadro-bege">⌂</div><div class="nome">${esc(l.nome)}</div>
          <div class="linhas">${(l.linhas || []).map(esc).join("<br>")}</div></div>`).join("");
      const vazios = `<div class="lugar" style="--c:#8a8a8a"><div class="quadro-bege">?</div><div class="nome">?????</div></div>`.repeat(s.vazias || 0);
      corpo = `<div class="lugares">${revelados}${vazios}</div>`;
    } else if (s.tipo === "armas") {
      const cartas = ARMAS.map((a) => cartaHtml({
        nome: a.nome, sub: a.tipo, cor: a.cor, arma: a.id, simbolo: a.simbolo,
        img: a.img, pixel: a.pixel, linhas: [a.resumo]
      }));
      corpo = `<div class="cartas">${cartas.join("")}${cartaOculta("Em breve").repeat(s.vazias || 0)}</div>`;
    } else if (s.tipo === "bancadas" && typeof BAL !== "undefined") {
      const itens = [...BAL.S.map((b) => ({ id: b.id, nome: b.n, g: b.g, linha: b.who.split(".")[0] + "." })),
        { id: "petala", nome: "Pétala de Lírio Negro", g: ["W","N","E","N","Ns","N","E","N","W"], linha: "Sobe a Black Lily um nível." }];
      corpo = `<div class="cartas bancadas">${itens.map((b) => `<div class="carta clicavel" style="--c:#ff9a3a" data-bancada="${b.id}">
        <div class="retrato">${b.g ? BAL.craft(b.g).replace(/<p class="leg">.*?<\/p>/, "") : '<span class="inicial">⚙</span>'}</div>
        <div class="nome">${esc(b.nome)}</div><div class="linhas"><p>${esc(b.linha)}</p></div><span class="selo-wiki">abrir wiki</span></div>`).join("")}</div>`;
    }

    const el = document.createElement("section");
    el.className = `secao ${s.largura === "cheia" ? "cheia" : ""}`;
    const logo = s.logo ? `<img class="logo" src="${esc(s.logo)}" alt="${esc(s.titulo)}">` : `<h2 class="logo logo-texto">${esc(s.titulo)}</h2>`;
    el.innerHTML = `${logo}<div class="secao-dentro">${corpo}</div>`;
    mundo.appendChild(el);
  }
  // Armas sem imagem: mostra o símbolo grande na cor da arma
  mundo.querySelectorAll(".carta[data-arma] .inicial").forEach((span) => {
    const arma = ARMAS.find((a) => a.id === span.closest(".carta").dataset.arma);
    span.textContent = arma.simbolo || arma.nome[0];
  });
}

// Enquadra o quadro inteiro na tela
function ajustar() {
  const r = quadro.getBoundingClientRect();
  const w = mundo.offsetWidth, h = mundo.offsetHeight;
  vista.zoom = Math.min(r.width / w, r.height / h, 1);
  vista.x = (r.width - w * vista.zoom) / 2;
  vista.y = (r.height - h * vista.zoom) / 2;
  aplicarVista();
}

// ------------------------------------------------------------ Arrastar e zoom
const ponteiros = new Map();
let distanciaPinca = 0;
let moveu = 0;
let armaTocada = null;

quadro.addEventListener("pointerdown", (e) => {
  quadro.setPointerCapture(e.pointerId);
  ponteiros.set(e.pointerId, { x: e.clientX, y: e.clientY });
  moveu = 0;
  const cartao = e.target.closest("[data-arma], [data-ficha], [data-bancada]");
  if (ponteiros.size === 1) armaTocada = cartao ? (cartao.dataset.ficha ? "ficha:" + cartao.dataset.ficha : cartao.dataset.bancada ? "bancada:" + cartao.dataset.bancada : cartao.dataset.arma) : null;
  quadro.classList.add("arrastando");
  if (ponteiros.size === 2) {
    const [p1, p2] = [...ponteiros.values()];
    distanciaPinca = Math.hypot(p1.x - p2.x, p1.y - p2.y);
  }
});

quadro.addEventListener("pointermove", (e) => {
  if (!ponteiros.has(e.pointerId)) return;
  const antes = ponteiros.get(e.pointerId);
  const agora = { x: e.clientX, y: e.clientY };
  ponteiros.set(e.pointerId, agora);

  if (ponteiros.size === 1) {
    vista.x += agora.x - antes.x;
    vista.y += agora.y - antes.y;
    moveu += Math.abs(agora.x - antes.x) + Math.abs(agora.y - antes.y);
    aplicarVista();
  } else if (ponteiros.size === 2) {
    // Pinça com dois dedos
    const [p1, p2] = [...ponteiros.values()];
    const dist = Math.hypot(p1.x - p2.x, p1.y - p2.y);
    const r = quadro.getBoundingClientRect();
    if (distanciaPinca) zoomEm(dist / distanciaPinca, (p1.x + p2.x) / 2 - r.left, (p1.y + p2.y) / 2 - r.top);
    distanciaPinca = dist;
    moveu = 999;
  }
});

function soltar(e) {
  // Toque rápido numa arma (sem arrastar) abre a wiki
  if (e.type === "pointerup" && ponteiros.size === 1 && armaTocada && moveu < 6) {
    if (armaTocada.startsWith("ficha:")) abrirFicha(armaTocada.slice(6));
    else if (armaTocada.startsWith("bancada:")) abrirBancada(armaTocada.slice(8));
    else abrirWiki(armaTocada);
  }
  armaTocada = null;
  ponteiros.delete(e.pointerId);
  distanciaPinca = 0;
  if (ponteiros.size === 0) quadro.classList.remove("arrastando");
}
quadro.addEventListener("pointerup", soltar);
quadro.addEventListener("pointercancel", soltar);

quadro.addEventListener("wheel", (e) => {
  e.preventDefault();
  const r = quadro.getBoundingClientRect();
  zoomEm(Math.exp(-e.deltaY * 0.0015), e.clientX - r.left, e.clientY - r.top);
}, { passive: false });

// Teclado: setas movem, + e - dão zoom, 0 enquadra tudo
quadro.addEventListener("keydown", (e) => {
  const r = quadro.getBoundingClientRect();
  const passos = { ArrowLeft: [60, 0], ArrowRight: [-60, 0], ArrowUp: [0, 60], ArrowDown: [0, -60] };
  if (passos[e.key]) { vista.x += passos[e.key][0]; vista.y += passos[e.key][1]; aplicarVista(); }
  else if (e.key === "+" || e.key === "=") zoomEm(1.2, r.width / 2, r.height / 2);
  else if (e.key === "-") zoomEm(1 / 1.2, r.width / 2, r.height / 2);
  else if (e.key === "0") ajustar();
});

document.getElementById("zoom-mais").onclick = () => { const r = quadro.getBoundingClientRect(); zoomEm(1.25, r.width / 2, r.height / 2); };
document.getElementById("zoom-menos").onclick = () => { const r = quadro.getBoundingClientRect(); zoomEm(0.8, r.width / 2, r.height / 2); };
document.getElementById("zoom-ajustar").onclick = ajustar;
window.addEventListener("resize", ajustar);

montarSecoes();
ajustar();
// A fonte chega depois e muda o tamanho do texto: enquadra de novo
if (document.fonts) document.fonts.ready.then(ajustar);
