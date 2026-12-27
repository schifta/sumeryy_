// Trilha sonora de Nova Aurora: músicas originais geradas no navegador (Web Audio).
// Cada personagem tem um tema (escala, andamento, timbre). Nenhum arquivo de áudio.
(function () {
  const ESCALAS = {
    menor: [0, 2, 3, 5, 7, 8, 10], maior: [0, 2, 4, 5, 7, 9, 11], dorico: [0, 2, 3, 5, 7, 9, 10],
    frigio: [0, 1, 3, 5, 7, 8, 10], lidio: [0, 2, 4, 6, 7, 9, 11], penta: [0, 3, 5, 7, 10], japones: [0, 1, 5, 7, 8]
  };
  // nome, nota base (MIDI), escala, bpm, timbre da melodia, densidade (0-1)
  const T = (nome, base, escala, bpm, onda, dens) => ({ nome, base, escala, bpm, onda, dens });
  const TEMAS = {
    padrao: T("Nova Aurora", 57, "dorico", 72, "triangle", 0.55),
    deus: T("Deus", 60, "lidio", 66, "sine", 0.5),
    summer: T("Summer", 62, "maior", 84, "triangle", 0.6),
    cornelia: T("Cornélia", 50, "frigio", 58, "sawtooth", 0.4),
    luminus: T("Luminus", 52, "menor", 76, "triangle", 0.55),
    slime_san: T("Slime San", 55, "dorico", 92, "square", 0.6),
    berreta: T("Berreta", 53, "frigio", 100, "square", 0.7),
    schifta: T("Schifta", 59, "menor", 80, "triangle", 0.65),
    suetam: T("Suetam", 61, "penta", 70, "sine", 0.5),
    c4rn3s: T("C4RN3S", 57, "maior", 110, "square", 0.7),
    biruta: T("Biruta", 54, "menor", 78, "sawtooth", 0.5),
    kaleu: T("Kaleu", 50, "menor", 62, "sawtooth", 0.45),
    aurel_veyr: T("Aurel Veyr", 52, "frigio", 64, "sine", 0.45),
    draco: T("Drago", 48, "dorico", 74, "triangle", 0.5),
    gabriel: T("Gabriel", 55, "maior", 96, "square", 0.6),
    vcp: T("VCP", 45, "frigio", 88, "sawtooth", 0.55),
    xynolote: T("Xynolote", 63, "japones", 68, "sine", 0.5),
    gusta: T("Gusta", 49, "frigio", 60, "sawtooth", 0.45),
    capy: T("Capy", 60, "penta", 104, "triangle", 0.65),
    pietro: T("Pietro", 58, "lidio", 76, "sine", 0.55),
    lumen: T("Lumen", 62, "lidio", 112, "square", 0.7),
    samanta: T("Samanta", 64, "lidio", 78, "triangle", 0.55),
    bibi: T("Bibi Altruísta", 59, "japones", 72, "sine", 0.5),
    arquimago: T("Arquimago", 51, "menor", 94, "square", 0.6),
    wosm: T("Wosm", 57, "japones", 64, "triangle", 0.45),
    oldcat: T("OldCat", 47, "dorico", 70, "triangle", 0.5),
    morth: T("Morth", 52, "dorico", 72, "triangle", 0.5),
    fenna: T("Fenna", 64, "menor", 56, "sine", 0.4)
  };

  let ctx, mestre, eco, atual = "padrao", tocando = false, passo = 0, proximo = 0, timer, rnd;
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const semente = (s) => { let h = 2166136261; for (const c of s) h = Math.imul(h ^ c.charCodeAt(0), 16777619); return () => ((h = Math.imul(h ^ (h >>> 15), 2246822507) >>> 0) / 4294967296); };

  function iniciarAudio() {
    ctx = new (window.AudioContext || window.webkitAudioContext)();
    mestre = ctx.createGain(); mestre.gain.value = Number(localStorage.getItem("na_vol") ?? 0.5) * 0.35;
    eco = ctx.createDelay(1); eco.delayTime.value = 0.33;
    const fb = ctx.createGain(); fb.gain.value = 0.35;
    const filtro = ctx.createBiquadFilter(); filtro.type = "lowpass"; filtro.frequency.value = 2200;
    eco.connect(fb); fb.connect(eco); eco.connect(filtro); filtro.connect(mestre); mestre.connect(ctx.destination);
  }

  function nota(t, midi, dur, onda, vol, comEco) {
    const o = ctx.createOscillator(), g = ctx.createGain(), f = ctx.createBiquadFilter();
    o.type = onda; o.frequency.value = freq(midi);
    f.type = "lowpass"; f.frequency.value = onda === "sine" ? 4000 : 1400;
    g.gain.setValueAtTime(0, t); g.gain.linearRampToValueAtTime(vol, t + 0.02);
    g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
    o.connect(f); f.connect(g); g.connect(mestre); if (comEco) g.connect(eco);
    o.start(t); o.stop(t + dur + 0.05);
  }

  function grau(tema, n) {
    const e = ESCALAS[tema.escala], oit = Math.floor(n / e.length);
    return tema.base + e[((n % e.length) + e.length) % e.length] + 12 * oit;
  }

  // progressão I - VI - IV - V em graus da escala; melodia em passeio aleatório com semente
  const ACORDES = [0, 5, 3, 4];
  let mel = 7;
  function agendar() {
    const tema = TEMAS[atual], colcheia = 60 / tema.bpm / 2;
    while (proximo < ctx.currentTime + 0.2) {
      const compasso = Math.floor(passo / 8) % 4, raiz = ACORDES[compasso];
      if (passo % 8 === 0) {
        [0, 2, 4].forEach((d) => nota(proximo, grau(tema, raiz + d) - 12, colcheia * 8, "sine", 0.05, true));
        nota(proximo, grau(tema, raiz) - 24, colcheia * 4, "triangle", 0.12, false);
      }
      if (passo % 8 === 4) nota(proximo, grau(tema, raiz + 4) - 24, colcheia * 3, "triangle", 0.08, false);
      if (rnd() < tema.dens) {
        mel += Math.round((rnd() - 0.5) * 4);
        if (passo % 8 === 0) mel = raiz + 7 + [0, 2, 4][Math.floor(rnd() * 3)];
        mel = Math.max(raiz + 3, Math.min(raiz + 14, mel));
        const longa = rnd() < 0.3 ? 2 : 1;
        nota(proximo, grau(tema, mel), colcheia * longa * 1.6, tema.onda, tema.onda === "sine" ? 0.12 : 0.06, true);
      }
      passo++; proximo += colcheia;
      if (passo % 64 === 0) rnd = semente(atual); // repete a frase de 8 compassos
    }
  }

  function tocar() {
    if (!ctx) iniciarAudio();
    ctx.resume(); tocando = true; proximo = ctx.currentTime + 0.05; passo = 0; rnd = semente(atual);
    clearInterval(timer); timer = setInterval(agendar, 50); atualizarUI();
  }
  function parar() { tocando = false; clearInterval(timer); if (ctx) ctx.suspend(); atualizarUI(); }
  function trocar(id) {
    const novo = TEMAS[id] ? id : "padrao";
    if (novo === atual) return;
    atual = novo; passo = 0; rnd = semente(atual); mel = 7; atualizarUI();
  }

  // interface: botão fixo no canto com play/pausa, nome da faixa e volume
  const caixa = document.createElement("div");
  caixa.className = "trilha";
  caixa.innerHTML = `<button type="button" aria-label="Tocar trilha">♪</button>
    <span class="faixa">Nova Aurora</span>
    <input type="range" min="0" max="1" step="0.05" aria-label="Volume">`;
  document.body.appendChild(caixa);
  const botao = caixa.querySelector("button"), volume = caixa.querySelector("input"), faixa = caixa.querySelector(".faixa");
  volume.value = localStorage.getItem("na_vol") ?? 0.5;
  botao.onclick = () => (tocando ? parar() : tocar());
  volume.oninput = () => { localStorage.setItem("na_vol", volume.value); if (mestre) mestre.gain.value = volume.value * 0.35; };
  function atualizarUI() {
    botao.textContent = tocando ? "❚❚" : "♪";
    botao.setAttribute("aria-label", tocando ? "Pausar trilha" : "Tocar trilha");
    faixa.textContent = "Tema: " + TEMAS[atual].nome;
    caixa.classList.toggle("ativa", tocando);
  }
  atualizarUI();

  // troca de tema ao abrir a ficha de um personagem (ou a arma dele) e volta ao fechar
  if (typeof abrirFicha === "function") {
    const orig = abrirFicha;
    window.abrirFicha = abrirFicha = function (id) { trocar(id); return orig.apply(this, arguments); };
  }
  if (typeof abrirWiki === "function" && typeof ARMAS !== "undefined") {
    const origW = abrirWiki;
    window.abrirWiki = abrirWiki = function (id) {
      const a = ARMAS.find((x) => x.id === id);
      const dono = a && a.dono && typeof FICHAS !== "undefined" && Object.keys(FICHAS).find((k) => FICHAS[k].nome === a.dono);
      if (dono) trocar(dono);
      return origW.apply(this, arguments);
    };
  }
  const wiki = document.getElementById("wiki");
  if (wiki) wiki.addEventListener("close", () => trocar("padrao"));
})();
