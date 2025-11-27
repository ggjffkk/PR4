package com.example.shortcircuitcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShortCircuitCalculatorApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortCircuitCalculatorApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            TabsScreen()
        }
    }
}

@Composable
fun TabsScreen() {
    var selected by remember { mutableStateOf(0) }

    // Назви вкладок відповідно до прикладів
    val tabs = listOf("Прикл. 7.1 (Кабелі)", "Прикл. 7.2 (Шини 10kV)", "Прикл. 7.3 (ХПнЕМ режими)")

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {

        // Панель вкладок
        TabRow(selectedTabIndex = selected) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selected == index,
                    onClick = { selected = index },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Перемикання між екранами
        when(selected) {
            0 -> Example71Screen()
            1 -> Example72Screen()
            2 -> Example73Screen()
        }
    }
}

/* ----------------------------- СПІЛЬНІ КОМПОНЕНТИ ----------------------------- */

// Поле введення чисел
@Composable
fun InputField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    )
}

// Відображення рядка результату
@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
    }
}

// Форматування чисел
fun formatA(x: Double?): String = if (x == null) "-" else String.format("%.2f A", x)
fun formatDouble(x: Double?): String = if (x == null) "-" else String.format("%.2f", x)

/* ----------------------------- ПРИКЛАД 7.1 ----------------------------- */
/* Вибір кабелів для двотрансформаторної підстанції */

