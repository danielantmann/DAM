package org.example.practicaexamen.data.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "canciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String banda;

    private Integer anio;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "genero_id", nullable = false)
    private GeneroEntity genero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UserEntity propietario;
}