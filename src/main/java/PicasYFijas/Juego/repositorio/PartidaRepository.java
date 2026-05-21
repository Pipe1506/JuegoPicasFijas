package PicasYFijas.Juego.repositorio;

import PicasYFijas.Juego.entidades.Partida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PartidaRepository extends JpaRepository<Partida, Long> {

    List<Partida> findTop10ByGanadaTrueOrderByIntentosUsadosAscFechaFinAsc();

    @Query("SELECT p FROM Partida p WHERE p.terminada = true ORDER BY p.fechaFin DESC")
    List<Partida> findPartidasTerminadasRecientes();
}
