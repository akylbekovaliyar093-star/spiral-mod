# Spiral World

Minecraft Forge mod for **Minecraft 1.21.11**.

Spiral World is planned to add:
- A world whose terrain follows a giant spiral.
- Two rendering modes: vanilla rendering and Spiral Render.
- A configurable visible-chunk budget (up to 4096 chunks).
- A configurable chunk processing rate (chunks per second).
- Distance-based LOD texture/detail levels.

## Spiral Render LOD plan

| Distance from player | LOD texture/detail grid |
| --- | --- |
| 0–511 chunks | Full detail |
| 512–1023 chunks | 8×8 |
| 1024–2047 chunks | 4×4 |
| 2048–3071 chunks | 2×2 |
| 3072+ chunks | 1×1 |

These are target LOD levels for distant terrain representations. They do not resize or replace Minecraft's original block textures.

## Important performance note

A 4096-chunk display range is a target setting, not a guarantee of lag-free performance. Actual performance depends on CPU, GPU, RAM, storage, world generation, and the LOD implementation. Spiral Render should reduce distant geometry and prioritize nearby chunks.

## Development

- Minecraft: 1.21.11
- Forge: 61.2.6
- Java: 21
- Build: `gradle build`

The repository currently contains the initial project scaffold. Spiral terrain generation and the custom renderer are planned development tasks, not completed features yet.
