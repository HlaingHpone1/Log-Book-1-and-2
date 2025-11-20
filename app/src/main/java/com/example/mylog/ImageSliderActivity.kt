package com.example.mylog

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.mylog.ui.theme.MyLogTheme
import kotlinx.coroutines.delay

class ImageSliderActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyLogTheme {
                SimpleImageSliderApp()
            }
        }
    }
}

data class ImageItem(
    val drawableRes: Int,
    val titleRes: Int,
    val descriptionRes: Int
)

enum class TransitionType {
    FADE, SLIDE, ZOOM
}

@Composable
fun SimpleImageSliderApp() {
    val images = listOf(
        ImageItem(
            drawableRes = R.drawable.sample_image_1,
            titleRes = R.string.image_1_title,
            descriptionRes = R.string.image_1_description
        ),
        ImageItem(
            drawableRes = R.drawable.sample_image_2,
            titleRes = R.string.image_2_title,
            descriptionRes = R.string.image_2_description
        ),
        ImageItem(
            drawableRes = R.drawable.sample_image_3,
            titleRes = R.string.image_3_title,
            descriptionRes = R.string.image_3_description
        ),
        ImageItem(
            drawableRes = R.drawable.sample_image_4,
            titleRes = R.string.image_4_title,
            descriptionRes = R.string.image_4_description
        ),
        ImageItem(
            drawableRes = R.drawable.sample_image_5,
            titleRes = R.string.image_5_title,
            descriptionRes = R.string.image_5_description
        ),
        ImageItem(
            drawableRes = R.drawable.sample_image_6,
            titleRes = R.string.image_6_title,
            descriptionRes = R.string.image_6_description
        ),
        ImageItem(
            drawableRes = R.drawable.sample_image_7,
            titleRes = R.string.image_7_title,
            descriptionRes = R.string.image_7_description
        )
    )
    
    var currentIndex by remember { mutableStateOf(0) }
    var isSlideshowPlaying by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showDescriptionPanel by remember { mutableStateOf(true) }
    var transitionType by remember { mutableStateOf(TransitionType.FADE) }
    var slideshowInterval by remember { mutableStateOf(3000) }
    
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    
    // Auto-play slideshow
    LaunchedEffect(isSlideshowPlaying, slideshowInterval) {
        if (isSlideshowPlaying) {
            while (isSlideshowPlaying) {
                delay(slideshowInterval.toLong())
                if (isSlideshowPlaying && images.isNotEmpty()) {
                    currentIndex = (currentIndex + 1) % images.size
                }
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E))
    ) {
        if (isFullscreen) {
                FullscreenImageView(
                    imageItem = images[currentIndex],
                    onExitFullscreen = { isFullscreen = false },
                    onPrevious = {
                        if (images.isNotEmpty()) {
                            currentIndex = if (currentIndex > 0) currentIndex - 1 else images.size - 1
                        }
                    },
                    onNext = {
                        if (images.isNotEmpty()) {
                            currentIndex = (currentIndex + 1) % images.size
                        }
                    }
                )
        } else {
            if (isLandscape) {
                LandscapeLayout(
                    images = images,
                    currentIndex = currentIndex,
                    isSlideshowPlaying = isSlideshowPlaying,
                    showDescriptionPanel = showDescriptionPanel,
                    transitionType = transitionType,
                    slideshowInterval = slideshowInterval,
                    onPrevious = {
                        if (images.isNotEmpty()) {
                            currentIndex = if (currentIndex > 0) currentIndex - 1 else images.size - 1
                        }
                    },
                    onNext = {
                        if (images.isNotEmpty()) {
                            currentIndex = (currentIndex + 1) % images.size
                        }
                    },
                    onToggleSlideshow = { isSlideshowPlaying = !isSlideshowPlaying },
                    onEnterFullscreen = { isFullscreen = true }
                )
            } else {
                PortraitLayout(
                    images = images,
                    currentIndex = currentIndex,
                    isSlideshowPlaying = isSlideshowPlaying,
                    showDescriptionPanel = showDescriptionPanel,
                    transitionType = transitionType,
                    slideshowInterval = slideshowInterval,
                    onPrevious = {
                        if (images.isNotEmpty()) {
                            currentIndex = if (currentIndex > 0) currentIndex - 1 else images.size - 1
                        }
                    },
                    onNext = {
                        if (images.isNotEmpty()) {
                            currentIndex = (currentIndex + 1) % images.size
                        }
                    },
                    onToggleSlideshow = { isSlideshowPlaying = !isSlideshowPlaying },
                    onEnterFullscreen = { isFullscreen = true }
                )
            }
        }
    }
}

