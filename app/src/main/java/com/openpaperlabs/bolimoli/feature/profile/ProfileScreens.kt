package com.openpaperlabs.bolimoli.feature.profile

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.profile.ChildProfile
import com.openpaperlabs.bolimoli.feature.parent.ParentLabel
import com.openpaperlabs.bolimoli.feature.parent.ParentLines
import com.openpaperlabs.bolimoli.feature.parent.parentLearning
import com.openpaperlabs.bolimoli.core.profile.ProfileLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressStore
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsChip
import com.openpaperlabs.bolimoli.ui.theme.KidsDepth
import com.openpaperlabs.bolimoli.ui.theme.KidsEnter
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.StreakLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.FlameIcon
import com.openpaperlabs.bolimoli.ui.theme.kidsFieldColors

@Composable
fun ProfileSelectScreen(
    profiles: List<ChildProfile>,
    onSelect: (String) -> Unit,
    onCreateFirst: (name: String, avatar: String) -> Unit,
    onCancel: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val today = ProgressLogic.today()
    val progressById = remember(profiles) {
        profiles.associate { it.id to ProgressStore(context, it.id, it.learningLanguageId).load() }
    }
    var showCreate by remember { mutableStateOf(false) }

    KidsEnter {
        Column(
            modifier = modifier
                .fillMaxSize()
                .kidsSky()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KiliMascot(mood = KiliMood.IDLE, modifier = Modifier.height(140.dp))
            KidsCard {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "யார் கற்கிறார்கள்?",
                        fontFamily = KidsTamil,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = BoliTextPrimaryLight,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.ui_who_learning),
                        fontFamily = KidsLatin,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = BoliTextSecondaryLight,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (profiles.isEmpty()) {
                KidsCard(modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "வரவேற்கிறோம்!",
                            fontFamily = KidsTamil,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = BoliTextPrimaryLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.ui_create_profile_hint),
                            fontFamily = KidsLatin,
                            fontSize = 16.sp,
                            color = BoliTextSecondaryLight,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        KidsButton(
                            label = stringResource(R.string.ui_create_profile),
                            onClick = { showCreate = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(profiles, key = { it.id }) { profile ->
                        val state = progressById[profile.id]
                        ProfileCard(
                            profile = profile,
                            stars = state?.totalStars ?: 0,
                            streak = state?.let { ProgressLogic.displayStreak(it, today) } ?: 0,
                            onClick = { onSelect(profile.id) }
                        )
                    }
                }
            }

            if (onCancel != null) {
                Spacer(modifier = Modifier.height(8.dp))
                KidsButton(
                    label = stringResource(R.string.ui_back),
                    onClick = onCancel,
                    container = androidx.compose.ui.graphics.Color.White,
                    lip = StageLip,
                    contentColor = BoliPurple,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showCreate) {
        ProfileEditorDialog(
            initial = null,
            existing = profiles,
            onSave = { name, avatar ->
                showCreate = false
                onCreateFirst(name, avatar)
            },
            onDismiss = { showCreate = false }
        )
    }
}

@Composable
private fun ProfileCard(
    profile: ChildProfile,
    stars: Int,
    streak: Int,
    onClick: () -> Unit
) {
    KidsCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(96.dp)
                        .background(StageLip, CircleShape)
                )
                Box(
                    Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(BoliPurpleContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profile.avatar, fontSize = 44.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = profile.name,
                fontFamily = KidsLatin,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = BoliTextPrimaryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KidsChip(
                    emoji = "",
                    label = "$streak",
                    container = androidx.compose.ui.graphics.Color.White,
                    lip = StageLip,
                    contentColor = BoliTextPrimaryLight,
                    leading = { FlameIcon(tint = StreakLip, modifier = Modifier.size(16.dp)) }
                )
                KidsChip(
                    emoji = "★",
                    label = "$stars",
                    container = BoliStarGold,
                    lip = StarLip,
                    contentColor = BoliStarInk
                )
            }
        }
    }
}

@Composable
fun ProfileEditorDialog(
    initial: ChildProfile?,
    existing: List<ChildProfile>,
    onSave: (name: String, avatar: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var avatar by remember { mutableStateOf(initial?.avatar ?: ProfileLogic.AVATARS.first()) }
    val error = ProfileLogic.validateName(name, existing, initial?.id)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            ParentLines(
                if (initial == null) ParentLabel.NEW_PROFILE else ParentLabel.EDIT_PROFILE
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(ProfileLogic.MAX_NAME_LENGTH) },
                    singleLine = true,
                    label = {
                        Text(
                            stringResource(R.string.ui_child_name),
                            fontFamily = KidsTamil
                        )
                    },
                    isError = error == ProfileLogic.NameError.DUPLICATE,
                    supportingText = {
                        if (error == ProfileLogic.NameError.DUPLICATE) {
                            Text(
                                stringResource(R.string.ui_name_used),
                                fontFamily = KidsTamil
                            )
                        }
                    },
                    colors = kidsFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(R.string.ui_picture),
                        fontFamily = KidsTamil,
                        fontSize = 16.sp,
                        color = BoliTextSecondaryLight
                    )
                    ProfileLogic.AVATARS.chunked(4).forEach { rowAvatars ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowAvatars.forEach { emoji ->
                                val selected = emoji == avatar
                                KidsDepth(
                                    container = if (selected) BoliPurpleContainer else BoliChipIdle,
                                    lip = if (selected) BoliPurpleLip else StageLip,
                                    circleSize = 56.dp,
                                    lipThickness = 5.dp,
                                    onClick = { avatar = emoji },
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                ) {
                                    Text(emoji, fontSize = 28.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            KidsButton(
                label = parentLearning(ParentLabel.SAVE),
                subtitle = stringResource(R.string.ui_save),
                onClick = { onSave(name.trim(), avatar) },
                enabled = error == null
            )
        },
        dismissButton = {
            KidsButton(
                label = parentLearning(ParentLabel.CANCEL),
                subtitle = stringResource(R.string.ui_cancel),
                onClick = onDismiss,
                container = androidx.compose.ui.graphics.Color.White,
                lip = StageLip,
                contentColor = BoliPurple
            )
        }
    )
}
