package com.tiendasneto.ventas.transferencia.solicitud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudCancelacionVenta(@NotBlank @Size(max = 240) String motivo) {}
