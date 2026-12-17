package com.duoc.movimientos.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/** Comunicación entre microservicios: movimientos-service -> silos-service. */
@Component
public class SiloClient {

    private static final Logger log = LoggerFactory.getLogger(SiloClient.class);

    private final RestClient rest;

    public SiloClient(@Value("${silos.service.url}") String baseUrl) {
        this.rest = RestClient.builder().baseUrl(baseUrl).build();
    }

    /** Ajusta el nivel del silo. Si silos-service no responde, devuelve vacío y el movimiento igual se guarda. */
    public Optional<SiloInfo> ajustarNivel(Long siloId, double delta) {
        try {
            SiloInfo info = rest.patch()
                    .uri("/api/silos/{id}/nivel?delta={delta}", siloId, delta)
                    .retrieve()
                    .body(SiloInfo.class);
            return Optional.ofNullable(info);
        } catch (Exception e) {
            log.warn("No se pudo actualizar el silo {}: {}", siloId, e.getMessage());
            return Optional.empty();
        }
    }
}
