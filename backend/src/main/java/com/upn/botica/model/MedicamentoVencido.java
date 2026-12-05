package com.upn.botica.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "medicamentos_vencidos")
@Schema(description = "Registro de baja de un medicamento vencido")
public class MedicamentoVencido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(
            accessMode = Schema.AccessMode.READ_ONLY,
            description = "Identificador generado por la base de datos",
            example = "1"
    )
    private Long id;

    @NotNull(message = "El medicamento es obligatorio")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "medicamento_id", nullable = false)
    @Schema(description = "Medicamento dado de baja")
    private Medicamento medicamento;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que 0")
    @Column(nullable = false)
    @Schema(description = "Unidades retiradas del stock", example = "5")
    private Integer cantidad;

    @NotNull(message = "La fecha de baja es obligatoria")
    @Column(name = "fecha_baja", nullable = false)
    @Schema(description = "Fecha y hora en que se registro la baja", example = "2026-11-14T10:30:00")
    private LocalDateTime fechaBaja;

    @NotBlank(message = "El motivo es obligatorio")
    @Size(min = 3, max = 150, message = "El motivo debe tener entre 3 y 150 caracteres")
    @Column(nullable = false, length = 150)
    @Schema(description = "Motivo de la baja", example = "Producto vencido en estante")
    private String motivo;

    @NotBlank(message = "El responsable es obligatorio")
    @Size(min = 3, max = 120, message = "El responsable debe tener entre 3 y 120 caracteres")
    @Column(nullable = false, length = 120)
    @Schema(description = "Persona que autoriza o registra la baja", example = "Q.F. Maria Lopez")
    private String responsable;

    @Size(max = 250, message = "La observacion no debe superar los 250 caracteres")
    @Column(length = 250)
    @Schema(description = "Observacion adicional", example = "Se destruyo segun protocolo interno")
    private String observacion;

    public MedicamentoVencido() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }

    public void setMedicamento(Medicamento medicamento) {
        this.medicamento = medicamento;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(LocalDateTime fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    /**
     * Costo de la perdida calculado en Java. No se persiste en MySQL.
     */
    @Transient
    @Schema(
            accessMode = Schema.AccessMode.READ_ONLY,
            description = "Costo total de la perdida (precio unitario por cantidad)",
            example = "4.00"
    )
    public Double getCostoPerdida() {
        if (medicamento == null || medicamento.getPrecio() == null || cantidad == null) {
            return null;
        }
        return medicamento.getPrecio() * cantidad;
    }
}
