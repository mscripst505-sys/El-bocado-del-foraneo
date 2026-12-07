<h1 align="center">🍳 El bocado del foráneo</h1>

<p align="center">
  Recetas caseras mexicanas según lo que tienes en tu refri.<br>
  Pensada para estudiantes foráneos que quieren cocinar sin estar viendo un video en cada intento.
</p>

<p align="center">
  <img src="https://img.shields.io/github/v/release/mscripst505-sys/El-bocado-del-foraneo?label=versión" alt="Versión">
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84" alt="Android 7.0 o superior">
  <img src="https://img.shields.io/badge/licencia-GPL--3.0-orange" alt="Licencia GPL-3.0">
</p>

---

## Qué hace

- **Mi refri:** marcas lo que tienes (huevo, tortillas, jitomate, frijoles…).
- **¿Qué cocino?:** te muestra lo que puedes preparar ya, y lo que casi puedes, con el ingrediente que te falta.
- **85 recetas caseras** para estufa y licuadora: desayunos, comidas y guisados, cenas y antojitos, postres y bebidas.
- **Receta del día**, **al azar** y **buscador** por platillo o ingrediente.
- **Modo cocina:** un paso a la vez en letra grande, con temporizador.
- **Porciones ajustables:** de 1 a 12, y las cantidades se recalculan.
- **Pasos con temporizador** y pantalla siempre encendida mientras cocinas.
- **Favoritos** y **lista de compras**.
- **Sin internet, sin anuncios, sin cuentas.**
- **Se actualiza desde la app.**

## Instalar

1. Ve a [**Releases**](https://github.com/mscripst505-sys/El-bocado-del-foraneo/releases/latest) y descarga **ElBocado.apk**.
2. Ábrelo. Android pedirá **permitir instalar apps de esta fuente**: actívalo solo para tu navegador.
3. Si Play Protect muestra un aviso, léelo antes de continuar: puede aparecer porque la app no viene de Google Play. Cada versión publica el **SHA-256** del APK y la huella del certificado de firma para verificarla.

Después de instalarla una vez, las versiones nuevas te llegan con una ventana de **Actualizar** dentro de la app.

## Privacidad

No recopila ningún dato. Todo se guarda en tu teléfono. Lee la [política de privacidad](PRIVACIDAD.md).

## Cómo está hecha

- **Kotlin**, vistas XML y Material Design 3.
- Las recetas están en [`app/src/main/assets/recetario.json`](app/src/main/assets/recetario.json).
- **Hecha con IA:** el código lo escribió Claude (Anthropic) a partir de las ideas, pruebas y decisiones de Felipe.
- **GitHub Actions** prueba, compila, firma y publica cada versión.

## Licencia

Software libre bajo la licencia [GPL-3.0](LICENSE).

### Agregar o editar recetas
Las recetas se escriben en [`herramientas/recetas.py`](herramientas/recetas.py) (y los tips en `herramientas/tips.py`). Al correr `python3 herramientas/recetas.py` se genera `recetario.json`, revisando que todos los ingredientes existan.
