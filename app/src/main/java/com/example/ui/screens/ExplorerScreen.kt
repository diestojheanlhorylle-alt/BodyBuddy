package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnatomyCatalog
import com.example.data.model.AnatomyLayer
import com.example.data.model.OrganInfo
import com.example.ui.components.InteractiveAnatomyCanvas
import com.example.ui.components.OrganInspectorContent
import com.example.ui.viewmodel.ExplorerUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorerScreen(
  state: ExplorerUiState,
  onToggleLayer: (AnatomyLayer) -> Unit,
  onSetPreset: (Set<AnatomyLayer>) -> Unit,
  onSelectOrgan: (OrganInfo) -> Unit,
  onOpenSystemInGuide: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showCompactSheet by rememberSaveable { mutableStateOf(false) }

  BackHandler(enabled = showCompactSheet) {
    showCompactSheet = false
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    // Header Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.explorer_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.explorer_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(
          text = "${state.exploredOrganIds.size}/${AnatomyCatalog.organs.size} Studied",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Layer Toggle Controls + Quick Presets
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.Layers,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Body Layers",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(
          onClick = { onSetPreset(AnatomyLayer.entries.toSet()) },
          modifier = Modifier.testTag("preset_all_layers"),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text("All", style = MaterialTheme.typography.labelLarge)
        }
        TextButton(
          onClick = { onSetPreset(setOf(AnatomyLayer.SKELETAL, AnatomyLayer.NEUROVASCULAR)) },
          modifier = Modifier.testTag("preset_xray_layers"),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text("X-Ray", style = MaterialTheme.typography.labelLarge)
        }
        TextButton(
          onClick = { onSetPreset(setOf(AnatomyLayer.SURFACE, AnatomyLayer.ORGANS)) },
          modifier = Modifier.testTag("preset_visceral_layers"),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text("Organs", style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      items(AnatomyLayer.entries) { layer ->
        val active = layer in state.activeLayers
        FilterChip(
          selected = active,
          onClick = { onToggleLayer(layer) },
          label = { Text(layer.title) },
          leadingIcon = if (active) {
            {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }
          } else {
            {
              Icon(
                imageVector = Icons.Filled.Visibility,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
          modifier = Modifier.testTag("layer_chip_${layer.name.lowercase()}"),
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Quick-jump Organ Selector Strip
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      items(AnatomyCatalog.organs, key = { it.id }) { organ ->
        val selected = organ.id == state.selectedOrgan?.id
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (selected) organ.category.accentColor else MaterialTheme.colorScheme.surface,
          border = BorderStroke(
            width = 1.dp,
            color = if (selected) organ.category.accentColor else MaterialTheme.colorScheme.outlineVariant,
          ),
          modifier = Modifier
            .clickable {
              onSelectOrgan(organ)
              showCompactSheet = true
            }
            .testTag("organ_chip_${organ.id}"),
        ) {
          Text(
            text = organ.name,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Responsive Body Silhouette + Inspector Pane
    BoxWithConstraints(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
    ) {
      val isWide = maxWidth >= 700.dp

      if (isWide) {
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          InteractiveAnatomyCanvas(
            activeLayers = state.activeLayers,
            selectedOrgan = state.selectedOrgan,
            exploredOrganIds = state.exploredOrganIds,
            onOrganSelected = onSelectOrgan,
            modifier = Modifier
              .weight(0.52f)
              .fillMaxHeight(),
          )
          Surface(
            modifier = Modifier
              .weight(0.48f)
              .fillMaxHeight(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            val organ = state.selectedOrgan ?: AnatomyCatalog.organs.first()
            OrganInspectorContent(
              organ = organ,
              isExplored = organ.id in state.exploredOrganIds,
              onOpenSystemInGuide = onOpenSystemInGuide,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          InteractiveAnatomyCanvas(
            activeLayers = state.activeLayers,
            selectedOrgan = state.selectedOrgan,
            exploredOrganIds = state.exploredOrganIds,
            onOrganSelected = { organ ->
              onSelectOrgan(organ)
              showCompactSheet = true
            },
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
          )

          // Compact Preview Bar at bottom of canvas
          state.selectedOrgan?.let { organ ->
            val system = AnatomyCatalog.systemById(organ.systemId)
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { showCompactSheet = true }
                .testTag("organ_summary_banner"),
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
              border = BorderStroke(1.dp, organ.category.accentColor.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${organ.name} • ${system.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = organ.category.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = organ.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                  color = organ.category.accentColor.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "Inspect",
                      style = MaterialTheme.typography.labelLarge,
                      color = organ.category.accentColor,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.Filled.OpenInFull,
                      contentDescription = "Open full organ profile",
                      tint = organ.category.accentColor,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
  }

  if (showCompactSheet && state.selectedOrgan != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showCompactSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      OrganInspectorContent(
        organ = state.selectedOrgan,
        isExplored = state.selectedOrgan.id in state.exploredOrganIds,
        onOpenSystemInGuide = { systemId ->
          showCompactSheet = false
          onOpenSystemInGuide(systemId)
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