@Composable
fun Example71Screen() {

    // Значення за замовчуванням можна замінити на дані контрольного прикладу
    var ull by remember { mutableStateOf("10.0") }        // Напруга
    var length by remember { mutableStateOf("120.0") }    // Довжина кабелю
    var loadCurrent by remember { mutableStateOf("315.0") } // Робочий струм
    var cableSection by remember { mutableStateOf("95") } // Переріз кабелю
    var conductor by remember { mutableStateOf("Cu") }    // Матеріал провідника

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {

        Text("Приклад 7.1 — Вибір кабелів", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))

        InputField("U (лінія-лінія), kV", ull) { ull = it }
        InputField("Довжина кабелю, m", length) { length = it }
        InputField("Робочий струм, A", loadCurrent) { loadCurrent = it }
        InputField("Переріз кабелю S, мм²", cableSection) { cableSection = it }

        OutlinedTextField(
            value = conductor,
            onValueChange = { conductor = it },
            label = { Text("Матеріал провідника (Cu/Al)") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            // Тут може бути реалізована формула вибору кабелю
            // (якщо хочеш — я додам її)
        }) {
            Text("Оцінити")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Примітка: введені значення — приклад. Можна використати свої дані.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/* ----------------------------- ПРИКЛАД 7.2 ----------------------------- */
/* Розрахунок струмів КЗ на шинах 10 кВ */

@Composable
fun Example72Screen() {

    // Вхідні дані
    var ull by remember { mutableStateOf("10.0") }        // Напруга, кВ
    var zBus by remember { mutableStateOf("0.20") }       // Опір шин
    var zLine by remember { mutableStateOf("0.15") }      // Опір лінії
    var cableSection by remember { mutableStateOf("95") } // Переріз кабелю
    var duration by remember { mutableStateOf("0.2") }    // Тривалість КЗ
    var kCu by remember { mutableStateOf("115") }         // k для міді
    var dynFactor by remember { mutableStateOf("2.5") }   // Динамічний коеф.

    // Результати
    var i3ph by remember { mutableStateOf<Double?>(null) }
    var i1ph by remember { mutableStateOf<Double?>(null) }
    var thermalOk by remember { mutableStateOf<Boolean?>(null) }
    var thermalLeft by remember { mutableStateOf<Double?>(null) }
    var thermalRight by remember { mutableStateOf<Double?>(null) }
    var dynamicOk by remember { mutableStateOf<Boolean?>(null) }
    var dynamicLimit by remember { mutableStateOf<Double?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {

        Text("Приклад 7.2 — Струми КЗ на шинах 10 кВ", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))

        // Поля введення
        InputField("U (лінія-лінія), kV", ull) { ull = it }
        InputField("Z шини, Ω", zBus) { zBus = it }
        InputField("Z лінії, Ω", zLine) { zLine = it }
        InputField("Переріз кабелю, мм²", cableSection) { cableSection = it }
        InputField("Тривалість КЗ, с", duration) { duration = it }
        InputField("k (мідь)", kCu) { kCu = it }
        InputField("Динамічний множник", dynFactor) { dynFactor = it }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            // Кнопка розрахунку
            Button(onClick = {

                val U_kV = ull.toDoubleOrNull() ?: 0.0
                val Zt = zBus.toDoubleOrNull() ?: Double.POSITIVE_INFINITY
                val Zp = zLine.toDoubleOrNull() ?: Double.POSITIVE_INFINITY
                val S = cableSection.toDoubleOrNull() ?: 0.0
                val t = duration.toDoubleOrNull() ?: 0.0
                val k = kCu.toDoubleOrNull() ?: 0.0
                val dFactor = dynFactor.toDoubleOrNull() ?: 1.0

                val UllV = U_kV * 1000.0

                // 3-фазний струм КЗ
                val i3 = if (Zt > 0.0) UllV / (sqrt(3.0) * Zt) else null

                // 1-фазний струм КЗ
                val UphV = UllV / sqrt(3.0)
                val i1 = if (Zp > 0.0) UphV / Zp else null

                i3ph = i3
                i1ph = i1

                // Термічна стійкість
                if (i3 != null && t > 0.0 && S > 0.0) {
                    val left = i3 * sqrt(t)
                    val right = k * S
                    thermalLeft = left
                    thermalRight = right
                    thermalOk = left <= right
                } else {
                    thermalOk = null
                }

                // Динамічна стійкість
                if (i3 != null && S > 0.0) {
                    val dyn = dFactor * k * S
                    dynamicLimit = dyn
                    dynamicOk = i3 <= dyn
                } else {
                    dynamicOk = null
                }

            }) {
                Text("Розрахувати")
            }

            // Скидання значень
            OutlinedButton(onClick = {
                ull = "10.0"
                zBus = "0.20"
                zLine = "0.15"
                cableSection = "95"
                duration = "0.2"
                kCu = "115"
                dynFactor = "2.5"
                i3ph = null
                i1ph = null
                thermalOk = null
                dynamicOk = null
            }) {
                Text("Скинути")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Вивід результатів
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text("Результати:", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))

                ResultRow("Струм 3-ф КЗ", formatA(i3ph))
                ResultRow("Струм 1-ф КЗ", formatA(i1ph))

                Spacer(modifier = Modifier.height(6.dp))

                Text("Термічна стійкість:")
                Text("I·√t = ${formatDouble(thermalLeft)} ; k·S = ${formatDouble(thermalRight)}")
                Text(
                    text = when (thermalOk) {
                        true -> "Стійкість: OK"
                        false -> "Стійкість: НЕ ВИТРИМУЄ"
                        else -> "-"
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text("Динамічна стійкість:")
                Text("Допустимий динам. струм ≈ ${formatDouble(dynamicLimit)} A")
                Text(
                    text = when (dynamicOk) {
                        true -> "Стійкість: OK"
                        false -> "Стійкість: НЕ ВИТРИМУЄ"
                        else -> "-"
                    }
                )
            }
        }
    }
}

/* ----------------------------- ПРИКЛАД 7.3 ----------------------------- */
/* Струми КЗ в трьох режимах: нормальний, мінімальний, аварійний */

@Composable
fun Example73Screen() {

    // Вхідні дані для трьох режимів
    var ull by remember { mutableStateOf("10.0") }

    var zNormal by remember { mutableStateOf("0.30") }
    var zMinimal by remember { mutableStateOf("0.60") }
    var zEmergency by remember { mutableStateOf("0.12") }

    // Результати
    var iNormal by remember { mutableStateOf<Double?>(null) }
    var iMinimal by remember { mutableStateOf<Double?>(null) }
    var iEmergency by remember { mutableStateOf<Double?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {

        Text("Приклад 7.3 — ХПнЕМ: три режими", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))

        InputField("U (кВ)", ull) { ull = it }
        InputField("Z Normal, Ω", zNormal) { zNormal = it }
        InputField("Z Minimal, Ω", zMinimal) { zMinimal = it }
        InputField("Z Emergency, Ω", zEmergency) { zEmergency = it }

        Spacer(modifier = Modifier.height(8.dp))

        Row {

            Button(onClick = {

                val U_kV = ull.toDoubleOrNull() ?: 0.0
                val UllV = U_kV * 1000.0

                val zn = zNormal.toDoubleOrNull() ?: 0.0
                val zm = zMinimal.toDoubleOrNull() ?: 0.0
                val ze = zEmergency.toDoubleOrNull() ?: 0.0

                // Розрахунок струмів у кожному режимі
                iNormal = if (zn > 0.0) UllV / (sqrt(3.0) * zn) else null
                iMinimal = if (zm > 0.0) UllV / (sqrt(3.0) * zm) else null
                iEmergency = if (ze > 0.0) UllV / (sqrt(3.0) * ze) else null

            }) {
                Text("Розрахувати")
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(onClick = {
                ull = "10.0"
                zNormal = "0.30"
                zMinimal = "0.60"
                zEmergency = "0.12"
                iNormal = null
                iMinimal = null
                iEmergency = null
            }) {
                Text("Скинути")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(8.dp)) {

                ResultRow("I (Normal)", formatA(iNormal))
                ResultRow("I (Minimal)", formatA(iMinimal))
                ResultRow("I (Emergency)", formatA(iEmergency))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Примітка: значення введені як приклад. Введіть свої дані згідно завдання.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}