import { headersSesion } from './encabezadosSesion'
import { datosErrorApi } from './errorApi'

async function respuestaJson(respuesta) {
  if (!respuesta.ok) {
    const detalle = await datosErrorApi(respuesta)
    throw new Error(detalle.mensaje)
  }
  return respuesta.json()
}

export async function listarExistencias(sucursalId) {
  return respuestaJson(await fetch(`/api/inventario?sucursalId=${encodeURIComponent(sucursalId)}`))
}

export async function registrarMovimientoInventario(datos, contrasenaConfirmacion) {
  return respuestaJson(await fetch('/api/inventario/movimientos', {
    method: 'POST', headers: headersSesion(true, contrasenaConfirmacion), body: JSON.stringify(datos),
  }))
}
