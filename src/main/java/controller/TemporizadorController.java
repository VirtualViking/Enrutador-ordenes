package controller;

import com.enrutador.ordenes.scheduler.TemporizadorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/temporizador")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TemporizadorController {

    private final TemporizadorService temporizadorService;

    @PostMapping("/tick")
    public ResponseEntity<Map<String, Object>> ejecutarTick() {
        log.info("POST /api/temporizador/tick - Ejecutar tick manual");

        temporizadorService.ejecutarTickManual();

        return ResponseEntity.ok(Map.of(
                "mensaje", "Tick ejecutado correctamente",
                "timestamp", java.time.LocalDateTime.now()
        ));
    }

    @GetMapping("/stats")
    public ResponseEntity<TemporizadorService.TemporizadorStats> obtenerStats() {
        log.info("GET /api/temporizador/stats");

        TemporizadorService.TemporizadorStats stats = temporizadorService.obtenerStats();

        return ResponseEntity.ok(stats);
    }
}
