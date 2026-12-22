package pl.vincheck.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Bg = Color(0xFF0B1017)
private val Panel = Color(0xFF17212D)
private val Accent = Color(0xFFFF9F1C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VinCheckScreen() }
    }
}

@Composable
private fun VinCheckScreen() {
    var vin by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var report by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("VIN CHECK", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = Color.White)
            Text("DARMOWA WSTĘPNA WERYFIKACJA POJAZDU", color = Accent, style = MaterialTheme.typography.labelMedium)
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Numer VIN", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    OutlinedTextField(value = vin, onValueChange = { vin = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(17) }, label = { Text("Wpisz 17 znaków VIN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("${vin.length}/17 znaków", color = Color.LightGray)
                    Button(onClick = {
                        error = ""; report = ""
                        if (vin.length != 17 || vin.any { it in "IOQ" }) { error = "VIN musi mieć 17 znaków i nie może zawierać I, O ani Q." }
                        else {
                            busy = true
                            scope.launch {
                                try { report = withContext(Dispatchers.IO) { loadReport(vin) } }
                                catch (e: Exception) { error = "Nie udało się pobrać danych: ${e.message ?: "błąd sieci"}" }
                                finally { busy = false }
                            }
                        }
                    }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "SPRAWDZANIE…" else "SPRAWDŹ VIN") }
                    if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777))
                }
            }
            if (report.isNotBlank()) {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("RAPORT WSTĘPNY", color = Accent, fontWeight = FontWeight.Bold)
                        Text(report, color = Color.White)
                        Text("Uwaga: brak rekordu w bazie nie potwierdza bezwypadkowości ani braku kradzieży.", color = Color(0xFFFFC46B), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("DODATKOWE ŹRÓDŁA", color = Accent, fontWeight = FontWeight.Bold)
            SourceCard("Historia Pojazdu – Polska", "Wymaga VIN, numeru rejestracyjnego i daty pierwszej rejestracji.", "https://historiapojazdu.gov.pl/")
            SourceCard("CEPiK – dane publiczne", "Oficjalne informacje o pojazdach i rejestrach państwowych.", "https://www.gov.pl/web/cepik")
            SourceCard("NHTSA – akcje przywoławcze", "Dane amerykańskiego regulatora; zakres poza USA jest ograniczony.", "https://www.nhtsa.gov/recalls")
            Text("VIN CHECK 1.0.0 • Źródła danych są opisane przy wynikach. Nie wszystkie kraje udostępniają bezpłatną historię szkód.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SourceCard(title: String, description: String, url: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            Text(url, color = Accent, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun loadReport(vin: String): String {
    val endpoint = "https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValuesExtended/$vin?format=json"
    val conn = URL(endpoint).openConnection() as HttpURLConnection
    conn.connectTimeout = 15000; conn.readTimeout = 20000; conn.requestMethod = "GET"
    val body = conn.inputStream.bufferedReader().use { it.readText() }
    conn.disconnect()
    val rows = JSONObject(body).getJSONArray("Results")
    if (rows.length() == 0) return "Brak odpowiedzi dekodera NHTSA dla podanego VIN."
    val o = rows.getJSONObject(0)
    fun field(key: String) = o.optString(key).takeIf { it.isNotBlank() && it != "0" && it != "Not Applicable" } ?: "Brak danych"
    val fields = listOf(
        "Producent" to field("Manufacturer"), "Marka" to field("Make"),
        "Model" to field("Model"), "Rok modelowy" to field("ModelYear"),
        "Typ nadwozia" to field("BodyClass"), "Silnik" to field("DisplacementL"),
        "Paliwo" to field("FuelTypePrimary"), "Skrzynia" to field("TransmissionStyle"),
        "Napęd" to field("DriveType"), "Kraj produkcji" to field("PlantCountry"),
        "Fabryka" to field("PlantCompanyName"), "Wersja" to field("Trim")
    )
    return "Źródło: NHTSA vPIC\n\n" + fields.joinToString("\n") { "${it.first}: ${it.second}" }
}
