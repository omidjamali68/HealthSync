package com.example.healthsync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthsync.R

fun String.toPersianDigits(): String {
    val english = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
    val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    var result = this
    for (i in 0..9) {
        result = result.replace(english[i], persian[i])
    }
    return result
}

private data class DrawerMenuItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val isDestructive: Boolean = false
)

@Composable
fun AppDrawer(
    userName: String = "",
    userMobile: String = "",
    onClose: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToHealthProfile: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit,
    onShowMessage: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val displayUserName = userName.ifBlank { "امید جمالی" }
    val displayUserMobile = (userMobile.ifBlank { "09372216032" }).toPersianDigits()

    val primaryGreen = Color(0xFF10B981)

    val menuItems = listOf(
        DrawerMenuItem(
            title = "پروفایل کاربری",
            icon = Icons.Default.Person,
            onClick = onNavigateToProfile
        ),
        DrawerMenuItem(
            title = "پروفایل سلامت",
            icon = Icons.Default.Favorite,
            onClick = onNavigateToHealthProfile
        ),
        DrawerMenuItem(
            title = "دسترسی‌ها",
            icon = Icons.Default.Shield,
            onClick = onNavigateToPermissions
        ),
        DrawerMenuItem(
            title = "تنظیمات",
            icon = Icons.Default.Settings,
            onClick = onNavigateToSettings
        ),
        DrawerMenuItem(
            title = "خرید اشتراک",
            icon = Icons.Default.AccountBalanceWallet,
            onClick = { onShowMessage?.invoke("بخش خرید اشتراک به زودی فعال می‌شود") }
        ),
        DrawerMenuItem(
            title = "یادآوری",
            icon = Icons.Default.NotificationsNone,
            onClick = { onShowMessage?.invoke("بخش یادآوری به زودی فعال می‌شود") }
        ),
        DrawerMenuItem(
            title = "درباره طب‌دیتا",
            icon = Icons.Default.Info,
            onClick = { onShowMessage?.invoke("سامانه هوشمند پایش سلامت طب‌دیتا لایف v1.0") }
        ),
        DrawerMenuItem(
            title = "ویدئو آموزشی",
            icon = Icons.Default.PlayCircleOutline,
            onClick = { onShowMessage?.invoke("ویدیوهای آموزشی به زودی قرار می‌گیرند") }
        ),
        DrawerMenuItem(
            title = "دعوت از دوستان",
            icon = Icons.Default.GroupAdd,
            onClick = { onShowMessage?.invoke("لینک دعوت از دوستان به زودی فعال می‌شود") }
        ),
        DrawerMenuItem(
            title = "پرسش‌های متداول",
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            onClick = { onShowMessage?.invoke("بخش پرسش‌های متداول در دسترس است") }
        ),
        DrawerMenuItem(
            title = "چالش‌ها",
            icon = Icons.Default.OutlinedFlag,
            onClick = { onShowMessage?.invoke("چالش‌های سلامتی به زودی آغاز می‌شوند") }
        ),
        DrawerMenuItem(
            title = "ارتباط با پشتیبانی",
            icon = Icons.Default.HeadsetMic,
            onClick = { onShowMessage?.invoke("پشتیبانی: support@tebdata.ir") }
        ),
        DrawerMenuItem(
            title = stringResource(R.string.logout),
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            onClick = onLogout,
            isDestructive = true
        )
    )

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, bottom = 16.dp)
        ) {
            // Close Button Bar (X at top left in RTL)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = primaryGreen,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // User Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onNavigateToProfile() }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User Details (Name & Phone) + Avatar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Avatar Icon
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFECFDF5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = primaryGreen,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = displayUserName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F2937)
                            )
                        )
                        Text(
                            text = displayUserMobile,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                color = Color(0xFF6B7280)
                            )
                        )
                    }
                }

                // Chevron icon (Left side in RTL)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = primaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = Color(0xFFF1F5F9),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Drawer Items List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp)
            ) {
                menuItems.forEach { item ->
                    val textColor = if (item.isDestructive) Color(0xFFEF4444) else Color(0xFF374151)
                    val iconColor = if (item.isDestructive) Color(0xFFEF4444) else primaryGreen

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                item.onClick()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = textColor
                            )
                        )
                    }

                    HorizontalDivider(
                        color = Color(0xFFF8FAFC),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}
