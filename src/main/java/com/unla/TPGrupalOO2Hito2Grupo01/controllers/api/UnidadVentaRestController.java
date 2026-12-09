package com.unla.TPGrupalOO2Hito2Grupo01.controllers.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unla.TPGrupalOO2Hito2Grupo01.dtos.UnidadVentaFormDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.UnidadVentaRequestDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.UnidadVentaResponseDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.UserDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.Role;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.UnidadVenta;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IFestivalService;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IUnidadVenta;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/unidades-venta")
@Tag(name = "Unidades de venta",
        description = "Alta de unidades de venta (food truck o puesto desarmable) junto con su responsable")
public class UnidadVentaRestController {

    private final IUnidadVenta unidadVentaService;
    private final IUser userService;
    private final IFestivalService festivalService;

    public UnidadVentaRestController(IUnidadVenta unidadVentaService,
                                     IUser userService,
                                     IFestivalService festivalService) {
        this.unidadVentaService = unidadVentaService;
        this.userService = userService;
        this.festivalService = festivalService;
    }

    // @Transactional: si falla la creación de la unidad, también se deshace el alta del
    // responsable (si no, el username quedaría ocupado y no se podría reintentar).
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    @Operation(
            summary = "Dar de alta una unidad de venta",
            description = "Crea la unidad de venta del tipo indicado (FOOD_TRUCK o PUESTO_DESARMABLE) "
                    + "y su responsable (usuario con rol RESPONSABLE). "
                    + "Según el tipo son obligatorios: patente (FOOD_TRUCK) o "
                    + "cantidadCarpas y tiempo (PUESTO_DESARMABLE). "
                    + "La clave del responsable nunca se devuelve en la respuesta.")
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Unidad de venta creada",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UnidadVentaResponseDTO.class))),
            @ApiResponse(responseCode = "400",
                    description = "Datos inválidos, tipo de unidad inexistente, "
                            + "usuario ya registrado o festival inexistente",
                    content = @Content)
    })
    public ResponseEntity<UnidadVentaResponseDTO> crearUnidadVenta(
            @Valid @RequestBody UnidadVentaRequestDTO request) {

        // 0. El festival tiene que existir y estar activo (igual que el select de la web).
        // Se valida antes de crear nada.
        boolean festivalActivo = festivalService.getAllActive().stream()
                .anyMatch(f -> f.getIdFestival().equals(request.getIdFestival()));
        if (!festivalActivo) {
            // El advice de la API la convierte en un 400 con JSON
            throw new IllegalArgumentException("El festival indicado no existe o no está activo.");
        }

        // 1. UserRequestDTO (API) -> UserDTO (service)
        UserDTO userWebDTO = new UserDTO();
        userWebDTO.setUsername(request.getResponsable().getUsername());
        userWebDTO.setPassword(request.getResponsable().getPassword());

        // 2. Crear el usuario (el service encripta la clave)
        UserDTO responsableGuardado = userService.agregarUser(userWebDTO, Role.RESPONSABLE);

        // 3. UnidadVentaRequestDTO (API) -> UnidadVentaFormDTO (service)
        UnidadVentaFormDTO formDTO = new UnidadVentaFormDTO();
        formDTO.setNombre(request.getNombre());
        formDTO.setSuperficie(request.getSuperficie());
        formDTO.setIdFestival(request.getIdFestival());
        formDTO.setTipoUnidad(request.getTipoUnidad());
        formDTO.setPatente(request.getPatente());
        formDTO.setConexion(request.getConexion() != null ? request.getConexion() : false);
        formDTO.setCantidadCarpas(request.getCantidadCarpas());
        formDTO.setTiempo(request.getTiempo());

        // 4. Guardar y recibir la entidad con los datos generados (id y código)
        UnidadVenta entidadGuardada = unidadVentaService.agregarUnidadVentaYRetornar(formDTO, responsableGuardado);

        // 5. Armar la respuesta
        UnidadVentaResponseDTO response = new UnidadVentaResponseDTO();
        response.setIdUnidadVenta(entidadGuardada.getIdUnidadVenta());
        response.setCodigo(entidadGuardada.getCodigo());
        response.setNombre(formDTO.getNombre());
        response.setSuperficie(formDTO.getSuperficie());
        response.setTipoUnidad(formDTO.getTipoUnidad());
        response.setResponsable(responsableGuardado.getUsername());

        if (UnidadVentaFormDTO.FOOD_TRUCK.equals(formDTO.getTipoUnidad())) {
            response.setPatente(formDTO.getPatente());
            response.setConexion(formDTO.isConexion());
        } else if (UnidadVentaFormDTO.PUESTO_DESARMABLE.equals(formDTO.getTipoUnidad())) {
            response.setCantidadCarpas(formDTO.getCantidadCarpas());
            response.setTiempo(formDTO.getTiempo());
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}