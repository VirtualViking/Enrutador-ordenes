package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class AsignarAreaRequest {

    @NotBlank(message = "El ID del área es obligatorio")
    private Long areaId;

    @Size(max = 100, message = "El nombre de la persona asignada no puede exceder 100 caracteres")
    private String asignadaA;
}
