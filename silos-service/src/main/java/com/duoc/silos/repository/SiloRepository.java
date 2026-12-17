package com.duoc.silos.repository;

import com.duoc.silos.model.Silo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiloRepository extends JpaRepository<Silo, Long> {
    List<Silo> findByGranjaId(Long granjaId);

    void deleteByGranjaId(Long granjaId);
}
