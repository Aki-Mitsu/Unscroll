package app.unscroll.ui.settings

import app.unscroll.ui.theme.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AboutBlue = Color(0xFF2563EB)
private val AboutBlueTint = Color(0xFFE8EDFF)

@Composable
internal fun AboutUnscrollCard(version: String) {
    SettingsCard {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AboutAppMark()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Unscroll", color = Ink, style = CardTitleStyle.copy(fontWeight = FontWeight.Bold))
                    Surface(color = AboutBlueTint, shape = CircleShape) {
                        Text("v$version", color = AboutBlue, style = SmallLabelStyle.copy(fontSize = 8.sp), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                    }
                }
                Text("A student digital wellbeing app for mindful social media habits.", color = Muted, style = SupportingTextStyle.copy(lineHeight = 14.sp))
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 11.dp, end = 11.dp, bottom = 11.dp)
                .clip(RoundedCornerShape(12.dp)).background(AboutBlueTint)
                .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingsGlyph("privacy", Teal, Modifier.size(14.dp))
                Text("Private & On-Device", color = Ink, style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold))
            }
            Text("Monitoring data stays locally on your device. Nothing is uploaded or shared externally.", color = Muted, style = SmallLabelStyle.copy(lineHeight = 14.sp))
        }
    }
}

@Composable
private fun AboutAppMark() {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(UnscrollDimensions.HeaderBrandCornerRadius)).background(AboutBlue),
        contentAlignment = Alignment.Center
    ) {
        SettingsGlyph("brand", Color.White, Modifier.size(24.dp))
    }
}
