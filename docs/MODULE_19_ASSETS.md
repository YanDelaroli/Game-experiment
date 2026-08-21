# Recursos visuais do Módulo 19

## Direção artística

O Véu de Cinzas mantém fantasia medieval sóbria, câmera isométrica elevada, materiais plausíveis, iluminação âmbar superior esquerda e preenchimento azul-acinzentado. O chão deixa de ser uma cor lisa, enquanto a fogueira deixa de ser um triângulo geométrico. Os dois recursos abaixo são originais, ficam empacotados no APK e funcionam integralmente offline.

| Arquivo | Dimensão | Grade | Transparência | Conteúdo | Tamanho |
|---|---:|---:|---|---|---:|
| `atlas_terrain_materials.webp` | 768 × 512 | 3 × 2 | Opaco | estrada de pedra, gramado, chão de floresta, rochas, pântano e água | 103.156 bytes |
| `sprite_campfire.webp` | 384 × 352 | 1 × 1 | Canal alfa real | círculo de pedras, lenha carbonizada, brasas e chamas | 29.754 bytes |

O catálogo completo passa a conter dez imagens e sete áudios, totalizando **846.312 bytes**, abaixo do teto automatizado de **900.000 bytes**. A fonte original do terreno foi gerada em 1536 × 1024 pixels; a fogueira foi gerada com fundo transparente e depois reduzida para o tamanho efetivamente usado no aplicativo.

As seis células do terreno seguem a ordem canônica, da esquerda para a direita: estrada, gramado e floresta na linha superior; rochas, pântano e água na linha inferior. Cada amostra é recortada diretamente dentro do losango isométrico. Nenhuma textura adiciona imagens de árvores, cidades ou personagens por cima do mapa existente.

## Prompts finais auditáveis

### Atlas opaco de seis terrenos

```text
Use case: stylized-concept
Asset type: production-ready texture atlas for an offline mobile isometric 2.5D dark-fantasy role-playing game.
Primary request: create ONE exact six-cell opaque terrain-material atlas for O Véu de Cinzas, arranged in precisely THREE equal columns and TWO equal rows, edge-to-edge with absolutely no borders, no gutters, no captions, no text.
Subject: top-left weathered medieval cobblestone road with tan compacted dirt between irregular stones; top-middle dense living meadow grass and moss with tiny amber blades; top-right rich forest floor of dark earth, emerald moss, fallen oak leaves and scattered roots; bottom-left rugged mountain slate, rough granite and gravel; bottom-middle wet swamp mud, reeds, dark green moss and shallow reflective puddles; bottom-right deep blue river water with layered natural ripples and subtle pale reflected highlights.
Style/medium: premium pre-rendered 2.5D fantasy game environmental material textures, believable near-photographic mineral and plant detail, hand-polished but not cartoon, not vector, not pixel art.
Composition/framing: strict exact 3x2 grid of equal rectangular opaque tiles; each cell must be completely covered by its own seamless repeatable top-down ground material; close-up macro surface view only; no full landscapes, trees, buildings, people, horizons or objects crossing between cells.
Lighting/mood: coherent soft upper-left warm amber light with cool blue ambient shadow, dramatic visible texture even when sampled into a small isometric diamond.
Constraints: fully opaque background and pixels; exactly six distinct material fields in the exact specified positions; no frames, separators, shadows outside tiles, typography, labels, numbers, logos or watermarks.
```

### Fogueira isométrica detalhada

```text
Use case: stylized-concept
Asset type: isolated transparent sprite for an offline mobile isometric 2.5D dark-fantasy RPG camp scene.
Primary request: create ONE highly detailed, readable, premium pre-rendered isometric fantasy campfire prop, with a genuinely transparent alpha background.
Subject: compact circular firepit made of eight rough individually visible charcoal-grey fieldstones, three crossed charred oak logs, bright incandescent orange cracks in the wood, deep glowing red coals, tall layered yellow-orange flames with a near-white core, a few tiny rising embers and believable warm volumetric firelight. The fire must feel alive, rich, realistic and substantially more detailed than a flat triangular icon.
Style/medium: believable stylized realism matching a sober medieval dark-fantasy frontier RPG; elevated three-quarter isometric orthographic camera; finely rendered stone, ash, bark, ember and flame materials; no cartoon, no vector, no pixel art.
Composition/framing: exactly one complete centered campfire object, fully visible from stones to flames, practical diamond-compatible isometric footprint, generous truly transparent padding around all sides, no cropped flame tips, no opaque black/white/colored rectangle, no environment.
Lighting/mood: intense luminous amber and golden flame contrasting deep crimson coals and cool charcoal stones; subtle localized translucent glow allowed only immediately around flame.
Constraints: actual transparent background and transparent outer corners; no grass, ground plane, scenery, tree, character, equipment, text, labels, frame, logo or watermark.
```
