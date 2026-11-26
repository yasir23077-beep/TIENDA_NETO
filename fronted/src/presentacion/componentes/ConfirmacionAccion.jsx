import { useEffect, useState } from 'react'

export default function ConfirmacionAccion({ solicitud, onResolver }) {
  const [contrasena, setContrasena] = useState('')
  const [huellaSimulada, setHuellaSimulada] = useState(false)

  useEffect(() => {
    setContrasena('')
    setHuellaSimulada(false)
  }, [solicitud])

  if (!solicitud) return null

  const confirmar = (evento) => {
    evento.preventDefault()
    if (solicitud.requiereHuellaSimulada && !huellaSimulada) return
    onResolver(solicitud.requiereContrasena ? contrasena : true)
  }

  return (
    <div className="confirmacion-capa" role="presentation">
      <form className="confirmacion-dialogo" role="dialog" aria-modal="true" aria-labelledby="confirmacion-titulo" onSubmit={confirmar}>
        <span className="confirmacion-icono" aria-hidden="true">!</span>
        <h2 id="confirmacion-titulo">{solicitud.titulo}</h2>
        <p>{solicitud.texto}</p>
        {solicitud.requiereHuellaSimulada && <section className="simulacion-huella" aria-label="Simulacion de huella dactilar">
          <span className="simulacion-huella-icono" aria-hidden="true"><svg viewBox="0 0 32 32" focusable="false"><path d="M16 4a10 10 0 0 0-10 10M16 8a6 6 0 0 0-6 6M16 12a2 2 0 0 0-2 2c0 7-1 10-3 13M20 14c0 7-1 11-3 14M24 14c0 5-.5 9-2 12M8 16c-.2 4-1 7-2 9M12 14c0 5-.3 9-1.5 12" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round"/></svg></span>
          <div>
            <strong>{huellaSimulada ? 'Lectura simulada completada' : 'Verificacion de demostracion'}</strong>
            <p>{huellaSimulada ? 'Ahora confirma tu contrasena para que el servidor autorice la accion.' : 'No se lee ni guarda una huella real. Pulsa para simular el lector.'}</p>
          </div>
          {!huellaSimulada && <button className="btn btn-outline-dark btn-sm" type="button" onClick={() => setHuellaSimulada(true)}>Simular huella</button>}
        </section>}
        {solicitud.requiereContrasena && <label className="form-label" htmlFor="confirmacion-contrasena">Confirma tu contraseña
          <input id="confirmacion-contrasena" className="form-control" type="password" autoComplete="current-password" value={contrasena} disabled={solicitud.requiereHuellaSimulada && !huellaSimulada} onChange={(evento) => setContrasena(evento.target.value)} required autoFocus />
        </label>}
        <div className="confirmacion-acciones">
          <button className="btn btn-outline-secondary" type="button" onClick={() => onResolver(null)}>Cancelar</button>
          <button className="btn btn-neto" type="submit" disabled={(solicitud.requiereHuellaSimulada && !huellaSimulada) || (solicitud.requiereContrasena && !contrasena)}>{solicitud.boton ?? 'Confirmar'}</button>
        </div>
      </form>
    </div>
  )
}
