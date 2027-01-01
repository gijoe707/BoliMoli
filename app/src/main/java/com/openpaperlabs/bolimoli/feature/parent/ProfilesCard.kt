package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.theme.AvatarBadge
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliNeutralTile
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.profile.ChildProfile
import com.openpaperlabs.bolimoli.feature.profile.ProfileEditorDialog
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

/**
 * Parent section card for managing child profiles: create, edit, delete, and switch.
 * Each profile keeps its own stars, streak and lesson progress.
 */
@Composable
fun ProfilesCard(
    profiles: List<ChildProfile>,
    activeProfileId: String?,
    onCreate: (name: String, avatar: String) -> Unit,
    onEdit: (id: String, name: String, avatar: String) -> Unit,
    onDelete: (id: String) -> Unit,
    onSwitch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ChildProfile?>(null) }
    var deleting by remember { mutableStateOf<ChildProfile?>(null) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ParentLines(ParentLabel.PROFILES)
            Text(
                text = stringResource(R.string.ui_profiles_hint),
                fontSize = 12.sp,
                fontFamily = KidsTamil,
                color = BoliTextSecondaryLight
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                profiles.forEach { profile ->
                    val isActive = profile.id == activeProfileId
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isActive) BoliChipIdle else BoliNeutralTile
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = BoliPurpleContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AvatarBadge(profile.avatar, 40.dp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BoliTextPrimaryLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isActive) {
                                    Text(
                                        text = stringResource(R.string.ui_active_now),
                                        fontSize = 12.sp,
                                        fontFamily = KidsTamil,
                                        color = BoliSuccessInk,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            IconButton(onClick = { editing = profile }) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.ui_edit_named, profile.name),
                                    tint = BoliPurple
                                )
                            }
                            IconButton(onClick = { deleting = profile }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = stringResource(R.string.ui_delete_named, profile.name),
                                    tint = BoliError
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showCreate = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoliPurple)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    ParentLines(
                        ParentLabel.ADD,
                        titleColor = Color.White,
                        subtitleColor = Color.White,
                        titleSize = 14.sp,
                        centered = true
                    )
                }
                if (profiles.size > 1) {
                    OutlinedButton(
                        onClick = onSwitch,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        ParentLines(ParentLabel.SWITCH, titleSize = 14.sp, centered = true)
                    }
                }
            }
        }
    }

    if (showCreate) {
        ProfileEditorDialog(
            initial = null,
            existing = profiles,
            onSave = { name, avatar ->
                showCreate = false
                onCreate(name, avatar)
            },
            onDismiss = { showCreate = false }
        )
    }

    editing?.let { profile ->
        ProfileEditorDialog(
            initial = profile,
            existing = profiles,
            onSave = { name, avatar ->
                editing = null
                onEdit(profile.id, name, avatar)
            },
            onDismiss = { editing = null }
        )
    }

    deleting?.let { profile ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = {
                Column {
                    Text(
                        "${parentLearning(ParentLabel.DELETE)} ${profile.name}?",
                        fontFamily = KidsTamil,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.ui_delete_named, profile.name),
                        fontFamily = KidsTamil,
                        fontSize = 12.sp
                    )
                }
            },
            text = {
                Text(
                    stringResource(R.string.ui_delete_profile_body, profile.name),
                    fontSize = 14.sp,
                    fontFamily = KidsTamil
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deleting = null
                        onDelete(profile.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BoliError)
                ) {
                    ParentLines(
                        ParentLabel.DELETE,
                        titleColor = Color.White,
                        subtitleColor = Color.White,
                        titleSize = 14.sp,
                        centered = true
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) {
                    ParentLines(ParentLabel.CANCEL, titleSize = 14.sp, centered = true)
                }
            }
        )
    }
}
