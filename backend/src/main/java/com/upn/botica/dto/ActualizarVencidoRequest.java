package com.upn.botica.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ActualizarVencidoRequest {

    @NotBlank(message = "El motivo es obligatorio")
    @Size(min = 3, max = 150, message = "El motivo debe tener entre 3 y 150 caracteres")
    @Schema(description = "Motivo corregido de la baja", example = "Producto vencido en estante")
    private String motivo;

    @NotBlank(message = "El responsable es obligatorio")
    @Size(min = 3, max = 120, message = "El responsable debe tener entre 3 y 120 caracteres")
    @Schema(description = "Responsable corregido de la baja", example = "Q.F. Maria Lopez")
    private String responsable;

    @Size(max = 250, message = "La observacion no debe superar los 250 caracteres")
    @Schema(description = "Observacion corregida", example = "Se destruyo segun protocolo interno")
    private String observacion;

    public ActualizarVencidoRequest() {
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
}
