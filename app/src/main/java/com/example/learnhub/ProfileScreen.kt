package com.example.learnhub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.learnhub.data.UserEntity
import com.example.learnhub.observability.AnalyticsManager
import com.example.learnhub.observability.CrashlyticsConsentManager
import com.example.learnhub.ui.theme.*

@Composable
fun ProfileScreen(
    user: UserEntity?,
    onSave: (String, String, String) -> Unit,
    onBack: () -> Unit,
    isSaving: Boolean = false,
    saveSuccess: Boolean = false,
    saveError: String? = null,
    onClearStatus: () -> Unit = {},
    onLogout: (() -> Unit)? = null
) {
    var name by remember(user?.id) {
        mutableStateOf(user?.name ?: "")
    }

    var phone by remember(user?.id) {
        mutableStateOf(user?.phone ?: "")
    }

    var bio by remember(user?.id) {
        mutableStateOf(user?.bio ?: "")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        LearnHubTopBar(
            title = "My Profile",
            subtitle = "Manage your personal information",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (user == null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceTint,
                border = BorderStroke(1.dp, OutlineBorder)
            ) {
                Text(
                    text = "No user profile found.",
                    modifier = Modifier.padding(20.dp),
                    color = NavyAbyss
                )
            }
        } else {
            // Gradient Navy Profile Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = RoyalNavy
            ) {
                Row(
                    modifier = Modifier
                        .background(HeroNavyGradient)
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(IceSky),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name.firstOrNull()?.uppercase() ?: "S",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyAbyss
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name.ifBlank { "Student" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceSky
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = PureWhite.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Role: ${user.role}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = IceSky,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, OutlineBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            onClearStatus()
                        },
                        label = { Text("Full Name") },
                        leadingIcon = { PersonIcon(tint = SteelBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = learnHubTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = user.email,
                        onValueChange = {},
                        label = { Text("Email Address") },
                        leadingIcon = { EmailIcon(tint = MistBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = learnHubTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            onClearStatus()
                        },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = learnHubTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = bio,
                        onValueChange = {
                            bio = it
                            onClearStatus()
                        },
                        label = { Text("About Me") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = learnHubTextFieldColors()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val context = LocalContext.current

            var analyticsConsent by remember {
                mutableStateOf(AnalyticsManager.hasUserConsented(context))
            }

            var crashlyticsConsent by remember {
                mutableStateOf(
                    CrashlyticsConsentManager.hasUserConsented(context)
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, OutlineBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Text(
                        text = stringResource(R.string.privacy_analytics_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NavyAbyss
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.privacy_analytics_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelBlue
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Analytics consent
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.privacy_analytics_switch_label),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyAbyss
                            )

                            Text(
                                text = "Share anonymous usage insights to help improve LearnHub.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlue
                            )
                        }
                        Switch(
                            checked = analyticsConsent,
                            onCheckedChange = { isChecked ->
                                analyticsConsent = isChecked
                                AnalyticsManager.setConsent(context, isChecked)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = OutlineBorder)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Crashlytics consent
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Share Crash Reports",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyAbyss
                            )

                            Text(
                                text = "Allow anonymous crash diagnostics to help improve app stability.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlue
                            )
                        }

                        Switch(
                            checked = crashlyticsConsent,
                            onCheckedChange = { isChecked ->
                                crashlyticsConsent = isChecked
                                CrashlyticsConsentManager.setConsent(
                                    context,
                                    isChecked
                                )
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LeadershipTeamSection()

            if (saveError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = saveError,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            } else if (saveSuccess) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessGreen.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Profile changes saved!",
                        color = SuccessGreen,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    onSave(name, phone, bio)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !isSaving && name.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalNavy,
                    contentColor = PureWhite
                )
            ) {
                Text(
                    text = if (isSaving) "SAVING..." else "SAVE CHANGES",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (onLogout != null) {
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = DangerRed
                )
            ) {
                Text(
                    text = "Logout",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun LeadershipTeamSection() {
    val teamMembers = remember {
        listOf(
            Triple("Dipak O Shah", "Managing Director", "file:///android_asset/team/dipak-shah.jpg"),
            Triple("Jagruti D Shah", "Executive Director", "file:///android_asset/team/jagruti-mam.jpg"),
            Triple("Roshani Mam", "Director & Academic Head", "file:///android_asset/team/roshani-mam.jpg"),
            Triple("Ujala D Shah", "Director & Tech Lead", "file:///android_asset/team/ujala-shah.jpg"),
            Triple("Nachiket D Shah", "Director & Strategy Lead", "file:///android_asset/team/nachiket-shah.jpg")
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, OutlineBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Roshani Technologies Leadership",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NavyAbyss
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Meet the leadership team driving excellence in technical education.",
                style = MaterialTheme.typography.bodySmall,
                color = SteelBlue
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                teamMembers.forEach { (name, role, photoUrl) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(105.dp)
                    ) {
                        val context = LocalContext.current
                        val imageRequest = remember(photoUrl) {
                            ImageRequest.Builder(context)
                                .data(photoUrl)
                                .crossfade(true)
                                .build()
                        }
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(IceSky),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = imageRequest,
                                contentDescription = name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyAbyss,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = role,
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
