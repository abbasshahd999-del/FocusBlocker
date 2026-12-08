
package com.example.focusblockertest

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.focusblockertest.ui.theme.FocusBlockerTestTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

data class InstalledApp(
    val name: String,
    val packageName: String
)

class MainActivity : ComponentActivity() {

    private fun getInstalledApps(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager.queryIntentActivities(intent, 0)
            .map {
                InstalledApp(
                    name = it.loadLabel(packageManager).toString(),
                    packageName = it.activityInfo.packageName
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }
    private fun saveFocusSettings(
        selectedApps: Set<String>,
        endTimeMillis: Long
    ) {
        val prefs = getSharedPreferences("FocusBlockerPrefs", MODE_PRIVATE)

        prefs.edit()
            .putStringSet("selectedApps", selectedApps)
            .putLong("endTimeMillis", endTimeMillis)
            .putBoolean("focusActive", true)
            .apply()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FocusBlockerTestTheme {

                var apps by remember {
                    mutableStateOf(emptyList<InstalledApp>())
                }

                var selectedApps by remember {
                    mutableStateOf(setOf<String>())
                }

                var selectedDuration by remember {
                    mutableIntStateOf(30)
                }

                var focusStarted by remember {
                    mutableStateOf(false)
                }
                var remainingSeconds by remember {
                    mutableIntStateOf(0)
                }
                LaunchedEffect(focusStarted) {
                    if (focusStarted) {
                        while (remainingSeconds > 0) {
                            delay(1000.milliseconds)
                            remainingSeconds--
                        }

                        focusStarted = false
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "FocusBlocker",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = {
                        apps = getInstalledApps()
                    }) {
                        Text("Show Installed Apps")
                    }

                    Text("Selected Apps: ${selectedApps.size}")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Choose Apps to Block")

                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(apps) { app ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(app.name)
                                    Text(
                                        app.packageName,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Checkbox(
                                    checked = app.packageName in selectedApps,
                                    onCheckedChange = { checked ->
                                        selectedApps =
                                            if (checked) {
                                                selectedApps + app.packageName
                                            } else {
                                                selectedApps - app.packageName
                                            }
                                    }
                                )
                            }

                            HorizontalDivider()
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Choose Focus Duration",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "$selectedDuration Minutes",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Slider(
                        value = selectedDuration.toFloat(),
                        onValueChange = {
                            selectedDuration = it.toInt()
                        },
                        valueRange = 5f..180f,
                        steps = 34,
                        enabled = !focusStarted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            remainingSeconds = selectedDuration * 60

                            val endTime = System.currentTimeMillis() +
                                    (selectedDuration * 60 * 1000L)

                            saveFocusSettings(selectedApps, endTime)

                            focusStarted = true
                        },
                        enabled = selectedApps.isNotEmpty() && !focusStarted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start Focus")
                    }

                    if (focusStarted) {
                        val minutes = remainingSeconds / 60
                        val seconds = remainingSeconds % 60

                        Text(
                            text = "%02d:%02d".format(minutes, seconds),
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Text("Focus session is running!")

                        Button(onClick = {
                            focusStarted = false
                            remainingSeconds = 0
                        }) {
                            Text("End Session")
                        }
                    }
                }
            }
        }
    }
}
