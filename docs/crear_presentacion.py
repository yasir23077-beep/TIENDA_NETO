from pathlib import Path
# Requiere: python -m pip install python-pptx
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE, MSO_CONNECTOR
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.util import Inches, Pt


OUT = Path(__file__).with_name('PRESENTACION_SISTEMA_VENTAS_NETO_ACTUALIZADA.pptx')
prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
BLANK = prs.slide_layouts[6]

NAVY = '142B43'
INK = '17324D'
GREEN = '67B32E'
LIME = 'C7E76B'
ORANGE = 'F28A2E'
BG = 'F4F7F3'
WHITE = 'FFFFFF'
MUTED = '5E7183'
PALE_GREEN = 'E9F4DF'
PALE_BLUE = 'E8EFF5'
PALE_ORANGE = 'FFF0E2'
RED = 'B6544D'
FONT = 'Aptos'


def color(value):
    return RGBColor.from_string(value)


def rect(slide, x, y, w, h, fill, radius=False, line=None):
    shp = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE if radius else MSO_SHAPE.RECTANGLE,
                                 Inches(x), Inches(y), Inches(w), Inches(h))
    shp.fill.solid(); shp.fill.fore_color.rgb = color(fill)
    shp.line.fill.background() if line is None else None
    if line:
        shp.line.color.rgb = color(line)
    if radius:
        shp.adjustments[0] = 0.12
    return shp


def text(slide, value, x, y, w, h, size=18, col=INK, bold=False,
         align=PP_ALIGN.LEFT, valign=MSO_ANCHOR.TOP, font=FONT, margin=0.02):
    box = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = box.text_frame; tf.clear(); tf.word_wrap = True
    tf.margin_left = Inches(margin); tf.margin_right = Inches(margin)
    tf.margin_top = Inches(margin); tf.margin_bottom = Inches(margin)
    tf.vertical_anchor = valign
    p = tf.paragraphs[0]; p.alignment = align
    p.space_after = Pt(0)
    r = p.add_run(); r.text = value
    r.font.name = font; r.font.size = Pt(size); r.font.bold = bold; r.font.color.rgb = color(col)
    return box


def rich_text(slide, segments, x, y, w, h, size=18, col=INK, align=PP_ALIGN.LEFT):
    box = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = box.text_frame; tf.clear(); tf.word_wrap = True
    tf.margin_left = Inches(.02); tf.margin_right = Inches(.02)
    p = tf.paragraphs[0]; p.alignment = align
    for value, bold, seg_col in segments:
        r = p.add_run(); r.text = value; r.font.name = FONT; r.font.size = Pt(size)
        r.font.bold = bold; r.font.color.rgb = color(seg_col or col)
    return box


def new_slide(dark=False):
    s = prs.slides.add_slide(BLANK)
    bg = s.background.fill; bg.solid(); bg.fore_color.rgb = color(NAVY if dark else BG)
    return s


def footer(slide, n, dark=False, source=None):
    col = 'B8C6D1' if dark else MUTED
    text(slide, 'PROYECTO ACADÉMICO · DATOS DE DEMOSTRACIÓN', .55, 7.14, 8.8, .18, 8, col)
    text(slide, f'{n:02}', 12.35, 7.08, .4, .25, 10, GREEN if not dark else LIME, True, PP_ALIGN.RIGHT)
    if source:
        text(slide, source, .55, 6.86, 11.8, .2, 8, col)


def heading(slide, eyebrow, title, subtitle=None, dark=False):
    c = LIME if dark else GREEN
    text(slide, eyebrow.upper(), .62, .42, 11.8, .22, 10, c, True)
    text(slide, title, .62, .78, 12.0, .65, 29, WHITE if dark else NAVY, True)
    if subtitle:
        text(slide, subtitle, .64, 1.45, 11.8, .48, 14, 'D5E0E8' if dark else MUTED)


