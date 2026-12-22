package pl.vincheck.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

private val Bg = Color(0xFF0B1119)
private val Panel = Color(0xFF172331)
private val Accent = Color(0xFFFFA21A)
private val Muted = Color(0xFFB8C2CE)
private val Green = Color(0xFF75D6A0)
private val Amber = Color(0xFFFFC46B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VinCheckScreen(
                openUrl = { url -> startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            )
        }
    }
}

private data class VehicleData(
    val make: String,
    val model: String,
    val year: String,
    val manufacturer: String,
    val body: String,
    val engine: String,
    val fuel: String,
    val transmission: String,
    val drive: String,
    val country: String,
    val trim: String,
    val recalls: List<String>,
    val recallNote: String
)

@Composable
private fun VinCheckScreen(openUrl: (String) -> Unit) {
    var vin by remember { mutableStateOf("") }
    var registration by remember { mutableStateOf("") }
    var firstRegistration by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf<VehicleData?>(null) }
    var checkedVin by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, background = Bg, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(color = Bg) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("VIN CHECK", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = Color.White)
                    Text("BEZPŁATNA WERYFIKACJA POJAZDU", color = Accent, fontWeight = FontWeight.Bold)
                    Text("Wiele źródeł • jawne pochodzenie danych • bez płatnych API", color = Muted, style = MaterialTheme.typography.bodySmall)
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("DANE POJAZDU", color = Accent, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = vin,
                            onValueChange = { vin = it.uppercase().filter(Char::isLetterOrDigit).take(17) },
                            label = { Text("Numer VIN (17 znaków)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("${vin.length}/17", color = Muted)
                        OutlinedTextField(
                            value = registration,
                            onValueChange = { registration = it.uppercase().take(12) },
                            label = { Text("Numer rejestracyjny (Polska)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = firstRegistration,
                            onValueChange = { firstRegistration = it.take(10) },
                            label = { Text("Data pierwszej rejestracji (DD.MM.RRRR)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Numer rejestracyjny i data pierwszej rejestracji są potrzebne do bezpłatnej usługi Historia Pojazdu.",
                            color = Muted, style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = {
                                error = ""
                                vehicle = null
                                if (vin.length != 17 || vin.any { it in "IOQ" }) {
                                    error = "VIN musi mieć 17 znaków i nie może zawierać I, O ani Q."
                                } else {
                                    busy = true
                                    checkedVin = vin
                                    scope.launch {
                                        try {
                                            vehicle = withContext(Dispatchers.IO) { loadVehicle(vin) }
                                        } catch (e: Exception) {
                                            error = "Nie udało się pobrać danych dekodera: ${e.message ?: "błąd sieci"}"
                                        } finally {
                                            busy = false
                                        }
                                    }
                                }
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(if (busy) "SPRAWDZANIE…" else "DEKODUJ VIN", fontWeight = FontWeight.Bold)
                        }
                        if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777))
                    }
                }

                vehicle?.let { data ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("DANE ZDEKODOWANE", color = Accent, fontWeight = FontWeight.Bold)
                            Text("${data.make} ${data.model}".trim().ifBlank { "Nie ustalono modelu" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("VIN: $checkedVin", color = Muted, style = MaterialTheme.typography.bodySmall)
                            Divider(color = Color(0xFF344354))
                            DataLine("Producent", data.manufacturer)
                            DataLine("Marka", data.make)
                            DataLine("Model", data.model)
                            DataLine("Rok modelowy", data.year)
                            DataLine("Nadwozie", data.body)
                            DataLine("Silnik", data.engine)
                            DataLine("Paliwo", data.fuel)
                            DataLine("Skrzynia", data.transmission)
                            DataLine("Napęd", data.drive)
                            DataLine("Kraj produkcji", data.country)
                            DataLine("Wersja", data.trim)
                            Text("Źródło: NHTSA vPIC. Dla europejskich VIN-ów zakres dekodowania może być ograniczony.", color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("AKCJE PRZYW OŁAWCZE", color = Accent, fontWeight = FontWeight.Bold)
                            if (data.recalls.isEmpty()) {
                                Text(data.recallNote, color = Muted)
                            } else {
                                Text("Znalezione wpisy: ${data.recalls.size}", color = Green, fontWeight = FontWeight.Bold)
                                data.recalls.forEachIndexed { index, item ->
                                    Text("${index + 1}. $item", color = Color.White)
                                }
                            }
                            Text("Źródło NHTSA dotyczy przede wszystkim rynku USA. Brak wpisu nie potwierdza braku akcji serwisowych w Europie.", color = Amber, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("HISTORIA POJAZDU – POLSKA", color = Accent, fontWeight = FontWeight.Bold)
                        Text("Oficjalna, bezpłatna usługa państwowa. Może pokazać przebiegi z badań, historię badań, status kradzieży, większe uszkodzenia oraz dostępne ryzyka zagraniczne.", color = Color.White)
                        Text("Wpisz VIN, numer rejestracyjny i datę pierwszej rejestracji. Dla części danych zagranicznych wymagany jest Profil Zaufany.", color = Muted, style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = { openUrl("https://historiapojazdu.gov.pl/") },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("OTWÓRZ HISTORIĘ POJAZDU") }
                        Text("Aplikacja nie pobiera ani nie przechwytuje danych z tej usługi automatycznie. Wyniki sprawdzisz bezpośrednio na stronie państwowej.", color = Amber, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("CO JESZCZE WARTO SPRAWDZIĆ", color = Accent, fontWeight = FontWeight.Bold)
                        SourceButton("NHTSA – akcje przywoławcze", "https://www.nhtsa.gov/recalls", openUrl)
                        SourceButton("NHTSA – zgłoszenia usterek", "https://www.nhtsa.gov/vehicle/complaints", openUrl)
                        SourceButton("CEPiK – otwarte dane i dokumentacja API", "https://api.cepik.gov.pl/doc", openUrl)
                    }
                }

                Text(
                    "WAŻNE: brak danych w którymkolwiek źródle nie oznacza, że pojazd jest bezwypadkowy, niekradziony lub ma oryginalny przebieg. VIN CHECK nie ma dostępu do zamkniętych baz ubezpieczycieli ani komercyjnych baz carVertical, autoDNA czy CARFAX.",
                    color = Amber, style = MaterialTheme.typography.bodySmall
                )
                Text("VIN CHECK • darmowa wersja • źródła i ograniczenia jawne", color = Muted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun DataLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Text(label, color = Muted, modifier = Modifier.weight(1f))
        Text(value.ifBlank { "Brak danych" }, color = Color.White, modifier = Modifier.weight(1.2f))
    }
}

@Composable
private fun SourceButton(title: String, url: String, openUrl: (String) -> Unit) {
    OutlinedButton(onClick = { openUrl(url) }, modifier = Modifier.fillMaxWidth()) {
        Text(title)
    }
}

private fun loadVehicle(vin: String): VehicleData {
    val endpoint = "https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValuesExtended/$vin?format=json"
    val root = getJson(endpoint)
    val rows = root.optJSONArray("Results")
        ?: throw IllegalStateException("Brak wyników dekodowania")
    if (rows.length() == 0) throw IllegalStateException("Dekoder nie zwrócił danych")
    val o = rows.getJSONObject(0)
    fun field(key: String): String {
        val value = o.optString(key, "").trim()
        return if (value.isBlank() || value == "0" || value == "Not Applicable" || value == "null") "" else value
    }

    val make = field("Make")
    val model = field("Model")
    val year = field("ModelYear")
    val recallResult = if (make.isNotBlank() && model.isNotBlank() && year.isNotBlank()) {
        loadRecalls(make, model, year)
    } else {
        emptyList<String>() to "Nie pobrano akcji przywoławczych: dekoder nie zwrócił marki, modelu i roku."
    }

    return VehicleData(
        make = make, model = model, year = year,
        manufacturer = field("Manufacturer"), body = field("BodyClass"),
        engine = listOf(field("DisplacementL").takeIf { it.isNotBlank() }?.let { "${it} l" }, field("EngineCylinders").takeIf { it.isNotBlank() }?.let { "${it} cyl." }, field("EngineModel")).filterNotNull().joinToString(" ").ifBlank { "" },
        fuel = field("FuelTypePrimary"), transmission = field("TransmissionStyle"),
        drive = field("DriveType"), country = field("PlantCountry"), trim = field("Trim"),
        recalls = recallResult.first, recallNote = recallResult.second
    )
}

private fun loadRecalls(make: String, model: String, year: String): Pair<List<String>, String> {
    return try {
        val url = "https://api.nhtsa.gov/ recalls/recallsByVehicle?make=${enc(make)}&model=${enc(model)}&modelYear=${enc(year)}".replace(" ", "")
        val json = getJson(url)
        val results = json.optJSONArray("results")
        if (results == null || results.length() == 0) {
            emptyList<String>() to "NHTSA nie zwróciła akcji dla tego modelu i rocznika."
        } else {
            val items = (0 until minOf(results.length(), 12)).map { i ->
                val item = results.getJSONObject(i)
                val component = item.optString(" Component", item.optString("Component", "Element"))
                val summary = item.optString(" Summary", item.optString("Summary", "Brak opisu"))
                val campaign = item.optString(" NHTSACampaignNumber", item.optString("NHTSACampaignNumber", ""))
                listOf(component, summary, campaign).filter { it.isNotBlank() }.joinToString(" — ")
            }
            items to "Dane NHTSA"
        }
    } catch (e: Exception) {
        emptyList<String>() to "Nie udało się połączyć z bazą akcji NHTSA: ${e.message ?: "błąd sieci"}"
    }
}

private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

private fun getJson(address: String): JSONObject {
    val connection = URL(address).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 15000
        connection.readTimeout = 20000
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "application/json")
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream.bufferedReader().use { it.readText() }
        if (code !in 200..299) throw IllegalStateException("HTTP $code")
        return JSONObject(body)
    } finally {
        connection.disconnect()
    }
}
