# F9 — Informe IEEE: estado real

**Fecha:** 01/12/2026.

## Entregado

- `docs/informe-ieee/informe.tex`: fuente LaTeX con plantilla IEEE vigente
  `\documentclass[10pt,conference]{IEEEtran}`, dos columnas, citas numéricas y
  bibliografía IEEE incrustada (16 referencias).
- Diagrama de arquitectura en TikZ, tablas con `booktabs`, 11 secciones más
  apéndice de guion de demostración.
- `docs/informe-ieee/README.md`: instrucciones de compilación.

## Datos reales incorporados

50 pruebas JVM + 14 por variante Android; cobertura 100 % de líneas (99/99) y
93,7 % de ramas (59/63); Semgrep 7→0 en rama de parches, Detekt 11→10; MobSF
49→57→69; `jadx` 8 333 frente a 2 975 fuentes; riesgo residual 3–6 (bajo);
pipeline verde en `feature/lab-fix-vulnerabilidades` y SAST rojo en
`feature/lab-vulnerabilidades`.

## Validación realizada

No hay `pdflatex`, `latexmk` ni `bibtex` en este entorno. Se validó la estructura
del fuente: 12 entornos `\begin`/`\end` equilibrados y llaves balanceadas. Por
ello **no se afirma que el PDF exista ni que la compilación haya terminado**.

## Pendiente para cerrar F9

1. Compilar `informe.tex` en Overleaf o TeX Live con `IEEEtran.cls` y exportar
   `informe.pdf` a `docs/informe-ieee/`.
2. Ensayar la demo de 8 pasos del apéndice en dispositivo propio con `scrcpy`
   (sin dispositivo conectado al redactar).
3. Preparar la presentación, si el docente la solicita como archivo separado.

Por este motivo F9 queda **🟨 en curso**, y no se hicieron commit ni push de
estos cambios, según la instrucción recibida.
