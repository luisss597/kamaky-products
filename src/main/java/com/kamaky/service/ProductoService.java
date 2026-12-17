
package com.kamaky.service;

import com.kamaky.domain.Producto;
import com.kamaky.repository.ProductoRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    // Obtener productos
    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean soloDisponibles) {
        if (soloDisponibles) {
            return productoRepository.findByDisponibleTrueOrderByNombreAsc();
        }
        return productoRepository.findAll();
    }

    // Obtener productos por categoría
    @Transactional(readOnly = true)
    public List<Producto> getProductosPorCategoria(Integer idCategoria) {
        if (idCategoria == null) {
            return productoRepository.findByDisponibleTrueOrderByNombreAsc();
        }

        return productoRepository
                .findByCategoriaIdCategoriaAndDisponibleTrueOrderByNombreAsc(idCategoria);
    }

    // Buscar productos por nombre y categoría
    @Transactional(readOnly = true)
    public List<Producto> buscarProductos(String nombre, Integer idCategoria) {

        if (nombre == null || nombre.isBlank()) {
            return getProductosPorCategoria(idCategoria);
        }

        if (idCategoria == null) {
            return productoRepository
                    .findByNombreContainingIgnoreCaseAndDisponibleTrueOrderByNombreAsc(
                            nombre.trim());
        }

        return productoRepository
                .findByNombreContainingIgnoreCaseAndCategoriaIdCategoriaAndDisponibleTrueOrderByNombreAsc(
                        nombre.trim(), idCategoria);
    }

    // Obtener productos destacados
    @Transactional(readOnly = true)
    public List<Producto> getProductosDestacados() {
        return productoRepository.findTop3ByDisponibleTrueOrderByIdProductoDesc();
    }

    // Obtener un producto por ID
    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    // Guardar o actualizar un producto
    @Transactional
    public void save(Producto producto) {

        if (producto.getImagen() != null) {
            producto.setImagen(producto.getImagen().trim());

            if (producto.getImagen().isEmpty()) {
                producto.setImagen(null);
            }
        }

        productoRepository.save(producto);
    }

    // Eliminar un producto por ID
    @Transactional
    public void delete(Integer idProducto) {

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto no existe: " + idProducto));

        productoRepository.delete(producto);
    }

    // Eliminar producto por nombre
    @Transactional
    public void deleteByNombre(String nombre) {
        productoRepository.deleteByNombreIgnoreCase(nombre);
    }
}
