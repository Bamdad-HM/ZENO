
package com.zeno.browser

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Movie
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val ZenoBlack = Color(0xFF101719)
private val ZenoTeal = Color(0xFF48C9B0)
private val ZenoCard = Color(0xFF1C292D)

// Persian Nastaliq font
@Composable
fun zenoNastaliqFont(): FontFamily {
    val context = LocalContext.current

    return remember {
        val typeface = runCatching {
            Typeface.createFromAsset(
                context.assets,
                "fonts/IranNastaliq.ttf"
            )
        }.getOrNull()

        if (typeface != null) {
            FontFamily(typeface)
        } else {
            FontFamily.Default
        }
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var showSplash by remember {
                mutableStateOf(true)
            }

            LaunchedEffect(Unit) {
                window.decorView.systemUiVisibility =
                    (View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

                delay(3000)

                showSplash = false

                window.decorView.systemUiVisibility =
                    View.SYSTEM_UI_FLAG_VISIBLE
            }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = ZenoBlack,
                    surface = ZenoCard,
                    primary = ZenoTeal
                )
            ) {
                if (showSplash) {
                    SplashScreen()
                } else {
                    HomeScreen()
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {

    val context = LocalContext.current

    val movie = remember {
        context.resources
            .openRawResource(R.drawable.zeno_isfahan)
            .use { Movie.decodeStream(it) }
            ?: throw IllegalStateException(
                "Could not decode Isfahan GIF"
            )
    }

    val bitmap = remember {
        Bitmap.createBitmap(
            movie.width().coerceAtLeast(1),
            movie.height().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
    }

    val canvas = remember {
        Canvas(bitmap)
    }

    var frameTick by remember {
        mutableStateOf(0)
    }

    // Smooth frame-by-frame GIF playback
    LaunchedEffect(movie) {

        val duration = movie.duration().coerceAtLeast(1)

        val startTime = withFrameNanos {
            it
        }

        while (true) {

            val frameTime = withFrameNanos {
                it
            }

            val elapsedMs =
                (frameTime - startTime) / 1_000_000.0

            // 12% faster playback
            val animationTime =
                ((elapsedMs * 1.12) % duration).toInt()

            movie.setTime(animationTime)

            canvas.drawColor(android.graphics.Color.TRANSPARENT)
            movie.draw(canvas, 0f, 0f)

            frameTick++
        }
    }

    val currentFrame = frameTick
    val nastaliq = zenoNastaliqFont()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZenoBlack),
        contentAlignment = Alignment.Center
    ) {

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Isfahan animated background",
            modifier = Modifier.fillMaxSize(0.97f),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(alpha = 0.18f)
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 55.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "ZENO",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 8.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "به وسعت جهان",
                color = Color.White,
                fontSize = 21.sp,
                fontFamily = nastaliq
            )
        }
    }
}

@Composable
fun HomeScreen() {

    val context = LocalContext.current
    val nastaliq = zenoNastaliqFont()

    val staticIsfahan = remember {
        val movie = context.resources
            .openRawResource(R.drawable.zeno_isfahan)
            .use { Movie.decodeStream(it) }
            ?: throw IllegalStateException(
                "Could not decode Isfahan GIF"
            )

        val bitmap = Bitmap.createBitmap(
            movie.width().coerceAtLeast(1),
            movie.height().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)

        movie.setTime(0)
        movie.draw(canvas, 0f, 0f)

        bitmap.asImageBitmap()
    }

    var searchText by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZenoBlack)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {

            Image(
                bitmap = staticIsfahan,
                contentDescription = "Isfahan theme",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = 0.30f)
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "⌂  ZENO",
                    color = ZenoTeal,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 5.sp
                )

                Text(
                    text = "زنو، به وسعت جهان",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontFamily = nastaliq
                )
            }
        }

        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 18.dp,
                    bottom = 12.dp
                ),
            placeholder = {
                Text(
                    "جست‌وجو در وب...",
                    color = Color.LightGray
                )
            },
            leadingIcon = {
                Text("⌕", fontSize = 27.sp)
            },
            trailingIcon = {
                Text("🎙", fontSize = 20.sp)
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ZenoTeal,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = ZenoTeal
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ShortcutItem("G", "Google")
            ShortcutItem("▶", "YouTube")
            ShortcutItem("W", "Wikipedia")
            ShortcutItem("✈", "Telegram")
            ShortcutItem("+", "افزودن")
        }

        Spacer(
            modifier = Modifier.height(22.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = ZenoCard
            ),
            shape = RoundedCornerShape(18.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "به ZENO خوش آمدید",
                    color = ZenoTeal,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "جهان وب را کشف کنید.",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZenoCard)
                .navigationBarsPadding()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            BottomItem("⌂", "خانه", true)
            BottomItem("▦", "دسته‌بندی", false)
            BottomItem("♧", "بوکمارک‌ها", false)
            BottomItem("↓", "دانلودها", false)
            BottomItem("☰", "بیشتر", false)
        }
    }
}

@Composable
fun ShortcutItem(
    symbol: String,
    label: String
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(52.dp)
                .background(
                    ZenoCard,
                    RoundedCornerShape(15.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = symbol,
                color = ZenoTeal,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}

@Composable
fun BottomItem(
    symbol: String,
    label: String,
    selected: Boolean
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = symbol,
            color = if (selected) {
                ZenoTeal
            } else {
                Color.LightGray
            },
            fontSize = 23.sp
        )

        Text(
            text = label,
            color = if (selected) {
                ZenoTeal
            } else {
                Color.LightGray
            },
            fontSize = 10.sp
        )
    }
}
