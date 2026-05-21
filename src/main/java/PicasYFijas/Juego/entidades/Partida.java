package PicasYFijas.Juego.entidades;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "partidas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nombreJugador;

    @Column(nullable = false, length = 4)
    private String numeroSecreto;

    @Column(nullable = false)
    private int intentosMaximos = 20;

    @Column(nullable = false)
    private int intentosUsados = 0;

    @Column(nullable = false)
    private boolean terminada = false;

    @Column(nullable = false)
    private boolean ganada = false;

    @Column(nullable = false)
    private LocalDateTime fechaInicio = LocalDateTime.now();

    private LocalDateTime fechaFin;

    @OneToMany(mappedBy = "partida", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<Intento> intentos = new ArrayList<>();
}
