package com.unla.TPGrupalOO2Hito2Grupo01.controllers.api;

import com.unla.TPGrupalOO2Hito2Grupo01.dtos.PedidoRespuestaDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.Pedido;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.UnidadVenta;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IPedidoService;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IUnidadVenta;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@PreAuthorize("hasAuthority('CAJERO')")
@Tag(name = "Pedidos API", description = "Gestión de pedidos")
public class PedidoApiController
{
    private final IPedidoService pedidoService;
    private final IUnidadVenta unidadVentaService;

    public PedidoApiController(IPedidoService pedidoService, IUnidadVenta unidadVentaService)
    {
        this.pedidoService = pedidoService;
        this.unidadVentaService = unidadVentaService;
    }

    // -----------------------METODO PARA OBTENER UNIDAD DE VENTA-------------------------------

    private UnidadVenta obtenerUnidad(Authentication authentication)
    {
        return unidadVentaService.findByCajeroUsername(authentication.getName());
    }

    // -----------------------METODO GET PEDIDO (CONSULTAR PEDIDOS)-------------------------------

    @GetMapping
    @Operation(
            summary = "Consultar pedidos con filtros",
            description = "Obtiene pedidos de la unidad de venta filtrando por fecha, numeroPedido y platoId"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de pedidos obtenido",
                    content = @Content(schema = @Schema(implementation = PedidoRespuestaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Error al obtener la unidad de venta")
    })
    public ResponseEntity<?> getPedido(
            @Parameter(description = "Fecha del pedido (YYYY-MM-DD)", example = "2026-11-26")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Parameter(description = "Número de pedido", example = "1")
            @RequestParam(required = false) Integer numeroPedido,
            @Parameter(description = "ID del plato incluido en el pedido", example = "1")
            @RequestParam(required = false) Integer platoId,
            Authentication authentication)
    {
        try
        {
            UnidadVenta unidad = obtenerUnidad(authentication);
            List<Pedido> base;

            if (numeroPedido != null)
            {
                if (numeroPedido > 0)
                {
                    base = pedidoService.buscarPorNumeroYUnidad(numeroPedido, unidad.getIdUnidadVenta())
                            .map(List::of).orElseGet(List::of);
                }
                else
                {
                    base = List.of();
                }
            }
            else if (fecha != null)
            {
                base = pedidoService.getByUnidadYFecha(unidad.getIdUnidadVenta(), fecha);
            }
            else
            {
                base = pedidoService.getByUnidad(unidad.getIdUnidadVenta());
            }

            List<PedidoRespuestaDTO> resultado = base.stream()
                    .filter(p -> fecha == null || fecha.equals(p.getFecha()))
                    .filter(p -> platoId == null || (p.getItemsPedido() != null && p.getItemsPedido().stream()
                            .anyMatch(item -> item.getPlato() != null && platoId.equals(item.getPlato().getIdPlato()))))
                    .map(PedidoRespuestaDTO::new)
                    .toList();

            return ResponseEntity.ok(resultado);
        }
        catch (IllegalArgumentException ex)
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage()));
        }
    }
}
