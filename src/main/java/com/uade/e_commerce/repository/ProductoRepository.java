package com.uade.e_commerce.repository;

import com.uade.e_commerce.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaIgnoreCaseAndActivoTrue(String categoria);// Spring Data arma la query automaticamente a partir del
                                                               // nombre del metodo

    // Devuelve todos los productos activos ordenados alfabeticamente por nombre
    List<Producto> findByActivoTrueOrderByNombreAsc();

    List<Producto> findByAdministradorIdAndActivoTrueOrderByNombreAsc(Long administradorId);

    // Devuelve las categorias distintas que existen actualmente en la tabla,
    // ordenadas alfabeticamente
    @Query("SELECT DISTINCT p.categoria FROM Producto p WHERE p.activo = true ORDER BY p.categoria ASC")
    List<String> findCategoriasDistinct();
}
