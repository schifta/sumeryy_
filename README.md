# Nova Aurora

Site do Modpack dos Subs: downloads do modpack e do servidor, mapa da lore de Nova Aurora e mini wiki das armas.

## Como editar

- **Textos, lore e armas:** tudo fica em `dados.js`. Para adicionar uma arma, copie um bloco da lista `ARMAS` e troque os valores. Imagens vão em `assets/img/`.
- **Mapa grande:** página `mapa.html` (seções em `SECOES_MAPA` no `dados.js`; títulos gerados por `gerador/logos.py`). Estilo em `mapa.css`, lógica em `mapa.js`.
- **Visual:** `style.css`.
- **Depois de mudar CSS ou JS:** troque o `?v=...` nos `<link>`/`<script>` do `index.html` e do `mapa.html`, senão o navegador pode misturar arquivo novo com antigo.
- **Lógica (mapa, wiki, downloads):** `app.js`.

## Downloads

Os botões de download leem a release mais nova do repositório (aba *Releases*):

- arquivo com `server` ou `servidor` no nome → botão **Servidor**;
- primeiro `.mrpack` ou `.zip` restante → botão **Modpack**.

Basta publicar uma release nova com esses arquivos e o site se atualiza sozinho.

## Ver localmente

Abra um terminal na pasta e rode `python -m http.server`, depois acesse http://localhost:8000.
