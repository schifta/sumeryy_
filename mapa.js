// Mapa grande: monta os cartões de MAPA_GRANDE (dados.js) num quadro que arrasta e dá zoom.

const quadro = document.getElementById("quadro");
const mundo = document.getElementById("mundo");
const svg = document.getElementById("linhas");

const vista = { x: 0, y: 0, zoom: 1 };
const ZOOM_MIN = 0.2, ZOOM_MAX = 2.5;

function aplicarVista() {
  mundo.style.transform = `translate(${vista.x}px, ${vista.y}px) scale(${vista.zoom})`;
  // O pontilhado do fundo acompanha o movimento, como no Miro
  const passo = 28 * vista.zoom;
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

// ------------------------------------------------------------ Cartões
function montarCartoes() {
  for (const c of MAPA_GRANDE.cartoes) {
    const el = document.createElement("div");
    const tipo = c.tipo || "normal";
    el.className = `cartao-mapa ${tipo === "arma" ? "arma-mapa" : tipo}`;
    el.style.left = c.x + "px";
    el.style.top = c.y + "px";
    el.style.setProperty("--cor", RAMOS[c.ramo].cor);

    if (tipo === "arma") {
      const arma = ARMAS.find((a) => a.id === c.arma);
      el.style.setProperty("--cor-arma", arma.cor);
      el.innerHTML = `<div class="imagem">${imagemDaArma(arma)}</div><h3>${esc(arma.nome)}</h3><small>${esc(arma.tipo)}</small>`;
      el.dataset.arma = arma.id;
    } else {
      let html = `<h3>${esc(c.titulo)}</h3>`;
      if (c.texto) html += c.texto.map((t) => `<p>${esc(t)}</p>`).join("");
      if (c.lista) html += `<ul>${c.lista.map((t) => `<li>${esc(t)}</li>`).join("")}</ul>`;
      el.innerHTML = html;
    }
    mundo.appendChild(el);
  }
}

// Linhas curvas entre os cartões, na cor do ramo do cartão de destino
function montarLinhas() {
  const porId = Object.fromEntries(MAPA_GRANDE.cartoes.map((c) => [c.id, c]));
  const ns = "http://www.w3.org/2000/svg";
  for (const [de, para] of MAPA_GRANDE.ligacoes) {
    const a = porId[de], b = porId[para];
    const dx = (b.x - a.x) * 0.5, dy = (b.y - a.y) * 0.5;
    // Curva sai na horizontal ou na vertical, conforme a direção principal
    const d = Math.abs(dx) >= Math.abs(dy)
      ? `M ${a.x} ${a.y} C ${a.x + dx} ${a.y}, ${b.x - dx} ${b.y}, ${b.x} ${b.y}`
      : `M ${a.x} ${a.y} C ${a.x} ${a.y + dy}, ${b.x} ${b.y - dy}, ${b.x} ${b.y}`;
    const caminho = document.createElementNS(ns, "path");
    caminho.setAttribute("d", d);
    caminho.setAttribute("stroke", RAMOS[b.ramo].cor);
    svg.appendChild(caminho);
  }
}

function montarLegenda() {
  document.getElementById("legenda").innerHTML = Object.values(RAMOS)
    .filter((r) => r.nome !== "Nova Aurora")
    .map((r) => `<span style="--cor:${r.cor}"><i></i>${esc(r.nome)}</span>`).join("");
}

// Enquadra todos os cartões na tela
function ajustar() {
  const xs = MAPA_GRANDE.cartoes.map((c) => c.x), ys = MAPA_GRANDE.cartoes.map((c) => c.y);
  const margem = 180;
  const minX = Math.min(...xs) - margem, maxX = Math.max(...xs) + margem;
  const minY = Math.min(...ys) - margem, maxY = Math.max(...ys) + margem;
  const r = quadro.getBoundingClientRect();
  vista.zoom = Math.min(r.width / (maxX - minX), r.height / (maxY - minY), 1);
  vista.x = (r.width - (maxX - minX) * vista.zoom) / 2 - minX * vista.zoom;
  vista.y = (r.height - (maxY - minY) * vista.zoom) / 2 - minY * vista.zoom;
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
  const cartao = e.target.closest("[data-arma]");
  if (ponteiros.size === 1) armaTocada = cartao ? cartao.dataset.arma : null;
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
  if (e.type === "pointerup" && ponteiros.size === 1 && armaTocada && moveu < 6) abrirWiki(armaTocada);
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

montarLinhas();
montarCartoes();
montarLegenda();
ajustar();
