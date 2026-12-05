# ChemLab: estructura del código

Paquete base: `core/src/main/java/com/chemlab/game/`

`ChemLabGame.java` pasó de 7.381 líneas a unas 600. Todo lo demás se repartió por responsabilidad.

| Archivo | Líneas | Qué contiene |
|---|---|---|
| `ChemLabGame.java` | 557 | Punto de entrada. Ciclo de vida (create/render/resize/dispose), navegación entre pantallas y estado compartido (stage, skin, fuente, cámara…). |
| `Pantalla.java` | 14 | Enum con las pantallas del juego. |
| `pantallas/SplashScreen.java` | 175 | Carátula de inicio: sello de la institución, nombre del juego y temas. |
| `pantallas/MenuScreen.java` | 253 | Menú principal. |
| `pantallas/LaboratorioScreen.java` | 518 | Laboratorio: mezcla de metales y no metales. |
| `pantallas/ReaccionesScreen.java` | 552 | Reacciones reales (segundo modo del laboratorio). |
| `pantallas/SolucionesScreen.java` | 621 | Soluciones: molaridad y diluciones. |
| `pantallas/ExploradorScreen.java` | 325 | Capítulo 1: tabla periódica interactiva y ficha del elemento. |
| `pantallas/PruebaScreen.java` | 379 | Prueba del capítulo 1 (símbolos). |
| `pantallas/ConstructorScreen.java` | 1430 | Capítulo 2: constructor molecular en 3D. |
| `pantallas/BalanceoScreen.java` | 991 | Capítulo 3: balanceo de ecuaciones en 3D. |
| `pantallas/RetosScreen.java` | 109 | Sala de retos y logros. |
| `pantallas/AyudaScreen.java` | 133 | Pantalla "Cómo se juega" y pantallas secundarias. |
| `escena3d/Escenario3D.java` | 271 | Creación del escenario 3D (mesa, vaso, matraz, cámara). |
| `escena3d/MezclaVisual.java` | 475 | Lógica y animación de la mezcla en 3D. |
| `ui/EstilosUI.java` | 275 | Skin, estilos, fondos redondeados, avatar circular. |
| `ui/ComponentesUI.java` | 244 | Botones, labels, tarjetas, listas, animación de entrada, barra de XP. |
| `ui/Confeti.java` | 92 | Efecto de confeti. |
| `progreso/Progreso.java` | 361 | Progreso guardado, XP y nivel del jugador. |
| `progreso/DrChem.java` | 112 | Dr. Chem: burbuja de consejos y avisos. |
| `progreso/GestorLogros.java` | 89 | Comprobación de logros (medallas). |
| `audio/Sonidos.java` | ~90 | Efectos de sonido: tonos de la interfaz (generados) y sonidos de laboratorio (`assets/sonidos/`: vidrio, verter, burbujas, efervescencia, reaccion), que suenan durante la mezcla 3D. |
| `sensores/SensoresJuego.java` | ~190 | Sensores del dispositivo: agitar (mezclar) e inclinar (mover la cámara 3D). |
| `escritura/PizarraEscritura.java` | ~330 | Ventana para escribir con el dedo; manda los trazos al reconocedor (se usa en la Prueba de elementos). |
| `escritura/ReconocedorTrazos.java` | ~35 | Interfaz del reconocedor de escritura. En Android la implementa `android/.../ReconocedorTinta.java` (ML Kit). |
| `modelo/Logro.java` | 17 | Datos: un logro. |
| `modelo/AtomoVis.java` | 17 | Datos: átomo dibujado en 3D. |
| `modelo/Ecuacion.java` | 13 | Datos: ecuación a balancear. |
| `modelo/Molecula.java` | 11 | Datos: forma de una molécula. |
| `datos/Logros.java` | 26 | Tabla de logros. |
| `datos/Ecuaciones.java` | 43 | Tabla de ecuaciones por nivel y nombres de nivel. |
| `FuenteTTF.java` | 53 | Carga de la fuente (sin cambios). |
| `quimica/DesafioFormula.java` | 192 | Lógica química (sin cambios). |
| `quimica/Elemento.java` | 88 | Lógica química (sin cambios). |
| `quimica/ExplicacionQuimica.java` | 84 | Lógica química (sin cambios). |
| `quimica/MotorQuimico.java` | 45 | Lógica química (sin cambios). |
| `quimica/ReaccionesQuimicas.java` | 328 | Lógica química (sin cambios). |
| `quimica/SolucionesQuimicas.java` | 397 | Lógica química (sin cambios). |
| `quimica/TablaPeriodica.java` | 113 | Lógica química (sin cambios). |