def bullet_card(slide, x, y, w, h, title, body, accent=GREEN, dark=False, number=None):
    rect(slide, x, y, w, h, '203B55' if dark else WHITE, True)
    rect(slide, x, y, .07, h, accent)
    tx = x + .28
    if number:
        text(slide, number, tx, y+.2, .5, .35, 19, accent, True)
        tx += .62
    text(slide, title, tx, y+.19, w-(tx-x)-.22, .38, 16, WHITE if dark else NAVY, True)
    text(slide, body, tx, y+.65, w-(tx-x)-.28, h-.76, 12.4, 'D5E0E8' if dark else MUTED)


def pill(slide, label, x, y, w, fill=PALE_GREEN, fg=INK):
    rect(slide, x, y, w, .34, fill, True)
    text(slide, label, x+.06, y+.05, w-.12, .2, 9, fg, True, PP_ALIGN.CENTER)


# 1 · Portada
s = new_slide(True)
rect(s, 9.4, 0, 3.93, 7.5, GREEN)
rect(s, 10.0, .75, 2.55, 2.55, NAVY, True)
text(s, 'NETO', 10.22, 1.52, 2.1, .65, 34, WHITE, True, PP_ALIGN.CENTER)
for i, lab in enumerate(['VENTA', 'STOCK', 'SUCURSAL']):
    rect(s, 9.88, 4.02+i*.67, 2.84, .48, WHITE, True)
    text(s, lab, 10.02, 4.13+i*.67, 2.56, .2, 12, NAVY, True, PP_ALIGN.CENTER)
text(s, 'SISTEMA DE VENTAS', .72, 1.06, 8.3, .7, 34, WHITE, True)
text(s, 'Propuesta académica para una operación\nde tienda con varias sucursales', .76, 1.98, 8.0, 1.08, 25, 'DCE8EF')
rect(s, .78, 3.42, 1.15, .08, ORANGE)
text(s, 'Ventas · inventario · historial · usuarios', .78, 3.77, 7.9, .42, 17, LIME, True)
text(s, 'Presentado por: ____________________    Grupo: ______', .78, 5.94, 8.0, .32, 12, 'C4D0DA')
text(s, 'Prototipo escolar independiente; no es un sistema oficial de Tiendas Neto.', .78, 6.46, 8.3, .42, 10, 'B8C6D1')
footer(s, 1, True)

# 2 · El contexto
s = new_slide()
heading(s, '01 · Contexto', '¿Por qué pensar en Tiendas Neto?',
        'El caso de uso es una cadena de tiendas donde importan la operación sencilla y la disponibilidad por sucursal.')
bullet_card(s, .7, 2.15, 3.83, 2.65, 'Modelo cercano al cliente',
            'Neto comunica una propuesta de despensa de calidad a precios bajos y tiendas cercanas.', GREEN, number='01')
bullet_card(s, 4.75, 2.15, 3.83, 2.65, 'Operación distribuida',
            'Su sitio oficial informa presencia en más de 20 estados y más de 2,000 tiendas.', ORANGE, number='02')
bullet_card(s, 8.8, 2.15, 3.83, 2.65, 'Necesidad del proyecto',
            'Un prototipo académico permite mostrar cómo registrar ventas y consultar existencias por tienda.', GREEN, number='03')
rect(s, .72, 5.22, 11.88, .82, PALE_ORANGE, True)
text(s, 'Alcance honesto', .95, 5.4, 1.65, .25, 12, NAVY, True)
text(s, 'Es una propuesta escolar basada en un escenario de retail; no fue solicitada, validada ni desplegada por Tiendas Neto.',
     2.65, 5.34, 9.55, .4, 13, INK)
footer(s, 2, source='Fuente: sitio oficial de Tiendas Neto, “Quiénes somos” (consulta: diciembre de 2026).')

