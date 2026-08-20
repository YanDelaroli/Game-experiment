# Manifesto de recursos originais do Módulo 15

Nenhum arquivo visual ou sonoro de terceiros foi incorporado. As imagens foram geradas especificamente para **O Véu de Cinzas**, otimizadas em WebP e integradas sem texto, marcas ou personagens de franquias. Os áudios são sintetizados localmente por código e podem ser reproduzidos por `scripts/generate-audio-assets.py`.

## Direção visual

- fantasia sombria legível em telas pequenas;
- perspectiva elevada isométrica e materiais realistas estilizados;
- luz âmbar à esquerda contra preenchimento azul-acinzentado;
- couro, tecido, ferro e pedra com desgaste moderado;
- sem pixel art, anime, chibi, logotipos ou marcas d'água.

## Imagens

| Arquivo | Dimensão | Uso | Resumo do pedido de geração |
|---|---:|---|---|
| `sprite_adventurer.webp` | 320×480 | jogador | aventureiro completo em couro e tecido azul, espada e escudo, fundo transparente |
| `sprite_raider.webp` | 384×420 | Saqueador da Ponte | bandido em couro ferrugem, machado e broquel, direção oposta ao jogador |
| `sprite_mirefang.webp` | 512×341 | Rastejante do Brejo | predador anfíbio verde-musgo com bolsas de veneno e fundo transparente |
| `campaign_veil_of_ashes.webp` | 1024×576 | menu e campanha | Farol de Âmbar arruinado diante da cidade, brejo, mata e Véu fraturado |
| `companions_atlas.webp` | 900×450 | campanha | triptico consistente de Brann Varo, Maelis Venn e Vesper Tal |

As fontes de alta resolução foram reduzidas apenas para o tamanho necessário no celular. Os sprites preservam canal alfa; os cenários permanecem opacos.

## Áudio

| Arquivo | Duração | Uso |
|---|---:|---|
| `ambient_veil.ogg` | 18,00 s | loop discreto com drone, sinos e pulsação |
| `cue_step.wav` | 0,22 s | movimento |
| `cue_melee.wav` | 0,38 s | golpe corpo a corpo |
| `cue_ranged.wav` | 0,34 s | disparo à distância |
| `cue_magic.wav` | 0,62 s | habilidade especial ou cura |
| `cue_decision.wav` | 0,55 s | escolha, turno ou evento |
| `cue_failure.wav` | 0,52 s | ação recusada ou falha |

A trilha usa Ogg Vorbis mono; os seis efeitos usam WAV PCM mono 16-bit. Todos operam a 22.050 Hz e foram construídos com ondas, envelopes, ruído determinístico e notas simples, sem amostras externas.

## Prompts finais das imagens

As cinco imagens foram produzidas pelo gerador de imagens integrado. Estes são os pedidos finais, preservados para auditoria e futuras variações.

### Aventureiro

```text
Use case: stylized-concept
Asset type: 2.5D isometric mobile RPG character sprite
Primary request: original lone fantasy adventurer for the offline game "O Véu de Cinzas"
Scene/backdrop: genuinely transparent background
Subject: full-body adult adventurer wearing weathered dark-blue leather-and-cloth armor, bronze buckles, practical boots, short travel cloak, one-handed iron sword and small round shield; neutral ready stance; grounded proportions
Style/medium: polished 2.5D pre-rendered game sprite, stylized realism, detailed believable materials, not cartoon, not pixel art
Composition/framing: single character centered, complete silhouette including head, weapons and feet; three-quarter elevated isometric camera; facing southeast/down-right; generous transparent padding; readable at 96px tall
Lighting/mood: soft upper-left amber rim light with cool blue-gray fill, restrained fantasy atmosphere
Color palette: charcoal, muted navy, aged bronze, natural skin
Materials/textures: worn leather, woven cloth, scratched iron, subtle fabric seams
Constraints: actual transparent alpha background; exactly one character; no base plate; no scenery; no text; no logo; no watermark; no cropped limbs or weapons
Avoid: photorealistic person, anime, chibi, exaggerated armor, glowing magic, busy silhouette
```

### Saqueador da Ponte

```text
Use case: stylized-concept
Asset type: 2.5D isometric mobile RPG enemy sprite
Primary request: original human bridge raider enemy for the offline fantasy game "O Véu de Cinzas"
Scene/backdrop: genuinely transparent background
Subject: full-body rugged adult bandit in battered russet leather armor and patched dark cloth, hood pushed back, short axe and chipped buckler, aggressive ready stance; grounded medieval-fantasy proportions
Style/medium: polished 2.5D pre-rendered game sprite, stylized realism, detailed believable materials, not cartoon, not pixel art
Composition/framing: single character centered, complete silhouette including head, weapons and feet; three-quarter elevated isometric camera; facing southwest/down-left so he opposes the hero; generous transparent padding; readable at 96px tall
Lighting/mood: soft upper-left amber rim light with cool blue-gray fill
Color palette: iron gray, muted rust, weathered brown, dirty linen
Materials/textures: scratched iron, cracked leather, patched cloth, mud on boots
Constraints: actual transparent alpha background; exactly one character; no base plate; no scenery; no text; no logo; no watermark; no cropped limbs or weapons
Avoid: photorealistic person, anime, chibi, exaggerated armor, glowing magic, busy silhouette
```

