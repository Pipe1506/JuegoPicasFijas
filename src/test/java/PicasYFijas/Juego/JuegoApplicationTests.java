package PicasYFijas.Juego;

import PicasYFijas.Juego.servicio.ServicioJuego;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JuegoApplicationTests {

	@Autowired
	private ServicioJuego servicioJuego;

	@Test
	void contextLoads() {}

	@Test
	void testGenerarNumeroSecreto() {
		String numero = servicioJuego.generarNumeroSecreto();
		assertEquals(4, numero.length());
		// Todos los dígitos deben ser diferentes
		long distintos = numero.chars().distinct().count();
		assertEquals(4, distintos);
	}

	@Test
	void testCalcularPicasYFijas_TodosFijos() {
		int[] resultado = servicioJuego.calcularPicasYFijas("1234", "1234");
		assertEquals(4, resultado[0]); // fijas
		assertEquals(0, resultado[1]); // picas
	}

	@Test
	void testCalcularPicasYFijas_MixtoCorrect() {
		// secreto=1234, intento=1357 → fija=1(el 1), pica=1(el 3)
		int[] resultado = servicioJuego.calcularPicasYFijas("1234", "1357");
		assertEquals(1, resultado[0]); // fijas
		assertEquals(1, resultado[1]); // picas
	}

	@Test
	void testCalcularPicasYFijas_Ninguno() {
		int[] resultado = servicioJuego.calcularPicasYFijas("1234", "5678");
		assertEquals(0, resultado[0]);
		assertEquals(0, resultado[1]);
	}

	@Test
	void testNumeroValido() {
		assertTrue(servicioJuego.esNumeroValido("1234"));
		assertFalse(servicioJuego.esNumeroValido("1123")); // dígito repetido
		assertFalse(servicioJuego.esNumeroValido("123"));  // solo 3 dígitos
		assertFalse(servicioJuego.esNumeroValido("abcd")); // letras
	}
}