# 3 · Situación problema
s = new_slide()
heading(s, '02 · Justificación', '¿Qué problema busca atender?',
        'Hipótesis del proyecto: en una operación con sucursales se necesita consultar ventas y stock con datos organizados.')
items = [
    ('Captura', 'Registrar los artículos, cantidades, sucursal y forma de pago.'),
    ('Existencias', 'Descontar stock al vender y registrar movimientos de inventario.'),
    ('Seguimiento', 'Consultar folios, importes, estados y bitácora de acciones.'),
]
for i,(title,body) in enumerate(items):
    x=.82+i*4.14
    rect(s,x,2.26,3.72,2.28,WHITE,True)
    text(s,f'0{i+1}',x+.25,2.5,.7,.52,26,GREEN,True)
    text(s,title,x+.25,3.17,3.1,.38,19,NAVY,True)
    text(s,body,x+.25,3.68,3.12,.7,13,MUTED)
rect(s,.82,5.05,11.85,.9,NAVY,True)
text(s,'Objetivo general',1.08,5.25,2.1,.28,14,LIME,True)
text(s,'Centralizar el registro de ventas y el control básico de inventario de varias sucursales.',3.15,5.2,8.95,.4,17,WHITE,True)
footer(s, 3)

# 4 · Solución
s = new_slide()
heading(s, '03 · Solución', '¿Qué permite hacer el sistema?', 'Flujo principal de un cobro y sus datos asociados.')
steps = [
    ('01','Elegir tienda','Selecciona la sucursal activa.'),
    ('02','Escanear','Busca por código o nombre.'),
    ('03','Armar ticket','Agrega artículos y revisa stock.'),
    ('04','Cobrar','Registra efectivo o tarjeta.'),
    ('05','Consultar','Guarda folio, venta e inventario.'),
]
for i,(num,title,body) in enumerate(steps):
    x=.58+i*2.55
    rect(s,x,2.55,2.18,2.24,WHITE,True)
    rect(s,x+.18,2.76,.52,.52,GREEN if i!=3 else ORANGE,True)
    text(s,num,x+.2,2.91,.48,.18,11,WHITE,True,PP_ALIGN.CENTER)
    text(s,title,x+.18,3.52,1.82,.34,15,NAVY,True)
    text(s,body,x+.18,3.98,1.82,.55,11.2,MUTED)
    if i < 4:
        line=s.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x+2.18), Inches(3.65), Inches(x+2.48), Inches(3.65))
        line.line.color.rgb=color(GREEN); line.line.width=Pt(2)
rect(s,.7,5.3,11.9,.7,PALE_BLUE,True)
text(s,'Resultado:',.95,5.49,1.25,.24,13,NAVY,True)
text(s,'ticket consultable + movimientos de inventario + historial por sucursal',2.22,5.46,9.8,.28,15,INK)
footer(s, 4)

# 5 · Funciones y perfiles
s = new_slide()
heading(s, '04 · Funciones', 'Módulos y permisos', 'La interfaz organiza las tareas por rol y el backend vuelve a validar permisos.')
modules=[('Punto de venta','Carrito, pago y registro de ticket.'),('Historial','Consulta, exportación y estados de venta.'),('Inventario','Entradas, salidas y existencias por sucursal.'),('Catálogos','Productos, sucursales y precios.'),('Usuarios','Cuentas con perfiles.'),('Auditoría','Registro de acciones relevantes.')]
for i,(t,b) in enumerate(modules):
    col=i%3; row=i//3; x=.72+col*4.1; y=2.03+row*1.63
    bullet_card(s,x,y,3.78,1.35,t,b,accent=GREEN if i%2==0 else ORANGE)
