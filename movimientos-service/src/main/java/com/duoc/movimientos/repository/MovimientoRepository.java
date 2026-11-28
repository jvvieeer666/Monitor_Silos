package com.duoc.movimientos.repository;

import com.duoc.movimientos.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findBySiloIdOrderByIdDesc(Long siloId);

    List<Movimiento> findAllByOrderByIdDesc();
}
