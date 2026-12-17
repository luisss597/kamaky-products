
package com.kamaky.repository;

import com.kamaky.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Obtener productos disponibles
    List<Producto> findByDisponibleTrueOrderByNombreAsc();

    // Obtener productos disponibles por categoría
    List<Producto> findByCategoriaIdCategoriaAndDisponibleTrueOrderByNombreAsc(
            Integer idCategoria);

    // Obtener los tres productos destacados
    List<Producto> findTop3ByDisponibleTrueOrderByIdProductoDesc();

    // Buscar productos disponibles por nombre
    List<Producto> findByNombreContainingIgnoreCaseAndDisponibleTrueOrderByNombreAsc(
            String nombre);

    // Buscar productos por nombre y categoría
    List<Producto> findByNombreContainingIgnoreCaseAndCategoriaIdCategoriaAndDisponibleTrueOrderByNombreAsc(
            String nombre, Integer idCategoria);

    // Verificar si una categoría tiene productos asociados
    boolean existsByCategoriaIdCategoria(Integer idCategoria);
    
    // Eliminar producto por nombre
    void deleteByNombreIgnoreCase(String nombre);
}
