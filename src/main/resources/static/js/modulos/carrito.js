//Pantalla "Modificar cantidad": recalcula el subtotal cuando el usuario cambia la cantidad
document.addEventListener('DOMContentLoaded', function () {
    const cantidad = document.getElementById('cantidadInput');
    const precio = document.getElementById('precioUnitario');
    const subtotal = document.getElementById('subtotalItem');
    if (!cantidad || !precio || !subtotal) {
        return;
    }
    const formato = new Intl.NumberFormat('es-CR', {style: 'currency', currency: 'CRC'});

    cantidad.addEventListener('input', function () {
        const valor = parseInt(cantidad.value) || 0;
        subtotal.textContent = formato.format(valor * parseFloat(precio.dataset.precio));
    });
});
