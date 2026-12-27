package ir.tebdata.mobile.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import ir.tebdata.mobile.R
import ir.tebdata.mobile.ui.Routes

data class BottomNavItem(
    val route: String,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = Routes.DASHBOARD,
        labelRes = R.string.nav_home,
        activeIcon = Icons.Default.Home,
        inactiveIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = Routes.HEALTH_RECORD,
        labelRes = R.string.nav_health_record,
        activeIcon = Icons.Default.Favorite,
        inactiveIcon = Icons.Outlined.FavoriteBorder
    ),
    BottomNavItem(
        route = Routes.MEDICAL_RECORD,
        labelRes = R.string.nav_medical_record,
        activeIcon = Icons.Default.FolderSpecial,
        inactiveIcon = Icons.Outlined.Folder
    ),
    BottomNavItem(
        route = Routes.SYNC,
        labelRes = R.string.nav_sync,
        activeIcon = Icons.Default.Refresh,
        inactiveIcon = Icons.Outlined.Refresh
    )
)

@Composable
fun AppBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showQuickActionMenu by remember { mutableStateOf(false) }
    val baseRoute = currentRoute.substringBefore("?")

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .navigationBarsPadding(),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFFF8FAFC),
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Item 0: Home
                NavDestinationItem(
                    item = bottomNavItems[0],
                    isSelected = baseRoute == bottomNavItems[0].route,
                    onNavigate = onNavigate
                )

                // Item 1: Health Record
                NavDestinationItem(
                    item = bottomNavItems[1],
                    isSelected = baseRoute == bottomNavItems[1].route,
                    onNavigate = onNavigate
                )

                // Center Action Button (+)
                Box(
                    modifier = Modifier.padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = { showQuickActionMenu = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 6.dp,
                        border = BorderStroke(2.dp, Color.White),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.quick_action_title),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // Item 2: Medical Record
                NavDestinationItem(
                    item = bottomNavItems[2],
                    isSelected = baseRoute == bottomNavItems[2].route,
                    onNavigate = onNavigate
                )

                // Item 3: Sync
                NavDestinationItem(
                    item = bottomNavItems[3],
                    isSelected = baseRoute == bottomNavItems[3].route,
                    onNavigate = onNavigate
                )
            }
        }

        // Quick Action Card Box Overlay (Popup)
        if (showQuickActionMenu) {
            QuickActionCardBoxMenu(
                onDismiss = { showQuickActionMenu = false },
                onNavigateToHealthRecord = {
                    showQuickActionMenu = false
                    onNavigate("${Routes.HEALTH_RECORD}?tab=0")
                },
                onNavigateToMedicalRecord = {
                    showQuickActionMenu = false
                    onNavigate("${Routes.MEDICAL_RECORD}?tab=1")
                }
            )
        }
    }
}

@Composable
private fun NavDestinationItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onNavigate: (String) -> Unit
) {
    val activeBackgroundColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFE2E8F0) else Color.Transparent,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "activeBg"
    )

    val iconColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF64748B),
        animationSpec = tween(durationMillis = 200),
        label = "iconColor"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF64748B),
        animationSpec = tween(durationMillis = 200),
        label = "textColor"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!isSelected) {
                    onNavigate(item.route)
                }
            }
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(activeBackgroundColor)
                .padding(horizontal = 10.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                contentDescription = stringResource(item.labelRes),
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(1.dp))

        Text(
            text = stringResource(item.labelRes),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = textColor
        )
    }
}

@Composable
private fun QuickActionCardBoxMenu(
    onDismiss: () -> Unit,
    onNavigateToHealthRecord: () -> Unit,
    onNavigateToMedicalRecord: () -> Unit
) {
    Popup(
        alignment = Alignment.BottomCenter,
        onDismissRequest = onDismiss,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Dimmed semi-transparent backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )

            // Animated Card Box Container floating at the bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.quick_action_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.quick_action_subtitle),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                    )
                                )
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF1F5F9))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cancel),
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Card 1: Health Monitoring / پایش سلامت
                        QuickActionCardItem(
                            title = stringResource(R.string.quick_action_health_record_title),
                            description = stringResource(R.string.quick_action_health_record_desc),
                            icon = Icons.Default.Favorite,
                            containerGradient = listOf(Color(0xFFECFDF5), Color(0xFFF0FDF4)),
                            borderColor = Color(0xFFA7F3D0),
                            iconBgColor = Color(0xFF10B981),
                            titleColor = Color(0xFF065F46),
                            descColor = Color(0xFF047857),
                            badgeColor = Color(0xFF10B981),
                            onClick = onNavigateToHealthRecord
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Card 2: Medical Record / پرونده پزشکی
                        QuickActionCardItem(
                            title = stringResource(R.string.quick_action_medical_record_title),
                            description = stringResource(R.string.quick_action_medical_record_desc),
                            icon = Icons.Default.FolderSpecial,
                            containerGradient = listOf(Color(0xFFEFF6FF), Color(0xFFF0F9FF)),
                            borderColor = Color(0xFFBFDBFE),
                            iconBgColor = Color(0xFF2563EB),
                            titleColor = Color(0xFF1E40AF),
                            descColor = Color(0xFF1D4ED8),
                            badgeColor = Color(0xFF2563EB),
                            onClick = onNavigateToMedicalRecord
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Center Action FAB (Close X button matching screenshot 2)
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 8.dp,
                    border = BorderStroke(2.dp, Color.White),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cancel),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionCardItem(
    title: String,
    description: String,
    icon: ImageVector,
    containerGradient: List<Color>,
    borderColor: Color,
    iconBgColor: Color,
    titleColor: Color,
    descColor: Color,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerGradient.first(),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(containerGradient))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon Container Box
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Text Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = titleColor
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = descColor
                    )
                )
            }

            // Action Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeColor,
                contentColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quick_action_submit_btn),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}
