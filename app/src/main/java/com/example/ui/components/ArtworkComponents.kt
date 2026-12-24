package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AudioArtworkCache
import com.example.data.ArtworkType
import com.example.data.Song
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.AvatarHair
import com.example.ui.theme.AvatarShirt
import com.example.ui.theme.AvatarSkin
import com.example.ui.theme.ElectricBottom
import com.example.ui.theme.ElectricTop
import com.example.ui.theme.FocusBottom
import com.example.ui.theme.FocusTop
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.GoldCrownDeep
import com.example.ui.theme.HappyBgBottom
import com.example.ui.theme.HappyBgTop
import com.example.ui.theme.HappyInk
import com.example.ui.theme.HappyYellow
import com.example.ui.theme.HappyYellowShadow
import com.example.ui.theme.LavenderSecondary
import com.example.ui.theme.OnImageWhite
import com.example.ui.theme.PartyBottom
import com.example.ui.theme.PartyTop
import com.example.ui.theme.RoadTripGold
import com.example.ui.theme.RoadTripGround
import com.example.ui.theme.RoadTripSky
import com.example.ui.theme.RoadTripSunset
import com.example.ui.theme.WorkoutBottom
import com.example.ui.theme.WorkoutTop

@Composable
fun ArtworkImage(
    artwork: ArtworkType,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    when (artwork) {
        ArtworkType.DEFAULT -> Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary)),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Headphones,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.fillMaxSize(0.48f),
            )
        }

        ArtworkType.DREAMY_ESCAPE -> Image(
            painter = painterResource(id = R.drawable.img_dreamy_escape),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )

        ArtworkType.NEON_HEADPHONES -> Image(
            painter = painterResource(id = R.drawable.img_neon_headphones),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )

        ArtworkType.CHILL_PALMS -> Image(
            painter = painterResource(id = R.drawable.img_chill_palms),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )

        ArtworkType.FAVORITES_HEART -> Image(
            painter = painterResource(id = R.drawable.img_favorites_heart),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )

        ArtworkType.WORKOUT_HIT -> Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(WorkoutTop, Color(0xFF8EA8F5), WorkoutBottom),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OnImageWhite.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.72f, h * 0.25f),
                    radius = w * 0.65f,
                ),
                center = Offset(w * 0.72f, h * 0.25f),
                radius = w * 0.65f,
            )
            val pulse = Path().apply {
                moveTo(w * 0.08f, h * 0.62f)
                lineTo(w * 0.28f, h * 0.62f)
                lineTo(w * 0.39f, h * 0.34f)
                lineTo(w * 0.52f, h * 0.76f)
                lineTo(w * 0.65f, h * 0.28f)
                lineTo(w * 0.75f, h * 0.62f)
                lineTo(w * 0.92f, h * 0.62f)
            }
            drawPath(
                path = pulse,
                color = OnImageWhite.copy(alpha = 0.92f),
                style = Stroke(width = w * 0.065f, cap = StrokeCap.Round),
            )
            drawCircle(
                color = LavenderSecondary,
                radius = w * 0.06f,
                center = Offset(w * 0.65f, h * 0.28f),
            )
            drawCircle(
                color = OnImageWhite.copy(alpha = 0.35f),
                radius = w * 0.14f,
                center = Offset(w * 0.2f, h * 0.22f),
            )
        }

        ArtworkType.ROAD_TRIP -> Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(RoadTripSky, RoadTripSunset, RoadTripGold),
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OnImageWhite, RoadTripGold, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.54f),
                    radius = w * 0.4f,
                ),
                center = Offset(w * 0.5f, h * 0.54f),
                radius = w * 0.4f,
            )
            val mountains = Path().apply {
                moveTo(0f, h * 0.64f)
                lineTo(w * 0.22f, h * 0.48f)
                lineTo(w * 0.4f, h * 0.59f)
                lineTo(w * 0.65f, h * 0.46f)
                lineTo(w * 0.85f, h * 0.57f)
                lineTo(w, h * 0.5f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = mountains, color = RoadTripGround.copy(alpha = 0.85f))
            val road = Path().apply {
                moveTo(w * 0.44f, h * 0.6f)
                lineTo(w * 0.56f, h * 0.6f)
                lineTo(w * 0.92f, h)
                lineTo(w * 0.08f, h)
                close()
            }
            drawPath(path = road, color = RoadTripGround)
            drawLine(
                color = RoadTripGold.copy(alpha = 0.9f),
                start = Offset(w * 0.5f, h * 0.63f),
                end = Offset(w * 0.5f, h * 0.96f),
                strokeWidth = w * 0.035f,
                cap = StrokeCap.Round,
            )
            drawCircle(OnImageWhite.copy(alpha = 0.85f), radius = w * 0.038f, center = Offset(w * 0.38f, h * 0.8f))
            drawCircle(OnImageWhite.copy(alpha = 0.85f), radius = w * 0.038f, center = Offset(w * 0.62f, h * 0.8f))
        }

        ArtworkType.HAPPY_MOOD -> Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(colors = listOf(HappyBgTop, HappyBgBottom)),
            )
            drawCircle(OnImageWhite.copy(alpha = 0.45f), radius = w * 0.25f, center = Offset(w * 0.14f, h * 0.2f))
            drawCircle(OnImageWhite.copy(alpha = 0.35f), radius = w * 0.2f, center = Offset(w * 0.88f, h * 0.82f))
            val faceCenter = Offset(w * 0.5f, h * 0.52f)
            val faceRadius = w * 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OnImageWhite.copy(alpha = 0.9f), HappyYellow, HappyYellowShadow),
                    center = Offset(faceCenter.x - faceRadius * 0.32f, faceCenter.y - faceRadius * 0.34f),
                    radius = faceRadius * 1.35f,
                ),
                center = faceCenter,
                radius = faceRadius,
            )
            drawCircle(HappyInk, radius = faceRadius * 0.11f, center = Offset(faceCenter.x - faceRadius * 0.32f, faceCenter.y - faceRadius * 0.16f))
            drawCircle(HappyInk, radius = faceRadius * 0.11f, center = Offset(faceCenter.x + faceRadius * 0.32f, faceCenter.y - faceRadius * 0.16f))
            drawArc(
                color = HappyInk,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(faceCenter.x - faceRadius * 0.46f, faceCenter.y - faceRadius * 0.2f),
                size = Size(faceRadius * 0.92f, faceRadius * 0.72f),
                style = Stroke(width = w * 0.048f, cap = StrokeCap.Round),
            )
        }

        ArtworkType.MIDNIGHT_FOCUS -> Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(FocusTop, FocusBottom, Color(0xFFA7B5F8)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            for (i in 1..4) {
                drawCircle(
                    color = OnImageWhite.copy(alpha = 0.55f - i * 0.1f),
                    radius = w * (0.14f * i),
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = w * 0.025f),
                )
            }
            drawCircle(LavenderSecondary, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.5f))
        }

        ArtworkType.SOLAR_PARTY -> Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(PartyTop, LavenderSecondary, PartyBottom),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OnImageWhite.copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(w * 0.35f, h * 0.3f),
                    radius = w * 0.55f,
                ),
                center = Offset(w * 0.35f, h * 0.3f),
                radius = w * 0.55f,
            )
            val barHeights = listOf(0.32f, 0.58f, 0.44f, 0.72f, 0.4f)
            val barWidth = w * 0.085f
            val gap = w * 0.06f
            val startX = (w - (barHeights.size * barWidth + (barHeights.size - 1) * gap)) / 2f
            barHeights.forEachIndexed { idx, frac ->
                val barH = h * frac
                drawRoundRect(
                    color = OnImageWhite.copy(alpha = 0.9f),
                    topLeft = Offset(startX + idx * (barWidth + gap), (h - barH) / 2f),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            }
        }

        ArtworkType.ELECTRIC_NIGHT -> Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(ElectricTop, ElectricBottom, LavenderSecondary),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            val bolt = Path().apply {
                moveTo(w * 0.58f, h * 0.14f)
                lineTo(w * 0.28f, h * 0.54f)
                lineTo(w * 0.5f, h * 0.54f)
                lineTo(w * 0.4f, h * 0.88f)
                lineTo(w * 0.74f, h * 0.44f)
                lineTo(w * 0.52f, h * 0.44f)
                close()
            }
            drawPath(path = bolt, color = OnImageWhite.copy(alpha = 0.95f))
        }
    }
}

