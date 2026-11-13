package com.tiendasneto.ventas.transferencia.solicitud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SolicitudDevolucionVenta(
        @NotNull @Positive Integer cantidad,
        @NotBlank @Size(max = 240) String motivo
) {}
