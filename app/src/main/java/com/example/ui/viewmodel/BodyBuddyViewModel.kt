package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AnatomyCatalog
import com.example.data.local.BodyBuddyRepository
import com.example.data.local.ChallengeRecordEntity
import com.example.data.local.SystemMasteryEntity
import com.example.data.model.AnatomyLayer
import com.example.data.model.BodySystem
import com.example.data.model.ChallengeQuestion
import com.example.data.model.DifficultyLevel
import com.example.data.model.OrganInfo
import com.example.data.model.SystemCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MasteryFilter(val label: String) {
  ALL("All"),
  NEEDS_REVIEW("In Progress"),
  MASTERED("Mastered"),
}

data class ExplorerUiState(
  val activeLayers: Set<AnatomyLayer> = AnatomyLayer.entries.toSet(),
  val selectedOrgan: OrganInfo? = AnatomyCatalog.organById("heart"),
  val exploredOrganIds: Set<String> = emptySet(),
)

data class StudyGuideUiState(
  val searchQuery: String = "",
  val selectedCategory: SystemCategory? = null,
  val masteryFilter: MasteryFilter = MasteryFilter.ALL,
  val systems: List<BodySystem> = AnatomyCatalog.bodySystems,
  val masteryBySystemId: Map<String, SystemMasteryEntity> = emptyMap(),
  val selectedSystem: BodySystem? = null,
  val masteredCount: Int = 0,
  val totalSystems: Int = AnatomyCatalog.bodySystems.size,
)

data class AnswerFeedback(
  val question: ChallengeQuestion,
  val chosenCategory: SystemCategory,
  val isCorrect: Boolean,
  val pointsEarned: Int,
)

data class ChallengeLabUiState(
  val difficulty: DifficultyLevel = DifficultyLevel.BEGINNER,
  val questions: List<ChallengeQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val currentScore: Int = 0,
  val currentStreak: Int = 0,
  val roundBestStreak: Int = 0,
  val correctCount: Int = 0,
  val lastFeedback: AnswerFeedback? = null,
  val isRoundComplete: Boolean = false,
  val recordsByDifficulty: Map<DifficultyLevel, ChallengeRecordEntity> = emptyMap(),
) {
  val currentQuestion: ChallengeQuestion?
    get() = questions.getOrNull(currentIndex)
}

