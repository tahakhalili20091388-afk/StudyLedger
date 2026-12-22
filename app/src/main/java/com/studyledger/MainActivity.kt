package com.studyledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLayoutDirection
import org.json.JSONArray
import org.json.JSONObject

data class StudyRecord(val subject: String, val minutes: Int, val tests: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudyLedgerApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyLedgerApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("study_ledger", 0) }
    val records = remember {
        mutableStateListOf<StudyRecord>().apply {
            val data = JSONArray(prefs.getString("records", "[]"))
            for (i in 0 until data.length()) {
                val item = data.getJSONObject(i)
                add(StudyRecord(item.getString("subject"), item.getInt("minutes"), item.getInt("tests")))
            }
        }
    }
    var subject by rememberSaveable { mutableStateOf("زیست‌شناسی") }
    var minutes by rememberSaveable { mutableStateOf("70") }
    var tests by rememberSaveable { mutableStateOf("0") }
    var tab by rememberSaveable { mutableIntStateOf(0) }

    fun persist() {
        val array = JSONArray()
        records.forEach { r ->
            array.put(JSONObject().put("subject", r.subject).put("minutes", r.minutes).put("tests", r.tests))
        }
        prefs.edit().putString("records", array.toString()).apply()
    }

    val totalMinutes = records.sumOf { it.minutes }
    val totalTests = records.sumOf { it.tests }

    MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF9AA8FF), secondary = androidx.compose.ui.graphics.Color(0xFF54D6B0))) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Scaffold(
                topBar = { TopAppBar(title = { Text("StudyLedger", fontWeight = FontWeight.Bold) }) },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = {}, label = { Text("داشبورد") })
                        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = {}, label = { Text("ثبت مطالعه") })
                        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = {}, label = { Text("گزارش‌ها") })
                    }
                }
            ) { padding ->
                when (tab) {
                    0 -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        item { Text("خلاصه عملکرد", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item { SummaryCard("کل زمان مطالعه", (totalMinutes / 60).toString() + " ساعت و " + (totalMinutes % 60) + " دقیقه") }
                        item { SummaryCard("کل تست‌ها", totalTests.toString()) }
                        item { Text("آخرین فعالیت‌ها", style = MaterialTheme.typography.titleLarge) }
                        if (records.isEmpty()) item { Text("هنوز فعالیتی ثبت نشده است.") }
                        items(records.reversed()) { r ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(r.subject, fontWeight = FontWeight.SemiBold)
                                    Text(r.minutes.toString() + " دقیقه • " + r.tests + " تست")
                                }
                            }
                        }
                    }
                    1 -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item { Text("ثبت عملکرد", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item {
                            var expanded by remember { mutableStateOf(false) }
                            val subjects = listOf("زیست‌شناسی", "شیمی", "فیزیک", "ریاضی", "زمین‌شناسی", "عمومی")
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                OutlinedTextField(value = subject, onValueChange = {}, readOnly = true, label = { Text("درس") }, modifier = Modifier.fillMaxWidth().menuAnchor())
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    subjects.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { subject = s; expanded = false }) }
                                }
                            }
                        }
                        item { OutlinedTextField(value = minutes, onValueChange = { minutes = it }, label = { Text("مدت مطالعه به دقیقه") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
                        item { OutlinedTextField(value = tests, onValueChange = { tests = it }, label = { Text("تعداد تست") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
                        item {
                            Button(onClick = {
                                val m = minutes.toIntOrNull() ?: 0
                                val t = tests.toIntOrNull() ?: 0
                                if (m > 0 && t >= 0) {
                                    records.add(StudyRecord(subject, m, t))
                                    persist()
                                    tab = 0
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره فعالیت") }
                        }
                        item { Text("سوابق", style = MaterialTheme.typography.titleLarge) }
                        items(records.indices.toList().reversed()) { index ->
                            val r = records[index]
                            Card {
                                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(r.subject + " • " + r.minutes + " دقیقه • " + r.tests + " تست")
                                    TextButton(onClick = { records.removeAt(index); persist() }) { Text("حذف") }
                                }
                            }
                        }
                    }
                    else -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item { Text("گزارش‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item { SummaryCard("زمان ثبت‌شده", totalMinutes.toString() + " دقیقه") }
                        item { SummaryCard("تعداد تست", totalTests.toString()) }
                        val grouped = records.groupBy { it.subject }
                        grouped.forEach { (name, list) ->
                            item { SummaryCard(name, list.sumOf { it.minutes }.toString() + " دقیقه • " + list.sumOf { it.tests } + " تست") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
