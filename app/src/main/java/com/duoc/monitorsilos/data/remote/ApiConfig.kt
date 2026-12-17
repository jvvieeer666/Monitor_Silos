package com.duoc.monitorsilos.data.remote

/**
 * URLs base de las APIs.
 *
 * - Emulador de Android Studio: 10.0.2.2 apunta al localhost del PC.
 * - Celular físico: cambia 10.0.2.2 por la IP de tu PC en la red WiFi (ej: 192.168.1.50).
 */
object ApiConfig {
    const val SILOS_BASE_URL = "http://192.168.18.32:9098/"
    const val MOVIMIENTOS_BASE_URL = "http://192.168.18.32:9097/"

    // API externa (Open-Meteo, gratuita y sin API key)
    const val CLIMA_BASE_URL = "https://api.open-meteo.com/"
}
