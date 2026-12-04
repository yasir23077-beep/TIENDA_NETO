// Archivo: src/main/java/com/tiendasneto/ventas/repositorio/RepositorioVenta.java. Funcion: Consulta y guarda ventas con Spring Data JPA.
// Declara el paquete com.tiendasneto.ventas.repositorio al que pertenece esta clase.
package com.tiendasneto.ventas.repositorio;
// Importa com.tiendasneto.ventas.modelo.Venta para poder usar ese tipo o paquete en este archivo.
import com.tiendasneto.ventas.modelo.Venta;

// Repositorio CRUD de ventas; JpaRepository implementa las operaciones sin SQL manual.
// Importa org.springframework.data.jpa.repository.JpaRepository para poder usar ese tipo o paquete en este archivo.
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Declara interface RepositorioVenta y define su bloque de implementación.
public interface RepositorioVenta extends JpaRepository<Venta, Long> {
    List<Venta> findBySucursalIgnoreCaseOrderByFechaDesc(String sucursal);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venta v where v.id = :id")
    Optional<Venta> bloquearPorId(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venta v where v.folio = :folio order by v.id")
    List<Venta> bloquearPorFolio(@Param("folio") String folio);
}
