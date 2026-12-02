package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SystemMasteryEntity
import com.example.data.model.BodySystem
import com.example.data.model.SystemCategory
import com.example.ui.viewmodel.MasteryFilter
import com.example.ui.viewmodel.StudyGuideUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudyGuideScreen(
  state: StudyGuideUiState,
  onSearchQueryChange: (String) -> Unit,
  onSelectCategory: (SystemCategory?) -> Unit,
  onSelectMasteryFilter: (MasteryFilter) -> Unit,
  onOpenSystem: (BodySystem) -> Unit,
  onCloseSystem: () -> Unit,
  onToggleCheckpoint: (BodySystem, Int) -> Unit,
  onSetMastered: (BodySystem, Boolean) -> Unit,
  onLaunchLab: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = state.selectedSystem != null) {
    onCloseSystem()
  }

  val groupedSystems = SystemCategory.entries.mapNotNull { category ->
    val systemsInCategory = state.systems.filter { it.category == category }
    if (systemsInCategory.isEmpty()) null else category to systemsInCategory
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Mastery Overview Banner
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_atlas_banner_1796207219855),
                contentDescription = "BodyBuddy anatomical atlas illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(10.dp),
              ) {
                Text(
                  text = "${state.masteredCount}/${state.totalSystems} Mastered",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = stringResource(R.string.study_guide_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.study_guide_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(10.dp))
              val progress = if (state.totalSystems == 0) 0f else state.masteredCount.toFloat() / state.totalSystems
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(6.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
              )
            }
          }
        }
      }

      // Live Search Bar
      item {
        OutlinedTextField(
          value = state.searchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = { Text(stringResource(R.string.search_systems_hint)) },
          leadingIcon = {
            Icon(imageVector = Icons.Filled.Search, contentDescription = "Search")
          },
          trailingIcon = {
            if (state.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchQueryChange("") }) {
                Icon(imageVector = Icons.Filled.Clear, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("study_search_input"),
        )
      }

      // Category Filter Chips
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = state.selectedCategory == null,
              onClick = { onSelectCategory(null) },
              label = { Text("All Systems (10)") },
              modifier = Modifier.testTag("category_chip_all"),
            )
          }
          items(SystemCategory.entries) { category ->
            val selected = state.selectedCategory == category
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(if (selected) null else category) },
              label = { Text(category.title) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = category.accentColor.copy(alpha = 0.16f),
                selectedLabelColor = category.accentColor,
              ),
              modifier = Modifier.testTag("category_chip_${category.name.lowercase()}"),
            )
          }
        }
      }

      // Mastery Status Chips
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MasteryFilter.entries.forEach { filter ->
            FilterChip(
              selected = state.masteryFilter == filter,
              onClick = { onSelectMasteryFilter(filter) },
              label = { Text(filter.label) },
              modifier = Modifier.testTag("mastery_chip_${filter.name.lowercase()}"),
            )
          }
        }
      }

      if (groupedSystems.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "No matching body systems",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Try clearing your search or switching category filters.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        groupedSystems.forEach { (category, systems) ->
          item(key = "header_${category.name}") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(width = 4.dp, height = 22.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(category.accentColor),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  Text(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          items(systems, key = { it.id }) { system ->
            val mastery = state.masteryBySystemId[system.id]
            SystemStudyCard(
              system = system,
              mastery = mastery,
              onClick = { onOpenSystem(system) },
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  state.selectedSystem?.let { system ->
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onCloseSystem,
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      SystemDeepDiveSheetContent(
        system = system,
        mastery = state.masteryBySystemId[system.id],
        onToggleCheckpoint = { idx -> onToggleCheckpoint(system, idx) },
        onSetMastered = { mastered -> onSetMastered(system, mastered) },
        onLaunchLab = {
          onCloseSystem()
          onLaunchLab()
        },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SystemStudyCard(
  system: BodySystem,
  mastery: SystemMasteryEntity?,
  onClick: () -> Unit,
) {
  val completedCount = (0 until system.checkpoints.size).count { idx ->
    ((mastery?.completedCheckpointsMask ?: 0) and (1 shl idx)) != 0
  }
  val isMastered = mastery?.isMastered == true
  val accent = system.category.accentColor

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = 1.dp,
      color = if (isMastered) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("system_card_${system.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = system.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = system.tagline,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          color = if (isMastered) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (isMastered) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
              contentDescription = null,
              tint = if (isMastered) accent else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = if (isMastered) "Mastered" else "$completedCount/${system.checkpoints.size}",
              style = MaterialTheme.typography.labelMedium,
              color = if (isMastered) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        system.keyOrgans.take(4).forEach { organ ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = organ,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SystemDeepDiveSheetContent(
  system: BodySystem,
  mastery: SystemMasteryEntity?,
  onToggleCheckpoint: (Int) -> Unit,
  onSetMastered: (Boolean) -> Unit,
  onLaunchLab: () -> Unit,
) {
  val accent = system.category.accentColor
  val mask = mastery?.completedCheckpointsMask ?: 0
  val isMastered = mastery?.isMastered == true

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      color = accent.copy(alpha = 0.14f),
      shape = RoundedCornerShape(8.dp),
    ) {
      Text(
        text = system.category.title,
        style = MaterialTheme.typography.labelMedium,
        color = accent,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }

    Text(
      text = system.name,
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = system.summary,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )

    // Key Organs
    Text(
      text = "Key Organs & Structures",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      system.keyOrgans.forEach { organ ->
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = organ,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }

    // Dominant Tissues & Homeostasis
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Psychology, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Dominant Tissues & Homeostasis", style = MaterialTheme.typography.titleSmall)
      }
      system.dominantTissues.forEach { tissue ->
        Text("• $tissue", style = MaterialTheme.typography.bodyMedium)
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Homeostatic Role: ${system.homeostasisRole}",
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.primary,
      )
    }

    // Clinical Pearls
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Filled.MedicalServices,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Clinical Pearls", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
      }
      system.clinicalPearls.forEach { pearl ->
        Text("• $pearl", style = MaterialTheme.typography.bodyMedium)
      }
    }

    // Mastery Checkpoints
    Text(
      text = "Mastery Self-Checkpoints",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      system.checkpoints.forEachIndexed { idx, checkpoint ->
        val checked = (mask and (1 shl idx)) != 0
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (checked) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleCheckpoint(idx) }
            .testTag("checkpoint_${system.id}_$idx"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = checked,
              onCheckedChange = { onToggleCheckpoint(idx) },
            )
            Text(
              text = checkpoint,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = { onSetMastered(!isMastered) },
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("toggle_mastered_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text(if (isMastered) "Mastered ✓" else "Mark Mastered")
      }
      Button(
        onClick = onLaunchLab,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("study_to_lab_button"),
        colors = ButtonDefaults.buttonColors(containerColor = accent),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text("Classify in Lab", color = Color.White)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
