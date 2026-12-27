package ir.tebdata.mobile.ui.about

import ir.tebdata.mobile.BuildConfig
import ir.tebdata.mobile.R
import androidx.compose.ui.res.stringResource
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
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
                                Color(0xFFD1FAE5),
                                Color(0xFFECFDF5),
                                Color(0xFFE0F2FE)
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
                        contentDescription = stringResource(R.string.back_action),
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
                    text = stringResource(R.string.about_title),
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
                    text = stringResource(R.string.about_description),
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
                        contentDescription = stringResource(R.string.telegram),
                        onClick = {
                            openUrl(context, "https://t.me/omidjamali_jo")
                        }
                    )
                    SocialIconButton(
                        icon = Icons.Default.CameraAlt,
                        contentDescription = stringResource(R.string.instagram),
                        onClick = {
                            openUrl(context, "https://instagram.com/tebdatanotyet")
                        }
                    )
                    SocialIconButton(
                        icon = Icons.Default.Language,
                        contentDescription = stringResource(R.string.website),
                        onClick = {
                            openUrl(context, "https://tebdata.ir")
                        }
                    )
                    SocialIconButton(
                        icon = Icons.Default.Email,
                        contentDescription = stringResource(R.string.email),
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
                            text = stringResource(R.string.contact_support_button),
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
                val termsPrefixStr = stringResource(R.string.terms_prefix)
                val termsLinkStr = stringResource(R.string.terms_link_text)
                val termsText = buildAnnotatedString {
                    append(termsPrefixStr)
                    withStyle(
                        style = SpanStyle(
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(termsLinkStr)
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

                Spacer(modifier = Modifier.height(24.dp))

                // Check for Updates Button ("بررسی بروزرسانی")
                OutlinedButton(
                    onClick = {
                        openUpdateUrl(context, "https://cafebazaar.ir/app/com.example.healthsync")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFF10B981)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF10B981)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.check_for_updates),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dynamic App Version Display
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "version ${BuildConfig.VERSION_NAME} - cafeBazaar",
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

            // Background Ambient Glowing Circles
            drawCircle(
                color = Color(0xFF10B981).copy(alpha = 0.12f),
                radius = w * 0.35f,
                center = Offset(w * 0.2f, h * 0.3f)
            )
            drawCircle(
                color = Color(0xFF3B82F6).copy(alpha = 0.10f),
                radius = w * 0.30f,
                center = Offset(w * 0.8f, h * 0.4f)
            )

            // ECG Heartbeat Line running across background
            val ecgPath = Path().apply {
                moveTo(0f, h * 0.65f)
                lineTo(w * 0.15f, h * 0.65f)
                lineTo(w * 0.22f, h * 0.58f)
                lineTo(w * 0.28f, h * 0.72f)
                lineTo(w * 0.35f, h * 0.30f)
                lineTo(w * 0.42f, h * 0.82f)
                lineTo(w * 0.48f, h * 0.55f)
                lineTo(w * 0.54f, h * 0.65f)
                lineTo(w * 0.75f, h * 0.65f)
                lineTo(w * 0.80f, h * 0.52f)
                lineTo(w * 0.85f, h * 0.75f)
                lineTo(w * 0.90f, h * 0.65f)
                lineTo(w, h * 0.65f)
            }
            drawPath(
                path = ecgPath,
                color = Color(0xFF10B981).copy(alpha = 0.35f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 8f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            )

            // Main Medical Record File / Digital Health Document Card
            val docWidth = w * 0.38f
            val docHeight = h * 0.58f
            val docLeft = w * 0.31f
            val docTop = h * 0.20f

            // Document Shadow
            drawRoundRect(
                color = Color(0xFF0F172A).copy(alpha = 0.08f),
                topLeft = Offset(docLeft + 8f, docTop + 12f),
                size = Size(docWidth, docHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
            )

            // Document Main Body
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(docLeft, docTop),
                size = Size(docWidth, docHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
            )

            // Document Border
            drawRoundRect(
                color = Color(0xFFA7F3D0),
                topLeft = Offset(docLeft, docTop),
                size = Size(docWidth, docHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )

            // Header Banner of Document
            val headerPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = docLeft,
                            top = docTop,
                            right = docLeft + docWidth,
                            bottom = docTop + docHeight * 0.28f
                        ),
                        topLeft = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
                        topRight = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
                        bottomLeft = androidx.compose.ui.geometry.CornerRadius(0f, 0f),
                        bottomRight = androidx.compose.ui.geometry.CornerRadius(0f, 0f)
                    )
                )
            }
            drawPath(
                path = headerPath,
                color = Color(0xFF10B981)
            )

            // Medical Cross Symbol (+) on Document Header
            val crossCenterX = docLeft + docWidth * 0.22f
            val crossCenterY = docTop + docHeight * 0.14f
            val crossSize = 14f
            // Vertical bar
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(crossCenterX - 4f, crossCenterY - crossSize),
                size = Size(8f, crossSize * 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
            // Horizontal bar
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(crossCenterX - crossSize, crossCenterY - 4f),
                size = Size(crossSize * 2, 8f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )

            // Document Line Skeleton (Data metrics representation)
            val lineLeft = docLeft + docWidth * 0.15f
            val lineStartTop = docTop + docHeight * 0.38f
            val lineSpacing = docHeight * 0.12f

            // Line 1 (Metric 1 - Green bar)
            drawRoundRect(
                color = Color(0xFF10B981).copy(alpha = 0.85f),
                topLeft = Offset(lineLeft, lineStartTop),
                size = Size(docWidth * 0.70f, 10f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
            )

            // Line 2 (Metric 2 - Blue bar)
            drawRoundRect(
                color = Color(0xFF3B82F6).copy(alpha = 0.75f),
                topLeft = Offset(lineLeft, lineStartTop + lineSpacing),
                size = Size(docWidth * 0.52f, 10f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
            )

            // Line 3 (Metric 3 - Orange bar)
            drawRoundRect(
                color = Color(0xFFF59E0B).copy(alpha = 0.75f),
                topLeft = Offset(lineLeft, lineStartTop + lineSpacing * 2),
                size = Size(docWidth * 0.62f, 10f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
            )

            // Line 4 (Metric 4 - Soft gray bar)
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(lineLeft, lineStartTop + lineSpacing * 3),
                size = Size(docWidth * 0.40f, 8f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
        }

        // Floating Badges Overlay (AI, Security, Heart Rate)
        // 1. AI Analysis Badge (Top Right)
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 32.dp, end = 28.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "تحلیل AI",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                )
            }
        }

        // 2. Security Shield Badge (Center Left)
        Surface(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 24.dp, top = 20.dp),
            shape = CircleShape,
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier.padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // 3. Heart Health Badge (Bottom Right)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 40.dp),
            shape = CircleShape,
            color = Color(0xFFFFF1F2),
            border = BorderStroke(1.dp, Color(0xFFFECDD3)),
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier.padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFF43F5E),
                    modifier = Modifier.size(22.dp)
                )
            }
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
                text = stringResource(R.string.terms_dialog_title),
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
                    text = stringResource(R.string.terms_rule_1),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF4B5563)
                    ),
                    textAlign = TextAlign.Right
                )
                Text(
                    text = stringResource(R.string.terms_rule_2),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF4B5563)
                    ),
                    textAlign = TextAlign.Right
                )
                Text(
                    text = stringResource(R.string.terms_rule_3),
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
                Text(stringResource(R.string.terms_understood_button), color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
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

private fun openUpdateUrl(context: Context, webUrl: String) {
    val bazaarPackage = "com.farsitel.bazaar"
    val appId = "com.example.healthsync"
    val bazaarIntent = Intent(Intent.ACTION_VIEW, Uri.parse("bazaar://details?id=$appId")).apply {
        setPackage(bazaarPackage)
    }
    try {
        context.startActivity(bazaarIntent)
    } catch (e: Exception) {
        openUrl(context, webUrl)
    }
}
