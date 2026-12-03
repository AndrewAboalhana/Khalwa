package com.aa.khalwa.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aa.khalwa.resources.Res
import com.aa.khalwa.resources.amiri_regular
import com.aa.khalwa.resources.cairo
import org.jetbrains.compose.resources.Font

/** Cairo is a variable font (wght axis); each weight is the same file with a different variation. */
@Composable
fun cairoFamily(): FontFamily = FontFamily(
    listOf(
        FontWeight.Normal,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
    ).map { w ->
        Font(Res.font.cairo, weight = w, variationSettings = FontVariation.Settings(FontVariation.weight(w.weight)))
    },
)

@Composable
fun amiriFamily(): FontFamily = FontFamily(Font(Res.font.amiri_regular, FontWeight.Normal))

@Immutable
class KhalwaTypography(
    ui: FontFamily = FontFamily.Default,
    val scripture: FontFamily = FontFamily.Serif,
) {
    val heroNumber = TextStyle(fontFamily = ui, fontSize = 72.sp, lineHeight = 72.sp, fontWeight = FontWeight.ExtraBold)
    val titleL = TextStyle(fontFamily = ui, fontSize = 28.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
    val titleM = TextStyle(fontFamily = ui, fontSize = 20.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
    val body = TextStyle(fontFamily = ui, fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal)
    val bodyS = TextStyle(fontFamily = ui, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)
    val label = TextStyle(fontFamily = ui, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
    val verseNum = TextStyle(fontFamily = ui, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)

    /** Reader text. User scale 18-36sp; line height keeps the 46/24 ratio. */
    fun verse(size: Float = 24f) = TextStyle(
        fontFamily = scripture, fontSize = size.sp, lineHeight = (size * 46f / 24f).sp, fontWeight = FontWeight.Normal,
    )
}
