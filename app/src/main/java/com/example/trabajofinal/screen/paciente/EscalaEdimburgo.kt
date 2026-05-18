package com.example.trabajofinal.screen.paciente

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.common.io.Files.append
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*


data class PreguntaEPDS(
    val id: Int,
    val texto: String,
    val puntuacion: Int = -1
)

class EdimburgoViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _preguntas = mutableStateOf(listOf(
        PreguntaEPDS(1, "He sido capaz de reírme y ver el lado bueno de las cosas. 0: Tanto como siempre, 1: No tanto ahora, 2: Mucho menos ahora, 3: No, no he podido"),
        PreguntaEPDS(2, "He disfrutado mirando al futuro con ilusión. 0: Tanto como siempre, 1: Menos de lo que solía hacer, 2: Mucho menos de lo que solía hacer, 3: No, casi nada"),
        PreguntaEPDS(3, "Me he culpado sin razón cuando las cosas han ido mal. 0: Sí, casi siempre, 1: Sí, algunas veces, 2: No muy a menudo, 3: No, nunca"),
        PreguntaEPDS(4, "Me he sentido ansiosa o preocupada sin razón. 0: No, nunca, 1: Casi nunca, 2: Sí, a veces, 3: Sí, muy a menudo"),
        PreguntaEPDS(5, "He tenido miedo o pánico sin una buena razón. 0: Sí, bastante, 1: Sí, a veces, 2: No, no mucho, 3: No, nunca"),
        PreguntaEPDS(6, "Me he sentido asustada o con pánico sin motivo. 0: Sí, casi siempre, 1: Sí, a veces, 2: No, la mayoría de las veces, 3: No, tan bien como siempre"),
        PreguntaEPDS(7, "Las cosas me han superado o abrumado. 0: Sí, casi siempre, 1: Sí, a veces, 2: No muy a menudo, 3: No, nunca"),
        PreguntaEPDS(8, "Me he sentido triste o con pena. 0: Sí, casi siempre, 1: Sí, bastante a menudo, 2: No muy a menudo, 3: No, nunca"),
        PreguntaEPDS(9, "¿He llorado? 0: Sí, casi siempre, 1: Sí, bastante a menudo, 2: Ocasionalmente, 3: No, nunca"),
        PreguntaEPDS(10, "He pensado en autolesionarme. 0: Sí, bastante a menudo, 1: A veces, 2: Casi nunca, 3: Nunca")
    ).sortedBy { it.id })
    val preguntas: List<PreguntaEPDS> get() = _preguntas.value

    var formularioEnviado by mutableStateOf(false)
        private set

    fun actualizarRespuesta(preguntaId: Int, nuevaPuntuacion: Int) {
        _preguntas.value = _preguntas.value.map {
            if (it.id == preguntaId) it.copy(puntuacion = nuevaPuntuacion) else it
        }
    }

    fun calcularPuntuacionTotal(): Int {
        return _preguntas.value.sumOf { pregunta ->
            // Si no se ha respondido, no suma puntos
            if (pregunta.puntuacion == -1) return@sumOf 0
            when (pregunta.id) {
                // En estas preguntas, 0 es la mejor respuesta. Se suma el valor directo.
                1, 2, 4 -> pregunta.puntuacion
                // En estas, el botón 0 es la respuesta de mayor riesgo. Se invierte (3-valor).
                else -> 3 - pregunta.puntuacion
            }
        }
    }

    fun enviarFormulario() {
        val total = calcularPuntuacionTotal()
        val email = auth.currentUser?.email ?: return

        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val currentTime = sdf.format(Date())

        val notaRiesgo = if (total >= 13) {
            "Riesgo Elevado: Síntomas compatibles con depresión postnatal."
        } else {
            "Bajo riesgo: No se observan síntomas significativos."
        }

        val fhirObservation = hashMapOf(
            "resourceType" to "Observation",
            "status" to "final",
            "code" to mapOf(
                "coding" to listOf(
                    mapOf(
                        "system" to "http://loinc.org",
                        "code" to "71354-5",
                        "display" to "Edinburgh Postnatal Depression Scale [EPDS]"
                    )
                )
            ),
            "subject" to mapOf("reference" to "Patient/$email"),
            "effectiveDateTime" to currentTime,
            "valueInteger" to total,
            "note" to listOf(mapOf("text" to notaRiesgo)),
            "component" to _preguntas.value.map { p ->
                mapOf(
                    "code" to mapOf("text" to "Pregunta ${p.id}"),
                    "valueInteger" to p.puntuacion
                )
            },

            "pacienteEmail" to email,
            "respuestasSimples" to _preguntas.value.map { it.puntuacion }
        )

        db.collection("ResultadosEdimburgo")
            .add(fhirObservation)
            .addOnSuccessListener {
                formularioEnviado = true
                Log.i("EPDS", "Recurso guardado correctamente")
            }
            .addOnFailureListener { e ->
                Log.e("EPDS", "Error al guardar ", e)
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscalaEdimburgoScreen(navController: NavHostController, authViewModel: AuthViewModel) {
    val viewModel: EdimburgoViewModel = viewModel()

    Scaffold(
        topBar = { BarraSupPac(autenticador = authViewModel, navegador = navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Escala de Edimburgo (FHIR Observation)",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = buildAnnotatedString {
                    append("La ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) { append("EPDS") }
                    append(" es un test de 10 preguntas diseñado para ayudar a identificar el riesgo de depresión postnatal.")
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Justify,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            viewModel.preguntas.forEach { pregunta ->
                PreguntaItem(
                    pregunta = pregunta,
                    onRespuestaSeleccionada = { nuevaPuntuacion ->
                        viewModel.actualizarRespuesta(pregunta.id, nuevaPuntuacion)
                    },
                    isEnabled = !viewModel.formularioEnviado
                )
            }

            Spacer(Modifier.height(24.dp))

            val totalScore = viewModel.calcularPuntuacionTotal()
            val todasRespondidas = viewModel.preguntas.all { it.puntuacion != -1 }

            Button(
                onClick = { viewModel.enviarFormulario() },
                enabled = !viewModel.formularioEnviado && todasRespondidas,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = if (viewModel.formularioEnviado) "Puntuación Enviada: $totalScore" else "Enviar Resultados")
            }

            if (viewModel.formularioEnviado) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (totalScore >= 13) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Su puntuación es: $totalScore",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (totalScore >= 13) {
                                "Riesgo Elevado: Le recomendamos encarecidamente que hable con su médico sobre estos resultados lo antes posible."
                            } else {
                                "Su resultado indica un bajo riesgo. Si tiene alguna preocupación, consulte a su médico."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PreguntaItem(
    pregunta: PreguntaEPDS,
    onRespuestaSeleccionada: (Int) -> Unit,
    isEnabled: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Text(
            text = "P${pregunta.id}: ${pregunta.texto}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            (0..3).forEach { puntuacion ->
                Button(
                    onClick = { onRespuestaSeleccionada(puntuacion) },
                    enabled = isEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pregunta.puntuacion == puntuacion) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = if (pregunta.puntuacion == puntuacion) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(puntuacion.toString())
                }
            }
        }
    }
}