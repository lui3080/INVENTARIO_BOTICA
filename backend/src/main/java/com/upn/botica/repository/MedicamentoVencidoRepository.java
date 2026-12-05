package com.upn.botica.repository;

import com.upn.botica.model.MedicamentoVencido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface MedicamentoVencidoRepository extends JpaRepository<MedicamentoVencido, Long> {

    Page<MedicamentoVencido> findByMedicamentoNombreContainingIgnoreCase(String nombre, Pageable pageable);

    /**
     * Reporte JPQL de bajas por rango de fechas y nombre de medicamento.
     */
    @Query("SELECT v FROM MedicamentoVencido v " +
            "WHERE v.fechaBaja BETWEEN :fechaInicio AND :fechaFin " +
            "AND LOWER(v.medicamento.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    Page<MedicamentoVencido> buscarPorRango(
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin,
            @Param("nombre") String nombre,
            Pageable pageable);
}