### Rastejante do Brejo

```text
Use case: stylized-concept
Asset type: 2.5D isometric mobile RPG enemy sprite
Primary request: original "Rastejante do Brejo", a predatory swamp creature from the fantasy world A Fronteira do Véu
Scene/backdrop: genuinely transparent background
Subject: full-body low quadrupedal creature, wolf-sized, sinewy amphibian anatomy, dark moss-green hide, bony charcoal ridges, pale venom sacs along the jaw, four clawed feet, predatory crouch; unsettling but not gory
Style/medium: polished 2.5D pre-rendered game sprite, stylized realism, detailed believable creature materials, not cartoon, not pixel art
Composition/framing: single creature centered, complete silhouette including tail and claws; three-quarter elevated isometric camera; facing southwest/down-left; generous transparent padding; readable at 88px wide
Lighting/mood: soft upper-left amber rim light with cool blue-green swamp fill
Color palette: deep moss, charcoal, muted bone, small pale toxic accents
Materials/textures: wet leathery skin, rough bone ridges, subtle swamp residue
Constraints: actual transparent alpha background; exactly one creature; no base plate; no scenery; no text; no logo; no watermark; no cropped anatomy
Avoid: anime, cute, dragon, dinosaur, humanoid armor, excessive spikes, gore, glowing background
```

### Fronteira do Véu

```text
Use case: stylized-concept
Asset type: wide 2.5D isometric mobile RPG campaign header
Primary request: original establishing scene for "O Véu de Cinzas" in the fantasy world A Fronteira do Véu
Scene/backdrop: a ruined amber beacon tower on a broken ridge above misty forests, a distant fortified city and marshlands divided by a luminous fractured veil in the sky; no characters
Subject: the cracked beacon with a dim amber core as the clear focal point
Style/medium: polished 2.5D isometric environment render, stylized realism, handcrafted mobile RPG key art, detailed but readable
Composition/framing: wide landscape crop; elevated three-quarter isometric viewpoint; beacon near center; layered regions receding into atmospheric depth; safe dark edges for mobile UI overlay
Lighting/mood: twilight, warm amber beacon against cool blue-gray fog, solemn adventurous mood, subtle volumetric light
Color palette: charcoal stone, muted forest green, blue-gray mist, restrained amber highlights
Materials/textures: weathered masonry, moss, wet rock, ancient bronze mechanisms
Constraints: original fantasy setting; no text; no logo; no watermark; no modern objects; no recognizable franchise motifs; no character
Avoid: photorealistic landscape photo, anime, cartoon, extreme saturation, busy tiny details, giant floating text
```

### Companheiros

```text
Use case: stylized-concept
Asset type: three-character portrait atlas for a 2.5D isometric mobile RPG
Primary request: original shoulder-up portraits of the three companions from "O Véu de Cinzas"
Scene/backdrop: one continuous very dark blue-gray neutral studio backdrop, no scenery
Subject: exactly three distinct adult fantasy companions in three equal vertical columns, all facing slightly toward the center: left Brann Varo, an honorable weathered former sentinel man in restrained steel-and-navy armor with a shield strap; center Maelis Venn, an independent exiled woman cartographer with warm brown skin, short curly dark hair, practical forest-green travel clothes and a rolled map; right Vesper Tal, a pragmatic ash scout woman with olive skin, long black braid, charcoal hood and a small brass spyglass
Style/medium: polished 2.5D pre-rendered RPG portraits, stylized realism, believable faces and materials, consistent art direction
Composition/framing: exact horizontal triptych, three equal-width non-overlapping portrait zones, one person per zone, head and shoulders fully visible, consistent scale and eye line, generous margins
Lighting/mood: soft amber rim light from upper left and cool blue fill, solemn but approachable
Color palette: navy/steel for Brann, forest/parchment for Maelis, charcoal/bronze for Vesper
Materials/textures: worn armor, woven travel cloth, parchment, weathered leather
Constraints: exactly three people; no text; no names; no logo; no watermark; no dividers crossing faces; no cropped heads; no duplicate faces; no modern objects
Avoid: anime, cartoon, photorealistic studio photo, glamour, ornate royal costumes, exaggerated fantasy ears, glowing eyes
```
