
package com.kamaky.controller;

import com.kamaky.domain.Categoria;
import com.kamaky.domain.Producto;
import com.kamaky.service.CategoriaService;
import com.kamaky.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/producto")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    // Mostrar catálogo con búsqueda y filtro por categoría
    @GetMapping("/catalogo")
    public String catalogo(
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) String busqueda,
            Model model) {

        model.addAttribute("categorias", categoriaService.getCategorias(true));

        if (busqueda != null && !busqueda.isBlank()) {
            model.addAttribute(
                    "productos",
                    productoService.buscarProductos(busqueda, idCategoria));
        } else {
            model.addAttribute(
                    "productos",
                    productoService.getProductosPorCategoria(idCategoria));
        }

        model.addAttribute("idCategoriaSeleccionada", idCategoria);
        model.addAttribute("busqueda", busqueda);

        return "producto/catalogo";
    }

    // Mostrar administración de productos
    @GetMapping("/listado")
    public String listado(Model model) {

        Producto producto = new Producto();
        producto.setCategoria(new Categoria());

        model.addAttribute("producto", producto);
        model.addAttribute("productos", productoService.getProductos(false));
        model.addAttribute("categorias", categoriaService.getCategorias(true));

        return "producto/listado";
    }

    // Cargar un producto existente para editarlo
    @GetMapping("/editar/{idProducto}")
    public String editar(
            @PathVariable Integer idProducto,
            Model model,
            RedirectAttributes redirectAttributes) {

        return productoService.getProducto(idProducto)
                .map(producto -> {
                    model.addAttribute("producto", producto);
                    model.addAttribute("productos", productoService.getProductos(false));
                    model.addAttribute("categorias", categoriaService.getCategorias(true));

                    return "producto/listado";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "error", "No se encontró el producto solicitado.");

                    return "redirect:/producto/listado";
                });
    }

    // Guardar un producto nuevo o actualizar uno existente
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("producto") Producto producto,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Comprobar que se haya seleccionado una categoría
        Integer idCategoria = producto.getCategoria() != null
                ? producto.getCategoria().getIdCategoria()
                : null;

        if (idCategoria == null) {
            resultado.rejectValue(
                    "categoria",
                    "categoria.requerida",
                    "Debe seleccionar una categoría.");
        } else if (categoriaService.getCategoria(idCategoria)
                .filter(Categoria::isActiva)
                .isEmpty()) {

            resultado.rejectValue(
                    "categoria",
                    "categoria.invalida",
                    "La categoría seleccionada no existe o está inactiva.");
        }

        // Mostrar el formulario si existen errores de validación
        if (resultado.hasErrors()) {
            model.addAttribute("productos", productoService.getProductos(false));
            model.addAttribute("categorias", categoriaService.getCategorias(true));

            return "producto/listado";
        }

        boolean esEdicion = producto.getIdProducto() != null;

        try {
            productoService.save(producto);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    esEdicion
                            ? "El producto se actualizó correctamente."
                            : "El producto se agregó correctamente.");

        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se pudo guardar el producto.");
        }

        return "redirect:/producto/listado";
    }

    // Eliminar un producto
    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam Integer idProducto,
            RedirectAttributes redirectAttributes) {

        try {
            productoService.delete(idProducto);

            redirectAttributes.addFlashAttribute(
                    "exito", "El producto se eliminó correctamente.");

        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se puede eliminar el producto porque está relacionado con otros registros.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró el producto que desea eliminar.");
        }

        return "redirect:/producto/listado";
    }
}
