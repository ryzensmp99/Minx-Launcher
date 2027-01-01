package git.artdeell.mojo.minx.ui.screens

import androidx.compose.runtime.Composable
import git.artdeell.mojo.minx.DeviceRamInfo
import git.artdeell.mojo.minx.MinxAccount
import git.artdeell.mojo.minx.MinxSettings
import git.artdeell.mojo.minx.SidePanelType
import git.artdeell.mojo.minx.ui.MinxHomeScreen as ActualHomeScreen

@Composable
fun MinxHomeScreen(
    account: MinxAccount,
    settings: MinxSettings,
    ramInfo: DeviceRamInfo,
    activePanel: SidePanelType,
    statusMessage: String?,
    onVersionSelected: (String) -> Unit,
    onAccountUpdated: (MinxAccount) -> Unit,
    onOpenPanel: (SidePanelType) -> Unit,
    onOpenSkinStudio: () -> Unit,
    onOpenControlsEditor: () -> Unit,
    onPlayClicked: () -> Unit
) {
    ActualHomeScreen(
        account = account,
        settings = settings,
        ramInfo = ramInfo,
        activePanel = activePanel,
        statusMessage = statusMessage,
        onVersionSelected = onVersionSelected,
        onAccountUpdated = onAccountUpdated,
        onOpenPanel = onOpenPanel,
        onOpenSkinStudio = onOpenSkinStudio,
        onOpenControlsEditor = onOpenControlsEditor,
        onPlayClicked = onPlayClicked
    )
}
