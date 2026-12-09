package com.unla.TPGrupalOO2Hito2Grupo01.controllers.api;

import com.unla.TPGrupalOO2Hito2Grupo01.dtos.FoodTruckDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.FestivalResponseDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.PuestoDesarmableDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.UnidadVentaDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.UnidadVentaFormDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.dtos.UnidadVentaResponseDTO;
import com.unla.TPGrupalOO2Hito2Grupo01.entities.Festival;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IFestivalService;
import com.unla.TPGrupalOO2Hito2Grupo01.services.IUnidadVenta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// OJO: /api/v1/** es publico en SecurityConfiguration, asi que lo que protege
// los metodos de administrador es el @PreAuthorize. No quitarlo.
@RestController
@RequestMapping("/api/v1/festivales")
@Tag(name = "Festivales", description = "Consulta de festivales y de sus unidades de venta")
public class FestivalRestController {

    private final IFestivalService festivalService;
    private final IUnidadVenta unidadVentaService;

    public FestivalRestController(IFestivalService festivalService,
                                  IUnidadVenta unidadVentaService) {
        this.festivalService = festivalService;
        this.unidadVentaService = unidadVentaService;
    }

    // Publico: lo necesita quien se registra para elegir el festival
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar festivales activos",
            description = "Devuelve los festivales activos. Es público: sirve para poblar el select "
                    + "del alta de unidades de venta.")
    public ResponseEntity<List<FestivalResponseDTO>> listarFestivales() {
        List<FestivalResponseDTO> festivales = festivalService.getAllActive().stream()
                .map(entidad -> {
                    FestivalResponseDTO response = new FestivalResponseDTO();
                    response.setIdFestival(entidad.getIdFestival());
                    response.setNombre(entidad.getNombre());
                    response.setTemporada(entidad.getTemporada());
                    return response;
                })
                .toList();
        return ResponseEntity.ok(festivales);
    }

    // Solo ADMIN: igual que /festival/{id}/unidades/lista en la web
    @GetMapping(value = "/{idFestival}/unidades", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar las unidades de venta de un festival",
            description = "Requiere sesión iniciada con rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unidades del festival (puede estar vacío)"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe el festival indicado", content = @Content)
    })
    public ResponseEntity<List<UnidadVentaResponseDTO>> unidadesDeFestival(
            @Parameter(description = "Id del festival", example = "1")
            @PathVariable("idFestival") Integer idFestival) {

        Festival festival = festivalService.findById(idFestival)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el festival indicado."));

        List<UnidadVentaResponseDTO> unidades = unidadVentaService
                .traerUnidadesPorFestival(festival.getIdFestival())
                .stream()
                .map(this::aResponse)
                .toList();

        return ResponseEntity.ok(unidades);
    }

    private UnidadVentaResponseDTO aResponse(UnidadVentaDTO dto) {
        UnidadVentaResponseDTO response = new UnidadVentaResponseDTO();
        response.setIdUnidadVenta(dto.getIdUnidadVenta());
        response.setNombre(dto.getNombre());
        response.setCodigo(dto.getCodigo());
        response.setSuperficie(dto.getSuperficie());

        // Solo el username: nunca se expone el UserDTO completo
        if (dto.getResponsable() != null) {
            response.setResponsable(dto.getResponsable().getUsername());
        }

        if (dto instanceof FoodTruckDTO foodTruck) {
            response.setTipoUnidad(UnidadVentaFormDTO.FOOD_TRUCK);
            response.setPatente(foodTruck.getPatente());
            response.setConexion(foodTruck.isConexion());
        } else if (dto instanceof PuestoDesarmableDTO puesto) {
            response.setTipoUnidad(UnidadVentaFormDTO.PUESTO_DESARMABLE);
            response.setCantidadCarpas(puesto.getCantidadCarpas());
            response.setTiempo(puesto.getTiempo());
        }
        return response;
    }
}