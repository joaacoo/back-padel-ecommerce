package com.uade.e_commerce.service;

import org.springframework.transaction.annotation.Transactional;
import com.uade.e_commerce.exception.ResourceNotFoundException;
import com.uade.e_commerce.model.Producto;
import com.uade.e_commerce.model.Usuario;
import com.uade.e_commerce.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    // GET /api/productos (Obtener todos)
    public List<Producto> obtenerTodos() {
        return productoRepository.findByActivoTrueOrderByNombreAsc();
    }

    public List<Producto> obtenerMisProductos(Long administradorId) {
        return productoRepository.findByAdministradorIdAndActivoTrueOrderByNombreAsc(administradorId);
    }

    // GET /api/productos/{id} (Obtener por ID)
    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .orElse(null); // retorna null si no existe o fue eliminado
    }

    // POST /api/productos (Crear producto)
    @Transactional
    public Producto crearProducto(Producto producto, Usuario administrador) {
        producto.setAdministrador(administrador);
        producto.setActivo(true);
        return productoRepository.save(producto);
    }

    // PUT /api/productos/{id} (Modificar producto)
    @Transactional
    public Producto actualizarProducto(Long id, Producto datosActualizados, Long administradorId) {
        Producto producto = obtenerProductoPropio(id, administradorId);

        producto.setNombre(datosActualizados.getNombre());
        producto.setDescripcion(datosActualizados.getDescripcion());
        producto.setPrecio(datosActualizados.getPrecio());
        producto.setStock(datosActualizados.getStock());
        producto.setCategoria(datosActualizados.getCategoria());
        producto.setImagenUrl(datosActualizados.getImagenUrl());

        return productoRepository.save(producto);
    }

    // DELETE /api/productos/{id} (Eliminacion logica de producto)
    @Transactional
    public void eliminarProducto(Long id, Long administradorId) {
        Producto producto = obtenerProductoPropio(id, administradorId);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    private Producto obtenerProductoPropio(Long id, Long administradorId) {
        Producto producto = productoRepository.findById(id)
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        if (producto.getAdministrador() == null
                || !producto.getAdministrador().getId().equals(administradorId)) {
            throw new ResourceNotFoundException("Producto no encontrado entre tus publicaciones");
        }
        return producto;
    }

    // GET /api/productos/categoria/{categoria} (Filtrar por categoria)
    public List<Producto> filtrarPorCategoria(String categoria) {// Busca por categoria
        return productoRepository.findByCategoriaIgnoreCaseAndActivoTrue(categoria);
    }

    // GET /api/productos/categorias (Listado de categorias disponibles, sin repetidas)
    public List<String> obtenerCategorias() {
        return productoRepository.findCategoriasDistinct();
    }
}
