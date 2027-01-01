package git.artdeell.mojo.minx.ui.screens

import androidx.compose.runtime.Composable
import git.artdeell.mojo.minx.MinxControlLayout
import git.artdeell.mojo.minx.MinxGamepadBinding
import git.artdeell.mojo.minx.ui.MinxControlsEditorScreen as ActualControlsEditorScreen

@Composable
fun MinxControlsEditorScreen(
    layouts: List<MinxControlLayout>,
    activeLayoutId: String,
    gamepadBindings: List<MinxGamepadBinding>,
    connectedGamepads: List<String>,
    lastGamepadKeyLabel: String,
    onSelectLayout: (String) -> Unit,
    onUpdateLayout: (MinxControlLayout) -> Unit,
    onImportJson: () -> Unit,
    onExportJson: (MinxControlLayout) -> Unit,
    onBack: () -> Unit
) {
    ActualControlsEditorScreen(
        layouts = layouts,
        activeLayoutId = activeLayoutId,
        gamepadBindings = gamepadBindings,
        connectedGamepads = connectedGamepads,
        lastGamepadKeyLabel = lastGamepadKeyLabel,
        onSelectLayout = onSelectLayout,
        onUpdateLayout = onUpdateLayout,
        onImportJson = onImportJson,
        onExportJson = onExportJson,
        onBack = onBack
    )
}