rect(s,.78,5.57,11.78,.62,NAVY,True)
text(s,'CAJERO',1.02,5.76,1.15,.22,12,LIME,True)
text(s,'registra ventas',2.18,5.76,2.0,.22,12,WHITE)
text(s,'LÍDER',4.32,5.76,1.0,.22,12,LIME,True)
text(s,'administra tareas autorizadas',5.25,5.76,2.9,.22,12,WHITE)
text(s,'ENCARGADO',8.22,5.76,1.55,.22,12,LIME,True)
text(s,'gestiona usuarios y auditoría',9.72,5.76,2.55,.22,12,WHITE)
footer(s, 5)

# 6 · Arquitectura
s = new_slide(True)
heading(s, '05 · Tecnología', '¿Cómo está construido?', 'Docker Compose levanta la interfaz, la API y la base de datos.', True)
cards=[('NAVEGADOR','React + Vite','Pantallas de venta y administración'),('API','Java + Spring Boot','Reglas, permisos y movimientos'),('BASE DE DATOS','MariaDB','Ventas, catálogos y existencias')]
xs=[.8,4.85,8.9]
for i,(ey,t,b) in enumerate(cards):
    x=xs[i]; rect(s,x,2.5,3.45,1.82,'203B55',True)
    text(s,ey,x+.24,2.75,2.9,.25,10,LIME,True)
    text(s,t,x+.24,3.17,2.9,.35,20,WHITE,True)
    text(s,b,x+.24,3.65,2.95,.42,12,'D5E0E8')
    if i<2:
        line=s.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x+3.45), Inches(3.4), Inches(x+3.95), Inches(3.4))
        line.line.color.rgb=color(ORANGE); line.line.width=Pt(2)
rect(s,1.9,4.87,9.53,.67,GREEN,True)
text(s,'COMPOSE: construye y conecta los 3 servicios en una red local',2.15,5.08,9.0,.25,15,WHITE,True,PP_ALIGN.CENTER)
text(s,'La base persiste en un volumen Docker; el contenedor no es el repositorio ni sustituye el código.',1.7,5.89,10.1,.35,13,'D5E0E8',False,PP_ALIGN.CENTER)
footer(s, 6, True)

# 7 · Dispositivos
s = new_slide()
heading(s, '06 · Equipo', 'Periféricos y estado de integración', 'La PC de caja conecta el navegador con periféricos locales.')
bullet_card(s,.72,2.08,3.78,2.56,'Huella ZK · usada','Es el único dispositivo biométrico usado. El lector pasó la verificación en el Demo del fabricante; el flujo completo en ventas sigue en validación.',GREEN)
bullet_card(s,4.78,2.08,3.78,2.56,'Código de barras · después','No se implementó para esta entrega. Se propone como mejora para capturar productos con más rapidez.',ORANGE)
bullet_card(s,8.84,2.08,3.78,2.56,'Impresora · después','La integración y el formato para impresora de tickets quedan como trabajo futuro.',GREEN)
rect(s,.74,5.05,11.85,.84,PALE_ORANGE,True)
text(s,'Límite importante',.98,5.26,1.8,.25,13,NAVY,True)
text(s,'La opción “tarjeta” guarda el método elegido; no procesa pagos bancarios. La huella requiere el conector Windows abierto.',2.85,5.19,9.3,.43,13,INK)
footer(s, 7)

# 8 · Comparación
s = new_slide(True)
heading(s, '07 · Comparación', 'Problemas reportados y respuesta del prototipo',
        'Los dos primeros puntos provienen de observaciones del sistema actual; las demás capacidades se comparan solo donde hay información.', True)
