import { useEffect, useState } from 'react'

const CONECTOR_HUELLA = 'http://127.0.0.1:8765'

export default function ConfirmacionAccion({ solicitud, onResolver }) {
  const [contrasena, setContrasena] = useState('')
  const [huellaVerificada, setHuellaVerificada] = useState(false)
  const [lectorDisponible, setLectorDisponible] = useState(false)
  const [estadoLector, setEstadoLector] = useState('')
  const [leyendo, setLeyendo] = useState(false)

  useEffect(() => {
    setContrasena('')
    setHuellaVerificada(false)
    setLectorDisponible(false)
    setLeyendo(false)
    if (!solicitud?.requiereHuella) { setEstadoLector(''); return undefined }
    let activo = true
    setEstadoLector('Comprobando el lector. Puedes continuar con tu contraseña.')
    fetch(`${CONECTOR_HUELLA}/status`)
      .then((respuesta) => respuesta.json())
      .then((estado) => {
        if (!activo) return
        const disponible = Boolean(estado.ready && estado.enrolled)
        setLectorDisponible(disponible)
        setEstadoLector(disponible
          ? 'Lector listo. Puedes verificar tu huella o continuar con tu contraseña.'
          : 'Lector no disponible o sin huella registrada. Puedes continuar con tu contraseña.')
      })
      .catch(() => {
        if (!activo) return
        setLectorDisponible(false)
        setEstadoLector('No se encuentra el conector local. Puedes continuar con tu contraseña.')
      })
    return () => { activo = false }
  }, [solicitud])

  if (!solicitud) return null

  const leerHuella = async () => {
    setLeyendo(true)
    setEstadoLector('Coloca el dedo registrado sobre el lector…')
    try {
      const respuesta = await fetch(`${CONECTOR_HUELLA}/verify`, { method: 'POST' })
      const resultado = await respuesta.json()
      const verificada = Boolean(respuesta.ok && resultado.ok)
      setHuellaVerificada(verificada)
      setEstadoLector(verificada
        ? 'Huella verificada. Confirma también tu contraseña para continuar.'
        : `${resultado.message ?? 'No se verificó la huella.'} Puedes continuar con tu contraseña.`)
    } catch {
      setHuellaVerificada(false)
      setLectorDisponible(false)
      setEstadoLector('No se pudo comunicar con el lector. Puedes continuar con tu contraseña.')
    } finally { setLeyendo(false) }
  }

  const confirmar = (evento) => {
    evento.preventDefault()
    onResolver(solicitud.requiereContrasena ? contrasena : true)
  }

  return (
    <div className="confirmacion-capa" role="presentation">
      <form className="confirmacion-dialogo" role="dialog" aria-modal="true" aria-labelledby="confirmacion-titulo" onSubmit={confirmar}>
        <span className="confirmacion-icono" aria-hidden="true">!</span>
        <h2 id="confirmacion-titulo">{solicitud.titulo}</h2>
        <p>{solicitud.texto}</p>
        {solicitud.requiereHuella && <section className="simulacion-huella" aria-label="Opción de verificación con lector de huella">
          <span className="simulacion-huella-icono" aria-hidden="true"><svg viewBox="0 0 32 32" focusable="false"><path d="M16 4a10 10 0 0 0-10 10M16 8a6 6 0 0 0-6 6M16 12a2 2 0 0 0-2 2c0 7-1 10-3 13M20 14c0 7-1 11-3 14M24 14c0 5-.5 9-2 12M8 16c-.2 4-1 7-2 9M12 14c0 5-.3 9-1.5 12" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round"/></svg></span>
          <div><strong>{huellaVerificada ? 'Huella verificada' : 'Huella opcional'}</strong><p role="status">{estadoLector || 'Comprobando conector local…'}</p></div>
          {lectorDisponible && !huellaVerificada && <button className="btn btn-outline-dark btn-sm" type="button" onClick={leerHuella} disabled={leyendo}>{leyendo ? 'Leyendo…' : 'Leer huella'}</button>}
        </section>}
        {solicitud.requiereContrasena && <label className="form-label" htmlFor="confirmacion-contrasena">Confirma tu contraseña
          <input id="confirmacion-contrasena" className="form-control" type="password" autoComplete="current-password" value={contrasena} onChange={(evento) => setContrasena(evento.target.value)} required autoFocus />
        </label>}
        <div className="confirmacion-acciones">
          <button className="btn btn-outline-secondary" type="button" onClick={() => onResolver(null)}>Cancelar</button>
          <button className="btn btn-neto" type="submit" disabled={solicitud.requiereContrasena && !contrasena}>{solicitud.boton ?? 'Confirmar'}</button>
        </div>
      </form>
    </div>
  )
}
