package com.upn.botica.controller;

import com.upn.botica.dto.ActualizarVencidoRequest;
import com.upn.botica.dto.BajaVencidoRequest;
import com.upn.botica.model.MedicamentoVencido;
import com.upn.botica.service.MedicamentoVencidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/vencidos")
@Tag(name = "Medicamentos vencidos", description = "Registro y control de bajas de medicamentos vencidos")
public class MedicamentoVencidoController {

    private final MedicamentoVencidoService medicamentoVencidoService;

    public MedicamentoVencidoController(MedicamentoVencidoService medicamentoVencidoService) {
        this.medicamentoVencidoService = medicamentoVencidoService;
    }

    @GetMapping
    @Operation(
            summary = "Listar bajas de medicamentos vencidos",
            description = "Devuelve una pagina de bajas registradas usando page, size y sort"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagina de bajas obtenida correctamente")
    })
    public Page<MedicamentoVencido> listar(
            @PageableDefault(size = 5, sort = "fechaBaja", direction = Sort.Direction.DESC) Pageable pageable) {
        return medicamentoVencidoService.listarPaginado(pageable);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar bajas por nombre de medicamento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coincidencias obtenidas correctamente")
    })
    public Page<MedicamentoVencido> buscar(
            @Parameter(description = "Texto contenido en el nombre del medicamento", example = "jarabe")
            @RequestParam String nombre,
            @PageableDefault(size = 5, sort = "fechaBaja", direction = Sort.Direction.DESC) Pageable pageable) {
        return medicamentoVencidoService.buscarPorNombre(nombre, pageable);
    }

    @GetMapping("/reporte")
    @Operation(
            summary = "Reporte de bajas por rango de fechas",
            description = "Consulta JPQL con parametros nombrados para filtrar por fecha de inicio, fecha fin y nombre"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reporte obtenido correctamente"),
            @ApiResponse(responseCode = "400", description = "Rango de fechas invalido")
    })
    public Page<MedicamentoVencido> reporte(
            @Parameter(description = "Fecha y hora inicial en formato ISO", example = "2026-01-01T00:00:00")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha y hora final en formato ISO", example = "2026-12-31T23:59:59")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @Parameter(description = "Texto contenido en el nombre del medicamento", example = "jarabe")
            @RequestParam(defaultValue = "") String nombre,
            @PageableDefault(size = 5, sort = "fechaBaja", direction = Sort.Direction.DESC) Pageable pageable) {
        return medicamentoVencidoService.buscarPorRango(fechaInicio, fechaFin, nombre, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar una baja por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Baja encontrada"),
            @ApiResponse(responseCode = "404", description = "Baja no encontrada")
    })
    public ResponseEntity<MedicamentoVencido> obtener(
            @Parameter(description = "Identificador de la baja", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(medicamentoVencidoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(
            summary = "Registrar la baja de un medicamento vencido",
            description = "Operacion transaccional que descuenta el stock y registra la baja. "
                    + "Si simularError=true, se ejecuta ROLLBACK y no se modifica ninguna tabla"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Baja registrada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, medicamento no vencido o stock insuficiente"),
            @ApiResponse(responseCode = "404", description = "Medicamento no encontrado")
    })
    public ResponseEntity<MedicamentoVencido> registrar(
            @Valid @RequestBody BajaVencidoRequest request) {
        MedicamentoVencido vencido = medicamentoVencidoService.registrarBaja(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(vencido);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar los datos de una baja registrada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Baja actualizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos"),
            @ApiResponse(responseCode = "404", description = "Baja no encontrada")
    })
    public ResponseEntity<MedicamentoVencido> actualizar(
            @Parameter(description = "Identificador de la baja", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ActualizarVencidoRequest request) {
        return ResponseEntity.ok(medicamentoVencidoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Anular una baja y devolver el stock",
            description = "Operacion transaccional que devuelve las unidades al medicamento y elimina el registro de baja"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Baja anulada correctamente"),
            @ApiResponse(responseCode = "404", description = "Baja no encontrada")
    })
    public ResponseEntity<Void> anular(
            @Parameter(description = "Identificador de la baja", example = "1")
            @PathVariable Long id) {
        medicamentoVencidoService.anularBaja(id);
        return ResponseEntity.noContent().build();
    }
}
