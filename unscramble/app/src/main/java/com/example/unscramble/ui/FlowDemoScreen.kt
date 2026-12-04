package com.example.unscramble.ui

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unscramble.R
import com.example.unscramble.data.Location
import com.example.unscramble.data.LocationRepository
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn

/**
 * Экран сравнения холодного Flow и горячих SharedFlow / StateFlow.
 *
 * На каждый источник подписаны два коллектора. В LogCat:
 *  - COLD: строка "Location callback triggered source=COLD" появляется дважды на тик;
 *  - SHARED и STATE: строка появляется один раз на тик, оба коллектора получают значение.
 */
@Composable
fun FlowDemoScreen(modifier: Modifier = Modifier) {
    val repository = remember { LocationRepository() }
    val scope = rememberCoroutineScope()

    // 1. Холодный поток: каждый collectAsState создаёт отдельную подписку и отдельный запуск источника.
    val coldFlow = remember { repository.observeLocation(SOURCE_COLD) }
    val cold1 by coldFlow.collectAsState(initial = null)
    val cold2 by coldFlow.collectAsState(initial = null)

    // 2. Горячий SharedFlow: shareIn запускает источник один раз и раздаёт значения обоим подписчикам.
    val sharedFlow = remember {
        repository.observeLocation(SOURCE_SHARED)
            .shareIn(scope, SharingStarted.Eagerly, replay = 1)
    }
    val shared1 by sharedFlow.collectAsState(initial = null)
    val shared2 by sharedFlow.collectAsState(initial = null)

    // 3. Горячий StateFlow: stateIn дополнительно требует начальное значение и хранит последнее.
    val stateFlow = remember {
        repository.observeLocation(SOURCE_STATE)
            .stateIn(scope, SharingStarted.Eagerly, null)
    }
    val state1 by stateFlow.collectAsState(initial = null)
    val state2 by stateFlow.collectAsState(initial = null)

    var cold1Count by remember { mutableIntStateOf(0) }
    var cold2Count by remember { mutableIntStateOf(0) }
    var shared1Count by remember { mutableIntStateOf(0) }
    var shared2Count by remember { mutableIntStateOf(0) }
    var state1Count by remember { mutableIntStateOf(0) }
    var state2Count by remember { mutableIntStateOf(0) }

    LaunchedEffect(cold1) {
        cold1?.let {
            cold1Count++
            Log.d(TAG, "COLD collector#1 update: ${it.asText()} total=$cold1Count")
        }
    }
    LaunchedEffect(cold2) {
        cold2?.let {
            cold2Count++
            Log.d(TAG, "COLD collector#2 update: ${it.asText()} total=$cold2Count")
        }
    }
    LaunchedEffect(shared1) {
        shared1?.let {
            shared1Count++
            Log.d(TAG, "SHARED collector#1 update: ${it.asText()} total=$shared1Count")
        }
    }
    LaunchedEffect(shared2) {
        shared2?.let {
            shared2Count++
            Log.d(TAG, "SHARED collector#2 update: ${it.asText()} total=$shared2Count")
        }
    }
    LaunchedEffect(state1) {
        state1?.let {
            state1Count++
            Log.d(TAG, "STATE collector#1 update: ${it.asText()} total=$state1Count")
        }
    }
    LaunchedEffect(state2) {
        state2?.let {
            state2Count++
            Log.d(TAG, "STATE collector#2 update: ${it.asText()} total=$state2Count")
        }
    }

    DisposableEffect(Unit) {
        Log.d(TAG, "FlowDemoScreen entered composition")
        onDispose { Log.d(TAG, "FlowDemoScreen left composition") }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.flows_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.flows_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowCard(
            title = stringResource(R.string.cold_flow_title),
            description = stringResource(R.string.cold_flow_desc),
            first = cold1,
            firstCount = cold1Count,
            second = cold2,
            secondCount = cold2Count
        )
        FlowCard(
            title = stringResource(R.string.shared_flow_title),
            description = stringResource(R.string.shared_flow_desc),
            first = shared1,
            firstCount = shared1Count,
            second = shared2,
            secondCount = shared2Count
        )
        FlowCard(
            title = stringResource(R.string.state_flow_title),
            description = stringResource(R.string.state_flow_desc),
            first = state1,
            firstCount = state1Count,
            second = state2,
            secondCount = state2Count
        )

        Text(
            text = stringResource(R.string.composition_hint),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Фильтр LogCat: adb logcat -s LocationSource FlowDemo ComposeLifecycle",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FlowCard(
    title: String,
    description: String,
    first: Location?,
    firstCount: Int,
    second: Location?,
    secondCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CollectorRow(
                label = stringResource(R.string.collector_1),
                location = first,
                count = firstCount
            )
            CollectorRow(
                label = stringResource(R.string.collector_2),
                location = second,
                count = secondCount
            )
        }
    }
}

@Composable
private fun CollectorRow(
    label: String,
    location: Location?,
    count: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Text(
            text = location?.asText() ?: stringResource(R.string.no_value),
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = stringResource(R.string.updates, count),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

private fun Location.asText(): String =
    String.format(Locale.US, "%.4f, %.4f", latitude, longitude)

private const val TAG = "FlowDemo"
private const val SOURCE_COLD = "COLD"
private const val SOURCE_SHARED = "SHARED"
private const val SOURCE_STATE = "STATE"
