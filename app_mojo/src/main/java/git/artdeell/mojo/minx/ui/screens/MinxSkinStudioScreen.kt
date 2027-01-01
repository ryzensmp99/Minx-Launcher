package git.artdeell.mojo.minx.ui.screens

import androidx.compose.runtime.Composable
import git.artdeell.mojo.minx.MinxSkinPreset
import git.artdeell.mojo.minx.ui.MinxSkinStudioScreen as ActualSkinStudioScreen

@Composable
fun MinxSkinStudioScreen(
    activeSkinId: String,
    customSkinPath: String,
    onApplyPreset: (MinxSkinPreset) -> Unit,
    onUploadCustomPng: () -> Unit,
    onBack: () -> Unit
) {
    ActualSkinStudioScreen(
        activeSkinId = activeSkinId,
        customSkinPath = customSkinPath,
        onApplyPreset = onApplyPreset,
        onUploadCustomPng = onUploadCustomPng,
        onBack = onBack
    )
}
