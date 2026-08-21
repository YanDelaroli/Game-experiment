# Recursos visuais do Módulo 17

## Direção artística

O Véu de Cinzas mantém fantasia sóbria, materiais plausíveis, câmera isométrica elevada, iluminação âmbar superior esquerda e preenchimento azul-acinzentado. Os novos recursos substituem formas geométricas e letras por figuras e miniaturas com transparência real, sem exigir rede.

| Arquivo | Dimensão | Grade | Conteúdo | Tamanho |
|---|---:|---:|---|---:|
| `atlas_adventurers.webp` | 768 × 1152 | 3 × 4 | corpos leve/equilibrado/robusto × peles escura/marrom/bronzeada/clara | 110.104 bytes |
| `atlas_foliage.webp` | 768 × 768 | 2 × 2 | carvalho, pinheiro, salgueiro e rochas | 147.066 bytes |
| `atlas_landmarks.webp` | 1152 × 768 | 2 × 2 | cidade fortificada, masmorra, observatório em ruínas e ponte das lanternas | 142.494 bytes |

Os três WebPs preservam canal alfa. O catálogo completo contém oito imagens e sete áudios, totalizando 713.402 bytes e permanecendo abaixo do teto de 750.000 bytes.

A seleção de corpo e pele utiliza a célula apropriada do primeiro atlas. Curto, longo, trançado e raspado, combinados com cinco cores, são compostos localmente; portanto, as doze figuras admitem as configurações do save sem multiplicar o peso do APK.

## Prompts finais auditáveis

### Protagonistas configuráveis

```text
Use case: stylized-concept
Asset type: transparent 2.5D isometric fantasy RPG character customization sprite atlas
Primary request: produce ONE production-ready sprite atlas containing exactly twelve original full-body human fantasy adventurers organized as an exact clean grid of FOUR ROWS and THREE COLUMNS, for the offline dark-fantasy RPG O Véu de Cinzas.
Scene/backdrop: actual fully transparent alpha background behind all characters; no environment or scenery.
Subject: every cell contains exactly one complete adult human adventurer in a grounded neutral ready pose, facing three-quarter southeast with elevated isometric camera, wearing the same detailed muted navy/teal leather-and-cloth travel armor, bronze clasp, short travel cape, practical boots, fingerless gloves; no weapon covering face. ALL twelve adventurers must have shaved/bald heads and clearly visible human faces with clean scalp silhouettes, to allow hairstyle overlays. Each column consistently represents one body shape: left slim/light physique, middle balanced/athletic physique, right broad/robust physique. Each row consistently represents a skin tone: row one deep dark brown, row two medium brown, row three warm tan, row four light fair. Same framing, same camera, same pose, same scale, centered within each equal cell; meaningful natural variation only in physique and skin tone.
Style/medium: premium pre-rendered 2.5D game sprites, believable stylized realism, finely rendered leather, woven cloth, softly lit skin, realistic human proportions; not cartoon, not pixel art, not vector.
Composition/framing: strict exact 3 equal columns by 4 equal rows with clear transparent gutters, every character isolated inside its assigned equal grid cell, feet fully visible and aligned near each cell bottom, full head and scalp fully visible, no overlap, no clipping, no extra figures or objects.
Lighting/mood: soft upper-left amber rim light and cool blue-grey fill matching solemn fantasy frontier.
Constraints: exactly 12 people; strict 3x4 grid; genuine transparent alpha across background and gutters; each subject isolated; no text, no labels, no separators, no shadows connecting cells, no scenery, no bases, no watermark.
```

### Árvores e elementos dos biomas

```text
Use case: stylized-concept
Asset type: transparent 2.5D isometric mobile RPG vegetation and terrain prop atlas
Primary request: create ONE original fantasy forest sprite atlas with exactly FOUR separate environmental props in a precise TWO-COLUMN by TWO-ROW grid, matching the dark-fantasy game O Véu de Cinzas.
Scene/backdrop: actual transparent alpha everywhere between and behind the objects.
Subject: top-left a mature dense broadleaf oak tree with mossy bark, rounded layered deep-green foliage and visible trunk; top-right a tall mountain conifer/pine with layered dark emerald branches and sturdy trunk; bottom-left a twisted swamp willow with drooping muted olive canopy and exposed gnarled roots; bottom-right a cluster of weathered dark-grey isometric rocky outcrop boulders with small moss and amber lichen.
Style/medium: polished premium 2.5D pre-rendered game prop, elevated 3/4 isometric angle, believable stylized realism, rich natural textures and depth, not cartoon and not pixel art.
Composition/framing: exactly four isolated objects, one centered and fully visible inside each equal quadrant; generous transparent gutters and transparent edge padding; bases at a consistent ground line within each tile; no overlapping quadrants; object footprints readable on a small mobile isometric tile.
Lighting/mood: warm upper-left amber rim light with cool forest-blue ambient shadows.
Constraints: genuine transparent background; exact 2x2 atlas grid; no text, no labels, no scenery, no tiles, no artificial icon circles, no ground planes, no watermark, no cropped foliage.
```

### Cidades, masmorras, ruínas e pontos de interesse

```text
Use case: stylized-concept
Asset type: transparent 2.5D isometric fantasy RPG map landmark icon sprite atlas
Primary request: create ONE production-ready fantasy-world location atlas with exactly FOUR distinct original landmark miniatures arranged in a precise TWO-COLUMN by TWO-ROW grid for O Véu de Cinzas.
Scene/backdrop: genuinely transparent alpha background and transparent gutters.
Subject: top-left a fortified small fantasy settlement/city with warm stone walls, peaked slate roofs and tiny amber-lit windows; top-right an ominous dungeon entrance, a dark stone crypt doorway descending underground with iron-banded arch and faint red amber lantern; bottom-left an ancient ruined tower/observatory with a broken circular dome, crumbled grey masonry and moss; bottom-right a remarkable point-of-interest landmark: elegant stone lantern bridge over a tiny spectral spring, glowing warm amber beacons and a subtle runic standing stone. Each must read as a concrete three-dimensional miniature building/object rather than a flat symbol.
Style/medium: premium 2.5D isometric game-world icons, elevated 3/4 orthographic view, rendered realistic fantasy materials, restrained dark-fantasy palette; no cartoon, no pixel art.
Composition/framing: EXACT 2 equal columns x 2 equal rows; one full isolated landmark centered in each quadrant; consistent perspective, scale, grounding and light; clear silhouette at small map size; comfortable transparent padding, no overlap.
Lighting/mood: upper-left soft amber rim light, cool charcoal-blue shadows.
Constraints: exactly four objects, genuinely transparent alpha, no letters, no text, no labels, no borders, no icon badges, no circles, no UI, no watermark, no cropped buildings.
```
