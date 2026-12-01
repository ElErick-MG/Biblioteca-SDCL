# Informe IEEE — BiblioSec

Fuente LaTeX: [`informe.tex`](informe.tex).

## Formato

Sigue la plantilla vigente de IEEE para contribuciones de conferencia:

```latex
\documentclass[10pt,conference]{IEEEtran}
```

Dos columnas, 10 pt, bloque de autor IEEE, citas numéricas `[1]` y bibliografía
en formato IEEE. El diagrama de arquitectura está en TikZ y las tablas usan
`booktabs`; no se requiere ningún archivo gráfico externo.

## Compilación

En Overleaf (recomendado) o en una instalación TeX Live/MiKTeX que incluya
`IEEEtran.cls` (viene con la distribución):

```bash
pdflatex informe.tex
pdflatex informe.tex
```

La bibliografía está incrustada con `thebibliography`, por lo que **no se
necesita BibTeX**.

> En el entorno donde se redactó este informe no hay `pdflatex`, `latexmk` ni
> `bibtex` instalados, por lo que el PDF **no se generó aquí**. El estado real es
> "fuente LaTeX lista para compilar", no "PDF verificado".

## Contenido

Sections 1--11 según la estructura sugerida en `.docs/sistemaBiblioteca.md`
(resumen, introducción, marco teórico, arquitectura, metodología, matriz,
pentesting, mitigación, CI/CD, métricas y conclusiones), más un apéndice con el
guion de demostración y 16 referencias IEEE.

Los datos son los reales de F0--F8: 50 pruebas JVM, cobertura 100 % de líneas y
93,7 % de ramas, MobSF 49→57→69, `jadx` 8 333 frente a 2 975 fuentes y riesgo
residual 3--6 (bajo).