rect(s,.72,2.12,5.8,.48,'365169',True); text(s,'SISTEMA ACTUAL · REPORTADO',.95,2.25,5.3,.2,12,WHITE,True,PP_ALIGN.CENTER)
rect(s,6.8,2.12,5.8,.48,GREEN,True); text(s,'NUESTRA PROPUESTA',7.02,2.25,5.3,.2,12,WHITE,True,PP_ALIGN.CENTER)
rows=[
    ('Disponibilidad','Se reportan caídas del servidor varias veces por semana.','Docker Compose permite levantar una instancia local de demostración; no incorpora alta disponibilidad ni modo offline.'),
    ('Facilidad de uso','La interfaz actual se reporta difícil de usar.','Flujo de venta con búsqueda, carrito, importe y pago visibles; falta validarlo con empleados.'),
    ('Inventario','No se compara: no hay datos confirmados.','Consulta de existencias y ventas por sucursal.'),
    ('Control','No se compara: no hay datos confirmados.','Roles, confirmaciones y bitácora de acciones.'),
    ('Alcance','Sistema usado en operación, según lo reportado.','Prototipo académico sin integración empresarial ni soporte operativo.')]
for i,(a,b,c) in enumerate(rows):
    y=2.84+i*.62
    if i%2==0: rect(s,.72,y-.07,11.88,.54,'203B55',True)
    text(s,a,.92,y,1.34,.25,11,LIME,True)
    text(s,b,2.34,y,4.0,.34,11.1,WHITE)
    text(s,c,6.95,y,5.35,.34,11.1,'D5E0E8')
rect(s,1.06,6.16,11.2,.45,PALE_ORANGE,True)
text(s,'La propuesta mejora el flujo de uso; resolver caídas de servidor requeriría redundancia, monitoreo y pruebas de continuidad.',1.24,6.29,10.85,.18,10,NAVY,True,PP_ALIGN.CENTER)
footer(s, 8, True)

# 9 · Ventajas y desventajas
s = new_slide()
heading(s, '08 · Evaluación', 'Ventajas y límites del proyecto', 'La propuesta mejora el flujo de caja, pero aún no está lista para operación empresarial.')
rect(s,.72,2.04,5.78,3.95,WHITE,True); rect(s,.72,2.04,5.78,.12,GREEN)
text(s,'VENTAJAS',1.02,2.35,4.9,.36,18,NAVY,True)
pros=['Flujo de venta e inventario en un mismo sistema.','Existencias y tickets asociados a sucursales.','Roles y validación de acciones en el backend.','Compose permite reproducir la demo desde Git.','Sin licencia de POS comercial para la demostración.']
for i,item in enumerate(pros):
    text(s,'+',1.02,2.94+i*.52,.25,.26,16,GREEN,True)
    text(s,item,1.38,2.95+i*.52,4.72,.32,12.4,INK)
rect(s,6.82,2.04,5.78,3.95,WHITE,True); rect(s,6.82,2.04,5.78,.12,ORANGE)
text(s,'DESVENTAJAS / PENDIENTES',7.12,2.35,5.0,.36,18,NAVY,True)
cons=['Datos, usuarios y sucursales de demostración.','No procesa pagos ni emite comprobantes fiscales.','No tiene alta disponibilidad ni modo sin conexión.','No sincroniza con ERP, precios o stock de NETO.','Biometría requiere validar el conector; aún falta soporte operativo.']
for i,item in enumerate(cons):
    text(s,'–',7.12,2.94+i*.52,.25,.26,16,ORANGE,True)
    text(s,item,7.48,2.95+i*.52,4.72,.38,12.1,INK)
footer(s, 9)

# 10 · Datos demostrativos
s = new_slide()
heading(s, '09 · Datos de demostración', 'Información incluida en una base nueva', 'El sistema carga automáticamente registros ficticios para mostrar sus funciones.')
stats=[('22','productos'),('8','sucursales'),('3','tickets demo')]
for i,(n,label) in enumerate(stats):
    x=.88+i*4.05
    rect(s,x,2.15,3.55,1.55,NAVY,True)
    text(s,n,x+.18,2.38,3.15,.65,34,LIME,True,PP_ALIGN.CENTER)
    text(s,label,x+.18,3.15,3.15,.25,14,WHITE,True,PP_ALIGN.CENTER)
