// Archivo: GestionInventario.jsx
// Muestra y filtra las existencias por sucursal, resalta stock bajo y agotado, y permite a usuarios autorizados registrar entradas/salidas con confirmacion de contrasena y exportar el inventario filtrado a CSV.

import { useCallback, useEffect, useMemo, useState } from 'react'
import { listarExistencias, registrarMovimientoInventario } from '../../servicios/servicioInventario'
import { exportarCsv } from '../../servicios/exportarCsv'

const moneda = new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' })

function GestionInventario({ sucursales, puedeAdministrar, onAviso, onPedirContrasena }) {
  const [sucursalId, setSucursalId] = useState(() => String(sucursales[0]?.id ?? ''))
  const sucursalActivaId = sucursalId || String(sucursales[0]?.id ?? '')
  const [existencias, setExistencias] = useState([])
  const [busqueda, setBusqueda] = useState('')
  const [productoId, setProductoId] = useState('')
  const [tipo, setTipo] = useState('ENTRADA')
  const [cantidad, setCantidad] = useState(1)
  const [motivo, setMotivo] = useState('')
  const [cargando, setCargando] = useState(false)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')

  const cargar = useCallback(async () => {
    if (!sucursalActivaId) return
    setCargando(true)
    setError('')
    try {
      setExistencias(await listarExistencias(sucursalActivaId))
    } catch (e) {
      setError(e.message)
    } finally {
      setCargando(false)
    }
  }, [sucursalActivaId])

  useEffect(() => { cargar() }, [cargar])

  const filtradas = useMemo(() => existencias.filter((item) =>
    [item.codigo, item.nombre, item.categoria].some((v) => String(v ?? '').toLocaleLowerCase().includes(busqueda.trim().toLocaleLowerCase()))), [existencias, busqueda])
  const bajas = existencias.filter((item) => item.existencias <= 5).length
  const sucursalNombre = sucursales.find((s) => String(s.id) === String(sucursalActivaId))?.nombre ?? ''

  const exportarInventario = () => exportarCsv('inventario',
    ['Sucursal', 'Código', 'Producto', 'Categoría', 'Precio MXN', 'Existencias', 'Estado'],
    filtradas.map((item) => [sucursalNombre, item.codigo, item.nombre, item.categoria || 'General',
      Number(item.precio), item.existencias, item.existencias === 0 ? 'Agotado' : item.existencias <= 5 ? 'Stock bajo' : 'Disponible']))

  const guardar = async (evento) => {
    evento.preventDefault()
    setGuardando(true)
    setError('')
    try {
      const contrasena = await onPedirContrasena?.()
      if (!contrasena) return
      await registrarMovimientoInventario({ productoId: Number(productoId), sucursalId: Number(sucursalActivaId), tipo, cantidad: Number(cantidad), motivo: motivo.trim() || null }, contrasena)
      setMotivo('')
      await cargar()
      onAviso?.(tipo === 'ENTRADA' ? 'Entrada registrada y existencias actualizadas.' : 'Salida registrada y existencias actualizadas.')
    } catch (e) {
      setError(e.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <div className="row g-3">
      <section className="col-12 content-card p-4">
          <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
          <div><p className="eyebrow mb-1">EXISTENCIAS POR SUCURSAL</p><h2 className="h4 mb-0">Control de inventario</h2></div>
          <label className="form-label mb-0">Sucursal<select className="form-select" value={sucursalActivaId} onChange={(e) => setSucursalId(e.target.value)} disabled={!sucursales.length}>
            {!sucursales.length && <option value="">No hay sucursales</option>}{sucursales.map((s) => <option key={s.id} value={s.id}>{s.codigo} · {s.nombre}</option>)}
          </select></label>
        </div>
        <div className="row g-3 mb-4">
          <div className="col-sm-6"><div className="p-3 rounded border h-100"><small className="text-muted d-block">PRODUCTOS EN CATÁLOGO</small><strong className="fs-4">{existencias.length}</strong></div></div>
          <div className="col-sm-6"><div className="p-3 rounded border h-100"><small className="text-muted d-block">EXISTENCIA BAJA O AGOTADA (5 O MENOS)</small><strong className="fs-4">{bajas}</strong></div></div>
        </div>
        {puedeAdministrar ? <form className="row g-2 align-items-end mb-4 p-3 rounded bg-light" onSubmit={guardar}>
          <div className="col-md-4"><label className="form-label" htmlFor="mov-producto">Producto</label><select id="mov-producto" className="form-select" value={productoId} onChange={(e) => setProductoId(e.target.value)} required><option value="">Selecciona producto</option>{existencias.map((p) => <option key={p.productoId} value={p.productoId}>{p.codigo} · {p.nombre} ({p.existencias} disponibles)</option>)}</select></div>
          <div className="col-sm-4 col-md-2"><label className="form-label" htmlFor="mov-tipo">Movimiento</label><select id="mov-tipo" className="form-select" value={tipo} onChange={(e) => setTipo(e.target.value)}><option value="ENTRADA">Entrada</option><option value="SALIDA">Salida / merma</option></select></div>
          <div className="col-sm-4 col-md-2"><label className="form-label" htmlFor="mov-cantidad">Unidades</label><input id="mov-cantidad" className="form-control" type="number" min="1" step="1" value={cantidad} onChange={(e) => setCantidad(e.target.value)} required /></div>
          <div className="col-md-3"><label className="form-label" htmlFor="mov-motivo">Motivo (opcional)</label><input id="mov-motivo" className="form-control" maxLength="240" value={motivo} onChange={(e) => setMotivo(e.target.value)} placeholder="Compra, merma, ajuste..." /></div>
          <div className="col-md-1 d-grid"><button className="btn btn-neto" disabled={guardando || !sucursalId}>{guardando ? '...' : 'Guardar'}</button></div>
        </form> : <p className="alert alert-light">Puedes consultar existencias. Para registrar entradas o salidas necesitas el perfil de líder o encargado.</p>}
        <div className="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-3">
          <label className="flex-grow-1">Buscar producto<input className="form-control" type="search" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} placeholder="Código, nombre o categoría" /></label>
          <div className="d-flex gap-2"><button className="btn btn-outline-dark" type="button" onClick={cargar} disabled={cargando}>{cargando ? 'Actualizando…' : 'Actualizar'}</button><button className="btn btn-outline-dark" type="button" onClick={exportarInventario} disabled={!filtradas.length}>Exportar CSV</button></div>
        </div>
        {error && <div className="alert alert-danger" role="alert">{error}</div>}
        <div className="table-responsive"><table className="table table-hover align-middle mb-0">
          <thead><tr><th>Código</th><th>Producto</th><th>Categoría</th><th className="text-end">Precio</th><th className="text-end">Existencias</th><th>Estado</th></tr></thead>
          <tbody>{cargando && <tr><td colSpan="6" className="text-center">Cargando inventario…</td></tr>}
            {!cargando && filtradas.map((item) => <tr key={item.productoId}><td>{item.codigo}</td><td className="fw-semibold">{item.nombre}</td><td>{item.categoria || 'General'}</td><td className="text-end">{moneda.format(item.precio)}</td><td className="text-end fw-bold">{item.existencias}</td><td>{item.existencias === 0 ? <span className="badge text-bg-danger">Agotado</span> : item.existencias <= 5 ? <span className="badge text-bg-warning">Stock bajo</span> : <span className="badge text-bg-success">Disponible</span>}</td></tr>)}
            {!cargando && !filtradas.length && <tr><td colSpan="6" className="text-center text-muted py-4">No hay productos que coincidan.</td></tr>}
          </tbody>
        </table></div>
      </section>
    </div>
  )
}

export default GestionInventario
