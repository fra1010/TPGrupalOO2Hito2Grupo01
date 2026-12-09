package com.unla.TPGrupalOO2Hito2Grupo01.dtos;
import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Haberes de los empleados de la unidad de venta del responsable en un período")
public class HaberesResponseDTO {
    @Schema(description = "Fecha desde la que se liquidó", example = "2026-12-01")
    private LocalDate desde;

    @Schema(description = "Fecha hasta la que realmente se liquidó (si se pidió fin de festival, "
            + "o si superó el fin del festival, es el último día del festival)", example = "2026-12-09")
    private LocalDate hasta;

    @Schema(description = "true si el período incluye días posteriores a hoy: los importes son una proyección",
            example = "false")
    private boolean proyeccion;

    @Schema(description = "Recibo detallado de cada empleado (puede estar vacío)")
    private List<ReciboDetalladoDTO> recibos;
}
