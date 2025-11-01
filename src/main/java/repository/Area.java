package repository;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad que representa un área de trabajo que puede recibir asignaciones.
 */
@Entity
@Table(name = "areas", indexes = {
        @Index(name = "idx_area_nombre", columnList = "nombre", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String responsable;

    @Column(length = 100)
    private String email;

    @Column(length = 20)
    private String telefono;
}