class BodyBuddyViewModel(
  private val repository: BodyBuddyRepository,
) : ViewModel() {

  private val _activeLayers = MutableStateFlow(AnatomyLayer.entries.toSet())
  private val _selectedOrgan = MutableStateFlow(AnatomyCatalog.organById("heart"))

  val explorerState: StateFlow<ExplorerUiState> =
    combine(
      _activeLayers,
      _selectedOrgan,
      repository.exploredOrgans.map { list -> list.map { it.organId }.toSet() },
    ) { layers, selected, explored ->
      ExplorerUiState(
        activeLayers = layers,
        selectedOrgan = selected,
        exploredOrganIds = explored,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ExplorerUiState(),
    )

  private val _searchQuery = MutableStateFlow("")
  private val _selectedCategory = MutableStateFlow<SystemCategory?>(null)
  private val _masteryFilter = MutableStateFlow(MasteryFilter.ALL)
  private val _selectedSystem = MutableStateFlow<BodySystem?>(null)

  val studyGuideState: StateFlow<StudyGuideUiState> =
    combine(
      _searchQuery,
      _selectedCategory,
      _masteryFilter,
      repository.systemMastery.map { list -> list.associateBy { it.systemId } },
      _selectedSystem,
    ) { query, category, masteryFilter, masteryMap, selectedSystem ->
      val trimmed = query.trim().lowercase()
      val filtered = AnatomyCatalog.bodySystems.filter { system ->
        val matchesCategory = category == null || system.category == category
        val isMastered = masteryMap[system.id]?.isMastered == true
        val matchesMastery = when (masteryFilter) {
          MasteryFilter.ALL -> true
          MasteryFilter.NEEDS_REVIEW -> !isMastered
          MasteryFilter.MASTERED -> isMastered
        }
        val matchesSearch = trimmed.isEmpty() ||
          system.name.lowercase().contains(trimmed) ||
          system.tagline.lowercase().contains(trimmed) ||
          system.summary.lowercase().contains(trimmed) ||
          system.category.title.lowercase().contains(trimmed) ||
          system.keyOrgans.any { it.lowercase().contains(trimmed) } ||
          system.dominantTissues.any { it.lowercase().contains(trimmed) }
        matchesCategory && matchesMastery && matchesSearch
      }
      val masteredCount = AnatomyCatalog.bodySystems.count { masteryMap[it.id]?.isMastered == true }
      StudyGuideUiState(
        searchQuery = query,
        selectedCategory = category,
        masteryFilter = masteryFilter,
        systems = filtered,
        masteryBySystemId = masteryMap,
        selectedSystem = selectedSystem,
        masteredCount = masteredCount,
        totalSystems = AnatomyCatalog.bodySystems.size,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = StudyGuideUiState(),
    )

  private val _challengeState = MutableStateFlow(
    buildNewRoundState(DifficultyLevel.BEGINNER, emptyMap())
  )

  val challengeLabState: StateFlow<ChallengeLabUiState> =
    combine(
      _challengeState,
      repository.challengeRecords.map { records ->
        records.mapNotNull { rec ->
          DifficultyLevel.entries.firstOrNull { it.name == rec.difficultyName }?.let { it to rec }
        }.toMap()
      },
    ) { state, recordsMap ->
      state.copy(recordsByDifficulty = recordsMap)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = _challengeState.value,
    )

  // Explorer actions
  fun toggleLayer(layer: AnatomyLayer) {
    _activeLayers.update { current ->
      if (layer in current) {
        if (current.size > 1) current - layer else current
      } else {
        current + layer
      }
    }
  }

  fun setLayerPreset(layers: Set<AnatomyLayer>) {
    if (layers.isNotEmpty()) {
      _activeLayers.value = layers
    }
  }

  fun selectOrgan(organ: OrganInfo) {
    _selectedOrgan.value = organ
    // Ensure the organ's primary layer is visible so the user sees it highlighted
    _activeLayers.update { it + organ.primaryLayer }
    viewModelScope.launch {
      repository.markOrganExplored(organ.id)
    }
  }

  fun clearSelectedOrgan() {
    _selectedOrgan.value = null
  }

  // Study Guide actions
  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectCategoryFilter(category: SystemCategory?) {
    _selectedCategory.value = category
  }

  fun selectMasteryFilter(filter: MasteryFilter) {
    _masteryFilter.value = filter
  }

  fun openSystemDetail(system: BodySystem) {
    _selectedSystem.value = system
  }

  fun closeSystemDetail() {
    _selectedSystem.value = null
  }

  fun toggleCheckpoint(system: BodySystem, checkpointIndex: Int) {
    val current = studyGuideState.value.masteryBySystemId[system.id]
    viewModelScope.launch {
      repository.toggleCheckpoint(
        systemId = system.id,
        checkpointIndex = checkpointIndex,
        totalCheckpoints = system.checkpoints.size,
        currentMask = current?.completedCheckpointsMask ?: 0,
        currentMastered = current?.isMastered ?: false,
      )
    }
  }

  fun setSystemMastered(system: BodySystem, mastered: Boolean) {
    viewModelScope.launch {
      repository.setSystemMastered(
        systemId = system.id,
        mastered = mastered,
        totalCheckpoints = system.checkpoints.size,
      )
    }
  }

  // Challenge Lab actions
  fun selectDifficulty(difficulty: DifficultyLevel) {
    val records = challengeLabState.value.recordsByDifficulty
    _challengeState.value = buildNewRoundState(difficulty, records)
  }

  fun submitClassification(chosenCategory: SystemCategory) {
    val current = _challengeState.value
    if (current.isRoundComplete || current.lastFeedback != null) return
    val question = current.currentQuestion ?: return

    val isCorrect = chosenCategory == question.targetCategory
    val newStreak = if (isCorrect) current.currentStreak + 1 else 0
    val streakBonus = if (isCorrect && newStreak >= 2) (newStreak - 1) * 5 else 0
    val earned = if (isCorrect) current.difficulty.pointsPerCorrect + streakBonus else 0
    val newBestStreak = maxOf(current.roundBestStreak, newStreak)

    _challengeState.value = current.copy(
      currentScore = current.currentScore + earned,
      currentStreak = newStreak,
      roundBestStreak = newBestStreak,
      correctCount = current.correctCount + if (isCorrect) 1 else 0,
      lastFeedback = AnswerFeedback(
        question = question,
        chosenCategory = chosenCategory,
        isCorrect = isCorrect,
        pointsEarned = earned,
      ),
    )
  }

  fun advanceToNextQuestion() {
    val current = _challengeState.value
    if (current.lastFeedback == null) return
    val nextIndex = current.currentIndex + 1
    if (nextIndex >= current.questions.size) {
      _challengeState.value = current.copy(
        lastFeedback = null,
        isRoundComplete = true,
      )
      viewModelScope.launch {
        repository.recordChallengeResult(
          difficulty = current.difficulty,
          roundScore = current.currentScore,
          roundBestStreak = current.roundBestStreak,
          correctCount = current.correctCount,
          attemptedCount = current.questions.size,
        )
      }
    } else {
      _challengeState.value = current.copy(
        currentIndex = nextIndex,
        lastFeedback = null,
      )
    }
  }

  fun restartRound() {
    val current = _challengeState.value
    _challengeState.value = buildNewRoundState(current.difficulty, current.recordsByDifficulty)
  }

  private fun buildNewRoundState(
    difficulty: DifficultyLevel,
    records: Map<DifficultyLevel, ChallengeRecordEntity>,
  ): ChallengeLabUiState {
    val pool = AnatomyCatalog.challengeQuestions
      .filter { it.difficulty == difficulty }
      .shuffled()
    return ChallengeLabUiState(
      difficulty = difficulty,
      questions = pool,
      recordsByDifficulty = records,
    )
  }

  class Factory(private val repository: BodyBuddyRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return BodyBuddyViewModel(repository) as T
    }
  }
}
