package com.openpaperlabs.bolimoli.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.progress.Goals
import com.openpaperlabs.bolimoli.core.progress.LessonGoal
import com.openpaperlabs.bolimoli.ui.theme.BoliCard
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight

private const val REWARD_LENGTH = 40

/** What the goals stand at, for the parent page and the child's sticker window. */
data class GoalStatus(
    val lesson: LessonGoal? = null,
    val lessonsFinished: Int = 0,
    /** Minutes a week the children try for together; 0 when there is none. */
    val togetherTarget: Int = 0,
    val togetherMinutes: Int = 0
)

/** The lines that say how far along each goal is; empty when there is no goal. */
@Composable
fun goalLines(status: GoalStatus): List<String> = buildList {
    status.lesson?.let { goal ->
        add(stringResource(R.string.ui_goal_progress, goal.done(status.lessonsFinished), goal.target))
        if (goal.reward.isNotBlank()) add(stringResource(R.string.ui_goal_then, goal.reward))
    }
    if (status.togetherTarget > 0) {
        add(stringResource(R.string.ui_together_progress, status.togetherMinutes, status.togetherTarget))
    }
}

/** A reward promised for a few lessons, and a weekly goal the children share. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalsCard(
    status: GoalStatus,
    severalChildren: Boolean,
    onLessonGoal: (LessonGoal?) -> Unit,
    onTogetherGoal: (Int) -> Unit
) {
    var reward by remember { mutableStateOf("") }
    var target by remember { mutableIntStateOf(Goals.LESSON_TARGETS.first()) }

    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ui_goal), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
            goalLines(status).forEach { Text(it, fontSize = 14.sp, color = BoliTextPrimaryLight) }
            if (status.lesson == null) {
                Text(stringResource(R.string.ui_goal_hint), fontSize = 14.sp, color = BoliTextSecondaryLight)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Goals.LESSON_TARGETS.forEach {
                        FilterChip(
                            selected = target == it,
                            onClick = { target = it },
                            label = { Text(stringResource(R.string.ui_goal_lessons, it)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = reward,
                    onValueChange = { reward = it.take(REWARD_LENGTH) },
                    label = { Text(stringResource(R.string.ui_goal_reward)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(onClick = {
                    onLessonGoal(LessonGoal(target, status.lessonsFinished, reward.trim()))
                    reward = ""
                }) {
                    Text(stringResource(R.string.ui_goal_set))
                }
            } else {
                TextButton(onClick = { onLessonGoal(null) }) { Text(stringResource(R.string.ui_goal_clear)) }
            }
            if (severalChildren) {
                Text(stringResource(R.string.ui_together), fontSize = 14.sp, color = BoliTextSecondaryLight)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf(0) + Goals.TOGETHER_MINUTES).forEach {
                        FilterChip(
                            selected = status.togetherTarget == it,
                            onClick = { onTogetherGoal(it) },
                            label = {
                                Text(if (it == 0) stringResource(R.string.ui_together_off) else stringResource(R.string.ui_together_minutes, it))
                            }
                        )
                    }
                }
            }
        }
    }
}
