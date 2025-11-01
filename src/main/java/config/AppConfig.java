package config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de parámetros de la aplicación.
 * Lee los valores desde application.yml bajo el prefijo "app".
 */
@Configuration
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppConfig {

    private Timer timer = new Timer();
    private Sla sla = new Sla();
    private Seed seed = new Seed();

    @Getter
    @Setter
    public static class Timer {
        /**
         * Intervalo en segundos para ejecutar el tick del temporizador.
         * Valor por defecto: 15 segundos
         */
        private int intervalSeconds = 15;

        /**
         * Habilitar o deshabilitar el temporizador.
         * Valor por defecto: true
         */
        private boolean enabled = true;
    }

    @Getter
    @Setter
    public static class Sla {
        /**
         * Segundos límite antes de marcar una asignación como vencida.
         * Valor por defecto: 45 segundos
         */
        private int seconds = 45;

        /**
         * Estado al que cambia una asignación cuando excede el SLA.
         * Valores válidos: PENDIENTE, VENCIDA
         * Valor por defecto: VENCIDA
         */
        private String timeoutState = "VENCIDA";
    }

    @Getter
    @Setter
    public static class Seed {
        /**
         * Cargar datos semilla al iniciar.
         */
        private boolean loadData = true;
    }

    /**
     * Obtiene el intervalo del timer en milisegundos para uso en @Scheduled.
     */
    public long getTimerIntervalMillis() {
        return timer.intervalSeconds * 1000L;
    }
}