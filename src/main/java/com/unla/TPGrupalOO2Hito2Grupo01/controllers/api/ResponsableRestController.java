package com.unla.TPGrupalOO2Hito2Grupo01.controllers.api;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.TPGrupalOO2Hito2Grupo01.dtos.HaberesResponseDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.ReciboDetalladoDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IUnidadVenta;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/responsable")
@Tag(name = "Responsable",
        description = "Consultas del responsable sobre su unidad de venta (requiere rol RESPONSABLE)")
public class ResponsableRestController {

    private final IUnidadVenta unidadVentaService;

    public ResponsableRestController(IUnidadVenta unidadVentaService) {
        this.unidadVentaService = unidadVentaService;
    }

    @GetMapping(value = "/haberes", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('RESPONSABLE')")
    @Operation(
            summary = "Consultar los haberes de los empleados de mi unidad de venta",
            description = "Calcula el recibo de cada empleado activo de la unidad del responsable logueado. "
                    + "Sin parámetros liquida desde el día 1 del mes actual hasta hoy. "
                    + "Si 'hasta' supera el fin del festival, se liquida hasta el último día del festival. "
                    + "Con tipoEmpleado (CAJERO o COCINERO) se liquidan solo los empleados de ese tipo; "
                    + "si no se envía, se liquidan todos (COCINERO incluye ayudantes y lavaplatos). "
                    + "Si el período incluye días posteriores a hoy, 'proyeccion' es true y los importes "
                    + "son una proyección.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Haberes calculados (recibos puede estar vacío)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = HaberesResponseDTO.class) // Recomendado para que Swagger sepa qué devuelve
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Período inválido ('desde' posterior a 'hasta'), tipo de empleado inexistente o sin unidad de venta asignada",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No hay sesión iniciada",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene rol RESPONSABLE",
                    content = @Content
            )
    })
    public ResponseEntity<HaberesResponseDTO> obtenerHaberes(
            Authentication authentication,

            @Parameter(description = "Fecha desde (yyyy-MM-dd). Por defecto: día 1 del mes actual",
                    example = "2026-12-01")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,

            @Parameter(description = "Fecha hasta (yyyy-MM-dd). Por defecto: hoy", example = "2026-12-09")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,

            @Parameter(description = "Tipo de empleado a liquidar. Si no se envía, se liquidan todos",
                    schema = @Schema(allowableValues = {"CAJERO", "COCINERO"}), example = "COCINERO")
            @RequestParam(name = "tipoEmpleado", required = false) String tipoEmpleado) {

        LocalDate hoy = LocalDate.now();
        String username = authentication.getName();

        // 1) Valores por defecto: del día 1 del mes actual hasta hoy
        LocalDate desdeFinal = (desde != null) ? desde : hoy.withDayOfMonth(1);
        LocalDate hastaFinal = (hasta != null) ? hasta : hoy;

        // 2) Validación del rango
        if (desdeFinal.isAfter(hastaFinal)) {
            throw new IllegalArgumentException(
                    "El período no es válido: la fecha 'desde' no puede ser posterior a 'hasta'.");
        }

        // 3) Cálculo de los recibos (el service valida la unidad y el tipo de empleado)
        List<ReciboDetalladoDTO> recibos = unidadVentaService.calcularSueldoUnidadVenta(
                username, desdeFinal, hastaFinal, tipoEmpleado);

        // 4) Fecha 'hasta' que realmente se liquidó: si 'hasta' superó el fin del festival, la
        //    consulta liquidó hasta el último día del festival. Todos los recibos de la unidad
        //    comparten festival, así que alcanza con el primero.
        LocalDate hastaMostrada = hastaFinal;
        if (!recibos.isEmpty()) {
            LocalDate finLiquidado = recibos.get(0).getLiquidadoHasta();
            if (hastaFinal.isAfter(finLiquidado)) {
                hastaMostrada = finLiquidado;
            }
        }

        // true si el período incluye días posteriores a hoy: los importes son una proyección
        boolean proyeccion = hastaMostrada.isAfter(hoy);

        return ResponseEntity.ok(new HaberesResponseDTO(desdeFinal, hastaMostrada, proyeccion, recibos));
    }
}