package cisneros.memoramasaludjacc.model

import kotlin.random.Random

/** Personajes propios de la colección. [id] se guarda en el teléfono: no cambiarlo. */
data class CartaAlbum(val id: String, val emoji: String, val nombre: String, val consejo: String)

val album = listOf(
    CartaAlbum("agua", "💧", "Capitana Agua", "Toma agua durante el día."),
    CartaAlbum("brocoli", "🥦", "Don Brócoli", "Incluye verduras en tus comidas."),
    CartaAlbum("manzana", "🍎", "Doña Manzana", "La fruta aporta fibra y vitaminas."),
    CartaAlbum("jabon", "🧼", "Súper Jabón", "Lava tus manos 20 segundos."),
    CartaAlbum("cepillo", "🪥", "Sargento Cepillo", "Cepilla tus dientes 3 veces al día."),
    CartaAlbum("hilo", "🧵", "Madame Hilo", "El hilo dental limpia entre los dientes."),
    CartaAlbum("sueno", "😴", "Conde Siesta", "Procura un horario fijo para dormir."),
    CartaAlbum("caminata", "🚶", "Maestro Paso", "Caminar mejora la circulación."),
    CartaAlbum("corazon", "❤️", "Reina Corazón", "Menos sal ayuda a controlar la presión."),
    CartaAlbum("sol", "🧴", "Guardián Solar", "Usa bloqueador y repítelo cada 2 horas."),
    CartaAlbum("ojos", "👀", "Vigía 20-20", "Cada 20 minutos, descansa la vista."),
    CartaAlbum("vacuna", "💉", "Escudo Vacuna", "Mantén tus vacunas al día."),
    CartaAlbum("aire", "🪟", "Señora Brisa", "Ventila los espacios cerrados."),
    CartaAlbum("calma", "🫁", "Sabio Suspiro", "Respira profundo para calmarte."),
    CartaAlbum("amigos", "🤝", "Los Compadres", "Convivir cuida tu ánimo."),
    CartaAlbum("memoria", "🧩", "Profe Acertijo", "Leer y resolver retos mantiene activa tu mente."),
    CartaAlbum("calcio", "🥛", "Caballero Calcio", "El calcio ayuda a tus huesos."),
    CartaAlbum("medico", "🩺", "Doctora Chequeo", "Acude a tus revisiones médicas."),
    CartaAlbum("casco", "⛑️", "Capitán Casco", "Protege tu cabeza al rodar."),
    CartaAlbum("mosquito", "🪣", "Cazador de Charcos", "Vacía el agua estancada."),
    CartaAlbum("reciclaje", "♻️", "Ecoamigo", "Separa tus residuos."),
    CartaAlbum("humo", "🚭", "Héroe Sin Humo", "No fumar protege tus pulmones."),
    CartaAlbum("emergencia", "📞", "Centinela", "Ante una emergencia, pide ayuda."),
    CartaAlbum("pastillas", "💊", "Don Puntual", "Toma tus medicinas como te indicaron.")
)

/** Una carta que todavía no se tiene, o null si la colección está completa. */
fun cartaNueva(obtenidas: Set<String>, azar: Random = Random.Default): CartaAlbum? =
    album.filterNot { it.id in obtenidas }.randomOrNull(azar)
