package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class CambiarEstadoRequest {

    @NotBlank(message = "La acción es obligatoria")
    private String accion; // INICIAR, PAUSAR, COMPLETAR, CERRAR_SIN_SOLUCION

    @NotBlank(message = "El actor es obligatorio")
    @Size(max = 100, message = "El actor no puede exceder 100 caracteres")
    private String actor;

    @Size(max = 500, message = "El comentario no puede exceder 500 caracteres")
    private String comentario;
}
