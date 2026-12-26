package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GuidesCatalog
import com.example.domain.SolarGuide
import com.example.ui.SolarUiState
import com.example.ui.components.SolarAsyncImage
import com.example.ui.components.SolarCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.ConsumptionAmberDark
import com.example.ui.theme.ConsumptionAmberSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft

@Composable
fun GuidesTab(
    state: SolarUiState,
    onToggleOffline: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var openGuide by remember { mutableStateOf<SolarGuide?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SolarEmeraldSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${state.offlineGuideIds.size} de ${GuidesCatalog.guides.size} guías guardadas para consulta sin Internet.",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SolarEmeraldDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        items(GuidesCatalog.guides, key = { it.id }) { guide ->
            val savedOffline = guide.id in state.offlineGuideIds
            SolarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guide_card_${guide.id}"),
                onClick = { openGuide = guide }
            ) {
                SolarAsyncImage(
                    resId = guide.imageRes,
                    contentDescription = guide.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            text = guide.category,
                            backgroundColor = BatteryBlueSoft,
                            contentColor = BatteryBlue
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, null, tint = InkSecondary, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("${guide.readTimeMin} min", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    }
                    IconButton(onClick = { onToggleOffline(guide.id) }) {
                        Icon(
                            imageVector = if (savedOffline) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = if (savedOffline) "Guardada sin conexión" else "Descargar para leer sin conexión",
                            tint = if (savedOffline) SolarEmeraldDark else InkSecondary
                        )
                    }
                }
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = guide.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        }
    }

    openGuide?.let { guide ->
        AlertDialog(
            onDismissRequest = { openGuide = null },
            title = { Text(guide.title) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SolarAsyncImage(
                        resId = guide.imageRes,
                        contentDescription = guide.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    guide.sections.forEach { (heading, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(heading, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                            Text(body, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ConsumptionAmberSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.Lightbulb, null, tint = ConsumptionAmberDark, modifier = Modifier.size(18.dp))
                            Text(
                                text = guide.keyTip,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onToggleOffline(guide.id) }) {
                    Text(if (guide.id in state.offlineGuideIds) "Quitar offline" else "Guardar offline")
                }
            },
            dismissButton = {
                TextButton(onClick = { openGuide = null }) { Text("Cerrar") }
            }
        )
    }
}
