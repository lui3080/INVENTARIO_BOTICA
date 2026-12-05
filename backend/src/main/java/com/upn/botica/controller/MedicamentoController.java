package com.upn.botica.controller;

import com.upn.botica.model.Medicamento;
import com.upn.botica.service.MedicamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/medicamentos")
@Tag(name = "Medicamentos", description = "Operaciones del catalogo de medicamentos de la botica")
public class MedicamentoController {

    private final MedicamentoService medicamentoService;

    public MedicamentoController(MedicamentoService medicamentoService) {
        this.medicamentoService = medicamentoService;
    }

    @GetMapping
    @Operation(
            summary = "Listar medicamentos paginados",
            description = "Devuelve una pagina de medicamentos usando los parametros page, size y sort"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagina de medicamentos obtenida correctamente")
    })
    public Page<Medicamento> listar(
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return medicamentoService.listarPaginado(pageable);
    }

    @GetMapping("/lista")
    @Operation(
            summary = "Listar todos los medicamentos",
            description = "Devuelve la lista completa sin paginacion para llenar selectores en el frontend"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista completa obtenida correctamente")
    })
    public List<Medicamento> listarTodos() {
        return medicamentoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un medicamento por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Medicamento encontrado"),
            @ApiResponse(responseCode = "404", description = "Medicamento no encontrado")
    })
    public ResponseEntity<Medicamento> obtener(
            @Parameter(description = "Identificador del medicamento", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(medicamentoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar un medicamento")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Medicamento creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o codigo duplicado")
    })
    public ResponseEntity<Medicamento> crear(@Valid @RequestBody Medicamento medicamento) {
        Medicamento creado = medicamentoService.guardar(medicamento);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un medicamento existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Medicamento actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o codigo duplicado"),
            @ApiResponse(responseCode = "404", description = "Medicamento no encontrado")
    })
    public ResponseEntity<Medicamento> actualizar(
            @Parameter(description = "Identificador del medicamento", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody Medicamento medicamento) {
        return ResponseEntity.ok(medicamentoService.actualizar(id, medicamento));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un medicamento")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Medicamento eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Medicamento no encontrado")
    })
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador del medicamento", example = "1")
            @PathVariable Long id) {
        medicamentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar medicamentos por nombre paginados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coincidencias obtenidas correctamente")
    })
    public Page<Medicamento> buscar(
            @Parameter(description = "Texto contenido en el nombre del medicamento", example = "paracetamol")
            @RequestParam String nombre,
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return medicamentoService.buscarPorNombre(nombre, pageable);
    }

    @GetMapping("/pagina/avanzada")
    @Operation(
            summary = "Busqueda avanzada paginada",
            description = "Filtra por nombre, rango de precio y stock minimo usando una consulta JPQL con parametros nombrados"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado de la busqueda avanzada")
    })
    public Page<Medicamento> buscarAvanzado(
            @Parameter(description = "Texto contenido en el nombre", example = "amox")
            @RequestParam(defaultValue = "") String nombre,
            @Parameter(description = "Precio minimo", example = "0")
            @RequestParam(defaultValue = "0") Double precioMin,
            @Parameter(description = "Precio maximo", example = "999999")
            @RequestParam(defaultValue = "999999") Double precioMax,
            @Parameter(description = "Stock minimo", example = "0")
            @RequestParam(defaultValue = "0") Integer stockMin,
            @PageableDefault(size = 5, sort = "precio") Pageable pageable) {
        return medicamentoService.buscarAvanzado(nombre, precioMin, precioMax, stockMin, pageable);
    }

    @GetMapping("/vencidos")
    @Operation(
            summary = "Listar medicamentos vencidos por fecha",
            description = "Devuelve los medicamentos cuya fecha de vencimiento es anterior a la fecha indicada (por defecto hoy)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Medicamentos vencidos obtenidos correctamente")
    })
    public Page<Medicamento> listarVencidos(
            @Parameter(description = "Texto contenido en el nombre", example = "jarabe")
            @RequestParam(defaultValue = "") String nombre,
            @Parameter(description = "Fecha de referencia en formato ISO (yyyy-MM-dd)", example = "2026-11-14")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @PageableDefault(size = 5, sort = "fechaVencimiento") Pageable pageable) {
        return medicamentoService.listarVencidos(nombre, fecha, pageable);
    }

    @GetMapping("/stock-menor/{cantidad}")
    @Operation(summary = "Listar medicamentos con stock menor a una cantidad")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente")
    })
    public ResponseEntity<List<Medicamento>> listarPorStockMenorQue(
            @Parameter(description = "Cantidad de referencia", example = "10")
            @PathVariable int cantidad) {
        return ResponseEntity.ok(medicamentoService.listarPorStockMenorQue(cantidad));
    }
}