## Carátula de inicio

Al abrir el juego se muestra primero `SplashScreen` (pantalla `PORTADA`). El botón COMENZAR (o ESC / Atrás) llama a `ChemLabGame.entrarAlJuego()`: la primera vez va a "Cómo se juega" y después directo al menú.

Para personalizarla:
- Sello: archivo `assets/ui/sello.png`. Si no existe, se dibuja un círculo con la palabra SELLO.
- Logo del juego: archivo opcional `assets/ui/logo_juego.png`. Si no existe, se usa el logo de texto CHEM LAB.
- Textos: constantes `NOMBRE_INSTITUCION`, `DETALLE_INSTITUCION`, `ASIGNATURA`, `GRADO` y la lista `TEMAS`, al inicio de `SplashScreen.java`.

## Cómo se conectan las piezas

- `ChemLabGame` crea una instancia de cada módulo (campos `menuScreen`, `laboratorioScreen`, `balanceoScreen`, `estadoProgreso`, `sonidosJuego`, etc.).
- Cada módulo recibe el juego en el constructor y lo guarda en el campo `juego`.
- Para usar algo compartido: `juego.stage`, `juego.skin`.
- Para usar otro módulo: `juego.componentesUI.crearBoton(...)`, `juego.drChem.decir(...)`.
- El estado de cada pantalla vive dentro de su propia clase (por ejemplo las variables del balanceo están en `BalanceoScreen`).

## Carpeta `_descartado/`

No se compila. Contiene código que nada usaba, más el archivo original por si necesitas comparar:

- `ChemLabGame.original.java`: el archivo original completo (7.381 líneas).
- `quimica/` y `visor3d/`: clases que ningún código llamaba.
- `pantallas_antiguas/` y `ui_antiguo/`: versiones antiguas sin uso de `MenuScreen`, `LaboratorioScreen` y `ComponentesUI`, que tenían el mismo nombre que las nuevas.

Si no las necesitas, puedes borrar la carpeta entera.

## Íconos de la aplicación

Se generan todos desde una sola imagen con `icono/generar_iconos.py` (Android: `ic_launcher.png`, ícono adaptativo y `ic_launcher-web.png`; escritorio: `lwjgl3/icons/` y los íconos de ventana `chemlab16..128.png`).

1. Guarda tu logo como `icono/icono_juego.png` (PNG transparente, cuadrado, 1024 x 1024, con margen).
2. Desde la carpeta `ChemLab` ejecuta: `pip install pillow` y `python icono/generar_iconos.py`.

El fondo del ícono adaptativo es `ic_background_color` en `android/res/values/color.xml`.

## Sensores

`SensoresJuego` usa solo la API de libGDX (acelerómetro), sin librerías nuevas. Se actualiza en `ChemLabGame.render()`.

- Agitar: en LABORATORIO y REACCIONES inicia la mezcla (`mezclarPorSensor()`).
- Inclinar: en LABORATORIO, REACCIONES, SOLUCIONES y BALANCEO mueve la cámara (`Escenario3D.inclinar()`), sumado al giro con el dedo.
- Ya no hay botón de SENSORES ni de SONIDO en el menú: ambos quedan siempre activos (`Progreso.sensoresActivos` y `Progreso.sonidoActivo` valen true por defecto).
- En PC no hay sensor: F2 simula una sacudida.
- Si al inclinar la escena se mueve al revés, cambia `INVERTIR_INCLINACION_X/Y` al inicio de `SensoresJuego.java`.
