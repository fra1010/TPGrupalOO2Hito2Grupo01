package com.unla.TPGrupalOO2Hito2Grupo01.dtos;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos del usuario responsable de la unidad de venta")
public class UserRequestDTO {
    @NotBlank(message = "El usuario es obligatorio")
    @Size(max = 45, message = "El usuario no puede superar los 45 caracteres")
    @Schema(description = "Nombre de usuario", example = "responsable1")
    private String username;

    @NotBlank(message = "La clave es obligatoria")
    @Size(min = 6, max = 72, message = "La clave debe tener entre 6 y 72 caracteres")
    @Schema(description = "Clave en texto plano (se encripta en el servidor)", example = "claveSegura123")
    private String password;
}
