package PicasYFijas.Juego.entidades;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "intentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Intento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partida_id", nullable = false)
    private Partida partida;

    @Column(nullable = false, length = 4)
    private String numeroIngresado;

    @Column(nullable = false)
    private int fijas;

    @Column(nullable = false)
    private int picas;

    @Column(nullable = false)
    private int numeroIntento;
}
