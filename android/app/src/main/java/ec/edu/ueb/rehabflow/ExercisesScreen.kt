package ec.edu.ueb.rehabflow

import android.graphics.BitmapFactory
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
private fun rememberAssetImage(assetPath: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(assetPath) {
        runCatching {
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }
}

@Composable
fun ExercisesScreen(exercises: List<Exercise>, speak: (String) -> Unit, stop: () -> Unit) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var transcript by rememberSaveable { mutableStateOf(false) }
    var captions by rememberSaveable { mutableStateOf(true) }
    val e = exercises[selected]

    Page("Ejercicios guiados", "Rutinas en video disponibles sin conexión con subtítulos, pasos y transcripción.") {
        Text("Sigue siempre las indicaciones de tu especialista y detén el ejercicio si sientes dolor agudo.")
        Text("Elige un ejercicio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        exercises.forEachIndexed { index, exercise ->
            ExerciseChoice(
                selected = selected == index,
                exercise = exercise
            ) {
                selected = index
                transcript = false
                stop()
            }
        }
        StatusBadge(
            label = "${e.level} · ${e.duration}",
            icon = Icons.Outlined.FitnessCenter,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(e.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Text("FisioOnline · ${e.author}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        key(e.file) { LocalVideo(e, captions) }
        Setting("Subtítulos", "Muestra el texto sincronizado debajo del video.", captions) { captions = it }
        Text(e.description)
        OutlinedButton(
            onClick = { transcript = !transcript },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { stateDescription = if (transcript) "Expandida" else "Contraída" }
        ) {
            Icon(if (transcript) Icons.Outlined.ExpandLess else Icons.Outlined.Description, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                if (transcript) "Ocultar transcripción y pasos" else "Leer transcripción y pasos",
                style = MaterialTheme.typography.titleSmall
            )
        }
        if (transcript) Panel {
            Text("Pasos clave del ejercicio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            e.steps.forEachIndexed { i, step ->
                Text("${i + 1}. $step")
            }
            HorizontalDivider()
            Text("Transcripción", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            Text(e.transcript)
            Action("Escuchar transcripción", { speak("${e.title}. ${e.transcript}") }, icon = Icons.AutoMirrored.Outlined.VolumeUp)
            OutlinedAction("Detener lectura", Icons.Outlined.StopCircle) { stop() }
        }
    }
}

@Composable
private fun ExerciseChoice(selected: Boolean, exercise: Exercise, onSelect: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val thumb = rememberAssetImage("ejercicios/${exercise.file}.jpg")
    Surface(
        Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (focused) 3.dp else if (selected) 2.dp else 1.dp,
            if (selected || focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            Modifier.padding(12.dp).heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb,
                    contentDescription = null,
                    modifier = Modifier.size(width = 76.dp, height = 56.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                RadioButton(selected = selected, onClick = null)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(exercise.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("${exercise.duration} · ${exercise.level}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (selected) {
                    Text(
                        "Seleccionado",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

data class Cue(val start: Long, val end: Long, val text: String)

fun parseVtt(text: String): List<Cue> = text.replace("\r", "").split(Regex("""\n\s*\n""")).mapNotNull { block ->
    val lines = block.trim().lines()
    val index = lines.indexOfFirst { "-->" in it }
    if (index < 0) null else {
        val parts = lines[index].split("-->")
        fun millis(value: String): Long {
            val a = value.trim().substringBefore(' ').split(':')
            return (a.reversed().mapIndexed { i, s ->
                s.toDouble() * when (i) {
                    0 -> 1000
                    1 -> 60000
                    else -> 3600000
                }
            }.sum()).toLong()
        }
        runCatching {
            Cue(
                millis(parts[0]),
                millis(parts[1]),
                lines.drop(index + 1).joinToString("\n").replace(Regex("<[^>]+>"), "")
            )
        }.getOrNull()
    }
}

@Composable
fun LocalVideo(exercise: Exercise, captions: Boolean) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    var video by remember { mutableStateOf<VideoView?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var hasStarted by rememberSaveable(exercise.file) { mutableStateOf(false) }
    var position by rememberSaveable(exercise.file) { mutableIntStateOf(0) }
    var duration by rememberSaveable(exercise.file) { mutableIntStateOf(0) }
    var ready by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf(false) }
    val poster = rememberAssetImage("ejercicios/${exercise.file}.jpg")
    val cues = remember(exercise.file) {
        parseVtt(context.assets.open("ejercicios/${exercise.file}.vtt").bufferedReader().use { it.readText() })
    }
    val resource = when (exercise.file) {
        "movilidad-hombro" -> R.raw.movilidad_hombro
        "fortalecimiento-rodilla" -> R.raw.fortalecimiento_rodilla
        else -> R.raw.respiracion_diafragmatica
    }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                position = video?.currentPosition ?: position
                video?.pause()
                isPlaying = false
            }
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose {
            lifecycle.lifecycle.removeObserver(observer)
            video?.stopPlayback()
        }
    }

    LaunchedEffect(video) {
        while (true) {
            kotlinx.coroutines.delay(150)
            video?.let {
                if (it.isPlaying) {
                    position = it.currentPosition
                    if (it.duration > 0) duration = it.duration
                    isPlaying = true
                } else {
                    isPlaying = false
                }
            }
        }
    }

    fun seekBy(deltaMs: Int) {
        val target = (position + deltaMs).coerceIn(0, if (duration > 0) duration else Int.MAX_VALUE)
        video?.seekTo(target)
        position = target
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    video = this
                    contentDescription = "Video: ${exercise.title}. Usa los controles etiquetados debajo."
                    setVideoURI("android.resource://${context.packageName}/$resource".toUri())
                    setOnPreparedListener { mp ->
                        ready = true
                        if (mp.duration > 0) duration = mp.duration
                        seekTo(position)
                    }
                    setOnCompletionListener {
                        isPlaying = false
                        position = 0
                        seekTo(0)
                    }
                    setOnErrorListener { _, _, _ ->
                        problem = true
                        isPlaying = false
                        true
                    }
                    // Labeled Compose controls provide keyboard and TalkBack access.
                }
            },
            modifier = Modifier.fillMaxSize(),
            onRelease = { it.stopPlayback() }
        )
        if (!hasStarted && !isPlaying && poster != null) {
            Image(
                bitmap = poster,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }

    if (problem) {
        Text(
            "No se pudo reproducir el video. Puedes consultar la transcripción completa.",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }

    if (captions) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            val caption = cues.filter { position.toLong() in it.start until it.end }.joinToString("\n") { it.text }
            Text(
                text = caption.ifEmpty {
                    if (isPlaying) "…" else "Subtítulos activados. Inicia el video para seguir el texto."
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }

    val progress = if (duration > 0) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).semantics {
                contentDescription = "Progreso del video: ${formatDuration(position)}"
            }
        )
        Text(
            text = if (duration > 0) "${formatDuration(position)} / ${formatDuration(duration)}" else "${formatDuration(position)} · ${exercise.duration}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = {
                if (video?.isPlaying == true) {
                    video?.pause()
                    isPlaying = false
                } else {
                    hasStarted = true
                    video?.start()
                    isPlaying = true
                }
            },
            enabled = ready && !problem,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        ) {
            Icon(if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, null, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isPlaying) "Pausar video" else "Reproducir video")
        }
        OutlinedButton(
            onClick = {
                video?.seekTo(0)
                position = 0
            },
            enabled = ready && !problem,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        ) {
            Icon(Icons.Outlined.Replay, null, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("Reiniciar video")
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = { seekBy(-10_000) },
            enabled = ready && !problem,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        ) {
            Icon(Icons.Outlined.Replay10, null, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("-10 s")
        }
        OutlinedButton(
            onClick = { seekBy(10_000) },
            enabled = ready && !problem,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        ) {
            Icon(Icons.Outlined.Forward10, null, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("+10 s")
        }
    }
}
