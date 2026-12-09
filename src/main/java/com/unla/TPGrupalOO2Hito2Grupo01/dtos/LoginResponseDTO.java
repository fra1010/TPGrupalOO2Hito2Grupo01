package com.unla.TPGrupalOO2Hito2Grupo01.dtos;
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
@Schema(description = "Usuario que inició sesión")
public class LoginResponseDTO {
    @Schema(description = "Nombre de usuario", example = "responsable1")
    private String username;

    @Schema(description = "Roles del usuario", example = "[\"ROLE_RESPONSABLE\"]")
    private List<String> roles;
}