@Composable
fun FullscreenImageView(
    imageItem: ImageItem,
    onExitFullscreen: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { /* Handle swipe gestures */ }
                ) { _, dragAmount ->
                    if (dragAmount.x > 50) {
                        onPrevious()
                    } else if (dragAmount.x < -50) {
                        onNext()
                    }
                }
            }
    ) {
        // Image
        Image(
            painter = painterResource(id = imageItem.drawableRes),
            contentDescription = stringResource(id = imageItem.titleRes),
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentScale = ContentScale.Fit
        )
        
        // Exit button
        IconButton(
            onClick = onExitFullscreen,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Exit Fullscreen",
                tint = Color.White
            )
        }
        
        // Navigation buttons (hidden by default, show on tap)
        var showNavigation by remember { mutableStateOf(false) }
        
        LaunchedEffect(Unit) {
            delay(2000)
            showNavigation = false
        }
        
        if (showNavigation) {
            // Previous button
            IconButton(
                onClick = onPrevious,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp)
                    .background(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            // Next button
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(16.dp)
                    .background(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        
        // Tap to show/hide navigation
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // Handle tap to toggle navigation
                }
        )
    }
}

@Composable
fun PortraitLayout(
    images: List<ImageItem>,
    currentIndex: Int,
    isSlideshowPlaying: Boolean,
    showDescriptionPanel: Boolean,
    transitionType: TransitionType,
    slideshowInterval: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleSlideshow: () -> Unit,
    onEnterFullscreen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "Image Gallery",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        
        // Image Display with Swipe Support
        AnimatedImageCard(
            imageItem = images[currentIndex],
            transitionType = transitionType,
            modifier = Modifier
                .weight(1f)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = { /* Handle swipe gestures */ }
                    ) { _, dragAmount ->
                        if (images.isNotEmpty()) {
                            if (dragAmount.x > 100) {
                                onPrevious()
                            } else if (dragAmount.x < -100) {
                                onNext()
                            }
                        }
                    }
                },
            onTap = onEnterFullscreen
        )
        
        // Image Counter
        Text(
            text = "Image ${currentIndex + 1} of ${images.size}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF8E8E93),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        
        // Navigation Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Previous Button
            Button(
                onClick = onPrevious,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF333333),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Previous",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Previous", fontSize = 16.sp)
            }
            
            // Slideshow Toggle Button
            Button(
                onClick = onToggleSlideshow,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSlideshowPlaying) Color(0xFFFF3B30) else Color(0xFF4CAF50),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    imageVector = if (isSlideshowPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                    contentDescription = if (isSlideshowPlaying) "Stop Slideshow" else "Play Slideshow",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isSlideshowPlaying) "Stop" else "Play",
                    fontSize = 16.sp
                )
            }
            
            // Next Button
            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF333333),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("Next", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Next",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        // Page Indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(images.size) { index ->
                AnimatedVisibility(
                    visible = index == currentIndex,
                    enter = scaleIn(animationSpec = tween(300)),
                    exit = scaleOut(animationSpec = tween(300))
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (index == currentIndex) 12.dp else 8.dp)
                            .background(
                                color = Color(0xFFFF9500),
                                shape = RoundedCornerShape(50)
                            )
                    )
                }
                if (index < images.size - 1) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
        
        // Description Panel
        if (showDescriptionPanel) {
            AnimatedVisibility(
                visible = showDescriptionPanel,
                enter = slideInVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
            ) {
                DescriptionPanel(
                    imageItem = images[currentIndex],
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun DescriptionPanel(
    imageItem: ImageItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.description_panel_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
            
            Text(
                text = stringResource(id = imageItem.titleRes),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Text(
                text = stringResource(id = imageItem.descriptionRes),
                fontSize = 14.sp,
                color = Color(0xFFCCCCCC),
                lineHeight = 20.sp,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        }
    }
}

@Composable
fun AnimatedImageCard(
    imageItem: ImageItem,
    transitionType: TransitionType,
    modifier: Modifier = Modifier,
    onTap: () -> Unit = {}
) {
    var isVisible by remember { mutableStateOf(true) }
    
    LaunchedEffect(imageItem) {
        isVisible = false
        delay(150)
        isVisible = true
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        onClick = onTap
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image with Enhanced Animations
            AnimatedVisibility(
                visible = isVisible,
                enter = when (transitionType) {
                    TransitionType.FADE -> fadeIn(animationSpec = tween(300))
                    TransitionType.SLIDE -> slideInVertically(animationSpec = tween(300)) { it / 3 }
                    TransitionType.ZOOM -> scaleIn(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300))
                },
                exit = when (transitionType) {
                    TransitionType.FADE -> fadeOut(animationSpec = tween(150))
                    TransitionType.SLIDE -> slideOutVertically(animationSpec = tween(150)) { -it / 3 }
                    TransitionType.ZOOM -> scaleOut(animationSpec = tween(150)) + fadeOut(animationSpec = tween(150))
                }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = imageItem.drawableRes),
                        contentDescription = stringResource(id = imageItem.titleRes),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            
            // Title
            Text(
                text = stringResource(id = imageItem.titleRes),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun LandscapeLayout(
    images: List<ImageItem>,
    currentIndex: Int,
    isSlideshowPlaying: Boolean,
    showDescriptionPanel: Boolean,
    transitionType: TransitionType,
    slideshowInterval: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleSlideshow: () -> Unit,
    onEnterFullscreen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left side - Image
        Column(
            modifier = Modifier.weight(2f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = "Image Gallery",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            // Image Display
            AnimatedImageCard(
                imageItem = images[currentIndex],
                transitionType = transitionType,
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { /* Handle swipe gestures */ }
                        ) { _, dragAmount ->
                            if (images.isNotEmpty()) {
                                if (dragAmount.x > 100) {
                                    onPrevious()
                                } else if (dragAmount.x < -100) {
                                    onNext()
                                }
                            }
                        }
                    },
                onTap = onEnterFullscreen
            )
            
            // Image Counter
            Text(
                text = "Image ${currentIndex + 1} of ${images.size}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF8E8E93),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // Right side - Controls and Description
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Navigation Controls
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Previous Button
                Button(
                    onClick = onPrevious,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF333333),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Previous",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Previous", fontSize = 16.sp)
                }
                
                // Slideshow Toggle Button
                Button(
                    onClick = onToggleSlideshow,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSlideshowPlaying) Color(0xFFFF3B30) else Color(0xFF4CAF50),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(
                        imageVector = if (isSlideshowPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                        contentDescription = if (isSlideshowPlaying) "Stop Slideshow" else "Play Slideshow",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSlideshowPlaying) "Stop" else "Play",
                        fontSize = 16.sp
                    )
                }
                
                // Next Button
                Button(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF333333),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("Next", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Next",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // Description Panel for Landscape
            if (showDescriptionPanel) {
                AnimatedVisibility(
                    visible = showDescriptionPanel,
                    enter = slideInVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                    exit = slideOutVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                ) {
                    DescriptionPanel(
                        imageItem = images[currentIndex],
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SimpleImageSliderAppPreview() {
    MyLogTheme {
        SimpleImageSliderApp()
    }
}
