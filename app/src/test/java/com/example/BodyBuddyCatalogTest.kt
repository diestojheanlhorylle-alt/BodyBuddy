package com.example

import com.example.data.AnatomyCatalog
import com.example.data.model.DifficultyLevel
import com.example.data.model.SystemCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyBuddyCatalogTest {

  @Test
  fun `catalog contains all 10 major systems across 4 categories`() {
    assertEquals(10, AnatomyCatalog.bodySystems.size)
    val categories = AnatomyCatalog.bodySystems.map { it.category }.toSet()
    assertEquals(SystemCategory.entries.toSet(), categories)
  }

  @Test
  fun `catalog includes all required interactive organs`() {
    val organIds = AnatomyCatalog.organs.map { it.id }.toSet()
    val required = setOf("brain", "heart", "lungs", "liver", "kidneys", "femur", "thyroid")
    assertTrue(organIds.containsAll(required))
  }

  @Test
  fun `challenge lab has questions for all three difficulty levels`() {
    DifficultyLevel.entries.forEach { level ->
      val count = AnatomyCatalog.challengeQuestions.count { it.difficulty == level }
      assertTrue("Expected questions for $level", count >= 8)
    }
  }
}
