package com.duoc.movimientos.service;

import com.duoc.movimientos.client.SiloClient;
import com.duoc.movimientos.client.SiloInfo;
import com.duoc.movimientos.model.Alerta;
import com.duoc.movimientos.model.EstadoSilo;
import com.duoc.movimientos.model.Movimiento;
import com.duoc.movimientos.model.TipoMovimiento;
import com.duoc.movimientos.repository.AlertaRepository;
import com.duoc.movimientos.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MovimientoRepository movimientoRepo;
    private final AlertaRepository alertaRepo;
    private final SiloClient siloClient;

    public Movimiento registrar(Movimiento m) {
        m.setId(null);
        if (m.getFecha() == null || m.getFecha().isBlank()) {
            m.setFecha(LocalDateTime.now().format(FMT));
        }
        Movimiento guardado = movimientoRepo.save(m);

        double delta = m.getTipo() == TipoMovimiento.CARGA ? m.getCantidadKg() : -m.getCantidadKg();
        siloClient.ajustarNivel(m.getSiloId(), delta).ifPresent(this::generarAlertaSiCorresponde);
        return guardado;
    }

    private void generarAlertaSiCorresponde(SiloInfo silo) {
        if ("NORMAL".equals(silo.estado())) {
            return;
        }
        if (alertaRepo.existsBySiloIdAndAtendidaFalse(silo.id())) {
            return;
        }
        EstadoSilo nivel = EstadoSilo.valueOf(silo.estado());
        double pct = silo.capacidadTotalKg() > 0 ? silo.nivelActualKg() / silo.capacidadTotalKg() * 100 : 0;
        String texto = nivel == EstadoSilo.CRITICO ? "en nivel crítico" : "en nivel de advertencia";
        String mensaje = String.format(Locale.ROOT, "%s %s (%.1f%%)", silo.identificacion(), texto, pct);
        alertaRepo.save(new Alerta(null, silo.id(), mensaje, nivel, LocalDateTime.now().format(FMT), false));
    }
}
