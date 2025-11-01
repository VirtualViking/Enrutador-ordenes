package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class AsignarMultiplesAreasRequest {

    @NotBlank(message = "Se debe proporcionar al menos un área")
    private java.util.List<AsignarAreaRequest> asignaciones;

    @NotBlank(message = "El actor es obligatorio")
    @Size(max = 100)
    private String actor;
}
