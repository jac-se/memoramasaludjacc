package cisneros.memoramasaludjacc.model

import com.jacc.memoramasalud.model.CardPair
import kotlin.random.Random

const val MAHJONG_COLUMNAS = 5
const val MAHJONG_FILAS = 5

/** [nivel] 0 es el piso; 1 son las fichas de encima. */
data class Posicion(val fila: Int, val columna: Int, val nivel: Int)

data class Ficha(val posicion: Posicion, val emoji: String, val nombre: String)

/** Piso de 5×5 y un bloque de 3×3 encima: 34 fichas, 17 parejas. */
private val tablero: List<Posicion> = buildList {
    for (fila in 0 until MAHJONG_FILAS) for (columna in 0 until MAHJONG_COLUMNAS) add(Posicion(fila, columna, 0))
    for (fila in 1..3) for (columna in 1..3) add(Posicion(fila, columna, 1))
}

/** Libre: sin ficha encima y con el lado izquierdo o el derecho despejado. */
fun estaLibre(posicion: Posicion, ocupadas: Set<Posicion>): Boolean {
    val (fila, columna, nivel) = posicion
    if (Posicion(fila, columna, nivel + 1) in ocupadas) return false
    return Posicion(fila, columna - 1, nivel) !in ocupadas ||
        Posicion(fila, columna + 1, nivel) !in ocupadas
}

/**
 * Reparte las parejas en el mismo orden en que se podrían quitar, así siempre hay solución.
 * Como cada dibujo sale solo dos veces, ninguna jugada deja la partida trabada.
 */
fun crearMahjong(pares: List<CardPair>, semilla: Int): List<Ficha> {
    val azar = Random(semilla)
    val cartas = cartasUnicas(pares, azar)
    while (true) {
        val ocupadas = tablero.toMutableSet()
        val parejas = mutableListOf<Pair<Posicion, Posicion>>()
        while (ocupadas.isNotEmpty()) {
            val libres = ocupadas.filter { estaLibre(it, ocupadas) }
            if (libres.size < 2) break
            val (a, b) = libres.shuffled(azar).take(2)
            ocupadas -= a
            ocupadas -= b
            parejas += a to b
        }
        if (ocupadas.isNotEmpty()) continue

        return parejas.flatMapIndexed { i, (a, b) ->
            val carta = cartas[i]
            listOf(Ficha(a, carta.emoji, carta.nombre), Ficha(b, carta.emoji, carta.nombre))
        }
    }
}
