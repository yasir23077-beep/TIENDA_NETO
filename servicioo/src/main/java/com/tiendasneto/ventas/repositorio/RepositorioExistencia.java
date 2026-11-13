package com.tiendasneto.ventas.repositorio;

import com.tiendasneto.ventas.modelo.Existencia;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RepositorioExistencia extends JpaRepository<Existencia, Long> {
    @Query("select e from Existencia e join fetch e.producto p where e.sucursal.id = :sucursalId and p.activo = true order by p.nombre")
    List<Existencia> listarPorSucursal(@Param("sucursalId") Long sucursalId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Existencia e where e.producto.id = :productoId and e.sucursal.id = :sucursalId")
    Optional<Existencia> bloquear(@Param("productoId") Long productoId, @Param("sucursalId") Long sucursalId);

    Optional<Existencia> findByProductoIdAndSucursalId(Long productoId, Long sucursalId);
}
