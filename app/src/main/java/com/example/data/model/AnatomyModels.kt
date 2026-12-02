package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ControlIndigo
import com.example.ui.theme.ControlIndigoSoft
import com.example.ui.theme.ProtectionEmerald
import com.example.ui.theme.ProtectionEmeraldSoft
import com.example.ui.theme.SupportAmber
import com.example.ui.theme.SupportAmberSoft
import com.example.ui.theme.TransportCoral
import com.example.ui.theme.TransportCoralSoft

enum class SystemCategory(
  val title: String,
  val shortTitle: String,
  val subtitle: String,
  val accentColor: Color,
  val softContainerColor: Color,
) {
  SUPPORT_MOVEMENT(
    title = "Support & Movement",
    shortTitle = "Support",
    subtitle = "Structural framework, leverage & locomotion",
    accentColor = SupportAmber,
    softContainerColor = SupportAmberSoft,
  ),
  CONTROL_COORDINATION(
    title = "Control & Coordination",
    shortTitle = "Control",
    subtitle = "Rapid neural signaling & hormonal regulation",
    accentColor = ControlIndigo,
    softContainerColor = ControlIndigoSoft,
  ),
  TRANSPORT_MAINTENANCE(
    title = "Transport & Maintenance",
    shortTitle = "Transport",
    subtitle = "Circulation, gas exchange, nutrition & filtration",
    accentColor = TransportCoral,
    softContainerColor = TransportCoralSoft,
  ),
  PROTECTION_DEFENSE(
    title = "Protection & Defense",
    shortTitle = "Defense",
    subtitle = "Physical barriers & adaptive immune surveillance",
    accentColor = ProtectionEmerald,
    softContainerColor = ProtectionEmeraldSoft,
  ),
}

enum class AnatomyLayer(
  val title: String,
  val description: String,
) {
  SURFACE("Surface", "Integumentary contour & outer body landmarks"),
  SKELETAL("Skeletal", "Axial & appendicular osseous framework"),
  MUSCULAR("Muscular", "Skeletal muscle groups & fascial planes"),
  ORGANS("Visceral", "Thoracic, abdominal & cervical organs"),
  NEUROVASCULAR("Neuro & Vascular", "Brain, spinal cord, major vessels & nodes"),
}

data class BodySystem(
  val id: String,
  val name: String,
  val category: SystemCategory,
  val tagline: String,
  val summary: String,
  val keyOrgans: List<String>,
  val dominantTissues: List<String>,
  val homeostasisRole: String,
  val clinicalPearls: List<String>,
  val checkpoints: List<String>,
)

data class OrganInfo(
  val id: String,
  val name: String,
  val systemId: String,
  val category: SystemCategory,
  val primaryLayer: AnatomyLayer,
  val normX: Float,
  val normY: Float,
  val hitRadiusNorm: Float,
  val tissueTypes: List<String>,
  val location: String,
  val functions: List<String>,
  val clinicalInsights: String,
  val quickStat: String,
)

enum class DifficultyLevel(
  val label: String,
  val subtitle: String,
  val pointsPerCorrect: Int,
) {
  BEGINNER("Beginner", "Core organs & primary system roles", 10),
  INTERMEDIATE("Intermediate", "Tissue histology & physiological tasks", 20),
  ADVANCED("Advanced", "Clinical feedback loops & integration", 35),
}

data class ChallengeQuestion(
  val id: String,
  val difficulty: DifficultyLevel,
  val promptTitle: String,
  val promptSubtitle: String,
  val hintTag: String,
  val targetCategory: SystemCategory,
  val correctSystemName: String,
  val physiologicalExplanation: String,
)
