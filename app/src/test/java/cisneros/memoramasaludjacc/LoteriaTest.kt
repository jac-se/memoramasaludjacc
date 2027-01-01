package cisneros.memoramasaludjacc

import cisneros.memoramasaludjacc.data.ThemeRepository
import cisneros.memoramasaludjacc.model.CARTAS_MAZO
import cisneros.memoramasaludjacc.model.CARTAS_TABLA
import cisneros.memoramasaludjacc.model.crearPartida
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoteriaTest {
    private val pares = ThemeRepository.levels.flatMap { it.pack.pairs }

    @Test
    fun todaPartidaSePuedeGanarYNoRepiteCartas() {
        repeat(500) { semilla ->
            val partida = crearPartida(pares, semilla)
            assertEquals(CARTAS_MAZO, partida.mazo.size)
            assertEquals(CARTAS_TABLA, partida.tabla.size)
            assertTrue(partida.mazo.containsAll(partida.tabla))
            assertEquals(CARTAS_MAZO, partida.mazo.map { it.emoji }.toSet().size)
            assertEquals(CARTAS_MAZO, partida.mazo.map { it.nombre.lowercase() }.toSet().size)
        }
    }
}
