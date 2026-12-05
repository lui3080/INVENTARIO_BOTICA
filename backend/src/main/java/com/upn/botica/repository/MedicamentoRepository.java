package com.upn.botica.repository;

import com.upn.botica.model.Medicamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

    Optional<Medicamento> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    Page<Medicamento> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    /**
     * Consulta JPQL multicriterio con parametros nombrados.
     * Se usan los atributos Java de la entidad, no los nombres fisicos de la tabla.
     */
    @Query("SELECT m FROM Medicamento m " +
            "WHERE LOWER(m.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) " +
            "AND m.precio >= :precioMin " +
            "AND m.precio <= :precioMax " +
            "AND m.stock >= :stockMin")
    Page<Medicamento> buscarAvanzado(
            @Param("nombre") String nombre,
            @Param("precioMin") Double precioMin,
            @Param("precioMax") Double precioMax,
            @Param("stockMin") Integer stockMin,
            Pageable pageable);

    /**
     * Lista los medicamentos cuya fecha de vencimiento ya paso.
     */
    @Query("SELECT m FROM Medicamento m " +
            "WHERE m.fechaVencimiento < :fecha " +
            "AND LOWER(m.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    Page<Medicamento> buscarVencidos(
            @Param("fecha") LocalDate fecha,
            @Param("nombre") String nombre,
            Pageable pageable);

    @Query("SELECT m FROM Medicamento m WHERE m.stock < :cantidad ORDER BY m.stock ASC")
    List<Medicamento> buscarPorStockMenorQue(@Param("cantidad") int cantidad);
}
