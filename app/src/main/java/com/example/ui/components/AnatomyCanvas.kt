package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.AnatomyCatalog
import com.example.data.model.AnatomyLayer
import com.example.data.model.OrganInfo
import com.example.ui.theme.ArterialCoral
import com.example.ui.theme.BoneIvory
import com.example.ui.theme.BoneShadow
import com.example.ui.theme.HepaticBurgundy
import com.example.ui.theme.MuscleRose
import com.example.ui.theme.NerveGold
import com.example.ui.theme.NeuralIndigo
import com.example.ui.theme.ProtectionEmerald
import com.example.ui.theme.PulmonarySky
import com.example.ui.theme.RenalSienna
import com.example.ui.theme.SurgicalTeal
import com.example.ui.theme.ThyroidPlum
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun InteractiveAnatomyCanvas(
  activeLayers: Set<AnatomyLayer>,
  selectedOrgan: OrganInfo?,
  exploredOrganIds: Set<String>,
  onOrganSelected: (OrganInfo) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = isSystemInDarkTheme()
  val surfaceAlpha by animateFloatAsState(
    targetValue = if (AnatomyLayer.SURFACE in activeLayers) 1f else 0.14f,
    animationSpec = tween(260),
    label = "surfaceAlpha",
  )
  val skeletalAlpha by animateFloatAsState(
    targetValue = if (AnatomyLayer.SKELETAL in activeLayers) 1f else 0f,
    animationSpec = tween(260),
    label = "skeletalAlpha",
  )
  val muscularAlpha by animateFloatAsState(
    targetValue = if (AnatomyLayer.MUSCULAR in activeLayers) 1f else 0f,
    animationSpec = tween(260),
    label = "muscularAlpha",
  )
  val organsAlpha by animateFloatAsState(
    targetValue = if (AnatomyLayer.ORGANS in activeLayers) 1f else 0f,
    animationSpec = tween(260),
    label = "organsAlpha",
  )
  val neuroAlpha by animateFloatAsState(
    targetValue = if (AnatomyLayer.NEUROVASCULAR in activeLayers) 1f else 0f,
    animationSpec = tween(260),
    label = "neuroAlpha",
  )

  val infiniteTransition = rememberInfiniteTransition(label = "organPulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.55f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulseScale",
  )
  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.65f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulseAlpha",
  )

  val visibleOrgans = AnatomyCatalog.organs.filter { organ ->
    organ.primaryLayer in activeLayers || organ.id == selectedOrgan?.id
  }

  val gridColor = if (isDark) Color(0xFF1F3247) else Color(0xFFDCE6EE)
  val cardBgTop = if (isDark) Color(0xFF0E1823) else Color(0xFFF3F8FB)
  val cardBgBottom = if (isDark) Color(0xFF132232) else Color(0xFFE7EFF5)
  val outlineStroke = if (isDark) Color(0xFF47627A) else Color(0xFF8AA2B5)

  BoxWithConstraints(
    modifier = modifier
      .clip(RoundedCornerShape(24.dp))
      .background(Brush.verticalGradient(listOf(cardBgTop, cardBgBottom)))
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
      .testTag("anatomy_canvas_container")
      .semantics {
        contentDescription = "Interactive layered human anatomy diagram. Tap organs to inspect details."
      },
    contentAlignment = Alignment.Center,
  ) {
    val useWidth = maxWidth / maxHeight < 0.60f
    val diagramModifier = if (useWidth) {
      Modifier
        .fillMaxWidth()
        .aspectRatio(0.60f)
    } else {
      Modifier
        .fillMaxHeight()
        .aspectRatio(0.60f)
    }

    BoxWithConstraints(modifier = diagramModifier) {
      val widthPx = constraints.maxWidth.toFloat()
      val heightPx = constraints.maxHeight.toFloat()

      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(activeLayers, selectedOrgan) {
            detectTapGestures { offset ->
              val nx = offset.x / size.width.toFloat()
              val ny = offset.y / size.height.toFloat()

              val candidateOrgans = AnatomyCatalog.organs.filter {
                it.primaryLayer in activeLayers || it.id == selectedOrgan?.id
              }
              val hit = candidateOrgans
                .map { organ -> organ to hypot(nx - organ.normX, ny - organ.normY) }
                .filter { (organ, dist) -> dist <= organ.hitRadiusNorm }
                .minByOrNull { it.second }
                ?.first

              if (hit != null) {
                onOrganSelected(hit)
              } else {
                // Fallback: nearest organ even if tap was slightly outside radius
                val nearAny = AnatomyCatalog.organs
                  .map { organ -> organ to hypot(nx - organ.normX, ny - organ.normY) }
                  .filter { (_, dist) -> dist <= 0.095f }
                  .minByOrNull { it.second }
                  ?.first
                if (nearAny != null) {
                  onOrganSelected(nearAny)
                }
              }
            }
          }
      ) {
        drawBlueprintGrid(gridColor)
        drawHumanSurfaceLayer(alpha = surfaceAlpha, isDark = isDark, outlineColor = outlineStroke)

        if (skeletalAlpha > 0.01f) {
          drawSkeletalLayer(alpha = skeletalAlpha, isSelectedFemur = selectedOrgan?.id == "femur")
        }
        if (muscularAlpha > 0.01f) {
          drawMuscularLayer(alpha = muscularAlpha, selectedId = selectedOrgan?.id)
        }
        if (organsAlpha > 0.01f) {
          drawVisceralOrgansLayer(alpha = organsAlpha, selectedId = selectedOrgan?.id)
        }
        if (neuroAlpha > 0.01f) {
          drawNeuroVascularLayer(alpha = neuroAlpha, selectedId = selectedOrgan?.id)
        }

        // Draw interactive target pins for visible organs
        visibleOrgans.forEach { organ ->
          val center = Offset(organ.normX * size.width, organ.normY * size.height)
          val isSelected = organ.id == selectedOrgan?.id
          val isExplored = organ.id in exploredOrganIds
          val pinColor = organ.category.accentColor

          if (isSelected) {
            drawCircle(
              color = pinColor.copy(alpha = pulseAlpha),
              radius = 18.dp.toPx() * pulseScale,
              center = center,
            )
            drawCircle(
              color = pinColor.copy(alpha = 0.25f),
              radius = 15.dp.toPx(),
              center = center,
            )
          }

          drawCircle(
            color = Color.White,
            radius = if (isSelected) 7.5.dp.toPx() else 5.5.dp.toPx(),
            center = center,
          )
          drawCircle(
            color = pinColor,
            radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
            center = center,
          )
          if (isExplored && !isSelected) {
            drawCircle(
              color = SurgicalTeal,
              radius = 7.dp.toPx(),
              center = center,
              style = Stroke(width = 1.4.dp.toPx()),
            )
          }
        }
      }

      // Floating callout pill for currently selected organ
      if (selectedOrgan != null && widthPx > 0f && heightPx > 0f) {
        val anchorX = (selectedOrgan.normX * widthPx).roundToInt()
        val anchorY = (selectedOrgan.normY * heightPx).roundToInt()
        val showOnLeft = selectedOrgan.normX > 0.54f
        val offsetX = if (showOnLeft) (anchorX - 150).coerceAtLeast(16) else (anchorX + 26).coerceAtMost((widthPx - 210).toInt())
        val offsetY = (anchorY - 46).coerceIn(16, (heightPx - 80).toInt())

        Surface(
          modifier = Modifier
            .offset { IntOffset(offsetX, offsetY) }
            .padding(2.dp),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
          tonalElevation = 6.dp,
          shadowElevation = 6.dp,
        ) {
          Text(
            text = selectedOrgan.name,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = selectedOrgan.category.accentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
    }
  }
}

private fun DrawScope.drawBlueprintGrid(gridColor: Color) {
  val step = 28.dp.toPx()
  var x = 0f
  while (x < size.width) {
    drawLine(gridColor.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    x += step
  }
  var y = 0f
  while (y < size.height) {
    drawLine(gridColor.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    y += step
  }
  // Vertical anatomical midline
  drawLine(
    color = gridColor,
    start = Offset(size.width * 0.5f, size.height * 0.02f),
    end = Offset(size.width * 0.5f, size.height * 0.98f),
    strokeWidth = 1.5f,
  )
}

private fun DrawScope.drawHumanSurfaceLayer(alpha: Float, isDark: Boolean, outlineColor: Color) {
  val w = size.width
  val h = size.height
  val bodyFill = (if (isDark) Color(0xFF283E54) else Color(0xFFD5E3EE)).copy(alpha = 0.52f * alpha)
  val bodyStroke = outlineColor.copy(alpha = 0.85f * alpha)

  val bodyPath = Path().apply {
    // Head & Neck
    moveTo(w * 0.50f, h * 0.032f)
    cubicTo(w * 0.585f, h * 0.032f, w * 0.61f, h * 0.092f, w * 0.575f, h * 0.132f)
    cubicTo(w * 0.555f, h * 0.152f, w * 0.548f, h * 0.160f, w * 0.552f, h * 0.184f)
    // Right shoulder & arm (viewer's right = anatomical left)
    cubicTo(w * 0.64f, h * 0.195f, w * 0.745f, h * 0.215f, w * 0.775f, h * 0.285f)
    lineTo(w * 0.825f, h * 0.445f)
    lineTo(w * 0.852f, h * 0.545f)
    cubicTo(w * 0.86f, h * 0.575f, w * 0.805f, h * 0.585f, w * 0.79f, h * 0.545f)
    lineTo(w * 0.735f, h * 0.415f)
    lineTo(w * 0.695f, h * 0.305f)
    // Torso right
    cubicTo(w * 0.688f, h * 0.365f, w * 0.655f, h * 0.435f, w * 0.675f, h * 0.520f)
    // Right hip & leg
    cubicTo(w * 0.695f, h * 0.575f, w * 0.672f, h * 0.685f, w * 0.652f, h * 0.785f)
    lineTo(w * 0.640f, h * 0.935f)
    cubicTo(w * 0.645f, h * 0.965f, w * 0.575f, h * 0.968f, w * 0.570f, h * 0.935f)
    lineTo(w * 0.552f, h * 0.745f)
    lineTo(w * 0.525f, h * 0.575f)
    // Pelvis crotch bridge
    lineTo(w * 0.475f, h * 0.575f)
    // Left leg
    lineTo(w * 0.448f, h * 0.745f)
    lineTo(w * 0.430f, h * 0.935f)
    cubicTo(w * 0.425f, h * 0.968f, w * 0.355f, h * 0.965f, w * 0.360f, h * 0.935f)
    lineTo(w * 0.348f, h * 0.785f)
    cubicTo(w * 0.328f, h * 0.685f, w * 0.305f, h * 0.575f, w * 0.325f, h * 0.520f)
    // Torso left
    cubicTo(w * 0.345f, h * 0.435f, w * 0.312f, h * 0.365f, w * 0.305f, h * 0.305f)
    // Left arm
    lineTo(w * 0.265f, h * 0.415f)
    lineTo(w * 0.210f, h * 0.545f)
    cubicTo(w * 0.195f, h * 0.585f, w * 0.140f, h * 0.575f, w * 0.148f, h * 0.545f)
    lineTo(w * 0.175f, h * 0.445f)
    lineTo(w * 0.225f, h * 0.285f)
    cubicTo(w * 0.255f, h * 0.215f, w * 0.360f, h * 0.195f, w * 0.448f, h * 0.184f)
    cubicTo(w * 0.452f, h * 0.160f, w * 0.445f, h * 0.152f, w * 0.425f, h * 0.132f)
    cubicTo(w * 0.390f, h * 0.092f, w * 0.415f, h * 0.032f, w * 0.50f, h * 0.032f)
    close()
  }

  drawPath(bodyPath, color = bodyFill)
  drawPath(
    bodyPath,
    color = bodyStroke,
    style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round),
  )
}

private fun DrawScope.drawSkeletalLayer(alpha: Float, isSelectedFemur: Boolean) {
  val w = size.width
  val h = size.height
  val bone = BoneIvory.copy(alpha = 0.92f * alpha)
  val boneBorder = BoneShadow.copy(alpha = 0.95f * alpha)
  val femurColor = if (isSelectedFemur) Color(0xFFFFD580) else bone

  // Cranial vault
  drawOval(
    color = bone.copy(alpha = 0.28f * alpha),
    topLeft = Offset(w * 0.425f, h * 0.042f),
    size = Size(w * 0.150f, h * 0.098f),
  )
  drawOval(
    color = boneBorder,
    topLeft = Offset(w * 0.425f, h * 0.042f),
    size = Size(w * 0.150f, h * 0.098f),
    style = Stroke(width = 2.dp.toPx()),
  )

  // Vertebral column
  for (i in 0..13) {
    val vy = h * (0.165f + i * 0.025f)
    drawRoundRect(
      color = bone,
      topLeft = Offset(w * 0.483f, vy),
      size = Size(w * 0.034f, h * 0.016f),
      cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
      color = boneBorder,
      topLeft = Offset(w * 0.483f, vy),
      size = Size(w * 0.034f, h * 0.016f),
      cornerRadius = CornerRadius(4f, 4f),
      style = Stroke(width = 1.dp.toPx()),
    )
  }

  // Clavicles
  drawLine(bone, Offset(w * 0.50f, h * 0.212f), Offset(w * 0.34f, h * 0.222f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
  drawLine(bone, Offset(w * 0.50f, h * 0.212f), Offset(w * 0.66f, h * 0.222f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)

  // Sternum
  drawRoundRect(
    color = bone,
    topLeft = Offset(w * 0.486f, h * 0.220f),
    size = Size(w * 0.028f, h * 0.125f),
    cornerRadius = CornerRadius(8f, 8f),
  )

  // Ribcage (6 stylized bilateral arcs)
  for (r in 0..5) {
    val ry = h * (0.232f + r * 0.022f)
    val spread = w * (0.125f + (if (r < 4) r * 0.014f else (5 - r) * 0.012f))
    val leftRib = Path().apply {
      moveTo(w * 0.486f, ry)
      cubicTo(w * 0.42f, ry - h * 0.01f, w * 0.50f - spread, ry + h * 0.01f, w * 0.50f - spread * 0.82f, ry + h * 0.026f)
    }
    val rightRib = Path().apply {
      moveTo(w * 0.514f, ry)
      cubicTo(w * 0.58f, ry - h * 0.01f, w * 0.50f + spread, ry + h * 0.01f, w * 0.50f + spread * 0.82f, ry + h * 0.026f)
    }
    drawPath(leftRib, boneBorder, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
    drawPath(rightRib, boneBorder, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
  }

  // Pelvic girdle
  val pelvisPath = Path().apply {
    moveTo(w * 0.44f, h * 0.50f)
    cubicTo(w * 0.35f, h * 0.485f, w * 0.34f, h * 0.555f, w * 0.41f, h * 0.568f)
    lineTo(w * 0.59f, h * 0.568f)
    cubicTo(w * 0.66f, h * 0.555f, w * 0.65f, h * 0.485f, w * 0.56f, h * 0.50f)
    close()
  }
  drawPath(pelvisPath, bone.copy(alpha = 0.72f * alpha))
  drawPath(pelvisPath, boneBorder, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))

  // Left & Right Arm Bones (Humerus + Radius/Ulna)
  drawLine(bone, Offset(w * 0.32f, h * 0.235f), Offset(w * 0.255f, h * 0.385f), strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)
  drawLine(bone, Offset(w * 0.255f, h * 0.385f), Offset(w * 0.205f, h * 0.525f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
  drawLine(bone, Offset(w * 0.68f, h * 0.235f), Offset(w * 0.745f, h * 0.385f), strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)
  drawLine(bone, Offset(w * 0.745f, h * 0.385f), Offset(w * 0.795f, h * 0.525f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)

  // Left Femur (Highlighted clickable organ!) & Right Femur
  val femurStroke = if (isSelectedFemur) 8.dp.toPx() else 6.5.dp.toPx()
  // Left Femur (viewer's left)
  drawCircle(femurColor, radius = 6.dp.toPx(), center = Offset(w * 0.395f, h * 0.565f))
  drawLine(femurColor, Offset(w * 0.395f, h * 0.565f), Offset(w * 0.415f, h * 0.742f), strokeWidth = femurStroke, cap = StrokeCap.Round)
  drawLine(boneBorder, Offset(w * 0.395f, h * 0.565f), Offset(w * 0.415f, h * 0.742f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
  // Right Femur
  drawCircle(bone, radius = 6.dp.toPx(), center = Offset(w * 0.605f, h * 0.565f))
  drawLine(bone, Offset(w * 0.605f, h * 0.565f), Offset(w * 0.585f, h * 0.742f), strokeWidth = 6.5.dp.toPx(), cap = StrokeCap.Round)

  // Tibiae
  drawLine(bone, Offset(w * 0.415f, h * 0.755f), Offset(w * 0.395f, h * 0.925f), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
  drawLine(bone, Offset(w * 0.585f, h * 0.755f), Offset(w * 0.605f, h * 0.925f), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
}

private fun DrawScope.drawMuscularLayer(alpha: Float, selectedId: String?) {
  val w = size.width
  val h = size.height
  val muscle = MuscleRose.copy(alpha = 0.45f * alpha)
  val bicepsColor = if (selectedId == "biceps") ArterialCoral.copy(alpha = 0.85f * alpha) else MuscleRose.copy(alpha = 0.68f * alpha)
  val diaphragmColor = if (selectedId == "diaphragm") ArterialCoral.copy(alpha = 0.90f * alpha) else MuscleRose.copy(alpha = 0.78f * alpha)

  // Pectorals
  drawOval(muscle, Offset(w * 0.35f, h * 0.225f), Size(w * 0.14f, h * 0.085f))
  drawOval(muscle, Offset(w * 0.51f, h * 0.225f), Size(w * 0.14f, h * 0.085f))

  // Biceps (left clickable + right mirror)
  drawOval(bicepsColor, Offset(w * 0.215f, h * 0.270f), Size(w * 0.075f, h * 0.110f))
  drawOval(muscle, Offset(w * 0.710f, h * 0.270f), Size(w * 0.075f, h * 0.110f))

  // Diaphragm dome
  val diaphragmPath = Path().apply {
    moveTo(w * 0.355f, h * 0.368f)
    cubicTo(w * 0.42f, h * 0.325f, w * 0.58f, h * 0.325f, w * 0.645f, h * 0.368f)
    cubicTo(w * 0.58f, h * 0.352f, w * 0.42f, h * 0.352f, w * 0.355f, h * 0.368f)
    close()
  }
  drawPath(diaphragmPath, diaphragmColor)

  // Quadriceps
  drawOval(muscle, Offset(w * 0.340f, h * 0.585f), Size(w * 0.115f, h * 0.155f))
  drawOval(muscle, Offset(w * 0.545f, h * 0.585f), Size(w * 0.115f, h * 0.155f))
}

private fun DrawScope.drawVisceralOrgansLayer(alpha: Float, selectedId: String?) {
  val w = size.width
  val h = size.height

  // Thyroid (Butterfly gland in anterior neck)
  val thyroidColor = ThyroidPlum.copy(alpha = (if (selectedId == "thyroid") 0.98f else 0.80f) * alpha)
  drawOval(thyroidColor, Offset(w * 0.465f, h * 0.158f), Size(w * 0.028f, h * 0.032f))
  drawOval(thyroidColor, Offset(w * 0.507f, h * 0.158f), Size(w * 0.028f, h * 0.032f))
  drawRect(thyroidColor, Offset(w * 0.488f, h * 0.168f), Size(w * 0.024f, h * 0.012f))

  // Lungs (Right & Left lobes)
  val lungFill = PulmonarySky.copy(alpha = (if (selectedId == "lungs") 0.85f else 0.56f) * alpha)
  val lungStroke = PulmonarySky.copy(alpha = 0.95f * alpha)
  val rightLung = Path().apply {
    moveTo(w * 0.465f, h * 0.232f)
    cubicTo(w * 0.365f, h * 0.228f, w * 0.340f, h * 0.310f, w * 0.355f, h * 0.352f)
    cubicTo(w * 0.395f, h * 0.362f, w * 0.455f, h * 0.348f, w * 0.472f, h * 0.332f)
    close()
  }
  val leftLung = Path().apply {
    moveTo(w * 0.535f, h * 0.232f)
    cubicTo(w * 0.635f, h * 0.228f, w * 0.660f, h * 0.310f, w * 0.645f, h * 0.352f)
    cubicTo(w * 0.605f, h * 0.362f, w * 0.558f, h * 0.348f, w * 0.545f, h * 0.332f)
    close()
  }
  drawPath(rightLung, lungFill)
  drawPath(leftLung, lungFill)
  drawPath(rightLung, lungStroke, style = Stroke(width = 1.6.dp.toPx()))
  drawPath(leftLung, lungStroke, style = Stroke(width = 1.6.dp.toPx()))

  // Heart (Mediastinum tilted left)
  val heartColor = ArterialCoral.copy(alpha = (if (selectedId == "heart") 1f else 0.88f) * alpha)
  val heartPath = Path().apply {
    moveTo(w * 0.505f, h * 0.268f)
    cubicTo(w * 0.465f, h * 0.260f, w * 0.455f, h * 0.305f, w * 0.525f, h * 0.335f)
    cubicTo(w * 0.575f, h * 0.320f, w * 0.580f, h * 0.265f, w * 0.530f, h * 0.265f)
    close()
  }
  drawPath(heartPath, heartColor)
  drawPath(heartPath, Color.White.copy(alpha = 0.65f * alpha), style = Stroke(width = 1.4.dp.toPx()))

  // Liver (RUQ wedge)
  val liverColor = HepaticBurgundy.copy(alpha = (if (selectedId == "liver") 0.96f else 0.80f) * alpha)
  val liverPath = Path().apply {
    moveTo(w * 0.360f, h * 0.378f)
    cubicTo(w * 0.435f, h * 0.365f, w * 0.525f, h * 0.382f, w * 0.530f, h * 0.398f)
    cubicTo(w * 0.470f, h * 0.422f, w * 0.405f, h * 0.452f, w * 0.358f, h * 0.432f)
    close()
  }
  drawPath(liverPath, liverColor)

  // Stomach (LUQ J-pouch)
  val stomachColor = Color(0xFFE07A5F).copy(alpha = (if (selectedId == "stomach") 0.98f else 0.82f) * alpha)
  val stomachPath = Path().apply {
    moveTo(w * 0.515f, h * 0.395f)
    cubicTo(w * 0.595f, h * 0.385f, w * 0.625f, h * 0.438f, w * 0.570f, h * 0.452f)
    cubicTo(w * 0.520f, h * 0.458f, w * 0.498f, h * 0.435f, w * 0.515f, h * 0.395f)
    close()
  }
  drawPath(stomachPath, stomachColor)

  // Spleen (Left lateral)
  val spleenColor = ProtectionEmerald.copy(alpha = (if (selectedId == "spleen") 0.98f else 0.78f) * alpha)
  drawOval(spleenColor, Offset(w * 0.618f, h * 0.395f), Size(w * 0.044f, h * 0.042f))

  // Kidneys (Retroperitoneal pair)
  val kidneyColor = RenalSienna.copy(alpha = (if (selectedId == "kidneys") 0.98f else 0.82f) * alpha)
  drawOval(kidneyColor, Offset(w * 0.415f, h * 0.452f), Size(w * 0.045f, h * 0.048f))
  drawOval(kidneyColor, Offset(w * 0.540f, h * 0.445f), Size(w * 0.045f, h * 0.048f))
}

private fun DrawScope.drawNeuroVascularLayer(alpha: Float, selectedId: String?) {
  val w = size.width
  val h = size.height

  // Brain
  val brainColor = NeuralIndigo.copy(alpha = (if (selectedId == "brain") 0.96f else 0.78f) * alpha)
  drawOval(brainColor, Offset(w * 0.435f, h * 0.048f), Size(w * 0.130f, h * 0.068f))
  drawLine(
    Color.White.copy(alpha = 0.55f * alpha),
    Offset(w * 0.50f, h * 0.052f),
    Offset(w * 0.50f, h * 0.112f),
    strokeWidth = 1.5.dp.toPx(),
  )

  // Spinal cord
  val cordColor = NerveGold.copy(alpha = (if (selectedId == "spinal_cord") 0.98f else 0.75f) * alpha)
  drawLine(cordColor, Offset(w * 0.50f, h * 0.116f), Offset(w * 0.50f, h * 0.485f), strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)

  // Peripheral nerve branches
  for (i in 0..4) {
    val ny = h * (0.23f + i * 0.05f)
    drawLine(cordColor.copy(alpha = 0.5f * alpha), Offset(w * 0.50f, ny), Offset(w * 0.38f, ny + h * 0.025f), strokeWidth = 1.3.dp.toPx())
    drawLine(cordColor.copy(alpha = 0.5f * alpha), Offset(w * 0.50f, ny), Offset(w * 0.62f, ny + h * 0.025f), strokeWidth = 1.3.dp.toPx())
  }

  // Thymus & Lymphatic nodes
  val lymphColor = ProtectionEmerald.copy(alpha = (if (selectedId == "thymus_nodes") 0.98f else 0.78f) * alpha)
  drawOval(lymphColor, Offset(w * 0.478f, h * 0.212f), Size(w * 0.044f, h * 0.032f))
  drawCircle(lymphColor, radius = 3.5.dp.toPx(), center = Offset(w * 0.455f, h * 0.185f))
  drawCircle(lymphColor, radius = 3.5.dp.toPx(), center = Offset(w * 0.545f, h * 0.185f))
  drawCircle(lymphColor, radius = 3.5.dp.toPx(), center = Offset(w * 0.345f, h * 0.255f))
  drawCircle(lymphColor, radius = 3.5.dp.toPx(), center = Offset(w * 0.655f, h * 0.255f))
}
