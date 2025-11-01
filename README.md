# Enrutador-ordenes

# Enrutador de Órdenes Multiárea con Temporizador

Sistema de gestión de órdenes de trabajo con asignación multiárea, monitoreo de tiempos en segundos y temporizador automático con SLA.

- **Java 17+** (JDK)
- **Maven 3.8+**
- **Puerto 8080** disponible

## Instalación y Ejecución

### 1. Clonar el repositorio
```bash
git clone 
cd enrutador-ordenes
```

### 2. Configurar variables de entorno (opcional)
```bash
cp .env.example .env

### 3. Compilar el proyecto
```bash
mvn clean install
```

### 4. Ejecutar la aplicación
```bash
mvn spring-boot:run
```

### 5. Verificar funcionamiento
- API en: `http://localhost:8080`
- Console H2 (desarrollo): `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:ordenesdb`
  - User: `sa`
  - Password: **

## 🔧 Variables de Entorno


| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `SERVER_PORT` | Puerto del servidor | `8080` |
| `TIMER_INTERVAL_SECONDS` | Intervalo del tick (N_seg) | `15` |
| `SLA_SECONDS` | Segundos antes de timeout | `45` |
| `TIMEOUT_STATE` | Estado al exceder SLA | `VENCIDA` |

## Ejecutar Pruebas

```bash
mvn test
```

## Docker

```bash
docker-compose up --build
```

## Documentación API

### Endpoints principales

**Órdenes:**
- `POST /api/ordenes` - Crear orden
- `GET /api/ordenes` - Listar órdenes (filtros: ?estado=COMPLETADA)
- `GET /api/ordenes/{id}` - Detalle de orden

**Asignaciones:**
- `POST /api/ordenes/{id}/asignaciones` - Asignar áreas
- `PATCH /api/ordenes/{id}/areas/{areaId}` - Cambiar estado parcial

**Historial:**
- `GET /api/ordenes/{id}/historial` - Obtener historial de eventos

## 📖 Stack Tecnológico

- **Java 17**
- **Spring Boot 3.2**
- **Spring Data JPA**
- **H2 Database** (embebida)
- **Spring Scheduler** (temporizador)
- **Maven**
