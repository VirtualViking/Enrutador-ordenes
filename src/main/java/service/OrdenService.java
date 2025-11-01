package service;

import com.dto.request.AsignarAreaRequest;
import com.ordenes.dto.request.CambiarEstadoRequest;
import com.ordenes.dto.request.CrearOrdenRequest;
import com.ordenes.dto.response.*;
import com.ordenes.exception.*;
import com.ordenes.model.*;
import com.ordenes.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.AreaRepository;
import repository.HistorialRepository;
import repository.OrdenAreaRepository;
import repository.OrdenRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para la gestión de órdenes.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final AreaRepository areaRepository;
    private final OrdenAreaRepository ordenAreaRepository;
    private final HistorialRepository historialRepository;

    /**
     * Crea una nueva orden.
     */
    public OrdenResponse crearOrden(CrearOrdenRequest request) {
        log.info("Creando nueva orden: {}", request.getTitulo());

        Orden orden = Orden.builder()
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .creador(request.getCreador())
                .estadoGlobal(EstadoGlobal.NUEVA)
                .build();

        orden = ordenRepository.save(orden);

        // Registrar en historial
        registrarHistorial(orden, "CREACION", "Orden creada", request.getCreador());

        log.info("Orden creada con ID: {}", orden.getId());
        return mapearAOrdenResponse(orden);
    }

    /**
     * Lista todas las órdenes, opcionalmente filtradas por estado.
     */
    @Transactional(readOnly = true)
    public List<OrdenResponse> listarOrdenes(String estadoFiltro) {
        log.info("Listando órdenes con filtro: {}", estadoFiltro);

        List<Orden> ordenes;
        if (estadoFiltro != null && !estadoFiltro.isEmpty()) {
            EstadoGlobal estado = EstadoGlobal.valueOf(estadoFiltro.toUpperCase());
            ordenes = ordenRepository.findByEstadoGlobal(estado);
        } else {
            ordenes = ordenRepository.findAllByOrderByCreadaEnDesc();
        }

        return ordenes.stream()
                .map(this::mapearAOrdenResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene el detalle completo de una orden.
     */
    @Transactional(readOnly = true)
    public OrdenDetalleResponse obtenerDetalle(Long ordenId) {
        log.info("Obteniendo detalle de orden: {}", ordenId);

        Orden orden = ordenRepository.findByIdWithAsignaciones(ordenId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", ordenId));

        List<AsignacionResponse> asignaciones = orden.getAsignaciones().stream()
                .map(this::mapearAAsignacionResponse)
                .collect(Collectors.toList());

        List<HistorialResponse> historial = historialRepository
                .findByOrdenIdOrderByTimestampDesc(ordenId).stream()
                .map(this::mapearAHistorialResponse)
                .collect(Collectors.toList());

        return OrdenDetalleResponse.builder()
                .id(orden.getId())
                .titulo(orden.getTitulo())
                .descripcion(orden.getDescripcion())
                .creador(orden.getCreador())
                .estadoGlobal(orden.getEstadoGlobal())
                .creadaEn(orden.getCreadaEn())
                .actualizadaEn(orden.getActualizadaEn())
                .asignaciones(asignaciones)
                .historial(historial)
                .build();
    }

    /**
     * Asigna un área a una orden.
     */
    public AsignacionResponse asignarArea(Long ordenId, AsignarAreaRequest request, String actor) {
        log.info("Asignando área {} a orden {}", request.getAreaId(), ordenId);

        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", ordenId));

        Area area = areaRepository.findById(request.getAreaId())
                .orElseThrow(() -> new ResourceNotFoundException("Area", request.getAreaId()));

        // Verificar que no exista asignación previa
        if (ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, request.getAreaId()).isPresent()) {
            throw new DuplicateAssignmentException(ordenId, request.getAreaId());
        }

        OrdenArea asignacion = OrdenArea.builder()
                .orden(orden)
                .area(area)
                .asignadaA(request.getAsignadaA() != null ? request.getAsignadaA() : area.getResponsable())
                .estadoParcial(EstadoParcial.ASIGNADA)
                .segAcumulados(0)
                .build();

        asignacion = ordenAreaRepository.save(asignacion);

        // Actualizar estado global
        recalcularEstadoGlobal(orden);

        // Registrar en historial
        String detalle = String.format("Área %s asignada a %s",
                area.getNombre(), asignacion.getAsignadaA());
        registrarHistorial(orden, "ASIGNACION_AREA", detalle, actor);

        log.info("Área asignada correctamente");
        return mapearAAsignacionResponse(asignacion);
    }

    /**
     * Cambia el estado parcial de una asignación.
     */
    public AsignacionResponse cambiarEstado(Long ordenId, Long areaId, CambiarEstadoRequest request) {
        log.info("Cambiando estado de área {} en orden {}: {}", areaId, ordenId, request.getAccion());

        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", ordenId));

        OrdenArea asignacion = ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, areaId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Asignación no encontrada para orden " + ordenId + " y área " + areaId));

        EstadoParcial estadoAnterior = asignacion.getEstadoParcial();

        // Aplicar la acción según el estado actual
        switch (request.getAccion().toUpperCase()) {
            case "INICIAR":
                validarTransicion(estadoAnterior, EstadoParcial.EN_PROGRESO);
                asignacion.setEstadoParcial(EstadoParcial.EN_PROGRESO);
                asignacion.setIniciadaEn(LocalDateTime.now());
                break;

            case "PAUSAR":
                validarTransicion(estadoAnterior, EstadoParcial.PENDIENTE);
                asignacion.setEstadoParcial(EstadoParcial.PENDIENTE);
                asignacion.setPausadaEn(LocalDateTime.now());
                break;

            case "COMPLETAR":
                validarTransicion(estadoAnterior, EstadoParcial.COMPLETADA);
                asignacion.setEstadoParcial(EstadoParcial.COMPLETADA);
                asignacion.setCompletadaEn(LocalDateTime.now());
                break;

            case "CERRAR_SIN_SOLUCION":
                asignacion.setEstadoParcial(EstadoParcial.CERRADA_SIN_SOLUCION);
                asignacion.setCompletadaEn(LocalDateTime.now());
                break;

            default:
                throw new BusinessException("Acción no válida: " + request.getAccion());
        }

        asignacion = ordenAreaRepository.save(asignacion);

        // Recalcular estado global
        recalcularEstadoGlobal(orden);

        // Registrar en historial
        String detalle = String.format("Estado cambiado de %s a %s en área %s",
                estadoAnterior, asignacion.getEstadoParcial(), asignacion.getArea().getNombre());
        if (request.getComentario() != null) {
            detalle += ". Comentario: " + request.getComentario();
        }
        registrarHistorial(orden, "CAMBIO_ESTADO", detalle, request.getActor());

        log.info("Estado cambiado correctamente");
        return mapearAAsignacionResponse(asignacion);
    }

    /**
     * Recalcula el estado global de una orden según los estados parciales.
     */
    public void recalcularEstadoGlobal(Orden orden) {
        List<OrdenArea> asignaciones = ordenAreaRepository.findByOrdenId(orden.getId());

        if (asignaciones.isEmpty()) {
            orden.setEstadoGlobal(EstadoGlobal.NUEVA);
            ordenRepository.save(orden);
            return;
        }

        boolean algunaEnProgreso = asignaciones.stream()
                .anyMatch(a -> a.getEstadoParcial() == EstadoParcial.EN_PROGRESO);

        boolean algunaVencida = asignaciones.stream()
                .anyMatch(a -> a.getEstadoParcial() == EstadoParcial.VENCIDA);

        boolean todasCompletadas = asignaciones.stream()
                .allMatch(a -> a.getEstadoParcial() == EstadoParcial.COMPLETADA);

        boolean algunaCerradaSinSolucion = asignaciones.stream()
                .anyMatch(a -> a.getEstadoParcial() == EstadoParcial.CERRADA_SIN_SOLUCION);

        boolean todasPendientes = asignaciones.stream()
                .allMatch(a -> a.getEstadoParcial() == EstadoParcial.PENDIENTE);

        EstadoGlobal nuevoEstado;

        if (todasCompletadas) {
            nuevoEstado = EstadoGlobal.COMPLETADA;
        } else if (algunaCerradaSinSolucion) {
            nuevoEstado = EstadoGlobal.CERRADA_SIN_SOLUCION;
        } else if (algunaVencida) {
            nuevoEstado = EstadoGlobal.VENCIDA;
        } else if (algunaEnProgreso) {
            nuevoEstado = EstadoGlobal.EN_PROGRESO;
        } else if (todasPendientes) {
            nuevoEstado = EstadoGlobal.PENDIENTE;
        } else {
            nuevoEstado = EstadoGlobal.ASIGNADA;
        }

        if (orden.getEstadoGlobal() != nuevoEstado) {
            log.info("Estado global cambia de {} a {}", orden.getEstadoGlobal(), nuevoEstado);
            orden.setEstadoGlobal(nuevoEstado);
            ordenRepository.save(orden);
        }
    }

    /**
     * Valida si la transición de estado es válida.
     */
    private void validarTransicion(EstadoParcial estadoActual, EstadoParcial estadoNuevo) {
        // ASIGNADA -> EN_PROGRESO
        // EN_PROGRESO -> PENDIENTE, COMPLETADA
        // PENDIENTE -> EN_PROGRESO, COMPLETADA

        if (estadoActual == EstadoParcial.COMPLETADA ||
                estadoActual == EstadoParcial.CERRADA_SIN_SOLUCION) {
            throw new InvalidStateException(
                    "No se puede cambiar el estado desde " + estadoActual);
        }

        if (estadoNuevo == EstadoParcial.EN_PROGRESO &&
                estadoActual != EstadoParcial.ASIGNADA &&
                estadoActual != EstadoParcial.PENDIENTE) {
            throw new InvalidStateException(
                    "Solo se puede iniciar desde ASIGNADA o PENDIENTE");
        }
    }

    /**
     * Registra un evento en el historial.
     */
    private void registrarHistorial(Orden orden, String evento, String detalle, String actor) {
        Historial h = Historial.builder()
                .orden(orden)
                .evento(evento)
                .detalle(detalle)
                .estadoGlobal(orden.getEstadoGlobal().toString())
                .actor(actor)
                .build();

        historialRepository.save(h);
    }

    // Métodos de mapeo
    private OrdenResponse mapearAOrdenResponse(Orden orden) {
        return OrdenResponse.builder()
                .id(orden.getId())
                .titulo(orden.getTitulo())
                .creador(orden.getCreador())
                .estadoGlobal(orden.getEstadoGlobal())
                .cantidadAreas(orden.getAsignaciones().size())
                .creadaEn(orden.getCreadaEn())
                .actualizadaEn(orden.getActualizadaEn())
                .build();
    }

    private AsignacionResponse mapearAAsignacionResponse(OrdenArea oa) {
        return AsignacionResponse.builder()
                .id(oa.getId())
                .areaId(oa.getArea().getId())
                .areaNombre(oa.getArea().getNombre())
                .areaResponsable(oa.getArea().getResponsable())
                .asignadaA(oa.getAsignadaA())
                .estadoParcial(oa.getEstadoParcial())
                .segAcumulados(oa.getSegAcumulados())
                .iniciadaEn(oa.getIniciadaEn())
                .pausadaEn(oa.getPausadaEn())
                .completadaEn(oa.getCompletadaEn())
                .build();
    }

    private HistorialResponse mapearAHistorialResponse(Historial h) {
        return HistorialResponse.builder()
                .id(h.getId())
                .evento(h.getEvento())
                .detalle(h.getDetalle())
                .estadoGlobal(h.getEstadoGlobal())
                .timestamp(h.getTimestamp())
                .actor(h.getActor())
                .build();
    }

    /**
     * Obtiene KPIs del dashboard.
     */
    @Transactional(readOnly = true)
    public KpisResponse obtenerKpis() {
        List<Orden> ordenes = ordenRepository.findAll();

        return KpisResponse.builder()
                .totalOrdenes((long) ordenes.size())
                .ordenesNuevas(contarPorEstado(ordenes, EstadoGlobal.NUEVA))
                .ordenesAsignadas(contarPorEstado(ordenes, EstadoGlobal.ASIGNADA))
                .ordenesEnProgreso(contarPorEstado(ordenes, EstadoGlobal.EN_PROGRESO))
                .ordenesPendientes(contarPorEstado(ordenes, EstadoGlobal.PENDIENTE))
                .ordenesCompletadas(contarPorEstado(ordenes, EstadoGlobal.COMPLETADA))
                .ordenesCerradasSinSolucion(contarPorEstado(ordenes, EstadoGlobal.CERRADA_SIN_SOLUCION))
                .ordenesVencidas(contarPorEstado(ordenes, EstadoGlobal.VENCIDA))
                .build();
    }

    private Long contarPorEstado(List<Orden> ordenes, EstadoGlobal estado) {
        return ordenes.stream()
                .filter(o -> o.getEstadoGlobal() == estado)
                .count();
    }
}
