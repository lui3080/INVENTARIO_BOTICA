package com.upn.botica.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(
        name = "medicamentos",
        uniqueConstraints = @UniqueConstraint(name = "uk_medicamento_codigo", columnNames = "codigo")
)
@Schema(description = "Medicamento registrado en el catalogo de la botica")
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(
            accessMode = Schema.AccessMode.READ_ONLY,
            description = "Identificador generado por la base de datos",
            example = "1"
    )
    private Long id;

    @NotBlank(message = "El codigo es obligatorio")
    @Size(min = 4, max = 12, message = "El codigo debe tener entre 4 y 12 caracteres")
    @Column(nullable = false, length = 12, unique = true)
    @Schema(description = "Codigo unico del medicamento", example = "MED-001")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Column(nullable = false, length = 100)
    @Schema(description = "Nombre comercial o generico del medicamento", example = "Paracetamol 500 mg")
    private String nombre;

    @NotBlank(message = "El laboratorio es obligatorio")
    @Size(min = 3, max = 100, message = "El laboratorio debe tener entre 3 y 100 caracteres")
    @Column(nullable = false, length = 100)
    @Schema(description = "Laboratorio fabricante", example = "Laboratorios Bagó")
    private String laboratorio;

    @NotBlank(message = "El tipo de medicamento es obligatorio")
    @Size(min = 3, max = 50, message = "El tipo debe tener entre 3 y 50 caracteres")
    @Column(nullable = false, length = 50)
    @Schema(description = "Presentacion farmaceutica", example = "Tableta")
    private String tipo;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que 0")
    @Column(nullable = false)
    @Schema(description = "Precio unitario en soles", example = "0.80")
    private Double precio;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock debe ser igual o mayor que 0")
    @Column(nullable = false)
    @Schema(description = "Unidades disponibles en almacen", example = "120")
    private Integer stock;

    @NotNull(message = "La fecha de vencimiento es obligatoria")
    @Column(name = "fecha_vencimiento", nullable = false)
    @Schema(description = "Fecha de vencimiento del medicamento", example = "2027-12-31")
    private LocalDate fechaVencimiento;

    public Medicamento() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getLaboratorio() {
        return laboratorio;
    }

    public void setLaboratorio(String laboratorio) {
        this.laboratorio = laboratorio;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    /**
     * Propiedad calculada que NO se guarda en la base de datos.
     * @Transient le indica a JPA/Hibernate que no debe crear una columna
     * para este valor; se calcula en Java y se expone en el JSON.
     */
    @Transient
    @Schema(
            accessMode = Schema.AccessMode.READ_ONLY,
            description = "Estado calculado del stock: STOCK BAJO o DISPONIBLE",
            example = "DISPONIBLE"
    )
    public String getEstadoStock() {
        if (stock == null) {
            return null;
        }
        return stock < 10 ? "STOCK BAJO" : "DISPONIBLE";
    }

    /**
     * Propiedad calculada que compara la fecha de vencimiento con la fecha actual.
     */
    @Transient
    @Schema(
            accessMode = Schema.AccessMode.READ_ONLY,
            description = "Estado calculado segun la fecha de vencimiento: VENCIDO, POR VENCER o VIGENTE",
            example = "VIGENTE"
    )
    public String getEstadoVencimiento() {
        if (fechaVencimiento == null) {
            return null;
        }
        LocalDate hoy = LocalDate.now();
        if (fechaVencimiento.isBefore(hoy)) {
            return "VENCIDO";
        }
        if (!fechaVencimiento.isAfter(hoy.plusDays(30))) {
            return "POR VENCER";
        }
        return "VIGENTE";
    }

    /**
     * Dias restantes para el vencimiento. Un valor negativo indica que ya vencio.
     */
    @Transient
    @Schema(
            accessMode = Schema.AccessMode.READ_ONLY,
            description = "Dias restantes para el vencimiento (negativo si ya vencio)",
            example = "180"
    )
    public Long getDiasParaVencer() {
        if (fechaVencimiento == null) {
            return null;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }
}
