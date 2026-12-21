package com.example.service

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.data.db.AppDatabase
import com.example.data.repository.DhikrRepository
import com.example.engine.ArabicTextGuard
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.launch

/**
 * Translucent Quick Tasbih Overlay (excludeFromRecents="true", taskAffinity="")
 * launched from the Android Quick Settings Tile for instant one-hand counting.
 */
class QuickTasbihActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = DhikrRepository(applicationContext, AppDatabase.getInstance(applicationContext))

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                val view = LocalView.current
                val phrases = remember {
                    listOf(
                        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ",
                        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
                        "أَسْتَغْفِرُ اللَّهَ العَظِيمَ وَأَتُوبُ إِلَيْهِ",
                        "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ"
                    )
                }
                var phraseIdx by remember { mutableIntStateOf(0) }
                var count by remember { mutableIntStateOf(0) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { finish() },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth()
                            .clickable(enabled = false) {},
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF1C1C1E)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تسبيح ذَكِّر السريع",
                                    color = Color(0xFF30D158),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row {
                                    IconButton(onClick = { count = 0 }) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", tint = Color(0x99EBEBF5))
                                    }
                                    IconButton(onClick = { finish() }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color(0x99EBEBF5))
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = phrases[phraseIdx],
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 36.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { phraseIdx = (phraseIdx + 1) % phrases.size }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                            Text(
                                text = "المس الذكر لتبديل الصيغة",
                                color = Color(0x99EBEBF5),
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(22.dp))
                            Box(
                                modifier = Modifier
                                    .size(164.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF30D158).copy(alpha = 0.18f))
                                    .clickable {
                                        count += 1
                                        view.performHapticFeedback(
                                            if (count % 33 == 0) HapticFeedbackConstants.CONFIRM
                                            else HapticFeedbackConstants.CLOCK_TICK
                                        )
                                        lifecycleScope.launch {
                                            if (phraseIdx == 0) {
                                                repo.recordDailyActivity(addSalawat = 1)
                                            } else {
                                                repo.recordDailyActivity(addAdhkar = 1)
                                            }
                                            WidgetUpdater.updateAllWidgets(applicationContext)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = ArabicTextGuard.toArabicDigits(count),
                                        color = Color.White,
                                        fontSize = 46.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "اضغط للتسبيح",
                                        color = Color(0xFF30D158),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}
