package com.example.ui.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.QuizRepository
import com.example.data.UserProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MorphAddedColor
import com.example.ui.theme.MorphRemovedColor

@Composable
fun QuizScreen(
    progress: UserProgress,
    onQuizCompleted: (correctIds: Set<String>, percent: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedChapterFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All
    val filteredQuestions = remember(selectedChapterFilter) {
        if (selectedChapterFilter == 0) QuizRepository.questions
        else QuizRepository.questions.filter { it.chapterNumber == selectedChapterFilter }
    }

    var currentIndex by rememberSaveable(selectedChapterFilter) { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable(selectedChapterFilter, currentIndex) { mutableStateOf<Int?>(null) }
    var correctIdsInRun by remember(selectedChapterFilter) { mutableStateOf(setOf<String>()) }
    var isFinished by rememberSaveable(selectedChapterFilter) { mutableStateOf(false) }

    val safeIndex = currentIndex.coerceIn(0, (filteredQuestions.size - 1).coerceAtLeast(0))
    val question = filteredQuestions.getOrNull(safeIndex)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Bilgi Testi & Pekiştirme",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Her cevaptan sonra Gonzalez & Woods kaynaklı sade açıklamayı incele.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Mastery Summary Strip
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Çözülen Benzersiz Soru",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${progress.masteredQuestions.size} / ${QuizRepository.questions.size}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "En İyi: %${progress.bestQuizPercent}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Chapter Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedChapterFilter == 0,
                    onClick = {
                        selectedChapterFilter = 0
                        currentIndex = 0
                        selectedOption = null
                        correctIdsInRun = emptySet()
                        isFinished = false
                    },
                    label = { Text("Tüm Bölümler (${QuizRepository.questions.size})") }
                )
                for (ch in 1..9) {
                    FilterChip(
                        selected = selectedChapterFilter == ch,
                        onClick = {
                            selectedChapterFilter = ch
                            currentIndex = 0
                            selectedOption = null
                            correctIdsInRun = emptySet()
                            isFinished = false
                        },
                        label = { Text("Bölüm $ch") }
                    )
                }
            }
        }

        if (isFinished) {
            val percent = if (filteredQuestions.isEmpty()) 0
            else (correctIdsInRun.size * 100) / filteredQuestions.size
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = "Test Tamamlandı!",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "${correctIdsInRun.size} / ${filteredQuestions.size} Doğru (%$percent)",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = when {
                                percent >= 85 -> "Harika! Dijital görüntü işleme kavramlarına üst düzey hâkimsin."
                                percent >= 60 -> "Güzel gidiyorsun! Yanlış yaptığın başlıkları Laboratuvar'da canlı deneyerek pekiştirebilirsin."
                                else -> "Sorun değil! Dersler sekmesindeki 'Sıfırdan Basit Anlatım' kartlarına göz atıp tekrar dene."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                currentIndex = 0
                                selectedOption = null
                                correctIdsInRun = emptySet()
                                isFinished = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_restart_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Testi Tekrar Çöz")
                        }
                    }
                }
            }
        } else if (question != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "Bölüm ${question.chapterNumber} · ${question.chapterTitleTr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Soru ${safeIndex + 1} / ${filteredQuestions.size}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (safeIndex + 1).toFloat() / filteredQuestions.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        Text(
                            text = question.questionTr,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (question.formulaHint != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "İpucu: ${question.formulaHint}",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        val answered = selectedOption != null
                        question.optionsTr.forEachIndexed { idx, optionText ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == question.correctIndex
                            val borderColor = when {
                                !answered -> MaterialTheme.colorScheme.outlineVariant
                                isCorrect -> MorphAddedColor
                                isSelected -> MorphRemovedColor
                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            }
                            val bgColor = when {
                                !answered -> MaterialTheme.colorScheme.surface
                                isCorrect -> MorphAddedColor.copy(alpha = 0.14f)
                                isSelected -> MorphRemovedColor.copy(alpha = 0.14f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                            }

                            Surface(
                                onClick = {
                                    if (!answered) {
                                        selectedOption = idx
                                        if (idx == question.correctIndex) {
                                            correctIdsInRun = correctIdsInRun + question.id
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(if (answered && (isCorrect || isSelected)) 2.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val letter = listOf("A", "B", "C", "D").getOrElse(idx) { "?" }
                                    Text(
                                        text = "$letter)",
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (answered && isCorrect) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Doğru", tint = MorphAddedColor, modifier = Modifier.size(20.dp))
                                    } else if (answered && isSelected) {
                                        Icon(Icons.Filled.Error, contentDescription = "Yanlış", tint = MorphRemovedColor, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        if (answered) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Açıklama · ${question.bookRef}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = question.explanationTr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (safeIndex < filteredQuestions.lastIndex) {
                                    Button(
                                        onClick = {
                                            currentIndex = safeIndex + 1
                                            selectedOption = null
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quiz_next_button")
                                    ) {
                                        Text("Sonraki Soru")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            val pct = (correctIdsInRun.size * 100) / filteredQuestions.size
                                            onQuizCompleted(correctIdsInRun, pct)
                                            isFinished = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quiz_finish_button")
                                    ) {
                                        Text("Sonucu Gör")
                                    }
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    if (safeIndex < filteredQuestions.lastIndex) {
                                        currentIndex = safeIndex + 1
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Bu Soruyu Atla")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
