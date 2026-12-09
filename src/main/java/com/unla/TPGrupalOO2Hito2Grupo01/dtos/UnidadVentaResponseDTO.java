package com.unla.TPGrupalOO2Hito2Grupo01.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// NON_NULL: un FOOD_TRUCK no muestra cantidadCarpas/tiempo y un PUESTO_DESARMABLE no muestra patente/conexion
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos de respuesta de una unidad de venta")
public class UnidadVentaResponseDTO {
    @Schema(description = "Id interno de la base de datos", example = "1")
    private Integer idUnidadVenta;

    @Schema(description = "Nombre de la unidad", example = "Burger Wheels")
    private String nombre;

    @Schema(description = "Código único de la unidad", example = "FT-001")
    private String codigo;

    @Schema(description = "Superficie en metros cuadrados", example = "13.50")
    private Double superficie;

    @Schema(description = "Tipo de unidad", example = "FOOD_TRUCK")
    private String tipoUnidad;

    // ----- Datos del Responsable -----
    @Schema(description = "Nombre de usuario del responsable a cargo", example = "responsable1")
    private String responsable;

    // ----- Solo FOOD_TRUCK -----
    @Schema(description = "Patente del vehículo", example = "AB101CD")
    private String patente;

    @Schema(description = "Indica si tiene conexión", example = "true")
    private Boolean conexion;

    // ----- Solo PUESTO_DESARMABLE -----
    @Schema(description = "Cantidad de carpas", example = "2")
    private Integer cantidadCarpas;

    @Schema(description = "Tiempo de armado en minutos", example = "60")
    private Integer tiempo;
}