package com.unla.TPGrupalOO2Hito2Grupo01.controllers.api;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unla.TPGrupalOO2Hito2Grupo01.dtos.LoginRequestDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.LoginResponseDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * Login y logout con JSON para usar la API (y probarla desde Swagger).
 * Usa la misma autenticacion que el login de la web (AuthenticationManager de
 * SecurityConfiguration) y deja la sesion en la cookie JSESSIONID.
 * No reemplaza ni modifica /loginprocess ni /logout de la web.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Iniciar y cerrar sesión desde la API")
public class AuthRestController {
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthRestController(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @PostMapping(value = "/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Iniciar sesión",
            description = "Autentica al usuario y guarda la sesión en una cookie (JSESSIONID). "
                    + "Las llamadas siguientes desde el mismo navegador ya van autenticadas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión iniciada"),
            @ApiResponse(responseCode = "400", description = "Faltan usuario o clave", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuario o clave incorrectos", content = @Content)
    })
    public ResponseEntity<Object> login(
            @Valid @RequestBody LoginRequestDTO request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        Authentication autenticacion;
        try {
            autenticacion = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.getUsername(), request.getPassword()));
        } catch (AuthenticationException ex) {
            // Se responde aca mismo: si la excepcion sale del controller, ningun advice la maneja
            // y la persona termina viendo el HTML del login.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "estado", 401,
                    "error", "Credenciales inválidas",
                    "descripcion", "Usuario o clave incorrectos."
            ));
        }

        // Evita la fijacion de sesion si ya habia una sesion abierta
        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }

        // Spring Security 6 no guarda la sesion solo cuando se autentica a mano: hay que hacerlo
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        securityContextRepository.saveContext(contexto, httpRequest, httpResponse);

        List<String> roles = autenticacion.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .toList();

        return ResponseEntity.ok(new LoginResponseDTO(autenticacion.getName(), roles));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión",
            description = "Invalida la sesión actual. Si no había sesión, responde igual.")
    @ApiResponse(responseCode = "204", description = "Sesión cerrada")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        new SecurityContextLogoutHandler().logout(request, response, autenticacion);
        return ResponseEntity.noContent().build();
    }
}
