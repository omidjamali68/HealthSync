package com.example.healthsync.ui.about

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private class CurvedHeaderShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height * 0.70f)
            // Smooth curve matching the header wave in the reference image
            cubicTo(
                size.width * 0.70f, size.height * 1.05f,
                size.width * 0.30f, size.height * 0.50f,
                0f, size.height * 0.85f
            )
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showTermsDialog by remember { mutableStateOf(false) }

    if (showTermsDialog) {
        TermsAndConditionsDialog(onDismiss = { showTermsDialog = false })
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Hero Header with Graphic Illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(CurvedHeaderShape())
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFC8F7C5),
                                Color(0xFFE8F5E9),
                                Color(0xFFFFF3E0)
                            )
                        )
                    )
            ) {
                // Background Graphic Illustration (Smoothie Jar + Health Leaves & Fruits)
                AboutHeroGraphic(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 20.dp)
                )

                // Back Navigation Button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                        .size(40.dp)
                        .shadow(4.dp, CircleShape)
                        .background(Color.White, CircleShape)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = Color(0xFF10B981)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Content Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Title: درباره طب دیتا
                Text(
                    text = "درباره طب دیتا",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    ),
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Paragraph Text
                Text(
                    text = "طب دیتا یک پلتفرم مدیریت اطلاعات سلامت است که به شما کمک می‌کند سوابق و داده‌های پزشکی‌تان را یکپارچه، امن و همیشه در دسترس نگه دارید؛ تا با کمک تحلیل ها و تفسیرهای هوش مصنوعی (Ai) تصمیم‌های بهتر و آگاهانه‌تری برای سلامتی خودتان و خانواده‌تان بگیرید.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF374151)
                    ),
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Social Links Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SocialIconButton(
                        icon = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "تلگرام",
                        onClick = {
                            openUrl(context, "https://t.me/omidjamali_jo")
                        }
                    )
                    SocialIconButton(
                        icon = Icons.Default.CameraAlt,
                        contentDescription = "اینستاگرام",
                        onClick = {
                            openUrl(context, "https://instagram.com/tebdatanotyet")
                        }
                    )
                    SocialIconButton(
                        icon = Icons.Default.Language,
                        contentDescription = "وب‌سایت",
                        onClick = {
                            openUrl(context, "https://teb-data.ir")
                        }
                    )
                    SocialIconButton(
                        icon = Icons.Default.Email,
                        contentDescription = "ایمیل",
                        onClick = {
                            sendEmail(context, "o.jamali2016@gmail.com")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Support Call-to-Action Button ("تماس با پشتیبانی")
                Button(
                    onClick = {
                        dialPhone(context, "09372216032")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "تماس با پشتیبانی",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.HeadsetMic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Terms and Conditions link
                val termsText = buildAnnotatedString {
                    append("برای مشاهده قوانین و مقررات ")
                    withStyle(
                        style = SpanStyle(
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append("کلیک کنین")
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = termsText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        ),
                        modifier = Modifier.clickable {
                            showTermsDialog = true
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Version string at bottom
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "version 1.0.0 - TebData",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            color = Color(0xFF9CA3AF)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AboutHeroGraphic(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Decorative background leaf/cloud shapes
            val leafPath = Path().apply {
                moveTo(w * 0.1f, h * 0.2f)
                cubicTo(w * 0.3f, h * 0.05f, w * 0.5f, h * 0.1f, w * 0.45f, h * 0.35f)
                cubicTo(w * 0.3f, h * 0.5f, w * 0.15f, h * 0.4f, w * 0.1f, h * 0.2f)
                close()
            }
            drawPath(
                path = leafPath,
                color = Color(0xFF81C784).copy(alpha = 0.35f)
            )

            val fruitPath = Path().apply {
                moveTo(w * 0.75f, h * 0.15f)
                cubicTo(w * 0.95f, h * 0.1f, w * 0.98f, h * 0.35f, w * 0.8f, h * 0.45f)
                cubicTo(w * 0.65f, h * 0.5f, w * 0.6f, h * 0.25f, w * 0.75f, h * 0.15f)
                close()
            }
            drawPath(
                path = fruitPath,
                color = Color(0xFFFFB74D).copy(alpha = 0.4f)
            )

            // Smoothie Glass Jar body
            val jarLeft = w * 0.15f
            val jarTop = h * 0.28f
            val jarWidth = w * 0.26f
            val jarHeight = h * 0.48f

            // Jar Handle
            drawArc(
                color = Color(0xFF81C784),
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(jarLeft - jarWidth * 0.35f, jarTop + jarHeight * 0.2f),
                size = Size(jarWidth * 0.45f, jarHeight * 0.5f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f)
            )

            // Jar Fill (Liquid)
            drawRoundRect(
                color = Color(0xFFA7F3D0),
                topLeft = Offset(jarLeft, jarTop),
                size = Size(jarWidth, jarHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f)
            )

            // Jar Glass Outline
            drawRoundRect(
                color = Color(0xFF34D399),
                topLeft = Offset(jarLeft, jarTop),
                size = Size(jarWidth, jarHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
            )

            // Straw sticking out of jar
            val strawPath = Path().apply {
                moveTo(jarLeft + jarWidth * 0.6f, jarTop + jarHeight * 0.3f)
                lineTo(jarLeft + jarWidth * 1.1f, jarTop - jarHeight * 0.35f)
                lineTo(jarLeft + jarWidth * 1.35f, jarTop - jarHeight * 0.3f)
            }
            drawPath(
                path = strawPath,
                color = Color(0xFF10B981),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 14f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            // Orange Slice on rim
            drawCircle(
                color = Color(0xFFFBBF24),
                radius = 28f,
                center = Offset(jarLeft + jarWidth * 0.85f, jarTop + 10f)
            )
            drawCircle(
                color = Color(0xFFFFFBEB),
                radius = 22f,
                center = Offset(jarLeft + jarWidth * 0.85f, jarTop + 10f)
            )

            // Mint Leaf on top
            drawCircle(
                color = Color(0xFF059669),
                radius = 16f,
                center = Offset(jarLeft + jarWidth * 0.3f, jarTop - 5f)
            )
        }

        // Floating Hearts & Sparkles Layer
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 28.dp, end = 36.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color(0xFFF43F5E),
                modifier = Modifier.size(20.dp)
            )
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(24.dp)
            )
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color(0xFFFB7185),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SocialIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFF9FAFB))
            .border(1.dp, Color(0xFFE5E7EB), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color(0xFF10B981),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun TermsAndConditionsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "قوانین و مقررات طب دیتا",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                ),
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "۱. حریم خصوصی و امنیت داده‌ها:\nتمام اطلاعات سلامت و پرونده‌های پزشکی شما با استفاده از کلیدهای رمزنگاری پیشرفته ذخیره و منتقل می‌شوند و فقط با اجازه صریح شما قابل اشتراک‌گذاری خواهند بود.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF4B5563)
                    ),
                    textAlign = TextAlign.Right
                )
                Text(
                    text = "۲. تحلیل‌های هوش مصنوعی:\nگزارش‌ها و تفسیرهای هوش مصنوعی مکمل نظرات پزشک معالج شما هستند و نباید جایگزین تشخیص و تجویز مستقیم پزشکی قرار گیرند.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF4B5563)
                    ),
                    textAlign = TextAlign.Right
                )
                Text(
                    text = "۳. مالکیت داده‌ها:\nشما مالک کامل اطلاعات ثبت شده خود در طب دیتا هستید و هر زمان می‌توانید خروجی داده‌های خود را دریافت یا درخواست حذف کامل نمایید.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF4B5563)
                    ),
                    textAlign = TextAlign.Right
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("متوجه شدم", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
            }
        }
    )
}

private fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "امکان باز کردن لینک وجود ندارد: $url", Toast.LENGTH_SHORT).show()
    }
}

private fun sendEmail(context: Context, email: String) {
    try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "پشتیبانی طب دیتا")
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "پشتیبانی: $email", Toast.LENGTH_LONG).show()
    }
}

private fun dialPhone(context: Context, phoneNumber: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "شماره تماس پشتیبانی: 021-91000000", Toast.LENGTH_LONG).show()
    }
}
