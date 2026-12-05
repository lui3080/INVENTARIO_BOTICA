package com.upn.botica.service;

import com.upn.botica.dto.ActualizarVencidoRequest;
import com.upn.botica.dto.BajaVencidoRequest;
import com.upn.botica.exception.RecursoNoEncontradoException;
import com.upn.botica.model.Medicamento;
import com.upn.botica.model.MedicamentoVencido;
import com.upn.botica.repository.MedicamentoRepository;
import com.upn.botica.repository.MedicamentoVencidoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class MedicamentoVencidoService {

    private final MedicamentoRepository medicamentoRepository;
    private final MedicamentoVencidoRepository medicamentoVencidoRepository;

    public MedicamentoVencidoService(MedicamentoRepository medicamentoRepository,
                                     MedicamentoVencidoRepository medicamentoVencidoRepository) {
        this.medicamentoRepository = medicamentoRepository;
        this.medicamentoVencidoRepository = medicamentoVencidoRepository;
    }

    public Page<MedicamentoVencido> listarPaginado(Pageable pageable) {
        return medicamentoVencidoRepository.findAll(pageable);
    }

    public Page<MedicamentoVencido> buscarPorNombre(String nombre, Pageable pageable) {
        return medicamentoVencidoRepository.findByMedicamentoNombreContainingIgnoreCase(nombre, pageable);
    }

    public MedicamentoVencido buscarPorId(Long id) {
        return medicamentoVencidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Registro de medicamento vencido con id " + id + " no encontrado"));
    }

    public Page<MedicamentoVencido> buscarPorRango(LocalDateTime fechaInicio,
                                                   LocalDateTime fechaFin,
                                                   String nombre,
                                                   Pageable pageable) {
        LocalDateTime fin = fechaFin != null ? fechaFin : LocalDateTime.now();
        LocalDateTime inicio = fechaInicio != null ? fechaInicio : fin.minusDays(30);

        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha fin");
        }

        String filtroNombre = nombre != null ? nombre : "";
        return medicamentoVencidoRepository.buscarPorRango(inicio, fin, filtroNombre, pageable);
    }

    /**
     * Operacion transaccional compuesta:
     *  1. Descuenta el stock del medicamento.
     *  2. Registra la baja en la tabla medicamentos_vencidos.
     *
     * Si se lanza una RuntimeException (incluida la bandera simularError),
     * Spring ejecuta ROLLBACK y revierte ambas operaciones.
     */
    @Transactional
    public MedicamentoVencido registrarBaja(BajaVencidoRequest request) {
        Integer cantidad = request.getCantidad();
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        Medicamento medicamento = medicamentoRepository.findById(request.getMedicamentoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Medicamento con id " + request.getMedicamentoId() + " no encontrado"));

        if (!medicamento.getFechaVencimiento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "El medicamento aun no esta vencido. Fecha de vencimiento: "
                            + medicamento.getFechaVencimiento());
        }

        if (medicamento.getStock() < cantidad) {
            throw new IllegalArgumentException(
                    "Stock insuficiente. Stock disponible: " + medicamento.getStock());
        }

        // Operacion 1: descontar stock del medicamento.
        medicamento.setStock(medicamento.getStock() - cantidad);
        medicamentoRepository.saveAndFlush(medicamento);

        // Operacion 2: registrar la baja del medicamento vencido.
        MedicamentoVencido vencido = new MedicamentoVencido();
        vencido.setMedicamento(medicamento);
        vencido.setCantidad(cantidad);
        vencido.setFechaBaja(LocalDateTime.now());
        vencido.setMotivo(request.getMotivo());
        vencido.setResponsable(request.getResponsable());
        vencido.setObservacion(request.getObservacion());

        MedicamentoVencido vencidoGuardado = medicamentoVencidoRepository.saveAndFlush(vencido);

        // Punto de control didactico para demostrar el ROLLBACK.
        if (Boolean.TRUE.equals(request.getSimularError())) {
            throw new RuntimeException("Error simulado: Spring debe ejecutar ROLLBACK");
        }

        return vencidoGuardado;
    }

    @Transactional
    public MedicamentoVencido actualizar(Long id, ActualizarVencidoRequest request) {
        MedicamentoVencido existente = buscarPorId(id);
        existente.setMotivo(request.getMotivo());
        existente.setResponsable(request.getResponsable());
        existente.setObservacion(request.getObservacion());
        return medicamentoVencidoRepository.save(existente);
    }

    /**
     * Anula una baja registrada y devuelve las unidades al stock.
     * Tambien es una operacion transaccional de dos tablas.
     */
    @Transactional
    public void anularBaja(Long id) {
        MedicamentoVencido vencido = buscarPorId(id);
        Medicamento medicamento = vencido.getMedicamento();
        medicamento.setStock(medicamento.getStock() + vencido.getCantidad());
        medicamentoRepository.saveAndFlush(medicamento);
        medicamentoVencidoRepository.delete(vencido);
        medicamentoVencidoRepository.flush();
    }
}