rect(s,.9,4.18,11.5,1.02,PALE_GREEN,True)
text(s,'Arranque',1.18,4.42,1.35,.26,14,NAVY,True)
text(s,'Clonar rama feature/diseno-sistema → crear .env → docker compose up --build -d → abrir localhost:5174',2.55,4.37,9.4,.47,13,INK)
text(s,'El historial demo se crea solo si la base no tiene ventas. Las contraseñas de cajero, líder y encargado se configuran en .env.',1.08,5.55,11.15,.45,13,MUTED,False,PP_ALIGN.CENTER)
footer(s, 10)

# 11 · Conclusión y evolución
s = new_slide(True)
heading(s, '10 · Cierre', 'Conclusión', 'El proyecto demuestra cómo conectar la venta con el inventario y el historial por tienda.', True)
text(s,'“Un sistema de caja no solo cobra: también deja datos ordenados para revisar qué se vendió y dónde.”',
     1.08,2.15,11.2,1.0,26,WHITE,True,PP_ALIGN.CENTER)
text(s,'SIGUIENTE ETAPA',1.0,4.08,2.2,.25,11,LIME,True)
roadmap=['Probar con usuarios y datos reales autorizados','Validar el lector de huella de extremo a extremo','Integrar pagos, facturación y sistemas empresariales','Definir respaldos, soporte y seguridad de operación']
for i,t in enumerate(roadmap):
    x=1.0+(i%2)*5.75; y=4.55+(i//2)*.72
    rect(s,x,y,.4,.4,ORANGE if i==0 else GREEN,True)
    text(s,str(i+1),x,y+.08,.4,.2,10,WHITE,True,PP_ALIGN.CENTER)
    text(s,t,x+.56,y+.04,4.9,.34,13,WHITE)
text(s,'Preguntas',10.75,6.1,1.6,.4,20,LIME,True,PP_ALIGN.RIGHT)
footer(s, 11, True)

# 12 · Referencias
s = new_slide()
heading(s, 'Fuentes y alcance', 'Referencias', 'Fuentes públicas usadas para el contexto; el contenido del software proviene del repositorio del proyecto.')
refs=[
    ('Tiendas Neto · Quiénes somos','https://tiendasneto.com.mx/quienes-somos','Contexto institucional, propuesta de precios y presencia de tiendas.'),
    ('Tiendas Neto · Productos','https://tiendasneto.com.mx/productos','Categorías y nota pública de que disponibilidad/precios varían por tienda.'),
    ('README del proyecto','../README.md','Tecnologías, funciones, puertos y alcance del prototipo.'),
    ('Guía de entrega Docker','ENTREGA_DOCKER.md','Instrucciones para clonar y ejecutar la demo.')]
for i,(title,url,desc) in enumerate(refs):
    y=2.1+i*.83
    rect(s,.82,y,11.65,.65,WHITE,True)
    text(s,title,1.06,y+.11,3.1,.25,13,NAVY,True)
    t=text(s,url,4.15,y+.13,4.5,.22,10,GREEN,True)
    if url.startswith('http'):
        run=t.text_frame.paragraphs[0].runs[0]; run.hyperlink.address=url
    text(s,desc,8.55,y+.1,3.56,.34,10.1,MUTED)
rect(s,.85,5.75,11.6,.7,PALE_ORANGE,True)
text(s,'Nota:',1.08,5.97,.56,.22,11,NAVY,True)
text(s,'Las caídas y la dificultad de uso son observaciones reportadas; no se atribuyen a fuentes públicas oficiales.',1.7,5.92,10.3,.3,11,INK)
footer(s, 12)

prs.core_properties.title = 'Sistema de ventas NETO · Propuesta académica'
prs.core_properties.subject = 'Presentación del prototipo, justificación, comparación y límites'
prs.core_properties.author = 'Proyecto académico Sistema de ventas NETO'
prs.core_properties.keywords = 'punto de venta, inventario, sucursales, Docker'
prs.save(OUT)
print(OUT)
