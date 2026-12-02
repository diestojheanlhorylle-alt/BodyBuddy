package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.model.DifficultyLevel
import com.example.data.model.SystemCategory
import com.example.ui.theme.ProtectionEmerald
import com.example.ui.viewmodel.ChallengeLabUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChallengeLabScreen(
  state: ChallengeLabUiState,
  onSelectDifficulty: (DifficultyLevel) -> Unit,
  onSubmitClassification: (SystemCategory) -> Unit,
  onNextQuestion: () -> Unit,
  onRestartRound: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dropZoneBounds = remember { mutableStateMapOf<SystemCategory, Rect>() }
  var cardBounds by remember { mutableStateOf<Rect?>(null) }
  var dragOffset by remember { mutableStateOf(Offset.Zero) }
  var isDragging by remember { mutableStateOf(false) }

  val animatedOffsetX by animateFloatAsState(
    targetValue = if (isDragging) dragOffset.x else 0f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "dragX",
  )
  val animatedOffsetY by animateFloatAsState(
    targetValue = if (isDragging) dragOffset.y else 0f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "dragY",
  )

  // Determine which category bin the dragged card's center currently hovers over
  val hoveredCategory: SystemCategory? = if (isDragging && cardBounds != null) {
    val cardCenter = cardBounds!!.center + dragOffset
    dropZoneBounds.entries.firstOrNull { (_, rect) -> rect.contains(cardCenter) }?.key
  } else {
    null
  }

  val activeRecord = state.recordsByDifficulty[state.difficulty]

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Title & Records Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.challenge_lab_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.challenge_lab_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.EmojiEvents,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Best ${activeRecord?.bestScore ?: 0}",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      // Difficulty Selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DifficultyLevel.entries.forEach { level ->
          val selected = state.difficulty == level
          FilterChip(
            selected = selected,
            onClick = {
              dragOffset = Offset.Zero
              isDragging = false
              onSelectDifficulty(level)
            },
            label = {
              Text(
                text = level.label,
                style = MaterialTheme.typography.labelLarge,
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("difficulty_chip_${level.name.lowercase()}"),
          )
        }
      }

      // Live HUD Strip: Progress, Score, Streak
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (state.isRoundComplete) {
                "Round Complete"
              } else {
                "Specimen ${state.currentIndex + 1} / ${state.questions.size}"
              },
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.Bolt,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "${state.currentScore} pts",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.LocalFireDepartment,
                  contentDescription = null,
                  tint = if (state.currentStreak >= 2) Color(0xFFEA580C) else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "${state.currentStreak}x Streak",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (state.currentStreak >= 2) Color(0xFFEA580C) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          val progress = if (state.questions.isEmpty()) 0f
          else if (state.isRoundComplete) 1f
          else state.currentIndex.toFloat() / state.questions.size.toFloat()
          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(4.dp)),
          )
        }
      }

      if (state.isRoundComplete) {
        // Round Complete Summary
        RoundSummaryCard(
          state = state,
          onRestart = onRestartRound,
          onSelectNextDifficulty = {
            val next = when (state.difficulty) {
              DifficultyLevel.BEGINNER -> DifficultyLevel.INTERMEDIATE
              DifficultyLevel.INTERMEDIATE -> DifficultyLevel.ADVANCED
              DifficultyLevel.ADVANCED -> DifficultyLevel.BEGINNER
            }
            onSelectDifficulty(next)
          },
        )
      } else {
        val question = state.currentQuestion
        if (question != null) {
          val hasFeedback = state.lastFeedback != null

          // Draggable Specimen Card
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = if (isDragging) 10.dp else 3.dp,
            shadowElevation = if (isDragging) 14.dp else 2.dp,
            border = BorderStroke(
              width = if (isDragging) 2.dp else 1.dp,
              color = if (hoveredCategory != null) hoveredCategory.accentColor else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .zIndex(if (isDragging) 10f else 1f)
              .onGloballyPositioned { coords ->
                if (!isDragging) {
                  cardBounds = coords.boundsInRoot()
                }
              }
              .offset { IntOffset(animatedOffsetX.roundToInt(), animatedOffsetY.roundToInt()) }
              .graphicsLayer {
                scaleX = if (isDragging) 1.03f else 1f
                scaleY = if (isDragging) 1.03f else 1f
                rotationZ = (animatedOffsetX / 45f).coerceIn(-6f, 6f)
              }
              .then(
                if (!hasFeedback) {
                  Modifier.pointerInput(question.id) {
                    detectDragGestures(
                      onDragStart = { isDragging = true },
                      onDrag = { change, dragAmount ->
                        change.consume()
                        dragOffset += dragAmount
                      },
                      onDragEnd = {
                        val droppedOn = hoveredCategory
                        isDragging = false
                        dragOffset = Offset.Zero
                        if (droppedOn != null) {
                          onSubmitClassification(droppedOn)
                        }
                      },
                      onDragCancel = {
                        isDragging = false
                        dragOffset = Offset.Zero
                      },
                    )
                  }
                } else {
                  Modifier
                }
              )
              .testTag("specimen_drag_card"),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = question.hintTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
                if (!hasFeedback) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Filled.DragIndicator,
                      contentDescription = "Drag specimen",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = "Drag or tap bin",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }

              Text(
                text = question.promptTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = question.promptSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          // 4 Classification Category Drop Zones (2x2 grid)
          Text(
            text = "Classify into Physiological Group:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val pairs = SystemCategory.entries.chunked(2)
            pairs.forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                rowItems.forEach { category ->
                  val isHovered = hoveredCategory == category
                  val feedback = state.lastFeedback
                  val isCorrectTarget = feedback != null && feedback.question.targetCategory == category
                  val isWrongChosen = feedback != null && !feedback.isCorrect && feedback.chosenCategory == category

                  val borderColor = when {
                    isHovered -> category.accentColor
                    isCorrectTarget -> ProtectionEmerald
                    isWrongChosen -> MaterialTheme.colorScheme.error
                    else -> category.accentColor.copy(alpha = 0.40f)
                  }
                  val containerColor = when {
                    isHovered -> category.accentColor.copy(alpha = 0.20f)
                    isCorrectTarget -> ProtectionEmerald.copy(alpha = 0.16f)
                    isWrongChosen -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                    else -> MaterialTheme.colorScheme.surface
                  }

                  Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = containerColor,
                    border = BorderStroke(if (isHovered || isCorrectTarget) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                      .weight(1f)
                      .onGloballyPositioned { coords ->
                        dropZoneBounds[category] = coords.boundsInRoot()
                      }
                      .clickable(enabled = !hasFeedback) {
                        onSubmitClassification(category)
                      }
                      .testTag("category_bin_${category.name.lowercase()}"),
                  ) {
                    Column(
                      modifier = Modifier
                        .padding(14.dp)
                        .height(78.dp),
                      verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Box(
                          modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(category.accentColor),
                        )
                        if (isHovered) {
                          Text(
                            text = "DROP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = category.accentColor,
                          )
                        }
                      }
                      Column {
                        Text(
                          text = category.title,
                          style = MaterialTheme.typography.titleSmall,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = category.subtitle,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          maxLines = 2,
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // Immediate Physiological Explanation Feedback Card
          AnimatedVisibility(
            visible = state.lastFeedback != null,
            enter = fadeIn() + slideInVertically { it / 3 },
          ) {
            state.lastFeedback?.let { fb ->
              val statusColor = if (fb.isCorrect) ProtectionEmerald else MaterialTheme.colorScheme.error
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = statusColor.copy(alpha = 0.10f),
                border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.55f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("explanation_feedback_card"),
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = if (fb.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(22.dp),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = if (fb.isCorrect) "Correct! +${fb.pointsEarned} pts" else "Not quite — ${fb.question.targetCategory.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = statusColor,
                      )
                    }
                    Surface(
                      color = MaterialTheme.colorScheme.surface,
                      shape = RoundedCornerShape(8.dp),
                    ) {
                      Text(
                        text = fb.question.correctSystemName,
                        style = MaterialTheme.typography.labelMedium,
                        color = fb.question.targetCategory.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }

                  Text(
                    text = fb.question.physiologicalExplanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )

                  Button(
                    onClick = onNextQuestion,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                      .testTag("next_question_button"),
                    shape = RoundedCornerShape(14.dp),
                  ) {
                    Text(
                      text = if (state.currentIndex + 1 >= state.questions.size) "View Round Results" else "Next Specimen",
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun RoundSummaryCard(
  state: ChallengeLabUiState,
  onRestart: () -> Unit,
  onSelectNextDifficulty: () -> Unit,
) {
  val total = state.questions.size.coerceAtLeast(1)
  val accuracy = (state.correctCount * 100) / total
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("round_summary_card"),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(18.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Science,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .padding(16.dp)
            .size(36.dp),
        )
      }

      Text(
        text = "${state.difficulty.label} Lab Complete!",
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        StatColumn(label = "Score", value = "${state.currentScore}")
        StatColumn(label = "Accuracy", value = "$accuracy%")
        StatColumn(label = "Best Streak", value = "${state.roundBestStreak}x")
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onRestart,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("restart_round_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Retry")
        }
        Button(
          onClick = onSelectNextDifficulty,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("next_difficulty_button"),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("Next Level")
        }
      }
    }
  }
}

@Composable
private fun StatColumn(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
