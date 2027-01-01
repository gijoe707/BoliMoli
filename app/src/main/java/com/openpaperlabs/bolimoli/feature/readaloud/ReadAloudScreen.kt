package com.openpaperlabs.bolimoli.feature.readaloud

import com.openpaperlabs.bolimoli.feature.mascot.EmptyState
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import com.openpaperlabs.bolimoli.R
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.nav.NestedBackHandler
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import com.openpaperlabs.bolimoli.ui.theme.KidsStarRow
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.ItemProgress
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.ui.theme.BoliText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadAloudScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLesson: ((String) -> Unit)? = null,
    readingPosition: Int = 0,
    onReadingPositionChange: (Int) -> Unit = {},
    stories: List<ReadAloudStory>,
    /** The stories have a title and a summary for the interface language (only the built-in Tamil ones do). */
    hasEnglishText: Boolean,
    speechLocale: String,
    progress: ProgressState = ProgressState(),
    /** The story the saved position and stats belong to. */
    resumeStoryId: String? = null,
    onResumeStoryChange: (String) -> Unit = {},
    readingStats: ReadingStats = ReadingStats(),
    onReadingStatsChange: (ReadingStats) -> Unit = {},
    onPaceMeasured: (words: Int, millis: Long) -> Unit = { _, _ -> },
    onStoryCompleted: (storyId: String, stars: Int) -> Unit = { _, _ -> }
) {
    val storyLibrary = stories
    var selectedStory by rememberSaveable(stateSaver = androidx.compose.runtime.saveable.Saver(
        save = { it?.id },
        restore = { id -> storyLibrary.find { it.id == id } }
    )) { mutableStateOf<ReadAloudStory?>(null) }

    var gradeFilter by remember { mutableStateOf("All") }

    NestedBackHandler(enabled = selectedStory != null) {
        selectedStory = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(16.dp)
    ) {
        // The top bar already names the screen, so only an open story needs a title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                selectedStory?.let {
                    LearningDirection { Text(text = it.title, style = BoliText.tamilTitle, modifier = Modifier.fillMaxWidth()) }
                }
                if (selectedStory == null || needsInterfaceLine()) {
                    Text(
                        text = when {
                            selectedStory != null -> storyTitle(selectedStory!!)
                            hasEnglishText -> stringResource(R.string.ui_story_pick_grade)
                            else -> stringResource(R.string.ui_story_pick)
                        },
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedStory == null) {
            // One note when every story is a draft, otherwise a mark on each draft
            val allDrafts = storyLibrary.all { it.isDraft }
            if (allDrafts) {
                Text(
                    text = stringResource(R.string.ui_draft),
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            // Grade Filter Chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val grades = listOf("All", "Grade 1", "Grade 2", "Grade 3")
                grades.forEach { grade ->
                    val isSelected = gradeFilter == grade
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) BoliPurple else BoliPurpleContainer,
                        modifier = Modifier.clickable { gradeFilter = grade }
                    ) {
                        Text(
                            text = gradeLabel(grade),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else BoliPurpleDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val filteredStories = remember(gradeFilter, storyLibrary) {
                if (gradeFilter == "All") storyLibrary else storyLibrary.filter { it.gradeLevel == gradeFilter }
            }

            if (filteredStories.isEmpty()) {
                EmptyState(stringResource(R.string.ui_no_content))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredStories, key = { it.id }) { story ->
                        StoryCard(
                            story = story,
                            progress = PathProgress.activity(progress, ActivityKeys.story(story.id)),
                            markDraft = story.isDraft && !storyLibrary.all { it.isDraft },
                            onClick = {
                                // A different story starts from the top with a clean score.
                                if (story.id != resumeStoryId) {
                                    onResumeStoryChange(story.id)
                                    onReadingPositionChange(0)
                                    onReadingStatsChange(ReadingStats())
                                }
                                selectedStory = story
                            }
                        )
                    }
                }
            }
        } else {
            ReadAlongPlayer(
                sentences = selectedStory!!.sentences,
                onFinished = {
                    onReadingPositionChange(0)
                    onReadingStatsChange(ReadingStats())
                    selectedStory = null
                },
                initialStats = readingStats,
                onStatsChanged = onReadingStatsChange,
                onStarsEarned = { stars -> onStoryCompleted(selectedStory!!.id, stars) },
                onPaceMeasured = onPaceMeasured,
                questions = selectedStory!!.questions,
                listenFirst = true,
                onOpenLesson = onOpenLesson,
                initialPosition = readingPosition,
                onPositionChanged = onReadingPositionChange,
                speechLocale = speechLocale,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }
    }
}

@Composable
private fun StoryCard(
    story: ReadAloudStory,
    progress: ItemProgress,
    markDraft: Boolean,
    onClick: () -> Unit
) {
    KidsStage(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = BoliChipIdle
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(story.iconEmoji, fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BoliChipIdle
                    ) {
                        Text(
                            text = gradeLabel(story.gradeLevel),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoliTextSecondaryLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.ui_sentence_count, story.sentences.size),
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (markDraft) {
                    Text(
                        text = stringResource(R.string.ui_draft),
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }

                LearningDirection {
                    Text(
                        text = story.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BoliTextPrimaryLight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (needsInterfaceLine()) {
                    Text(
                        text = storyTitle(story),
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = storyAbout(story),
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )

                Spacer(modifier = Modifier.height(8.dp))

                KidsStarRow(progress.stars, starSize = 20.dp)
            }
            if (progress.done) {
                Spacer(modifier = Modifier.width(8.dp))
                KidsDoneTick(size = 28.dp)
            }
        }
    }
}

/** "All" and "Grade 2" are the filter keys; this is what the child sees. */
@Composable
private fun gradeLabel(grade: String): String =
    if (grade == "All") stringResource(R.string.ui_filter_all)
    else stringResource(R.string.ui_grade, grade.removePrefix("Grade "))

/** The story's name in the interface language. */
@Composable
private fun storyTitle(story: ReadAloudStory): String = when (story.id) {
    "story_crow_pitcher" -> stringResource(R.string.ui_story_crow_pitcher)
    "story_hare_tortoise" -> stringResource(R.string.ui_story_hare_tortoise)
    "story_lion_mouse" -> stringResource(R.string.ui_story_lion_mouse)
    "story_fox_grapes" -> stringResource(R.string.ui_story_fox_grapes)
    "story_clever_crow" -> stringResource(R.string.ui_story_clever_crow)
    else -> if (story.titleEnglish == story.gradeLevel) gradeLabel(story.gradeLevel) else story.titleEnglish
}

@Composable
private fun storyAbout(story: ReadAloudStory): String = when (story.id) {
    "story_crow_pitcher" -> stringResource(R.string.ui_story_crow_pitcher_about)
    "story_hare_tortoise" -> stringResource(R.string.ui_story_hare_tortoise_about)
    "story_lion_mouse" -> stringResource(R.string.ui_story_lion_mouse_about)
    "story_fox_grapes" -> stringResource(R.string.ui_story_fox_grapes_about)
    "story_clever_crow" -> stringResource(R.string.ui_story_clever_crow_about)
    else -> story.description
}
