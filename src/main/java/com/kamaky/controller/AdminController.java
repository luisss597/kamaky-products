package com.kamaky.controller;

import com.kamaky.service.CategoriaService;
import com.kamaky.service.PedidoService;
import com.kamaky.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class AdminController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final PedidoService pedidoService;

    @GetMapping("/admin")
    public String panel(Model model) {
        model.addAttribute("totalProductos", productoService.getProductos(false).size());
        model.addAttribute("productosDisponibles", productoService.getProductos(true).size());
        model.addAttribute("totalCategorias", categoriaService.getCategorias(false).size());
        model.addAttribute("totalPedidos", pedidoService.getPedidos(null).size());
        return "admin/panel";
    }
}
