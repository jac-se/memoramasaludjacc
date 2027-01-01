package cisneros.memoramasaludjacc

import cisneros.memoramasaludjacc.data.ThemeRepository
import cisneros.memoramasaludjacc.model.LADO_SOPA
import cisneros.memoramasaludjacc.model.PALABRAS_SOPA
import cisneros.memoramasaludjacc.model.crearSopa
import org.junit.Assert.assertEquals
import org.junit.Test

class SopaLetrasTest {
    private val pares = ThemeRepository.levels.flatMap { it.pack.pairs }

    @Test
    fun todasLasPalabrasEstanEnLaCuadricula() {
        repeat(500) { semilla ->
            val sopa = crearSopa(pares, semilla)
            assertEquals(LADO_SOPA * LADO_SOPA, sopa.letras.size)
            assertEquals(PALABRAS_SOPA, sopa.palabras.size)
            sopa.palabras.forEach { palabra ->
                assertEquals(palabra.texto, palabra.celdas.map { sopa.letras[it] }.joinToString(""))
            }
        }
    }
}
