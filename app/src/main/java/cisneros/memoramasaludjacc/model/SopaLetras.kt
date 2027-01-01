package cisneros.memoramasaludjacc.model

import com.jacc.memoramasalud.model.CardPair
import kotlin.random.Random

const val LADO_SOPA = 8
const val PALABRAS_SOPA = 5

private const val LETRAS = "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ"

/** [celdas] son las posiciones (fila * lado + columna) que ocupa la palabra, en orden. */
data class PalabraOculta(val texto: String, val celdas: List<Int>)

data class Sopa(val letras: List<Char>, val palabras: List<PalabraOculta>)

private fun sinAcentos(texto: String) = texto.uppercase()
    .replace('Á', 'A').replace('É', 'E').replace('Í', 'I')
    .replace('Ó', 'O').replace('Ú', 'U').replace('Ü', 'U')

/** Palabras sueltas de las cartas que caben en la cuadrícula. */
fun palabrasPosibles(pares: List<CardPair>): List<String> = pares
    .map { sinAcentos(it.left.substringAfter(' ').trim()) }
    .filter { palabra -> palabra.length in 4..LADO_SOPA && palabra.all { it in LETRAS } }
    .distinct()

/** Solo de izquierda a derecha y de arriba abajo, para que sea cómodo de leer. */
fun crearSopa(pares: List<CardPair>, semilla: Int): Sopa {
    val azar = Random(semilla)
    val letras = arrayOfNulls<Char>(LADO_SOPA * LADO_SOPA)
    val palabras = mutableListOf<PalabraOculta>()

    for (texto in palabrasPosibles(pares).shuffled(azar)) {
        if (palabras.size == PALABRAS_SOPA) break
        // una palabra dentro de otra se podría marcar en dos lugares
        if (palabras.any { texto in it.texto || it.texto in texto }) continue

        val lugares = buildList {
            for (fila in 0 until LADO_SOPA) for (columna in 0 until LADO_SOPA) {
                if (columna + texto.length <= LADO_SOPA) {
                    add(List(texto.length) { fila * LADO_SOPA + columna + it })
                }
                if (fila + texto.length <= LADO_SOPA) {
                    add(List(texto.length) { (fila + it) * LADO_SOPA + columna })
                }
            }
        }.filter { celdas ->
            celdas.indices.all { letras[celdas[it]] == null || letras[celdas[it]] == texto[it] }
        }

        if (lugares.isEmpty()) continue
        val celdas = lugares.random(azar)
        celdas.forEachIndexed { i, celda -> letras[celda] = texto[i] }
        palabras += PalabraOculta(texto, celdas)
    }

    return Sopa(letras.map { it ?: LETRAS.random(azar) }, palabras)
}
