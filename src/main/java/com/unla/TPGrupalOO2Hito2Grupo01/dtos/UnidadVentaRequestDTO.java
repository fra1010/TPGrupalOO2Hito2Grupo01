package com.unla.TPGrupalOO2Hito2Grupo01.dtos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos para dar de alta una unidad de venta vía API")
public class UnidadVentaRequestDTO {
    @NotBlank(message = "El nombre es obligatorio")
    @Schema(example = "Burger Wheels")
    private String nombre;

    @NotNull(message = "La superficie es obligatoria")
    @Positive(message = "La superficie tiene que ser positiva")
    @Schema(example = "13.50")
    private Double superficie;

    @NotNull(message = "El festival es obligatorio")
    @Schema(description = "Id del festival seleccionado", example = "1")
    private Integer idFestival;

    @NotBlank(message = "Debe seleccionar el tipo de unidad de venta")
    @Schema(description = "Tipo de unidad", allowableValues = {"FOOD_TRUCK", "PUESTO_DESARMABLE"}, example = "FOOD_TRUCK")
    private String tipoUnidad;

    // ----- Solo FOOD_TRUCK -----
    @Schema(description = "Obligatoria si el tipo es FOOD_TRUCK", example = "AB101CD")
    private String patente;

    @Schema(description = "Solo para FOOD_TRUCK", example = "true")
    private Boolean conexion;

    // ----- Solo PUESTO_DESARMABLE -----
    @Schema(description = "Obligatoria si el tipo es PUESTO_DESARMABLE", example = "2")
    private Integer cantidadCarpas;

    @Schema(description = "Obligatorio si el tipo es PUESTO_DESARMABLE", example = "60")
    private Integer tiempo;

    // ----- Responsable -----
    @NotNull(message = "El responsable es obligatorio")
    @Valid
    @Schema(description = "Datos del responsable a cargo")
    private UserRequestDTO responsable;

    // ------------------------------------------------------------------
    // Validaciones que dependen del tipo (mismas que UnidadVentaFormDTO en la web).
    // @JsonIgnore evita que aparezcan como propiedades en el JSON / Swagger.
    // ------------------------------------------------------------------

    // Sin tipo, el error ya lo informa @NotBlank; con tipo inventado, falla acá
    @JsonIgnore
    @AssertTrue(message = "El tipo de unidad seleccionado no es válido")
    public boolean isTipoUnidadValido() {
        if (tipoUnidad == null || tipoUnidad.isBlank()) {
            return true;
        }
        return UnidadVentaFormDTO.FOOD_TRUCK.equals(tipoUnidad)
                || UnidadVentaFormDTO.PUESTO_DESARMABLE.equals(tipoUnidad);
    }

    @JsonIgnore
    @AssertTrue(message = "La patente es obligatoria")
    public boolean isPatenteValida() {
        if (!UnidadVentaFormDTO.FOOD_TRUCK.equals(tipoUnidad)) {
            return true; // No aplica a este tipo
        }
        return patente != null && !patente.isBlank();
    }

    @JsonIgnore
    @AssertTrue(message = "La cantidad de carpas tiene que ser positiva")
    public boolean isCantidadCarpasValida() {
        if (!UnidadVentaFormDTO.PUESTO_DESARMABLE.equals(tipoUnidad)) {
            return true; // No aplica a este tipo
        }
        return cantidadCarpas != null && cantidadCarpas > 0;
    }

    @JsonIgnore
    @AssertTrue(message = "El tiempo tiene que ser positivo")
    public boolean isTiempoValido() {
        if (!UnidadVentaFormDTO.PUESTO_DESARMABLE.equals(tipoUnidad)) {
            return true; // No aplica a este tipo
        }
        return tiempo != null && tiempo > 0;
    }
}