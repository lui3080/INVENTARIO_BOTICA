package com.upn.botica.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class BajaVencidoRequest {

    @NotNull(message = "El medicamento es obligatorio")
    @Positive(message = "El identificador del medicamento debe ser mayor que 0")
    @Schema(description = "Identificador del medicamento que se dara de baja", example = "1")
    private Long medicamentoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que 0")
    @Schema(description = "Unidades que se retiran del stock", example = "5")
    private Integer cantidad;

    @NotBlank(message = "El motivo es obligatorio")
    @Size(min = 3, max = 150, message = "El motivo debe tener entre 3 y 150 caracteres")
    @Schema(description = "Motivo de la baja", example = "Producto vencido en estante")
    private String motivo;

    @NotBlank(message = "El responsable es obligatorio")
    @Size(min = 3, max = 120, message = "El responsable debe tener entre 3 y 120 caracteres")
    @Schema(description = "Persona responsable de la baja", example = "Q.F. Maria Lopez")
    private String responsable;

    @Size(max = 250, message = "La observacion no debe superar los 250 caracteres")
    @Schema(description = "Observacion adicional", example = "Se destruyo segun protocolo interno")
    private String observacion;

    @Schema(
            description = "Bandera didactica: si es true, se lanza un error despues de guardar para demostrar el ROLLBACK",
            example = "false"
    )
    private Boolean simularError = false;

    public BajaVencidoRequest() {
    }

    public Long getMedicamentoId() {
        return medicamentoId;
    }

    public void setMedicamentoId(Long medicamentoId) {
        this.medicamentoId = medicamentoId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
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

    public Boolean getSimularError() {
        return simularError;
    }

    public void setSimularError(Boolean simularError) {
        this.simularError = simularError;
    }
}
