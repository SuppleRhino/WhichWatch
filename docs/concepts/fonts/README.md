# Concept fonts — licences

Every font file in this folder is a local copy under the SIL Open Font License 1.1. None are loaded from the network when the app runs; these files exist for the concept boards and the type lab only.

| Font | Source | Licence text |
|---|---|---|
| Saira Stencil One, Barlow Condensed, Barlow, Fraunces, Karla, Archivo, JetBrains Mono | Google Fonts (`ofl/`) | Google Fonts OFL (not copied locally) |
| M PLUS 1, M PLUS 1 Code, Michroma, DotGothic16 | Google Fonts (`github.com/google/fonts`, `ofl/`) | `OFL-MPLUS1.txt`, `OFL-Michroma.txt`, `OFL-DotGothic16.txt` |
| Departure Mono | `github.com/rektdeckard/departure-mono` v1.500 | `OFL-DepartureMono.txt` |
| DSEG7 Classic | `github.com/keshikan/DSEG` v0.46 | `OFL-DSEG7.txt` |

`fonts.css` covers the concept boards; `type-fonts.css` covers the type lab candidates. Regenerate with `node src/fetch-fonts.mjs` (boards) and `node src/fetch-type-fonts.mjs` (type lab Google Fonts set); Departure Mono and DSEG7 are taken from their release archives.
