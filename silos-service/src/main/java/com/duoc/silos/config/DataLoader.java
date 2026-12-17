package com.duoc.silos.config;

import com.duoc.silos.model.Granja;
import com.duoc.silos.model.Silo;
import com.duoc.silos.repository.GranjaRepository;
import com.duoc.silos.repository.SiloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga los mismos datos de ejemplo que tenía la app (solo si la BD está vacía). */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final GranjaRepository granjaRepo;
    private final SiloRepository siloRepo;

    @Override
    public void run(String... args) {
        if (granjaRepo.count() > 0) {
            return;
        }
        Granja g1 = granjaRepo.save(new Granja(null, "Granja Melipilla", "Melipilla, RM", -33.69, -71.21));
        Granja g2 = granjaRepo.save(new Granja(null, "Granja San Antonio", "San Antonio, V Región", -33.59, -71.61));
        Granja g3 = granjaRepo.save(new Granja(null, "Granja Talca", "Talca, VII Región", -35.43, -71.66));

        siloRepo.save(silo(g1, "SILO-A1", 10000.0, 8500.0));
        siloRepo.save(silo(g1, "SILO-A2", 10000.0, 3200.0));
        siloRepo.save(silo(g1, "SILO-A3", 8000.0, 800.0));
        siloRepo.save(silo(g2, "SILO-B1", 12000.0, 11000.0));
        siloRepo.save(silo(g2, "SILO-B2", 12000.0, 1500.0));
        siloRepo.save(silo(g3, "SILO-C1", 9000.0, 7200.0));
    }

    private Silo silo(Granja g, String identificacion, double capacidad, double nivel) {
        return new Silo(null, g.getId(), identificacion, capacidad, nivel, null, null);
    }
}
