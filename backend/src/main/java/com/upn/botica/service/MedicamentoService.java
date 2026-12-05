package com.upn.botica.service;

import com.upn.botica.exception.RecursoNoEncontradoException;
import com.upn.botica.model.Medicamento;
import com.upn.botica.repository.MedicamentoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;

    public MedicamentoService(MedicamentoRepository medicamentoRepository) {
        this.medicamentoRepository = medicamentoRepository;
    }

    public List<Medicamento> listar() {
        return medicamentoRepository.findAll(Sort.by("nombre").ascending());
    }

    public Page<Medicamento> listarPaginado(Pageable pageable) {
        return medicamentoRepository.findAll(pageable);
    }

    public Medicamento buscarPorId(Long id) {
        return medicamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Medicamento con id " + id + " no encontrado"));
    }

    public Page<Medicamento> buscarPorNombre(String nombre, Pageable pageable) {
        return medicamentoRepository.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    public Page<Medicamento> buscarAvanzado(String nombre,
                                            Double precioMin,
                                            Double precioMax,
                                            Integer stockMin,
                                            Pageable pageable) {
        return medicamentoRepository.buscarAvanzado(nombre, precioMin, precioMax, stockMin, pageable);
    }

    public Page<Medicamento> listarVencidos(String nombre, LocalDate fecha, Pageable pageable) {
        LocalDate fechaReferencia = fecha != null ? fecha : LocalDate.now();
        String filtroNombre = nombre != null ? nombre : "";
        return medicamentoRepository.buscarVencidos(fechaReferencia, filtroNombre, pageable);
    }

    public List<Medicamento> listarPorStockMenorQue(int cantidad) {
        return medicamentoRepository.buscarPorStockMenorQue(cantidad);
    }

    @Transactional
    public Medicamento guardar(Medicamento medicamento) {
        medicamento.setCodigo(normalizarCodigo(medicamento.getCodigo()));
        validarCodigoUnico(medicamento.getCodigo(), null);
        return medicamentoRepository.save(medicamento);
    }

    @Transactional
    public Medicamento actualizar(Long id, Medicamento datos) {
        Medicamento existente = buscarPorId(id);
        String codigoNormalizado = normalizarCodigo(datos.getCodigo());
        validarCodigoUnico(codigoNormalizado, id);

        existente.setCodigo(codigoNormalizado);
        existente.setNombre(datos.getNombre());
        existente.setLaboratorio(datos.getLaboratorio());
        existente.setTipo(datos.getTipo());
        existente.setPrecio(datos.getPrecio());
        existente.setStock(datos.getStock());
        existente.setFechaVencimiento(datos.getFechaVencimiento());

        return medicamentoRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!medicamentoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Medicamento con id " + id + " no encontrado");
        }
        medicamentoRepository.deleteById(id);
    }

    private String normalizarCodigo(String codigo) {
        return codigo == null ? null : codigo.trim().toUpperCase();
    }

    private void validarCodigoUnico(String codigo, Long id) {
        medicamentoRepository.findByCodigo(codigo).ifPresent(encontrado -> {
            if (id == null || !encontrado.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "Ya existe un medicamento con el codigo " + codigo);
            }
        });
    }
}
