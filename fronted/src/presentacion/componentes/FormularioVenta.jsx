// Formulario para preparar un carrito y registrar varios productos en un mismo cobro.
import { useEffect, useRef, useState } from 'react'
// Reutiliza conversiones y cálculos definidos en el modelo de ventas.
import { calcularTotalVenta, normalizarVenta } from '../../modelos/venta'

const moneda = new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' })

// Función: Administra el formulario de venta y los artículos del carrito.
function FormularioVenta({ ventaEnEdicion, productos, existencias = [], sucursales, sucursalActual, onSucursalChange, onGuardar, onCancelar }) {
  const [productoId, setProductoId] = useState('')
  const [busquedaProducto, setBusquedaProducto] = useState('')
  const [cantidad, setCantidad] = useState(1)
  const [sucursal, setSucursal] = useState(ventaEnEdicion?.sucursal ?? sucursalActual ?? '')
  // Método inicial de cobro; el selector permite cambiarlo a tarjeta bancaria.
  const [formaPago, setFormaPago] = useState('EFECTIVO')
  const [carrito, setCarrito] = useState([])
  const [guardando, setGuardando] = useState(false)
  const [errorProducto, setErrorProducto] = useState('')
  const [codigoBarras, setCodigoBarras] = useState('')
  const [ticketImpresion, setTicketImpresion] = useState(null)
  const lectorCodigoRef = useRef(null)

  // Recupera el producto completo para mostrar su precio y enviar su identificador.
  const productoSeleccionado = productos.find((item) => String(item.id) === String(productoId))
  const stockSeleccionado = existencias.find((item) => String(item.productoId) === String(productoId))?.existencias
  // Limita las opciones usando el código, nombre o categoría escritos en la búsqueda.
  const productosFiltrados = productos.filter((item) =>
    [item.codigo, item.nombre, item.categoria].some((valor) =>
      String(valor ?? '').toLocaleLowerCase().includes(busquedaProducto.trim().toLocaleLowerCase())))
  // Suma el importe de cada artículo para mostrar el total antes de cobrar.
  const totalCarrito = carrito.reduce((suma, item) => suma + Number(item.precio) * item.cantidad, 0)
  // Recalcula el importe de la venta seleccionada cuando cambia la cantidad.
  const totalEdicion = calcularTotalVenta(cantidad, ventaEnEdicion?.precioUnitario ?? productoSeleccionado?.precio ?? 0)

  // Prepara los campos cuando un lider o encargado abre una venta para editarla.
  useEffect(() => {
    if (!ventaEnEdicion) return
    const producto = productos.find((item) => item.nombre.toLocaleLowerCase() === ventaEnEdicion.producto?.toLocaleLowerCase())
    setProductoId(producto ? String(producto.id) : '')
    setCantidad(ventaEnEdicion.cantidad)
    setSucursal(ventaEnEdicion.sucursal ?? sucursalActual ?? '')
    setFormaPago(ventaEnEdicion.formaPago ?? 'EFECTIVO')
  }, [ventaEnEdicion, productos, sucursalActual])

  // Elige automaticamente la sucursal disponible al iniciar una venta nueva.
  useEffect(() => {
    if (!sucursal && sucursales.length) setSucursal(sucursalActual || sucursales[0].nombre)
  }, [sucursal, sucursales, sucursalActual])

  // Función: Busca un producto por el código escrito o escaneado.
  const seleccionarProductoPorCodigo = (codigo) => {
    const normalizarCodigo = (valor) => String(valor ?? '').replace(/\s/g, '').toLocaleLowerCase()
    const producto = productos.find((item) => normalizarCodigo(item.codigo) === normalizarCodigo(codigo))
    if (!producto) {
      setErrorProducto('No encontramos ese codigo en el catalogo.')
      return
    }
    setProductoId(String(producto.id))
    setCodigoBarras('')
    setErrorProducto('')
    // Los lectores USB suelen comportarse como teclado y enviar Enter al final.
    // Agrega directamente el artículo para que cada escaneo actualice el carrito.
    const disponible = existencias.find((item) => String(item.productoId) === String(producto.id))?.existencias
    const enCarrito = carrito.find((item) => item.productoId === producto.id)?.cantidad ?? 0
    if (disponible !== undefined && enCarrito + 1 > disponible) {
      setErrorProducto(`No hay más existencias de ${producto.nombre} en esta sucursal.`)
      lectorCodigoRef.current?.focus()
      return
    }
    setCarrito((actual) => {
      const existente = actual.find((item) => item.productoId === producto.id)
      if (existente) return actual.map((item) => item.productoId === producto.id ? { ...item, cantidad: item.cantidad + 1 } : item)
      return [...actual, { productoId: producto.id, codigo: producto.codigo, nombre: producto.nombre, precio: Number(producto.precio), cantidad: 1 }]
    })
    setProductoId('')
    lectorCodigoRef.current?.focus()
  }

  // Agrega el articulo al carrito y suma la cantidad si ya estaba en el.
  // Función: Valida y agrega el producto o acumula su cantidad.
  const agregarAlCarrito = () => {
    if (!productoSeleccionado) {
      setErrorProducto('Selecciona un producto del catalogo.')
      return
    }
    const unidades = Number(cantidad)
    if (!Number.isInteger(unidades) || unidades < 1) {
      setErrorProducto('La cantidad debe ser un numero entero mayor que cero.')
      return
    }
    const disponible = existencias.find((item) => String(item.productoId) === String(productoSeleccionado.id))?.existencias
    const enCarrito = carrito.find((item) => item.productoId === productoSeleccionado.id)?.cantidad ?? 0
    if (disponible !== undefined && enCarrito + unidades > disponible) {
      setErrorProducto(`Solo hay ${disponible - enCarrito} piezas disponibles de ${productoSeleccionado.nombre} en esta sucursal.`)
      return
    }
    setCarrito((actual) => {
      const existente = actual.find((item) => item.productoId === productoSeleccionado.id)
      if (existente) return actual.map((item) => item.productoId === productoSeleccionado.id
        ? { ...item, cantidad: item.cantidad + unidades }
        : item)
      return [...actual, {
        productoId: productoSeleccionado.id,
        codigo: productoSeleccionado.codigo,
        nombre: productoSeleccionado.nombre,
        precio: Number(productoSeleccionado.precio),
        cantidad: unidades,
      }]
    })
    setProductoId('')
    setCantidad(1)
    setErrorProducto('')
  }

  // Envia el ticket completo; al editar, mantiene la operacion individual existente.
  // Función: Valida los datos y envía una venta o el carrito completo.
  const manejarEnvio = async (evento) => {
    evento.preventDefault()
    if (!sucursal) {
      setErrorProducto('Selecciona una sucursal antes de cobrar.')
      return
    }
    if (ventaEnEdicion) {
      if (!productoSeleccionado) {
        setErrorProducto('Selecciona un producto del catalogo.')
        return
      }
      setGuardando(true)
      try {
        const exito = await onGuardar(normalizarVenta({
          producto: productoSeleccionado.nombre,
          cantidad,
          precioUnitario: productoSeleccionado.precio,
          sucursal,
          formaPago,
        }))
        if (exito) onCancelar()
      } finally {
        setGuardando(false)
      }
      return
    }
    if (!carrito.length) {
      setErrorProducto('Agrega al menos un producto al carrito antes de registrar la venta.')
      return
    }
    setGuardando(true)
    try {
      const exito = await onGuardar({
        sucursal,
        formaPago,
        productos: carrito.map((item) => ({ productoId: item.productoId, cantidad: item.cantidad })),
      })
      if (exito) {
        setTicketImpresion({ sucursal, formaPago, productos: carrito, total: totalCarrito, fecha: new Date(), folio: typeof exito === 'object' ? exito.folio : '' })
        setCarrito([])
        setProductoId('')
        setCantidad(1)
        lectorCodigoRef.current?.focus()
      }
    } finally {
      setGuardando(false)
    }
  }

  // Quita una linea antes de confirmar el cobro.
  // Función: Quita del carrito el producto indicado.
  const quitarDelCarrito = (productoIdQuitar) => {
    const producto = carrito.find((item) => item.productoId === productoIdQuitar)
    if (!window.confirm(`¿Seguro que quieres eliminar ${producto?.nombre ?? 'este producto'} del ticket actual?`)) return
    setCarrito((actual) => actual.filter((item) => item.productoId !== productoIdQuitar))
  }

  // Renderiza la captura de productos, la sucursal elegida y el ticket actual.
  return (
    <form onSubmit={manejarEnvio} className="sale-form">
      <div className="row g-3 align-items-end mb-3">
        <div className="col-md-4">
          <label htmlFor="sucursal-venta" className="form-label">Sucursal</label>
          <select id="sucursal-venta" className="form-select" value={sucursal} onChange={(e) => { setSucursal(e.target.value); onSucursalChange(e.target.value) }} required disabled={guardando}>
            <option value="" disabled>Selecciona una sucursal</option>
            {sucursales.map((item) => <option key={item.id} value={item.nombre}>{item.codigo} · {item.nombre}</option>)}
          </select>
        </div>
        <div className="col-md-8">
          <label htmlFor="buscar-producto" className="form-label">Buscar producto</label>
          <input id="buscar-producto" className="form-control mb-2" type="search" value={busquedaProducto} onChange={(e) => setBusquedaProducto(e.target.value)} placeholder="Nombre, codigo o categoria" disabled={guardando || !productos.length} />
          <select id="producto" className="form-select" value={productoId} disabled={guardando || !productosFiltrados.length} onChange={(e) => { setProductoId(e.target.value); setErrorProducto('') }}>
            <option value="">{productosFiltrados.length ? 'Selecciona un producto' : 'No hay productos coincidentes'}</option>
            {productosFiltrados.map((item) => {
              const stock = existencias.find((existencia) => String(existencia.productoId) === String(item.id))?.existencias
              return <option key={item.id} value={item.id}>{item.codigo} · {item.nombre} · {moneda.format(item.precio)}{stock === undefined ? '' : ` · ${stock} disponibles`}</option>
            })}
          </select>
          <small className="catalog-hint">{productoSeleccionado ? `Precio: ${moneda.format(productoSeleccionado.precio)}${stockSeleccionado === undefined ? '' : ` · Existencias: ${stockSeleccionado}`}` : 'Al elegir un producto se muestra su precio y existencia en la sucursal.'}</small>
        </div>
        <div className="col-md-4">
          <label htmlFor="codigo-barras" className="form-label">Codigo de barras (opcional)</label>
          <input ref={lectorCodigoRef} id="codigo-barras" className="form-control" value={codigoBarras} placeholder="Escanea o escribe el codigo" disabled={guardando || !productos.length}
            onChange={(e) => { setCodigoBarras(e.target.value); setErrorProducto('') }}
            onKeyDown={(e) => { if (e.key === 'Enter') { e.preventDefault(); seleccionarProductoPorCodigo(codigoBarras) } }} />
          <small className="catalog-hint">Escanea aquí; el lector agrega una pieza por lectura. Conecta el lector USB como teclado.</small>
        </div>
        <div className="col-sm-4 col-md-2">
          <label htmlFor="cantidad" className="form-label">Cantidad</label>
          <input id="cantidad" type="number" min="1" step="1" className="form-control" value={cantidad}
            onChange={(e) => setCantidad(e.target.value)} required disabled={guardando} />
        </div>
        <div className="col-md-4">
          <span className="form-label d-block">Forma de pago</span>
          {/* Radios controlados: actualizan formaPago y envían EFECTIVO o TARJETA. */}
          <div className="payment-method-picker" role="group" aria-label="Selecciona la forma de pago">
            <label className={`payment-method-option ${formaPago === 'EFECTIVO' ? 'selected' : ''}`}>
              <input type="radio" name="forma-pago" value="EFECTIVO" checked={formaPago === 'EFECTIVO'} onChange={() => setFormaPago('EFECTIVO')} disabled={guardando} />
              <span aria-hidden="true">💵</span><span>Efectivo</span>
            </label>
            <label className={`payment-method-option ${formaPago === 'TARJETA' ? 'selected' : ''}`}>
              <input type="radio" name="forma-pago" value="TARJETA" checked={formaPago === 'TARJETA'} onChange={() => setFormaPago('TARJETA')} disabled={guardando} />
              <span aria-hidden="true">💳</span><span>Tarjeta bancaria</span>
            </label>
          </div>
          <small className="catalog-hint">Solo se registra la forma de pago; no se guardan datos de la tarjeta.</small>
        </div>
        <div className="col-sm-4 col-md-3">
          <label htmlFor="precio" className="form-label">Precio unitario</label>
          <input id="precio" className="form-control" value={moneda.format(ventaEnEdicion?.precioUnitario ?? productoSeleccionado?.precio ?? 0)} readOnly />
        </div>
        {ventaEnEdicion && <div className="col-sm-4 col-md-3">
          <label htmlFor="total-edicion" className="form-label">Nuevo importe</label>
          <input id="total-edicion" className="form-control" value={moneda.format(totalEdicion)} readOnly />
        </div>}
        {!ventaEnEdicion && <div className="col-sm-4 col-md-3 d-grid">
          <button type="button" className="btn btn-outline-dark" onClick={agregarAlCarrito} disabled={guardando || !productos.length}>Agregar al carrito</button>
        </div>}
        {errorProducto && <div className="col-12"><div className="alert alert-warning py-2 mb-0" role="alert">{errorProducto}</div></div>}
      </div>

      {!ventaEnEdicion && <section className="cart-panel" aria-label="Carrito de compra">
        <div className="cart-heading"><div><span className="eyebrow">TICKET ACTUAL</span><h3>Productos de esta compra</h3></div><span className="records-count">{carrito.reduce((n, item) => n + item.cantidad, 0)} piezas</span></div>
        <div className="table-responsive"><table className="table align-middle mb-0">
          <thead><tr><th>Producto</th><th className="text-end">Precio</th><th className="text-end">Cantidad</th><th className="text-end">Importe</th><th><span className="visually-hidden">Accion</span></th></tr></thead>
          <tbody>{carrito.map((item) => <tr key={item.productoId}>
            <td><strong>{item.nombre}</strong><small className="d-block text-muted">{item.codigo}</small></td>
            <td className="text-end">{moneda.format(item.precio)}</td><td className="text-end">{item.cantidad}</td>
            <td className="text-end fw-bold">{moneda.format(item.precio * item.cantidad)}</td>
            <td className="text-end"><button type="button" className="btn btn-sm btn-outline-secondary" onClick={() => quitarDelCarrito(item.productoId)} disabled={guardando}>Quitar</button></td>
          </tr>)}
          {!carrito.length && <tr><td colSpan="5" className="text-center text-muted py-4">El carrito esta vacio. Agrega los productos que lleva el cliente.</td></tr>}</tbody>
        </table></div>
        <div className="cart-total"><span>Total a cobrar</span><strong>{moneda.format(totalCarrito)}</strong></div>
      </section>}

      {ticketImpresion && <div className="ticket-impresion">
        <h1>Sistema de ventas NETO</h1>
        <p>{ticketImpresion.folio ? `Folio: ${ticketImpresion.folio}` : 'Ticket de venta'}<br />{ticketImpresion.fecha.toLocaleString('es-MX')}<br />Sucursal: {ticketImpresion.sucursal}</p>
        <hr />
        {ticketImpresion.productos.map((item) => <div key={item.productoId} className="ticket-linea"><span>{item.nombre} × {item.cantidad}</span><span>{moneda.format(item.precio * item.cantidad)}</span></div>)}
        <hr />
        <div className="ticket-linea"><strong>Total</strong><strong>{moneda.format(ticketImpresion.total)}</strong></div>
        <p>Pago: {ticketImpresion.formaPago === 'EFECTIVO' ? 'Efectivo' : 'Tarjeta bancaria'}<br />Gracias por su compra</p>
      </div>}

      <div className="d-flex flex-wrap gap-2 mt-3">
        <button type="submit" className="btn btn-neto" disabled={guardando || !sucursales.length || !productos.length || (!ventaEnEdicion && !carrito.length)}>
          {guardando && <span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />}
          {ventaEnEdicion ? 'Guardar cambios' : 'Cobrar y registrar venta'}
        </button>
        {ventaEnEdicion && <button type="button" className="btn btn-outline-secondary" onClick={onCancelar} disabled={guardando}>Cancelar edicion</button>}
        {!ventaEnEdicion && carrito.length > 0 && <button type="button" className="btn btn-outline-secondary" onClick={() => setCarrito([])} disabled={guardando}>Vaciar carrito</button>}
        {!ventaEnEdicion && <button type="button" className="btn btn-outline-dark" onClick={() => window.print()} disabled={!ticketImpresion} title={ticketImpresion ? 'Abre el diálogo de impresión del navegador' : 'Registra una venta para habilitar la impresión'}>Imprimir último ticket</button>}
      </div>
    </form>
  )
}

export default FormularioVenta
