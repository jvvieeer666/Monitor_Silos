package com.duoc.movimientos.repository;

import com.duoc.movimientos.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    boolean existsBySiloIdAndAtendidaFalse(Long siloId);

    List<Alerta> findByAtendida(boolean atendida);
}
