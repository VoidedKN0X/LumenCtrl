package com.vknxworks.lumenctrl.ui.editor

import com.vknxworks.lumenctrl.ui.ctrl.pulseBackground
import com.vknxworks.lumenctrl.R
import com.vknxworks.lumenctrl.tr
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewTimeline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vknxworks.lumenctrl.LumenViewModel
import com.vknxworks.lumenctrl.model.EditParams
import com.vknxworks.lumenctrl.model.Group
import com.vknxworks.lumenctrl.model.MixBand
import com.vknxworks.lumenctrl.model.Param
import com.vknxworks.lumenctrl.ui.ExportSheet
import com.vknxworks.lumenctrl.ui.ctrl.Ctrl
import com.vknxworks.lumenctrl.ui.ctrl.CtrlButton
import com.vknxworks.lumenctrl.ui.ctrl.CtrlButtonStyle
import com.vknxworks.lumenctrl.ui.ctrl.CtrlIconButton
import com.vknxworks.lumenctrl.ui.ctrl.CtrlMenu
import com.vknxworks.lumenctrl.ui.ctrl.CtrlMenuItem
import com.vknxworks.lumenctrl.ui.ctrl.CtrlNavPill
import com.vknxworks.lumenctrl.ui.ctrl.MonoLabel
import com.vknxworks.lumenctrl.ui.ctrl.NavItem

enum class Tool(private val labelText: Any) {
    PRESETS(R.string.presets), EDIT(R.string.edit), MASKS(R.string.masks), HEAL(R.string.heal),
    LAYERS(R.string.text_and_draw), CROP(R.string.crop);

    /** In the language the app is shown in right now (not the one it started in). */
    val label: String get() = com.vknxworks.lumenctrl.labelOf(labelText)
}

/** What a drag on the photo does in Text & draw. */
enum class LayerMode { TEXT, DRAW }

/** Heal: single spots, or brushing over a whole object to remove it. */
enum class HealMode { SPOT, REMOVE }

enum class Sheet { EXPORT, VERSIONS, HISTORY, INFO }

/** UI-only editor state (which tool, selections, pick modes). Edit data lives in the ViewModel. */
@Stable
class EditorState {
    var tool by mutableStateOf(Tool.EDIT)
    var group by mutableStateOf(Group.LIGHT)
    var selectedMask by mutableIntStateOf(-1)
    var selectedSpot by mutableIntStateOf(-1)
    var showMaskOverlay by mutableStateOf(true)
    var pickWhiteBalance by mutableStateOf(false)
    var pickFocus by mutableStateOf(false)
    var curveChannel by mutableIntStateOf(0)
    var mixBand by mutableStateOf(MixBand.RED)
    var healRadius by mutableFloatStateOf(0.04f)
    var showBefore by mutableStateOf(false)
    var sheet by mutableStateOf<Sheet?>(null)
    var vizHdr by mutableStateOf(false)
    var hdrView by mutableStateOf(false)
    var layerMode by mutableStateOf(LayerMode.TEXT)
    /** Id of the text or drawing layer being edited, or null. */
    var selectedLayer by mutableStateOf<String?>(null)
    var drawColor by mutableIntStateOf(com.vknxworks.lumenctrl.model.Overlay.WHITE)
    var drawWidth by mutableFloatStateOf(0.008f)
    var healMode by mutableStateOf(HealMode.SPOT)
    /** Brush strokes over the object to remove (x, y pairs in source uv), not yet applied. */
    val removeStrokes = androidx.compose.runtime.mutableStateListOf<List<Float>>()
    var removeRadius by mutableFloatStateOf(0.03f)
}

/** Made when shown: the names follow a change of the app's language. */
private fun toolItems() = listOf(
    NavItem(Tool.PRESETS.label, Icons.Outlined.AutoAwesome),
    NavItem(Tool.EDIT.label, Icons.Outlined.Tune),
    NavItem(Tool.MASKS.label, Icons.Outlined.Layers),
    NavItem(Tool.HEAL.label, Icons.Outlined.Healing),
    NavItem(Tool.LAYERS.label, Icons.Outlined.TextFields),
    NavItem(Tool.CROP.label, Icons.Outlined.Crop),
)

