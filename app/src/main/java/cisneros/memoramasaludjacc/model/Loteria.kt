package cisneros.memoramasaludjacc.model

import com.jacc.memoramasalud.model.CardPair
import kotlin.random.Random

const val CARTAS_TABLA = 9
const val CARTAS_MAZO = 18

data class CartaLoteria(val emoji: String, val nombre: String, val consejo: String)

/** [mazo] es el orden en que se cantan las cartas; [tabla] son las 9 del jugador, todas dentro del mazo. */
data class PartidaLoteria(val mazo: List<CartaLoteria>, val tabla: List<CartaLoteria>)

fun crearPartida(pares: List<CardPair>, semilla: Int): PartidaLoteria {
    val azar = Random(semilla)
    val mazo = cartasUnicas(pares, azar).take(CARTAS_MAZO)
    return PartidaLoteria(mazo, mazo.shuffled(azar).take(CARTAS_TABLA))
}

/** Cartas en orden aleatorio, sin nombres ni dibujos repetidos para que no se confundan. */
fun cartasUnicas(pares: List<CardPair>, azar: Random): List<CartaLoteria> = pares
    .map { CartaLoteria(it.left.substringBefore(' '), it.left.substringAfter(' '), it.right) }
    .shuffled(azar)
    .distinctBy { it.nombre.lowercase() }
    .distinctBy { it.emoji }
