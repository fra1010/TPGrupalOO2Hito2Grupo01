package com.unla.TPGrupalOO2Hito2Grupo01.dtos;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos de un festival devueltos por la API")
public class FestivalResponseDTO {
    @Schema(description = "Id del festival", example = "1")
    private Integer idFestival;

    @Schema(description = "Nombre del festival", example = "Festival Gastronómico Primavera 2026")
    private String nombre;

    @Schema(description = "Temporada del festival", example = "Primavera")
    private String temporada;
}
