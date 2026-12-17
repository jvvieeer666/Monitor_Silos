package com.duoc.movimientos.config;

import com.duoc.movimientos.model.Alerta;
import com.duoc.movimientos.model.EstadoSilo;
import com.duoc.movimientos.model.Movimiento;
import com.duoc.movimientos.model.TipoMovimiento;
import com.duoc.movimientos.repository.AlertaRepository;
import com.duoc.movimientos.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Datos de ejemplo (solo si las tablas están vacías). */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final MovimientoRepository movimientoRepo;
    private final AlertaRepository alertaRepo;

    @Override
    public void run(String... args) {
        if (movimientoRepo.count() == 0) {
            movimientoRepo.save(new Movimiento(null, 1L, TipoMovimiento.CARGA, 5000.0, "2026-09-24 08:00", "Juan Pérez"));
            movimientoRepo.save(new Movimiento(null, 1L, TipoMovimiento.CONSUMO, 500.0, "2026-09-25 12:00", "Sistema"));
            movimientoRepo.save(new Movimiento(null, 3L, TipoMovimiento.CONSUMO, 800.0, "2026-09-25 18:00", "Sistema"));
            movimientoRepo.save(new Movimiento(null, 5L, TipoMovimiento.DESCARGA, 3000.0, "2026-09-23 10:00", "María González"));
        }
        if (alertaRepo.count() == 0) {
            alertaRepo.save(new Alerta(null, 3L, "SILO-A3 en nivel crítico (10%)", EstadoSilo.CRITICO, "2026-09-25 20:30", false));
            alertaRepo.save(new Alerta(null, 5L, "SILO-B2 en nivel crítico (12.5%)", EstadoSilo.CRITICO, "2026-09-25 19:45", false));
            alertaRepo.save(new Alerta(null, 2L, "SILO-A2 en nivel de advertencia (32%)", EstadoSilo.ADVERTENCIA, "2026-09-25 20:30", false));
        }
    }
}
