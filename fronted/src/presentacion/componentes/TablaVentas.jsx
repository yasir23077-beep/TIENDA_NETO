// Tabla del historial de ventas; muestra acciones según los permisos del perfil.
const moneda = new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' })

// Función: Muestra las ventas y acciones que permite el rol.
function TablaVentas({ ventas, onEditar, onDevolver, onCancelarTicket, puedeEditar, puedeEliminar, cargando = false }) {
  // Oculta la columna de acciones cuando el perfil no tiene permisos de modificación.
  const mostrarAcciones = puedeEditar || puedeEliminar
  // Renderiza la tabla con estados de carga, lista vacía y acciones autorizadas.
  return (
    <div className="table-responsive">
      {/* Columnas de importes y acciones disponibles de acuerdo con el rol. */}
      <table className="table table-hover align-middle">
        <thead><tr><th>Folio</th><th>Fecha</th><th>Producto</th><th className="text-end">Cant.</th>
          <th className="text-end">Precio unitario</th><th className="text-end">Total neto</th><th>Pago</th><th>Estado</th>{mostrarAcciones && <th>Acciones</th>}</tr></thead>
        <tbody>
          {cargando && <tr><td colSpan={mostrarAcciones ? 9 : 8} className="text-center text-muted py-4"><span className="spinner-border spinner-border-sm me-2" role="status" />Cargando ventas…</td></tr>}
          {!cargando && ventas.map((venta) => (
            <tr key={venta.id}>
              <td><span className="badge text-bg-light">{venta.folio || `#${venta.id}`}</span></td>
              <td>{venta.fecha ? new Date(venta.fecha).toLocaleString('es-MX') : '—'}</td>
              <td className="fw-semibold">{venta.producto}</td>
              <td className="text-end">{venta.cantidadNeta ?? venta.cantidad}{(venta.cantidadDevuelta ?? 0) > 0 && <small className="d-block text-muted">{venta.cantidadDevuelta} devuelta(s)</small>}</td>
              <td className="text-end">{moneda.format(venta.precioUnitario)}</td>
              <td className="text-end fw-bold">{moneda.format(venta.totalNeto ?? venta.total)}</td>
              <td><span className="badge text-bg-light">{venta.formaPago === 'TARJETA' ? 'Tarjeta' : 'Efectivo'}</span></td>
              <td><span className={`badge ${venta.estado === 'CANCELADA' ? 'text-bg-danger' : venta.estado === 'DEVUELTA' ? 'text-bg-secondary' : venta.estado === 'DEVUELTA_PARCIAL' ? 'text-bg-warning' : 'text-bg-success'}`}>{(venta.estado ?? 'ACTIVA').replace('_', ' ')}</span>{venta.motivoEstado && <small className="d-block text-muted" title={venta.motivoEstado}>{venta.motivoEstado}</small>}</td>
              {mostrarAcciones && <td className="text-nowrap">
                {puedeEditar && (venta.estado ?? 'ACTIVA') === 'ACTIVA' && <button type="button" className="btn btn-outline-secondary btn-sm me-2" onClick={() => onEditar(venta)}>Editar</button>}
                {puedeEditar && venta.estado !== 'CANCELADA' && (venta.cantidadNeta ?? venta.cantidad) > 0 && <button type="button" className="btn btn-outline-dark btn-sm me-2" onClick={() => onDevolver(venta)}>Devolver</button>}
                {puedeEditar && venta.estado !== 'CANCELADA' && <button type="button" className="btn btn-outline-orange btn-sm" onClick={() => onCancelarTicket(venta)}>Cancelar ticket</button>}
              </td>}
            </tr>
          ))}
          {!cargando && ventas.length === 0 && <tr><td colSpan={mostrarAcciones ? 9 : 8} className="text-center text-muted py-4">No hay ventas que coincidan con la búsqueda.</td></tr>}
        </tbody>
      </table>
    </div>
  )
}

export default TablaVentas
