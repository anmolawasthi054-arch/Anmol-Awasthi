package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ShopBrandingConfig
import com.example.ShopBrandingManager
import com.example.ui.theme.PureWhite

@Composable
fun LaxmiSplashScreen(
    modifier: Modifier = Modifier,
    branding: ShopBrandingConfig = ShopBrandingConfig(),
    statusText: String = stringResource(R.string.loading_status),
    onContinueClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val theme = branding.theme
    val customLogo = remember(branding.hasCustomLogo, branding.logoVersion) {
        if (branding.hasCustomLogo) ShopBrandingManager.loadLogoBitmap(context) else null
    }
    val shopNameLen = branding.shopName.trim().length
    val splashTitleSp = when {
        shopNameLen <= 16 -> 27.sp
        shopNameLen <= 26 -> 22.sp
        else -> 18.sp
    }

    val infiniteTransition = rememberInfiniteTransition(label = "logo_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        theme.deepColor,
                        theme.navyColor,
                        theme.midColor,
                        theme.deepColor,
                    )
                )
            )
            .testTag("laxmi_splash_screen")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.accentColor.copy(alpha = glowAlpha * 0.36f),
                        theme.secondaryColor.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.24f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.24f),
                radius = size.width * 0.65f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .align(Alignment.Center)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .size(172.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = CircleShape,
                            ambientColor = theme.accentColor,
                            spotColor = theme.accentColor
                        )
                        .clip(CircleShape)
                        .background(PureWhite)
                        .border(4.dp, theme.accentColor.copy(alpha = glowAlpha), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (customLogo != null) {
                        Image(
                            bitmap = customLogo.asImageBitmap(),
                            contentDescription = branding.shopName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.laxmi_circle_logo_1797408449010),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = theme.navyColor.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, theme.secondaryColor.copy(alpha = 0.78f))
                ) {
                    Text(
                        text = stringResource(R.string.loading_badge_hi),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = theme.secondaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Middle Shop Storefront Banner + Golden Swoosh + Glossy Royal Blue Hero Oval
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                val bannerShape = GenericShape { size, _ ->
                    moveTo(0f, size.height * 0.34f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height * 0.68f)
                    lineTo(0f, size.height * 0.85f)
                    close()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .align(Alignment.TopCenter)
                        .clip(bannerShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.shop_banner),
                        contentDescription = stringResource(R.string.cd_shop_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        theme.accentColor.copy(alpha = 0.14f),
                                        Color.Transparent,
                                        theme.deepColor.copy(alpha = 0.55f)
                                    )
                                )
                            )
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.BottomCenter)
                ) {
                    val swooshPath = Path().apply {
                        moveTo(size.width * 0.03f, size.height * 0.60f)
                        quadraticTo(
                            size.width * 0.08f,
                            size.height * 0.22f,
                            size.width * 0.58f,
                            size.height * 0.18f
                        )
                    }
                    drawPath(
                        path = swooshPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                theme.secondaryColor,
                                Color(0xFFFFE566),
                                theme.secondaryColor.copy(alpha = 0.85f)
                            )
                        ),
                        style = Stroke(width = 22f, cap = StrokeCap.Round)
                    )

                    val ovalTopLeft = Offset(-size.width * 0.06f, size.height * 0.28f)
                    val ovalSize = Size(size.width * 1.12f, size.height * 0.70f)

                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                theme.midColor,
                                theme.navyColor,
                                theme.deepColor
                            ),
                            startY = ovalTopLeft.y,
                            endY = ovalTopLeft.y + ovalSize.height
                        ),
                        topLeft = ovalTopLeft,
                        size = ovalSize
                    )

                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                theme.accentColor.copy(alpha = 0.92f),
                                theme.secondaryColor.copy(alpha = 0.55f),
                                theme.accentColor.copy(alpha = 0.75f)
                            ),
                            startY = ovalTopLeft.y,
                            endY = ovalTopLeft.y + ovalSize.height
                        ),
                        topLeft = ovalTopLeft,
                        size = ovalSize,
                        style = Stroke(width = 5f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = branding.shopName,
                        fontSize = splashTitleSp,
                        lineHeight = (splashTitleSp.value + 4f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = if (branding.isCustomShop) {
                            "${branding.ownerName} • ${branding.displayPhone}"
                        } else {
                            stringResource(R.string.loading_title_hi)
                        },
                        fontSize = if (branding.isCustomShop) 14.sp else 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.secondaryColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.loading_subtitle),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = stringResource(R.string.loading_tagline),
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        color = PureWhite.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = theme.secondaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (branding.isCustomShop) branding.address else stringResource(R.string.shop_location),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.secondaryColor.copy(alpha = 0.95f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                if (onContinueClick != null) {
                    Button(
                        onClick = onContinueClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("splash_continue_otp_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.secondaryColor,
                            contentColor = theme.deepColor
                        )
                    ) {
                        Text(
                            text = "OTP Se Login Karein →",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    CircularProgressIndicator(
                        color = theme.secondaryColor,
                        trackColor = theme.midColor,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}