@Composable
fun EditorScreen(vm: LumenViewModel) {
    val c = Ctrl.colors
    val st = remember { EditorState() }
    val egg = com.vknxworks.lumenctrl.ui.ctrl.rememberEgg()
    val surprise = tr(R.string.egg_shake)
    // Easter egg: shake the phone while editing for a surprise look. Only a preview: the edit is not changed or
    // saved unless you tap Keep (then it's one undo step); Discard, any other edit or leaving the photo drops it.
    ShakeDetector {
        val r = kotlin.random.Random
        vm.previewShakeLook { p ->
            p.with(Param.TEMPERATURE, r.nextFloat() * 1.2f - 0.6f)
                .with(Param.TINT, r.nextFloat() * 0.8f - 0.4f)
                .with(Param.SATURATION, r.nextFloat() * 1.0f - 0.4f)
                .with(Param.CONTRAST, r.nextFloat() * 0.6f - 0.1f)
        }
        egg.fire(surprise, com.vknxworks.lumenctrl.ui.ctrl.EggKind.Disco)
    }
    val shake = vm.shakeLook
    if (shake != null && !shake.appliesTo(vm.params)) {
        // The edit changed in another way: the preview no longer applies, so it goes.
        androidx.compose.runtime.LaunchedEffect(shake) { vm.discardShakeLook() }
    }

    EditorFrame(
        panelHeight = 262.dp,
        top = { TopBar(vm, st) },
        picture = { ImageArea(vm, st, Modifier.fillMaxSize()) },
        below = { if (shake != null && shake.appliesTo(vm.params)) ShakeLookBar(vm, surprise) },
        panel = {
            when (st.tool) {
                Tool.PRESETS -> PresetPanel(vm)
                Tool.EDIT -> EditPanel(vm, st)
                Tool.MASKS -> MasksPanel(vm, st)
                Tool.HEAL -> HealPanel(vm, st)
                Tool.LAYERS -> LayersPanel(vm, st)
                Tool.CROP -> CropPanel(vm)
            }
        },
        bar = {
            CtrlNavPill(
                items = toolItems(), selected = st.tool.ordinal,
                onSelect = {
                    st.tool = Tool.entries[it]
                    st.pickWhiteBalance = false
                    st.pickFocus = false
                },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 12.dp),
            )
        },
    )

    when (st.sheet) {
        Sheet.EXPORT -> ExportSheet(
            initial = vm.settings.export, count = 1,
            onDismiss = { st.sheet = null },
            onExport = { opts, share -> vm.settings.updateExport(opts); vm.exportCurrent(opts, share); st.sheet = null },
        )
        Sheet.VERSIONS -> VersionsSheet(vm) { st.sheet = null }
        Sheet.HISTORY -> HistorySheet(vm) { st.sheet = null }
        Sheet.INFO -> InfoSheet(vm) { st.sheet = null }
        null -> Unit
    }
}

@Composable
private fun TopBar(vm: LumenViewModel, st: EditorState) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CtrlIconButton(Icons.AutoMirrored.Outlined.ArrowBack, tr(R.string.back_to_library), vm::close)
        Spacer(Modifier.size(10.dp))
        MonoLabel(vm.openPhoto?.meta?.name?.take(18) ?: "", Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            val ghost = CtrlButtonStyle.Ghost
            CtrlIconButton(Icons.AutoMirrored.Outlined.Undo, tr(R.string.undo), vm::undo, style = ghost, enabled = vm.canUndo, size = 40)
            CtrlIconButton(Icons.AutoMirrored.Outlined.Redo, tr(R.string.redo), vm::redo, style = ghost, enabled = vm.canRedo, size = 40)
            Box {
                CtrlIconButton(Icons.Outlined.MoreVert, tr(R.string.more_actions), { menu = true }, style = ghost, size = 40)
                CtrlMenu(menu, { menu = false }) {
                    CtrlMenuItem(tr(R.string.copy_settings), Icons.Outlined.ContentCopy) { vm.copySettings(); menu = false }
                    CtrlMenuItem(tr(R.string.paste_settings), Icons.Outlined.ContentPaste, enabled = vm.clipboard != null) { vm.pasteSettings(); menu = false }
                    CtrlMenuItem(tr(R.string.versions), Icons.Outlined.ViewTimeline) { st.sheet = Sheet.VERSIONS; menu = false }
                    CtrlMenuItem(tr(R.string.history), Icons.Outlined.History) { st.sheet = Sheet.HISTORY; menu = false }
                    CtrlMenuItem(tr(R.string.info), Icons.Outlined.Info) { st.sheet = Sheet.INFO; menu = false }
                    CtrlMenuItem(tr(R.string.reset_all), Icons.Outlined.RestartAlt) { vm.edit(tr(R.string.reset_all)) { EditParams() }; menu = false }
                }
            }
        }
        Spacer(Modifier.size(8.dp))
        CtrlIconButton(Icons.Outlined.Download, tr(R.string.export_or_share), { st.sheet = Sheet.EXPORT }, style = CtrlButtonStyle.Accent, enabled = vm.preview != null)
    }
}

/** Keep or Discard for the shake egg's preview look. */
@Composable
private fun ShakeLookBar(vm: LumenViewModel, label: String) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        androidx.compose.material3.Text(
            tr(R.string.shake_look_preview), Modifier.weight(1f),
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = Ctrl.colors.text,
        )
        CtrlButton(tr(R.string.shake_look_discard), onClick = vm::discardShakeLook, style = CtrlButtonStyle.Ghost)
        CtrlButton(tr(R.string.shake_look_keep), onClick = { vm.keepShakeLook(label) }, style = CtrlButtonStyle.Accent)
    }
}

/** Params shown as sliders for a group (hidden ones excluded). */
internal fun sliderParams(group: Group) = Param.entries.filter { it.group == group && it.ui }


/** Calls [onShake] on a firm shake (about 2.7 g), at most once every two seconds. Listens only while the editor is in front. */
@Composable
private fun ShakeDetector(onShake: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val latest = androidx.compose.runtime.rememberUpdatedState(onShake)
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        val sm = context.getSystemService(android.hardware.SensorManager::class.java)
        val sensor = sm?.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER)
        var last = 0L
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(e: android.hardware.SensorEvent) {
                val (x, y, z) = Triple(e.values[0], e.values[1], e.values[2])
                val g = kotlin.math.sqrt(x * x + y * y + z * z) / android.hardware.SensorManager.GRAVITY_EARTH
                val now = android.os.SystemClock.elapsedRealtime()
                if (g > 2.7f && now - last > 2000) { last = now; latest.value() }
            }
            override fun onAccuracyChanged(s: android.hardware.Sensor?, a: Int) {}
        }
        if (sensor != null) sm.registerListener(listener, sensor, android.hardware.SensorManager.SENSOR_DELAY_UI)
        onPauseOrDispose { sm?.unregisterListener(listener) }
    }
}
