#!/bin/bash
# Saca una captura PNG de cada pantalla (390x844, al doble de nitidez) y tres hojas de contacto.
set -e
BASE="$(cd "$(dirname "$0")/.." && pwd)"
D="${1:-canvas}"; CHECK="$BASE/$D/check"; SHOTS="$BASE/$D/capturas"; mkdir -p "$SHOTS"
CH="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
shot(){ "$CH" --headless=new --disable-gpu --hide-scrollbars --user-data-dir="$BASE/chrome-prof" --window-size=$3 --force-device-scale-factor=$4 --virtual-time-budget=6000 --screenshot="$2" "file://$1" >/dev/null 2>&1; }
ROW1="Hoy-lista Hoy-horas Inbox Cuando Cuando-hora Dia"; ROW2="Para-despues Cual-sale Semana Racha Racha-lista Habitos"; ROW3="Habito-nuevo Mision Perfil Areas Area-editar Alarma"; ROW4="Entrar Entrar-codigo Hoy-listo Hoy-sin-plan Dia-hoy"; ROW5="Sin-conexion Dia-sin-conexion Inbox-menu Hoy-horas-llena Cuando-ocupado Habito-hoy Habito-hora Habito-editar Cuando-habito"
for f in $ROW1 $ROW2 $ROW3 $ROW4 $ROW5; do shot "$CHECK/$f.html" "$SHOTS/$f.png" 390,844 2; done
n=1; for row in "$ROW1" "$ROW2" "$ROW3" "$ROW4" "$ROW5"; do
  { echo '<body style="margin:0;display:flex;gap:16px;padding:16px;background:#888">'; for f in $row; do echo "<img src=\"$SHOTS/$f.png\" width=390 height=844>"; done; echo '</body>'; } > "$SHOTS/fila$n.html"
  c=$(echo $row | wc -w); shot "$SHOTS/fila$n.html" "$SHOTS/fila$n.png" $((c*406+16)),876 1; n=$((n+1)); done
ls "$SHOTS"/*.png | wc -l
