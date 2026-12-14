# Aplica as chaves novas do Grimorio (round 4) no WeaponConfig.java e nos lang.
# Uso: python patch_grim4.py <raiz da fonte do mod>
import sys, json, os, io
root = sys.argv[1]
wc = os.path.join(root, "src/main/java/com/schifta/blacklilysword/config/WeaponConfig.java")
NEW = '''        lv(G_GRIMORIO, "grimorio.eclipse_damage", "Eclipse (Ultra Raio): dano a cada 4 tiques", 6, 12, 0, 200);
        add(G_GRIMORIO, "grimorio.eclipse_range", "Eclipse: alcance do raio (blocos)", 32, 4, 128);
        add(G_GRIMORIO, "grimorio.eclipse_radius", "Eclipse: largura do raio (blocos)", 1.5, 0.2, 6);
        add(G_GRIMORIO, "grimorio.eclipse_charge_time", "Eclipse: tempo alinhando o Sol e a Lua (s)", 1.0, 0, 10);
        add(G_GRIMORIO, "grimorio.eclipse_time", "Eclipse: duração do raio (s)", 2.5, 0.5, 20);
        lv(G_GRIMORIO, "grimorio.ray_damage", "Raio Solar: dano a cada 4 tiques", 2, 4, 0, 200);
        add(G_GRIMORIO, "grimorio.ray_range", "Raio Solar: alcance (blocos)", 16, 2, 64);
        add(G_GRIMORIO, "grimorio.ray_radius", "Raio Solar: largura (blocos)", 0.8, 0.1, 4);
        add(G_GRIMORIO, "grimorio.ray_cost", "Raio Solar: Carga Celestial gasta a cada 4 tiques (%)", 2, 0, 100);
        add(G_GRIMORIO, "grimorio.shield_cd", "Escudo Lunar: recarga no modo Lunar (s)", 8, 0, 120);
        add(G_GRIMORIO, "grimorio.shield_cd_normal", "Escudo Lunar: recarga no modo Normal (s)", 16, 0, 240);
        add(G_GRIMORIO, "grimorio.gear_return", "Engrenagem Lunar volta como bumerangue (1 sim, 0 não)", 1, 0, 1);
'''
s = io.open(wc, encoding="utf-8").read()
if "grimorio.eclipse_damage" not in s:
    anchor = s.index("grimorio.astro_scale")
    end = s.index("\n", anchor) + 1
    s = s[:end] + NEW + s[end:]
    io.open(wc, "w", encoding="utf-8", newline="").write(s)
    print("WeaponConfig ok")
else:
    print("WeaponConfig ja tinha")
LANG = {
 "pt_br": {
  "message.blacklilysword.grimorio_no_charge": "Sem Carga Celestial para o Raio Solar",
  "tooltip.blacklilysword.grimorio_controls": "Direito: Normal/Solar. Agachado + direito: Normal/Lunar. Esquerdo: ataque do modo (segurar no Solar = Raio Solar). Agachado + esquerdo com a barra cheia: suprema.",
  "tooltip.blacklilysword.grimorio_normal": "Dois Céus: a Engrenagem Lunar (%s) e uma bola de fogo do Sol (%s) saem juntas; Regeneração leve; Escudo Lunar mais lento. Suprema: Eclipse, o Sol e a Lua se alinham e soltam um Ultra Raio",
  "tooltip.blacklilysword.grimorio_solar": "Solar: Corte de Chamas (%s), parede de fogo que atravessa; segurar = Raio Solar (gasta carga); Forja Viva: imune a fogo e lava, -%s%% de dano mágico. Suprema: Explosão de Criação (%s)",
  "tooltip.blacklilysword.grimorio_lunar": "Lunar: Engrenagem Lunar (%s) que volta como bumerangue, Lentidão II por %ss; aura nos aliados; Escudo Lunar bloqueia um projétil. Suprema: Bênção da Lua Nova (cura %s%%)"
 },
 "en_us": {
  "message.blacklilysword.grimorio_no_charge": "No Celestial Charge for the Solar Ray",
  "tooltip.blacklilysword.grimorio_controls": "Right: Normal/Solar. Sneak + right: Normal/Lunar. Left: mode attack (hold in Solar = Solar Ray). Sneak + left with a full bar: ultimate.",
  "tooltip.blacklilysword.grimorio_normal": "Two Skies: the Lunar Gear (%s) and a Sun fireball (%s) fly together; light Regeneration; slower Lunar Shield. Ultimate: Eclipse, the Sun and Moon align and fire an Ultra Ray",
  "tooltip.blacklilysword.grimorio_solar": "Solar: Flame Cut (%s), a wall of fire that pierces; hold = Solar Ray (uses charge); Living Forge: immune to fire and lava, -%s%% magic damage. Ultimate: Burst of Creation (%s)",
  "tooltip.blacklilysword.grimorio_lunar": "Lunar: Lunar Gear (%s) that returns like a boomerang, Slowness II for %ss; ally aura; Lunar Shield blocks one projectile. Ultimate: New Moon Blessing (heals %s%%)"
 }}
for lang, kv in LANG.items():
    p = os.path.join(root, "src/main/resources/assets/blacklilysword/lang/%s.json" % lang)
    d = json.load(io.open(p, encoding="utf-8"))
    d.update(kv)
    io.open(p, "w", encoding="utf-8", newline="").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
    print(lang, "ok")
