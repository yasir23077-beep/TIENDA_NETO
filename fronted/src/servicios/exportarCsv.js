function protegerFormula(valor) {
  const texto = String(valor ?? '')
  return /^[\t\r ]*[=+\-@]/.test(texto) ? `'${texto}` : texto
}

function escaparCelda(valor) {
  return `"${protegerFormula(valor).replaceAll('"', '""')}"`
}

export function exportarCsv(nombreBase, encabezados, filas) {
  const contenido = [encabezados, ...filas]
    .map((fila) => fila.map(escaparCelda).join(';'))
    .join('\r\n')
  const archivo = new Blob([`\uFEFF${contenido}`], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(archivo)
  const enlace = document.createElement('a')
  const fecha = new Intl.DateTimeFormat('sv-SE').format(new Date())
  enlace.href = url
  enlace.download = `${nombreBase}-${fecha}.csv`
  document.body.appendChild(enlace)
  enlace.click()
  enlace.remove()
  window.setTimeout(() => URL.revokeObjectURL(url), 1000)
}
