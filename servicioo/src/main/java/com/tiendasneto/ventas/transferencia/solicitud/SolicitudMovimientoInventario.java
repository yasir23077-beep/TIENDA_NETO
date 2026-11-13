package com.tiendasneto.ventas.transferencia.solicitud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SolicitudMovimientoInventario(
        @NotNull Long productoId,
        @NotNull Long sucursalId,
        @NotBlank String tipo,
        @NotNull @Positive Integer cantidad,
        @Size(max = 240) String motivo
) {}
