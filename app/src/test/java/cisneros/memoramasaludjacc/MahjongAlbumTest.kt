package cisneros.memoramasaludjacc

import cisneros.memoramasaludjacc.data.ThemeRepository
import cisneros.memoramasaludjacc.model.album
import cisneros.memoramasaludjacc.model.cartaNueva
import cisneros.memoramasaludjacc.model.crearMahjong
import cisneros.memoramasaludjacc.model.estaLibre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MahjongAlbumTest {
    private val pares = ThemeRepository.levels.flatMap { it.pack.pairs }

    @Test
    fun jugandoCualquierParejaLibreSiempreSeLimpiaElTablero() {
        repeat(300) { semilla ->
            var fichas = crearMahjong(pares, semilla)
            assertEquals(34, fichas.size)
            assertTrue(fichas.groupBy { it.emoji }.values.all { it.size == 2 })
            val azar = Random(semilla)
            while (fichas.isNotEmpty()) {
                val ocupadas = fichas.map { it.posicion }.toSet()
                val jugada = fichas.filter { estaLibre(it.posicion, ocupadas) }
                    .groupBy { it.emoji }.values.filter { it.size == 2 }
                    .randomOrNull(azar)
                assertNotNull("sin jugadas con semilla $semilla", jugada)
                fichas = fichas - jugada!!.toSet()
            }
        }
    }

    @Test
    fun elAlbumEntregaCadaCartaUnaSolaVez() {
        val obtenidas = mutableSetOf<String>()
        repeat(album.size) { assertTrue(obtenidas.add(cartaNueva(obtenidas)!!.id)) }
        assertNull(cartaNueva(obtenidas))
    }
}
