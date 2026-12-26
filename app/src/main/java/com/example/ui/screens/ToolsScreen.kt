package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ApplianceEntity
import com.example.data.local.SavedQuoteEntity
import com.example.domain.QuoteProposal
import com.example.ui.SolarUiState
import com.example.ui.components.CurrencyBadgeButton
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftFieldBg

enum class ToolsSubTab(val label: String) {
    CALCULATOR("Calculadora"),
    QUOTER("Cotizador"),
    SIMULATOR("Simulador"),
    GUIDES("Guías")
}

@Composable
fun ToolsScreen(
    state: SolarUiState,
    selectedTab: ToolsSubTab,
    onSelectTab: (ToolsSubTab) -> Unit,
    onSaveAppliance: (ApplianceEntity) -> Unit,
    onToggleAppliance: (ApplianceEntity) -> Unit,
    onDeleteAppliance: (ApplianceEntity) -> Unit,
    onSaveQuote: (String, String, Double, Double, Double, QuoteProposal) -> Unit,
    onDeleteQuote: (SavedQuoteEntity) -> Unit,
    onRecordQuoteRequest: (String, String, String, String, String) -> Unit,
    onToggleOfflineGuide: (String) -> Unit,
    onCycleCurrency: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IceBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Herramientas",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                CurrencyBadgeButton(
                    currency = state.currency.active,
                    onClick = onCycleCurrency
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                color = SoftFieldBg
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    ToolsSubTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        Surface(
                            onClick = { onSelectTab(tab) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) PureWhite else Color.Transparent,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tools_tab_${tab.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) InkPrimary else InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            when (selectedTab) {
                ToolsSubTab.CALCULATOR -> CalculatorTab(
                    state = state,
                    onSaveAppliance = onSaveAppliance,
                    onToggleAppliance = onToggleAppliance,
                    onDeleteAppliance = onDeleteAppliance
                )
                ToolsSubTab.QUOTER -> QuoterTab(
                    state = state,
                    onSaveQuote = onSaveQuote,
                    onDeleteQuote = onDeleteQuote,
                    onRecordQuoteRequest = onRecordQuoteRequest
                )
                ToolsSubTab.GUIDES -> GuidesTab(
                    state = state,
                    onToggleOffline = onToggleOfflineGuide
                )
                ToolsSubTab.SIMULATOR -> SimulatorToolsTab(
                    state = state
                )
            }
        }
    }
}
