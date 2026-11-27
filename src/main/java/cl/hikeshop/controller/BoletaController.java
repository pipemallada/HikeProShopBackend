package cl.hikeshop.controller;

import cl.hikeshop.dto.BoletaRequest;
import cl.hikeshop.dto.Cupon;
import cl.hikeshop.model.Boleta;
import cl.hikeshop.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Compras de la tienda y cupones de descuento")
public class BoletaController {

    private final BoletaService boletaService;

    @PostMapping("/boletas")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra la compra del usuario con sesion iniciada")
    public Boleta crear(@Valid @RequestBody BoletaRequest pedido, @AuthenticationPrincipal Jwt sesion) {
        return boletaService.crear(Long.valueOf(sesion.getSubject()), pedido);
    }

    @GetMapping("/boletas")
    @Operation(summary = "Lista las boletas (ADMINISTRADOR y VENDEDOR)")
    public List<Boleta> listar() {
        return boletaService.listar();
    }

    @GetMapping("/boletas/{id}")
    @Operation(summary = "Detalle de una boleta (ADMINISTRADOR y VENDEDOR)")
    public Boleta obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }

    @GetMapping("/cupones/{codigo}")
    @Operation(summary = "Valida un cupon de descuento (publico)")
    public Cupon cupon(@PathVariable String codigo) {
        return boletaService.buscarCupon(codigo);
    }
}
