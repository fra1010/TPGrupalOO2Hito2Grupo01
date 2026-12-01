package com.unla.TPGrupalOO2Hito2Grupo01.controllers.api;

import com.unla.TPGrupalOO2Hito2Grupo01.dtos.PedidoDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.PedidoRespuestaDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.Pedido;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.UnidadVenta;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IPedidoService;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IUnidadVenta;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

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
@Tag(name = "Pedidos API", description = "Gestion de pedidos")
public class PedidoApiController
{
    private final IPedidoService pedidoService;
    private final IUnidadVenta unidadVentaService;

    public PedidoApiController(IPedidoService pedidoService, IUnidadVenta unidadVentaService)
    {
        this.pedidoService = pedidoService;
        this.unidadVentaService = unidadVentaService;
    }

    // -----------------------METODO PUT PEDIDO (EDITAR PEDIDO)-------------------------------

    @PutMapping("/{idPedido}")
    @Operation(summary = "Modificar pedido")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Pedido modificado correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pedido no encontrado"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Acceso denegado"
            )
    })

    public ResponseEntity<?> putPedido(@PathVariable Integer idPedido, @Valid @RequestBody PedidoDTO pedidoDTO,
            Authentication authentication)
    {
        ResponseEntity<?> respuesta;

        try
        {
            UnidadVenta unidad = unidadVentaService.findByCajeroUsername(authentication.getName());
            pedidoDTO.setIdUnidadVenta(unidad.getIdUnidadVenta());

            Pedido pedidoActualizado = pedidoService.actualizarPedido(idPedido, pedidoDTO, unidad);
            respuesta = ResponseEntity.ok(new PedidoRespuestaDTO(pedidoActualizado));

        }
        catch (IllegalArgumentException ex)
        {
            respuesta = ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }

        return respuesta;
    }

    private List<Pedido> obtenerPedidosBase(int idUnidadVenta, LocalDate fecha, Integer numeroPedido)
    {
        List<Pedido> pedidos = List.of();

        if (numeroPedido != null)
        {
            if (numeroPedido > 0)
            {
                pedidos = pedidoService.buscarPorNumeroYUnidad(numeroPedido, idUnidadVenta).map(List::of).orElseGet(List::of);
            }
        }
        else if (fecha != null)
        {
            pedidos = pedidoService.getByUnidadYFecha(idUnidadVenta, fecha);
        }
        else
        {
            pedidos = pedidoService.getByUnidad(idUnidadVenta);
        }

        return pedidos;
    }

    private boolean contienePlato(Pedido pedido, Integer platoId)
    {
        boolean encontrado = false;

        if (pedido.getItemsPedido() != null)
        {
            encontrado = pedido.getItemsPedido().stream().anyMatch(item -> item.getPlato() != null
                    && platoId.equals(item.getPlato().getIdPlato()));
        }

        return encontrado;
    // -----------------------METODO PUT PEDIDO (EDITAR PEDIDO)-------------------------------

    @PutMapping("/{idPedido}")
    @Operation(summary = "Modificar pedido")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Pedido modificado correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pedido no encontrado"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Acceso denegado"
            )
    })
    public ResponseEntity<?> putPedido(
            @PathVariable Integer idPedido,
            @Valid @RequestBody PedidoDTO pedidoDTO,
            Authentication authentication) {

        try {
            UnidadVenta unidad = obtenerUnidad(authentication);
            pedidoDTO.setIdUnidadVenta(unidad.getIdUnidadVenta());

            Pedido pedidoActualizado = pedidoService.actualizarPedido(
                    idPedido,
                    pedidoDTO,
                    unidad
            );

            return ResponseEntity.ok(
                    new PedidoRespuestaDTO(pedidoActualizado)
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    // -----------------------METODO DELETE PEDIDO (ELIMINAR PEDIDO)-------------------------------

    @DeleteMapping("/{idPedido}")
    @Operation(summary = "Eliminar pedido")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Pedido eliminado correctamente. La operación no devuelve contenido."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No se pudo eliminar el pedido porque los datos son inválidos o el pedido no existe.",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\"error\": \"Mensaje de error\"}"
                            )
                    )
            )
    })

    public ResponseEntity<?> deletePedido(@PathVariable Integer idPedido, Authentication authentication)
    {
        try
        {
            UnidadVenta unidad = obtenerUnidad(authentication);
            pedidoService.eliminarPedido(idPedido, unidad.getIdUnidadVenta());

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException ex)
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
        }
    }

    private UnidadVenta obtenerUnidad(Authentication authentication)
    {
        if (authentication == null || authentication.getName() == null)
        {
            throw new IllegalArgumentException("No hay un cajero autenticado");
        }
        UnidadVenta unidad = unidadVentaService.findByCajeroUsername(authentication.getName());

        if (unidad == null)
        {
            throw new IllegalArgumentException("El cajero no tiene una unidad de venta asignada");
        }
        return unidad;
    }
}

