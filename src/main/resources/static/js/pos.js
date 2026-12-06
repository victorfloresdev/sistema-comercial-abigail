// Recálculo rápido en Punto de Venta para 'bajar pedido' (< 2s) (RF06, RNF04)
document.addEventListener("DOMContentLoaded", function () {
    const qtyInputs = document.querySelectorAll(".pos-qty-input");
    qtyInputs.forEach(function (input) {
        input.addEventListener("change", function () {
            const form = input.closest("form");
            if (form) {
                form.submit();
            }
        });
    });
});
