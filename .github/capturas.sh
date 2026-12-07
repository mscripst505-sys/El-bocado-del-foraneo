#!/bin/bash
# Recorre la app en el teléfono virtual y toma capturas de cada pantalla.
# Busca los botones por su texto con uiautomator, así no depende de coordenadas.
tocar() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  local b
  b=$(adb shell cat /sdcard/ui.xml | tr '>' '\n' | grep -F "$1" | grep -o 'bounds="[^"]*"' | head -1 | grep -o '[0-9]\+')
  if [ -z "$b" ]; then echo "No encontré: $1"; return 1; fi
  set -- $b
  adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
  sleep 3
}
foto() { adb exec-out screencap -p > "captura_$1.png" || true; }

foto 1_refri
tocar 'text="Marcar los básicos del foráneo"' && sleep 4 && foto 2_basicos
tocar 'content-desc="Recetas"' || tocar 'text="Recetas"'
sleep 2; foto 3_recetas
tocar 'text="Ver receta"' && foto 4_receta
# Bajar hasta que aparezca el botón de modo cocina
for i in 1 2 3 4 5 6; do
  adb shell input touchscreen swipe 540 1700 540 700 600; sleep 2
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb shell cat /sdcard/ui.xml | grep -q 'text="Modo cocina' && break
done
foto 5_receta_abajo
tocar 'text="Modo cocina' && foto 6_modo_cocina
tocar 'text="Siguiente"' && foto 7_modo_cocina_paso2
adb shell input keyevent KEYCODE_BACK; sleep 1; adb shell input keyevent KEYCODE_BACK; sleep 1
adb shell input keyevent KEYCODE_BACK; sleep 2
tocar 'content-desc="Compras"' || tocar 'text="Compras"'
foto 8_compras
exit 0
