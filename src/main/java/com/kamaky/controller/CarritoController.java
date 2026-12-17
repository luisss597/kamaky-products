package com.kamaky.controller;

import com.kamaky.domain.ItemCarrito;
import com.kamaky.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//Carrito de compras (HU-004, HU-005, HU-006 y HU-007)
@Controller
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;
    private final MessageSource messageSource;

    // --- 1. MOSTRAR EL CARRITO (HU-007) ---
    @GetMapping("/carrito/listado")
    public String listado(HttpSession session, Model model) {
        List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(carrito));
        model.addAttribute("unidades", carritoService.contarUnidades(carrito));
        return "carrito/listado";
    }

    // --- 2. AGREGAR PRODUCTO AL CARRITO (HU-004) ---
    @PostMapping("/carrito/agregar")
    public String agregar(@RequestParam("idProducto") Integer idProducto,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
            carritoService.agregarProducto(carrito, idProducto);
            carritoService.guardarCarrito(session, carrito);
            redirectAttributes.addFlashAttribute("exito", texto("carrito.agregado"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", texto(e.getMessage()));
        }
        return "redirect:/producto/catalogo";
    }

    // --- 3. ELIMINAR PRODUCTO DEL CARRITO (HU-006) ---
    @PostMapping("/carrito/eliminar/{idProducto}")
    public String eliminar(@PathVariable("idProducto") Integer idProducto,
            HttpSession session, RedirectAttributes redirectAttributes) {
        List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
        carritoService.eliminarItem(carrito, idProducto);
        carritoService.guardarCarrito(session, carrito);
        redirectAttributes.addFlashAttribute("exito", texto("carrito.eliminado"));
        return "redirect:/carrito/listado";
    }

    // --- 4. PANTALLA PARA MODIFICAR LA CANTIDAD (HU-005) ---
    @GetMapping("/carrito/modificar/{idProducto}")
    public String modificar(@PathVariable("idProducto") Integer idProducto,
            HttpSession session, Model model) {
        List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
        ItemCarrito item = carritoService.buscarItem(carrito, idProducto);
        if (item == null) {
            return "redirect:/carrito/listado";
        }
        model.addAttribute("item", item);
        model.addAttribute("cantidadMaxima", CarritoService.CANTIDAD_MAXIMA);
        return "carrito/modifica";
    }

    // --- 5. ACTUALIZAR LA CANTIDAD (HU-005) ---
    @PostMapping("/carrito/actualizar")
    public String actualizar(@RequestParam("idProducto") Integer idProducto,
            @RequestParam("cantidad") int cantidad,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
            carritoService.actualizarCantidad(carrito, idProducto, cantidad);
            carritoService.guardarCarrito(session, carrito);
            redirectAttributes.addFlashAttribute("exito", texto("carrito.actualizado"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", texto(e.getMessage()));
        }
        return "redirect:/carrito/listado";
    }

    //Busca el texto en messages.properties según el idioma actual
    private String texto(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }
}
