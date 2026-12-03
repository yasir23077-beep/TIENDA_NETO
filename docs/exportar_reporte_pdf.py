"""Exporta REPORTE_PROYECTO.md a PDF usando solo la biblioteca estándar."""

from pathlib import Path
import re
import textwrap


DIRECTORIO = Path(__file__).resolve().parent
FUENTE = DIRECTORIO / "REPORTE_PROYECTO.md"
DESTINO = DIRECTORIO / "REPORTE_PROYECTO.pdf"
ANCHO = 82
ALTO = 49


def limpiar_markdown(linea: str) -> str:
    linea = re.sub(r"<br\s*/?>", "", linea, flags=re.IGNORECASE)
    linea = re.sub(r"\[([^]]+)\]\([^)]+\)", r"\1", linea)
    linea = re.sub(r"`([^`]+)`", r"\1", linea)
    linea = linea.replace("**", "").replace("*", "")
    linea = linea.replace("|", "  |  ")
    return linea


def construir_paginas(texto: str) -> list[list[tuple[str, str]]]:
    paginas: list[list[tuple[str, str]]] = [[]]
    for original in texto.splitlines():
        linea = original.strip()
        if not linea or linea == "---" or linea.startswith("```"):
            if linea == "---" and paginas[-1]:
                paginas.append([])
            elif not linea:
                paginas[-1].append(("", "body"))
            continue
        if linea.startswith("# "):
            estilo, contenido = "title", linea[2:]
            ancho = 58
        elif linea.startswith("## "):
            estilo, contenido = "h1", linea[3:]
            ancho = ANCHO
        elif linea.startswith("### "):
            estilo, contenido = "h2", linea[4:]
            ancho = ANCHO
        elif linea.startswith("- "):
            estilo, contenido = "body", "• " + limpiar_markdown(linea[2:])
            ancho = ANCHO
        elif linea.startswith("> "):
            estilo, contenido = "italic", limpiar_markdown(linea[2:])
            ancho = ANCHO
        else:
            estilo, contenido = "body", limpiar_markdown(linea)
            ancho = ANCHO

        for trozo in textwrap.wrap(contenido, width=ancho, break_long_words=True,
                                   break_on_hyphens=False) or [""]:
            if len(paginas[-1]) >= ALTO:
                paginas.append([])
            paginas[-1].append((trozo, estilo))
        if estilo in {"title", "h1", "h2"}:
            paginas[-1].append(("", "body"))
    return [pagina for pagina in paginas if pagina]


def literal_pdf(texto: str) -> str:
    datos = texto.encode("cp1252", errors="replace")
    return "<" + datos.hex().upper() + ">"


def crear_pdf(paginas: list[list[tuple[str, str]]]) -> bytes:
    objetos: list[bytes] = []
    num_paginas = len(paginas)
    id_catalogo, id_arbol, id_regular, id_negrita, id_cursiva = 1, 2, 3, 4, 5
    id_pagina_inicio = 6
    hijos = " ".join(f"{id_pagina_inicio + i * 2} 0 R" for i in range(num_paginas))
    objetos.extend([
        b"<< /Type /Catalog /Pages 2 0 R >>",
        f"<< /Type /Pages /Kids [{hijos}] /Count {num_paginas} >>".encode(),
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Times-Roman /Encoding /WinAnsiEncoding >>",
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Times-Bold /Encoding /WinAnsiEncoding >>",
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Times-Italic /Encoding /WinAnsiEncoding >>",
    ])
    fuentes = b"/F1 3 0 R /F2 4 0 R /F3 5 0 R"

    for indice, pagina in enumerate(paginas):
        id_pagina = id_pagina_inicio + indice * 2
        id_contenido = id_pagina + 1
        comandos = ["BT"]
        y = 752
        for linea, estilo in pagina:
            if estilo == "title":
                fuente, tamano, espacio = "F2", 21, 12
            elif estilo == "h1":
                fuente, tamano, espacio = "F2", 15, 8
            elif estilo == "h2":
                fuente, tamano, espacio = "F2", 12, 5
            elif estilo == "italic":
                fuente, tamano, espacio = "F3", 10, 4
            else:
                fuente, tamano, espacio = "F1", 10, 3
            if linea:
                comandos.append(f"/{fuente} {tamano} Tf 54 {y} Td {literal_pdf(linea)} Tj")
                comandos.append(f"-54 {-y} Td")
            y -= tamano + espacio
        comandos.append("ET")
        comandos.append(f"BT /F1 8 Tf 54 28 Td {literal_pdf(f'Informe del proyecto | Página {indice + 1}')} Tj ET")
        stream = "\n".join(comandos).encode("ascii")
        objetos.append(
            f"<< /Type /Page /Parent {id_arbol} 0 R /MediaBox [0 0 612 792] "
            f"/Resources << /Font << {fuentes} >> >> /Contents {id_contenido} 0 R >>".encode()
        )
        objetos.append(b"<< /Length " + str(len(stream)).encode() + b" >>\nstream\n" + stream + b"\nendstream")

    salida = bytearray(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
    offsets = [0]
    for numero, objeto in enumerate(objetos, start=1):
        offsets.append(len(salida))
        salida.extend(f"{numero} 0 obj\n".encode() + objeto + b"\nendobj\n")
    inicio_xref = len(salida)
    salida.extend(f"xref\n0 {len(offsets)}\n0000000000 65535 f \n".encode())
    for offset in offsets[1:]:
        salida.extend(f"{offset:010d} 00000 n \n".encode())
    salida.extend(
        f"trailer\n<< /Size {len(offsets)} /Root {id_catalogo} 0 R >>\n"
        f"startxref\n{inicio_xref}\n%%EOF\n".encode()
    )
    return bytes(salida)


def main() -> None:
    paginas = construir_paginas(FUENTE.read_text(encoding="utf-8"))
    DESTINO.write_bytes(crear_pdf(paginas))
    print(f"PDF creado: {DESTINO} ({len(paginas)} páginas)")


if __name__ == "__main__":
    main()
