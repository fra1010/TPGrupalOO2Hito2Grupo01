package com.unla.TPGrupalOO2Hito2Grupo01.dtos;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.CategoriaCocina;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.Turno;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Datos modificables de un empleado. No permite cambiar el tipo "
        + "(cajero o cocinero), el email ni la unidad de venta")
public class EmpleadoUpdateDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(example = "Rocío")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Schema(example = "Salinas")
    private String apellido;

    @NotNull(message = "El DNI es obligatorio")
    @Positive(message = "El DNI debe ser un número positivo")
    @Schema(example = "40123456")
    private Long dni;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Schema(example = "1995-04-12")
    private LocalDate fechaNacimiento;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @Schema(example = "2026-10-01")
    private LocalDate ingreso;

    @Schema(description = "Obligatorio si el empleado es cajero", example = "NOCHE")
    private Turno turno;

    @Schema(description = "Obligatoria si el empleado es cocinero", example = "COCINERO")
    private CategoriaCocina categoria;

    @Schema(description = "Solo para cocineros", example = "Parrilla")
    private String tareaEspecial;

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "El empleado debe tener al menos 18 años cumplidos")
    public boolean isMayorDeEdad() {
        if (fechaNacimiento == null) {
            return true;
        }
        return !fechaNacimiento.isAfter(LocalDate.now().minusYears(18));
    }
}