package PicasYFijas.Juego.dto;

import PicasYFijas.Juego.entidades.Partida;
import PicasYFijas.Juego.servicio.ServicioJuego;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class Juego {

    @Autowired
    private ServicioJuego servicioJuego;

    // ── Página de inicio ──────────────────────────────────────────────
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("mejoresPuntajes", servicioJuego.obtenerMejoresPuntajes());
        return "inicio";
    }

    // ── Iniciar nueva partida ─────────────────────────────────────────
    @PostMapping("/nueva-partida")
    public String nuevaPartida(@RequestParam String nombreJugador,
                               RedirectAttributes redirectAttributes) {
        if (nombreJugador == null || nombreJugador.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Debes ingresar tu nombre para jugar.");
            return "redirect:/";
        }
        Partida partida = servicioJuego.iniciarPartida(nombreJugador.trim());
        return "redirect:/juego/" + partida.getId();
    }

    // ── Pantalla del juego ────────────────────────────────────────────
    @GetMapping("/juego/{id}")
    public String juego(@PathVariable Long id, Model model) {
        try {
            Partida partida = servicioJuego.obtenerPartida(id);
            model.addAttribute("partida", partida);
            return "juego";
        } catch (Exception e) {
            return "redirect:/";
        }
    }

    // ── Procesar intento ──────────────────────────────────────────────
    @PostMapping("/juego/{id}/intentar")
    public String intentar(@PathVariable Long id,
                           @RequestParam String numero,
                           RedirectAttributes redirectAttributes) {
        try {
            ServicioJuego.ResultadoIntento resultado = servicioJuego.procesarIntento(id, numero);
            if (resultado.gano()) {
                redirectAttributes.addFlashAttribute("mensaje", "¡GANASTE en " + resultado.intentosUsados() + " intentos! 🎉");
                redirectAttributes.addFlashAttribute("tipoMensaje", "exito");
            } else if (resultado.perdio()) {
                redirectAttributes.addFlashAttribute("mensaje",
                        "¡Se acabaron los intentos! El número era: " + resultado.numeroSecreto());
                redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorIntento",
                    "Número inválido: debe tener 4 dígitos todos diferentes.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorIntento", e.getMessage());
        }
        return "redirect:/juego/" + id;
    }

    // ── Historial / Ranking ───────────────────────────────────────────
    @GetMapping("/ranking")
    public String ranking(Model model) {
        model.addAttribute("mejoresPuntajes", servicioJuego.obtenerMejoresPuntajes());
        model.addAttribute("recientes", servicioJuego.obtenerPartidasRecientes());
        return "ranking";
    }
}
