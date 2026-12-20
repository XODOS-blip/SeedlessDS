package com.seedlessds.app.emu

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.seedlessds.app.R
import kotlinx.coroutines.delay

/**
 * Creador que aparece en la pantalla de carga.
 *
 * [github] es el usuario de GitHub del que se descarga la foto de perfil
 * (https://github.com/<usuario>.png). Si es null, o si no hay internet, se muestra
 * un círculo con la inicial del nombre.
 *
 * Para usar una foto propia sin internet, copia una imagen a
 * app/src/main/res/drawable-nodpi/creator_<usuario>.png (en minúsculas y con "_" en
 * lugar de "-"; por ejemplo creator_xodos_blip.png). Tiene prioridad sobre la descarga.
 */
data class Creator(
    val name: String,
    @StringRes val role: Int,
    val github: String?,
)

object CreditsData {
    // EDITA ESTA LISTA para añadir o quitar nombres.
    val creators = listOf(
        Creator("SapphireRhodonite", R.string.credits_role_creator, "SapphireRhodonite"),
        Creator("Exophase y autores de DraStic", R.string.credits_role_drastic, null),
        Creator("XODOS-blip", R.string.credits_role_spanish, "XODOS-blip"),
    )
}

private const val LEAD_IN_MS = 600L
private const val PER_CREATOR_MS = 950L
private const val TAIL_MS = 900L

@Composable
fun CreditsLoadingScreen(onDone: () -> Unit) {
    val colors = seedless
    val creators = CreditsData.creators
    var shown by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    val total = LEAD_IN_MS + creators.size * PER_CREATOR_MS + TAIL_MS

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(total.toInt(), easing = LinearEasing))
    }
    LaunchedEffect(Unit) {
        delay(LEAD_IN_MS)
        repeat(creators.size) {
            shown = it + 1
            delay(PER_CREATOR_MS)
        }
        delay(TAIL_MS)
        onDone()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.bg)
            .pointerInput(Unit) { detectTapGestures { onDone() } },
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.credits_loading),
                color = colors.text,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.surface3),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress.value)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.red),
                )
            }
            Spacer(Modifier.height(36.dp))
            Text(
                stringResource(R.string.credits_title).uppercase(),
                color = colors.text3,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(18.dp))
            Column(
                Modifier.weight(1f).widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                creators.forEachIndexed { index, creator ->
                    AnimatedVisibility(
                        visible = index < shown,
                        enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 3 },
                    ) {
                        CreatorRow(creator)
                    }
                }
            }
            Text(
                stringResource(R.string.credits_tap_skip),
                color = colors.text3,
                fontFamily = Manrope,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CreatorRow(creator: Creator) {
    val colors = seedless
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(creator, 56.dp)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                creator.name,
                color = colors.text,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
            Text(
                stringResource(creator.role),
                color = colors.text2,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun Avatar(creator: Creator, size: androidx.compose.ui.unit.Dp) {
    val colors = seedless
    val context = LocalContext.current
    val modifier = Modifier
        .size(size)
        .clip(CircleShape)
        .border(2.dp, colors.line, CircleShape)

    @Composable
    fun Initial() {
        Box(modifier.background(colors.surface3), contentAlignment = Alignment.Center) {
            Text(
                creator.name.first().uppercase(),
                color = colors.text,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp,
            )
        }
    }

    val localRes = remember(creator.github) {
        creator.github?.let {
            val resName = "creator_" + it.lowercase().replace('-', '_')
            context.resources.getIdentifier(resName, "drawable", context.packageName)
        } ?: 0
    }
    when {
        localRes != 0 -> Image(
            painter = painterResource(localRes),
            contentDescription = creator.name,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
        creator.github != null -> SubcomposeAsyncImage(
            model = "https://github.com/${creator.github}.png?size=200",
            contentDescription = creator.name,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = { Initial() },
            error = { Initial() },
        )
        else -> Initial()
    }
}
