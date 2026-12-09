package com.unla.TPGrupalOO2Hito2Grupo01.dtos;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Credenciales para iniciar sesión")
public class LoginRequestDTO {
    @NotBlank(message = "El usuario es obligatorio")
    @Schema(description = "Nombre de usuario", example = "responsable1")
    private String username;

    @NotBlank(message = "La clave es obligatoria")
    @Schema(description = "Clave en texto plano", example = "claveSegura123")
    private String password;
}
