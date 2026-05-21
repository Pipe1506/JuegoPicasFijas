package PicasYFijas.Juego.repositorio;

import PicasYFijas.Juego.entidades.Intento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IntentoRepository extends JpaRepository<Intento, Long> {
}
