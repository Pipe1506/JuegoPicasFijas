package PicasYFijas.Juego.servicio;

import PicasYFijas.Juego.entidades.Intento;
import PicasYFijas.Juego.entidades.Partida;
import PicasYFijas.Juego.repositorio.IntentoRepository;
import PicasYFijas.Juego.repositorio.PartidaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ServicioJuego {

    @Autowired
    private PartidaRepository partidaRepository;

    @Autowired
    private IntentoRepository intentoRepository;

    /**
     * Genera un número secreto de 4 dígitos todos diferentes
     */
    public String generarNumeroSecreto() {
        List<Integer> digitos = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9));
        Collections.shuffle(digitos);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            sb.append(digitos.get(i));
        }
        // Asegurar que no empiece en 0 para que sea siempre de 4 dígitos visibles
        if (sb.charAt(0) == '0') {
            // Intercambiar con el primer dígito no-cero
            for (int i = 1; i < 4; i++) {
                if (sb.charAt(i) != '0') {
                    char tmp = sb.charAt(0);
                    sb.setCharAt(0, sb.charAt(i));
                    sb.setCharAt(i, tmp);
                    break;
                }
            }
        }
        return sb.toString();
    }

    /**
     * Inicia una nueva partida para el jugador
     */
    @Transactional
    public Partida iniciarPartida(String nombreJugador) {
        Partida partida = new Partida();
        partida.setNombreJugador(nombreJugador);
        partida.setNumeroSecreto(generarNumeroSecreto());
        partida.setIntentosMaximos(10);
        partida.setFechaInicio(LocalDateTime.now());
        return partidaRepository.save(partida);
    }

    /**
     * Procesa un intento del jugador y retorna el resultado
     */
    @Transactional
    public ResultadoIntento procesarIntento(Long partidaId, String numeroIngresado) {
        Partida partida = partidaRepository.findById(partidaId)
                .orElseThrow(() -> new RuntimeException("Partida no encontrada"));

        if (partida.isTerminada()) {
            throw new RuntimeException("La partida ya terminó");
        }

        if (!esNumeroValido(numeroIngresado)) {
            throw new IllegalArgumentException("El número debe tener 4 dígitos todos diferentes");
        }

        int[] resultado = calcularPicasYFijas(partida.getNumeroSecreto(), numeroIngresado);
        int fijas = resultado[0];
        int picas = resultado[1];

        // Guardar el intento
        Intento intento = new Intento();
        intento.setPartida(partida);
        intento.setNumeroIngresado(numeroIngresado);
        intento.setFijas(fijas);
        intento.setPicas(picas);
        intento.setNumeroIntento(partida.getIntentosUsados() + 1);
        intentoRepository.save(intento);

        partida.setIntentosUsados(partida.getIntentosUsados() + 1);
        partida.getIntentos().add(intento);

        boolean gano = fijas == 4;
        boolean seSacaron = partida.getIntentosUsados() >= partida.getIntentosMaximos();

        if (gano || seSacaron) {
            partida.setTerminada(true);
            partida.setGanada(gano);
            partida.setFechaFin(LocalDateTime.now());
        }

        partidaRepository.save(partida);

        return new ResultadoIntento(fijas, picas, gano, seSacaron,
                partida.getIntentosUsados(), partida.getIntentosMaximos(),
                gano || seSacaron ? partida.getNumeroSecreto() : null);
    }

    /**
     * Calcula fijas y picas entre el número secreto y el ingresado
     * Fija: dígito correcto en posición correcta
     * Pica: dígito correcto en posición incorrecta
     */
    public int[] calcularPicasYFijas(String secreto, String intento) {
        int fijas = 0;
        int picas = 0;

        for (int i = 0; i < 4; i++) {
            if (secreto.charAt(i) == intento.charAt(i)) {
                fijas++;
            } else if (secreto.indexOf(intento.charAt(i)) >= 0) {
                picas++;
            }
        }

        return new int[]{fijas, picas};
    }

    /**
     * Valida que el número sea de 4 dígitos sin repetición
     */
    public boolean esNumeroValido(String numero) {
        if (numero == null || !numero.matches("\\d{4}")) return false;
        Set<Character> chars = new HashSet<>();
        for (char c : numero.toCharArray()) {
            if (!chars.add(c)) return false;
        }
        return true;
    }

    public Partida obtenerPartida(Long id) {
        return partidaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Partida no encontrada"));
    }

    public List<Partida> obtenerMejoresPuntajes() {
        return partidaRepository.findTop10ByGanadaTrueOrderByIntentosUsadosAscFechaFinAsc();
    }

    public List<Partida> obtenerPartidasRecientes() {
        return partidaRepository.findPartidasTerminadasRecientes();
    }

    // DTO interno para el resultado de un intento
    public record ResultadoIntento(
            int fijas,
            int picas,
            boolean gano,
            boolean perdio,
            int intentosUsados,
            int intentosMaximos,
            String numeroSecreto
    ) {}
}
