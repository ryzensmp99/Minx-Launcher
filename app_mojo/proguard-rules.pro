# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\tools\adt-bundle-windows-x86_64-20131030\sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# We use Reflection on the builder to avoid creating too many objects
 -keep class net.objecthunter.exp4j.ExpressionBuilder**
 -keepclassmembers class net.objecthunter.exp4j.ExpressionBuilder** {
    *;
 }
# Option screens
 -keep class git.artdeell.mojo.prefs.screens** {*;}

# File dialog bridge: methods are looked up by name from native code
 -keep class git.artdeell.mojo.game.platform.dialog.FileDialogBridge { *; }
 -keep class git.artdeell.mojo.game.platform.dialog.SDLFileDialogHandler { *; }

# Home screen tiles are saved as JSON with Gson, the field names must stay
 -keep class git.artdeell.mojo.home.HomeTile { *; }

# Minx-Launcher (Minx Edition) models, Gson serialization, and Compose bridge
 -keep class git.artdeell.mojo.minx.data.** { *; }
 -keepclassmembers class git.artdeell.mojo.minx.data.** { *; }
 -keep class git.artdeell.mojo.minx.MinxLaunchContract { *; }
 -keep class git.artdeell.mojo.minx.MinxLauncherActivity { *; }
 -keep class git.artdeell.mojo.minx.MinxBranding { *; }
 -keep class git.artdeell.mojo.minx.perf.** { *; }
 -keep class git.artdeell.mojo.minx.managers.** { *; }
