package com.tiendasneto.ventas.repositorio;

import com.tiendasneto.ventas.modelo.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioMovimientoInventario extends JpaRepository<MovimientoInventario, Long> {}
