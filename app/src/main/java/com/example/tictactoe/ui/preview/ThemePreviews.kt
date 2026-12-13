package com.example.tictactoe.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** Every configuration SPEC.md's acceptance checks need. Put it on every component preview. */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Hebrew RTL", showBackground = true, locale = "iw")
@Preview(name = "Font 200%", showBackground = true, fontScale = 2f)
@Preview(name = "Small phone", showBackground = true, widthDp = 320)
@Preview(name = "Tablet", showBackground = true, widthDp = 1280)
@Preview(name = "Landscape phone", showBackground = true, widthDp = 800, heightDp = 360)
annotation class ThemePreviews
