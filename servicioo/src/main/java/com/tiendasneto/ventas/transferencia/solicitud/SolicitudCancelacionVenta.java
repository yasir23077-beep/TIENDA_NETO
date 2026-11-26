/*
 * Archivo: SolicitudCancelacionVenta.java
 * DTO de entrada para solicitar la cancelacion de una venta o ticket.
 * Valida que el motivo no este vacio y tenga como maximo 240 caracteres.
 */
package com.tiendasneto.ventas.transferencia.solicitud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudCancelacionVenta(@NotBlank @Size(max = 240) String motivo) {}
