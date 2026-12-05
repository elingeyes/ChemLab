#!/usr/bin/env python3
"""
Genera todos los íconos de ChemLab (Android y escritorio) a partir de UNA imagen.

USO (desde la carpeta ChemLab):
    pip install pillow
    python icono/generar_iconos.py                      # usa icono/icono_juego.png
    python icono/generar_iconos.py mi_logo.png          # usa tu propio logo

La imagen debe ser PNG con fondo TRANSPARENTE, cuadrada (ideal 1024x1024) y con el
dibujo centrado y con margen alrededor (Android recorta los bordes).
Si el archivo no existe, se crea un ícono provisional (matraz).
"""
import io
import os
import sys

from PIL import Image, ImageDraw, ImageFilter

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
AQUI = os.path.join(RAIZ, "icono")

FONDO = (10, 26, 56, 255)  # azul oscuro (el mismo de ic_background_color)


def icono_provisional(tam=1024):
    """Matraz con líquido cian y burbujas, sobre fondo transparente."""
    k = 4
    s = tam * k
    im = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)

    def p(x, y):
        return (x * s / 1024, y * s / 1024)

    cuerpo = [p(430, 250), p(430, 440), p(250, 740), p(250, 760),
              p(290, 800), p(734, 800), p(774, 760), p(774, 740),
              p(594, 440), p(594, 250)]

    # Líquido (se recorta con la forma del matraz)
    mascara = Image.new("L", (s, s), 0)
    ImageDraw.Draw(mascara).polygon(cuerpo, fill=255)
    liquido = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    ld = ImageDraw.Draw(liquido)
    ld.rectangle([0, p(0, 600)[1], s, s], fill=(34, 211, 238, 255))
    ld.rectangle([0, p(0, 700)[1], s, s], fill=(14, 165, 200, 255))
    im.paste(liquido, (0, 0), Image.composite(liquido.split()[3], Image.new("L", (s, s), 0), mascara))

    # Contorno del vidrio
    d.line(cuerpo + [cuerpo[0]], fill=(235, 250, 255, 255), width=int(s * 0.034), joint="curve")
    # Boca del matraz
    d.rounded_rectangle([p(400, 215)[0], p(0, 215)[1], p(624, 0)[0], p(0, 265)[1]],
                        radius=int(s * 0.02), fill=(235, 250, 255, 255))
    # Burbujas
    for cx, cy, r in [(480, 560, 26), (560, 500, 18), (520, 380, 22), (600, 640, 14)]:
        x, y = p(cx, cy)
        rr = r * s / 1024
        d.ellipse([x - rr, y - rr, x + rr, y + rr], outline=(235, 250, 255, 255), width=int(s * 0.008))

    return im.resize((tam, tam), Image.LANCZOS)


def cargar_logo(ruta):
    if os.path.exists(ruta):
        im = Image.open(ruta).convert("RGBA")
        lado = max(im.size)
        lienzo = Image.new("RGBA", (lado, lado), (0, 0, 0, 0))
        lienzo.paste(im, ((lado - im.width) // 2, (lado - im.height) // 2))
        return lienzo
    print("No se encontró", ruta, "-> se crea un ícono provisional.")
    im = icono_provisional()
    im.save(os.path.join(AQUI, "icono_juego.png"))
    return im


def escalar(im, lado):
    return im.resize((lado, lado), Image.LANCZOS)


def icono_cuadrado(logo, lado, redondeo=0.18, proporcion=0.78):
    """Ícono clásico: fondo azul con esquinas redondeadas y el logo encima."""
    k = 4
    s = lado * k
    base = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    ImageDraw.Draw(base).rounded_rectangle([0, 0, s - 1, s - 1], radius=int(s * redondeo), fill=FONDO)
    interior = int(s * proporcion)
    base.alpha_composite(escalar(logo, interior), ((s - interior) // 2, (s - interior) // 2))
    return base.resize((lado, lado), Image.LANCZOS)


def guardar(im, *partes):
    ruta = os.path.join(RAIZ, *partes)
    os.makedirs(os.path.dirname(ruta), exist_ok=True)
    im.save(ruta)
    print("  ", os.path.relpath(ruta, RAIZ))


def main():
    origen = sys.argv[1] if len(sys.argv) > 1 else os.path.join(AQUI, "icono_juego.png")
    logo = cargar_logo(origen)

    print("Android:")
    for carpeta, lado in [("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)]:
        guardar(icono_cuadrado(logo, lado), "android", "res", "drawable-" + carpeta, "ic_launcher.png")
    guardar(icono_cuadrado(logo, 512), "android", "ic_launcher-web.png")

    # Ícono adaptativo (Android 8+): capa de primer plano de 432 px.
    # Android recorta ~1/3 del borde, por eso el logo ocupa el 80 % del lienzo (deja margen en tu imagen).
    capa = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    interior = int(432 * 0.80)
    capa.alpha_composite(escalar(logo, interior), ((432 - interior) // 2, (432 - interior) // 2))
    guardar(capa, "android", "res", "drawable-nodpi", "ic_launcher_foreground.png")

    print("Escritorio:")
    for lado in (16, 32, 64, 128):
        guardar(icono_cuadrado(logo, lado), "lwjgl3", "src", "main", "resources", "chemlab%d.png" % lado)
    grande = icono_cuadrado(logo, 512)
    guardar(escalar(grande, 128), "lwjgl3", "icons", "logo.png")
    grande.save(os.path.join(RAIZ, "lwjgl3", "icons", "logo.ico"),
                sizes=[(16, 16), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
    print("   lwjgl3/icons/logo.ico")
    escalar(grande, 512).save(os.path.join(RAIZ, "lwjgl3", "icons", "logo.icns"))
    print("   lwjgl3/icons/logo.icns")
    print("Listo.")


if __name__ == "__main__":
    main()
