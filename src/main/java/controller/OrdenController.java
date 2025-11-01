package controller;

import com.enrutador.ordenes.dto.request.*;
import com.enrutador.ordenes.dto.response.*;
import com.enrutador.ordenes.service.OrdenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class OrdenController {

    private final OrdenService ordenService;

    @PostMapping
    public ResponseEntity<OrdenResponse> crearOrden(@Valid @RequestBody CrearOrdenRequest request) {
        log.info("POST /api/ordenes - Crear orden: {}", request.getTitulo());
        OrdenResponse response = ordenService.crearOrden(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrdenResponse>> listarOrdenes(
            @RequestParam(required = false) String estado) {
        log.info("GET /api/ordenes - Filtro: {}", estado);
        List<OrdenResponse> ordenes = ordenService.listarOrdenes(estado);
        return ResponseEntity.ok(ordenes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdenDetalleResponse> obtenerDetalle(@PathVariable Long id) {
        log.info("GET /api/ordenes/{} - Obtener detalle", id);
        OrdenDetalleResponse detalle = ordenService.obtenerDetalle(id);
        return ResponseEntity.ok(detalle);
    }

    @PostMapping("/{id}/asignaciones")
    public ResponseEntity<AsignacionResponse> asignarArea(
            @PathVariable Long id,
            @Valid @RequestBody AsignarAreaRequest request,
            @RequestHeader(value = "X-Actor", defaultValue = "SYSTEM") String actor) {
        log.info("POST /api/ordenes/{}/asignaciones - Asignar área {}", id, request.getAreaId());
        AsignacionResponse response = ordenService.asignarArea(id, request, actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PatchMapping("/{id}/areas/{areaId}")
    public ResponseEntity<AsignacionResponse> cambiarEstado(
            @PathVariable Long id,
            @PathVariable Long areaId,
            @Valid @RequestBody CambiarEstadoRequest request) {
        log.info("PATCH /api/ordenes/{}/areas/{} - Acción: {}", id, areaId, request.getAccion());
        AsignacionResponse response = ordenService.cambiarEstado(id, areaId, request);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{id}/historial")
    public ResponseEntity<List<HistorialResponse>> obtenerHistorial(@PathVariable Long id) {
        log.info("GET /api/ordenes/{}/historial", id);
        OrdenDetalleResponse detalle = ordenService.obtenerDetalle(id);
        return ResponseEntity.ok(detalle.getHistorial());
    }

    @GetMapping("/kpis")
    public ResponseEntity<KpisResponse> obtenerKpis() {
        log.info("GET /api/ordenes/kpis");
        KpisResponse kpis = ordenService.obtenerKpis();
        return ResponseEntity.ok(kpis);
    }
}