@Composable
fun SongArtworkImage(
    song: Song,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmap by produceState<android.graphics.Bitmap?>(initialValue = null, key1 = song.uri) {
        value = AudioArtworkCache.load(context, song.uri)
    }
    val artworkBitmap = bitmap
    if (artworkBitmap != null) {
        Image(
            bitmap = artworkBitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        ArtworkImage(
            artwork = ArtworkType.DEFAULT,
            contentDescription = contentDescription,
            modifier = modifier,
        )
    }
}

@Composable
fun UserAvatarBadge(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(p.accentSecondary, p.accentSoft, p.accentPrimary),
                ),
            )
            .border(width = 1.5.dp, color = p.glassBorderGlow, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            drawCircle(AvatarShirt, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.92f))
            drawCircle(AvatarSkin, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.44f))
            drawArc(
                color = AvatarHair,
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = Offset(w * 0.26f, h * 0.2f),
                size = Size(w * 0.48f, h * 0.4f),
            )
            drawArc(
                color = AvatarHair.copy(alpha = 0.7f),
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(w * 0.41f, h * 0.44f),
                size = Size(w * 0.18f, h * 0.11f),
                style = Stroke(width = w * 0.03f, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun GoldCrownBadge(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val crown = Path().apply {
                moveTo(w * 0.12f, h * 0.74f)
                lineTo(w * 0.18f, h * 0.3f)
                lineTo(w * 0.38f, h * 0.5f)
                lineTo(w * 0.5f, h * 0.2f)
                lineTo(w * 0.62f, h * 0.5f)
                lineTo(w * 0.82f, h * 0.3f)
                lineTo(w * 0.88f, h * 0.74f)
                close()
            }
            drawPath(
                path = crown,
                brush = Brush.verticalGradient(colors = listOf(GoldCrown, GoldCrownDeep)),
            )
            drawRoundRect(
                color = GoldCrownDeep,
                topLeft = Offset(w * 0.12f, h * 0.76f),
                size = Size(w * 0.76f, h * 0.12f),
                cornerRadius = CornerRadius(h * 0.06f, h * 0.06f),
            )
            drawCircle(OnImageWhite, radius = w * 0.05f, center = Offset(w * 0.5f, h * 0.2f))
        }
    }
}
