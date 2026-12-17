package com.kamaky.controller;

import com.kamaky.domain.EstadoPedido;
import com.kamaky.domain.ItemCarrito;
import com.kamaky.domain.Pedido;
import com.kamaky.domain.Usuario;
import com.kamaky.service.CarritoService;
import com.kamaky.service.PedidoService;
import com.kamaky.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//Registro, consulta y seguimiento de pedidos (HU-008, HU-017 y HU-018)
//Todas estas rutas piden iniciar sesión; listado, admin y estado son solo para ADMIN (SecurityConfig)
@Controller
@RequiredArgsConstructor
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // --- 1. CONFIRMAR EL PEDIDO (HU-008) ---
    @GetMapping("/confirmar")
    public String confirmar(HttpSession session, Model model) {
        List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
        if (carrito.isEmpty()) {
            return "redirect:/carrito/listado";
        }
        //Obtención del usuario autenticado (igual que en Tienda)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correo = auth.getName();
        model.addAttribute("usuario", usuarioService.getUsuarioPorCorreo(correo).orElse(null));
        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(carrito));
        model.addAttribute("unidades", carritoService.contarUnidades(carrito));
        return "pedido/confirmar";
    }

    // --- 2. REGISTRAR EL PEDIDO (HU-008) ---
    @PostMapping("/guardar")
    public String guardar(HttpSession session, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correo = auth.getName();
        Usuario usuario = usuarioService.getUsuarioPorCorreo(correo).orElse(null);
        if (usuario == null) {
            redirectAttributes.addFlashAttribute("error", texto("pedido.error.usuario"));
            return "redirect:/carrito/listado";
        }
        try {
            List<ItemCarrito> carrito = carritoService.obtenerCarrito(session);
            Pedido pedido = carritoService.procesarPedido(carrito, usuario);
            carritoService.limpiarCarrito(session);
            //Igual que en Tienda: el número del pedido viaja como atributo flash hacia el comprobante
            redirectAttributes.addFlashAttribute("idPedido", pedido.getIdPedido());
            return "redirect:/pedido/ver";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", texto(e.getMessage()));
            return "redirect:/carrito/listado";
        }
    }

    // --- 3. COMPROBANTE DEL PEDIDO RECIÉN REALIZADO ---
    @GetMapping("/ver")
    public String ver(@ModelAttribute("idPedido") Integer idPedido, Model model) {
        if (idPedido == null) {
            return "redirect:/pedido/misPedidos";
        }
        Pedido pedido = pedidoService.getPedidoConDetalle(idPedido).orElse(null);
        if (pedido == null) {
            return "redirect:/pedido/misPedidos";
        }
        model.addAttribute("pedido", pedido);
        return "pedido/ver";
    }

    // --- 4. SEGUIMIENTO: PEDIDOS DEL CLIENTE ---
    @GetMapping("/misPedidos")
    public String misPedidos(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("pedidos", pedidoService.getPedidosUsuario(auth.getName()));
        return "pedido/misPedidos";
    }

    // --- 5. DETALLE DE UN PEDIDO PARA EL CLIENTE (solo sus propios pedidos) ---
    @GetMapping("/detalle/{idPedido}")
    public String detalle(@PathVariable("idPedido") Integer idPedido,
            Model model, RedirectAttributes redirectAttributes) {
        Pedido pedido = pedidoService.getPedidoConDetalle(idPedido).orElse(null);
        if (pedido == null) {
            redirectAttributes.addFlashAttribute("error", texto("pedido.error.noExiste"));
            return "redirect:/pedido/misPedidos";
        }
        //Un cliente solo puede ver sus propios pedidos
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!pedido.getUsuario().getCorreo().equals(auth.getName())) {
            return "redirect:/acceso_denegado";
        }
        model.addAttribute("pedido", pedido);
        model.addAttribute("estados", EstadoPedido.values());
        return "pedido/detalle";
    }

    // --- 6. LISTADO DEL ADMINISTRADOR (HU-017) ---
    @GetMapping("/listado")
    public String listado(Model model) {
        var pedidos = pedidoService.getPedidos(null);
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("estadoActual", null);
        return "pedido/listado";
    }

    // --- 7. LISTADO FILTRADO POR ESTADO (igual que las pestañas de categorías en Tienda) ---
    @GetMapping("/listado/{estado}")
    public String listado(@PathVariable("estado") EstadoPedido estado, Model model) {
        var pedidos = pedidoService.getPedidos(estado);
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("estadoActual", estado);
        return "pedido/listado";
    }

    // --- 8. DETALLE DE CUALQUIER PEDIDO PARA EL ADMINISTRADOR ---
    @GetMapping("/admin/{idPedido}")
    public String detalleAdmin(@PathVariable("idPedido") Integer idPedido,
            Model model, RedirectAttributes redirectAttributes) {
        Pedido pedido = pedidoService.getPedidoConDetalle(idPedido).orElse(null);
        if (pedido == null) {
            redirectAttributes.addFlashAttribute("error", texto("pedido.error.noExiste"));
            return "redirect:/pedido/listado";
        }
        model.addAttribute("pedido", pedido);
        model.addAttribute("estados", EstadoPedido.values());
        return "pedido/detalle";
    }

    // --- 9. ACTUALIZAR EL ESTADO DEL PEDIDO (HU-018) ---
    @PostMapping("/estado")
    public String actualizarEstado(@RequestParam("idPedido") Integer idPedido,
            @RequestParam("estado") EstadoPedido estado,
            RedirectAttributes redirectAttributes) {
        try {
            pedidoService.actualizarEstado(idPedido, estado);
            redirectAttributes.addFlashAttribute("exito", texto("pedido.estado.actualizado"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", texto(e.getMessage()));
        }
        return "redirect:/pedido/admin/" + idPedido;
    }

    //Busca el texto en messages.properties según el idioma actual
    private String texto(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }
}
