package com.zeno.browser

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Movie
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

import kotlinx.coroutines.delay

private val ZenoBlack = Color(0xFF101719)
private val ZenoTeal = Color(0xFF48C9B0)
private val ZenoCard = Color(0xFF1C292D)

@Composable
fun zenoAssetFont(fileName: String): FontFamily {
    val context = LocalContext.current

    return remember(fileName) {
        val typeface = runCatching {
            Typeface.createFromAsset(
                context.assets,
                "fonts/$fileName"
            )
        }.getOrNull()

        if (typeface != null) {
            FontFamily(typeface)
        } else {
            FontFamily.Default
        }
    }
}

fun zenoTypography(persian: FontFamily): Typography {
    val base = Typography()

    fun TextStyle.withPersianFont() =
        copy(fontFamily = persian)

    return base.copy(
        displayLarge = base.displayLarge.withPersianFont(),
        displayMedium = base.displayMedium.withPersianFont(),
        displaySmall = base.displaySmall.withPersianFont(),
        headlineLarge = base.headlineLarge.withPersianFont(),
        headlineMedium = base.headlineMedium.withPersianFont(),
        headlineSmall = base.headlineSmall.withPersianFont(),
        titleLarge = base.titleLarge.withPersianFont(),
        titleMedium = base.titleMedium.withPersianFont(),
        titleSmall = base.titleSmall.withPersianFont(),
        bodyLarge = base.bodyLarge.withPersianFont(),
        bodyMedium = base.bodyMedium.withPersianFont(),
        bodySmall = base.bodySmall.withPersianFont(),
        labelLarge = base.labelLarge.withPersianFont(),
        labelMedium = base.labelMedium.withPersianFont(),
        labelSmall = base.labelSmall.withPersianFont()
    )
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val persianFont = zenoAssetFont("Estedad.ttf")
            val englishFont = zenoAssetFont("Inter.ttf")

            var showSplash by remember {
                mutableStateOf(true)
            }

            LaunchedEffect(Unit) {
                window.decorView.systemUiVisibility =
                    (
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )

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
                ),
                typography = zenoTypography(persianFont)
            ) {
                if (showSplash) {
                    SplashScreen(
                        persianFont = persianFont,
                        englishFont = englishFont
                    )
                } else {
                    HomeScreen(
                        persianFont = persianFont,
                        englishFont = englishFont
                    )
                }
            }
        }
    }
}
@Composable
fun SplashScreen(
    persianFont: FontFamily,
    englishFont: FontFamily
) {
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
        mutableIntStateOf(0)
    }

    LaunchedEffect(movie) {
        val duration = movie.duration().coerceAtLeast(1)
        val startTime = withFrameNanos { it }

        while (true) {
            val frameTime = withFrameNanos { it }

            val elapsedMs =
                (frameTime - startTime) / 1_000_000.0

            val animationTime =
                ((elapsedMs * 1.12) % duration).toInt()

            movie.setTime(animationTime)

            canvas.drawColor(
                android.graphics.Color.TRANSPARENT
            )

            movie.draw(canvas, 0f, 0f)

            frameTick++
        }
    }

    @Suppress("UNUSED_VARIABLE")
    val animationFrame = frameTick

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZenoBlack),
        contentAlignment = Alignment.Center
    ) {

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Isfahan animated background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            filterQuality = FilterQuality.High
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
                fontFamily = englishFont,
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
                fontFamily = persianFont
            )
        }
    }
}
@Composable
fun HomeScreen(
    persianFont: FontFamily,
    englishFont: FontFamily
) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current

    var searchText by remember {
        mutableStateOf("")
    }

    var addressText by remember {
        mutableStateOf("")
    }

    var browserUrl by remember {
        mutableStateOf<String?>(null)
    }

    var webView by remember {
        mutableStateOf<WebView?>(null)
    }

    val searchFont = if (
        searchText.any { it in '\u0000'..'\u024F' }
    ) {
        englishFont
    } else {
        persianFont
    }

    fun openPage(input: String) {
        val value = input.trim()

        if (value.isEmpty()) return

        val url = when {
            value.startsWith("https://", true) ||
            value.startsWith("http://", true) -> value

            !value.contains(" ") &&
            value.contains(".") -> "https://$value"

            else -> "https://www.google.com/search?q=${Uri.encode(value)}"
        }

        addressText = url
        browserUrl = url
    }

    fun closeBrowser() {
        webView?.stopLoading()
        webView?.destroy()
        webView = null
        browserUrl = null
        addressText = ""
    }

    BackHandler(enabled = browserUrl != null) {
        val currentWebView = webView

        if (currentWebView?.canGoBack() == true) {
            currentWebView.goBack()
        } else {
            closeBrowser()
        }
    }

    if (browserUrl != null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ZenoBlack)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZenoCard)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = addressText,
                    onValueChange = {
                        addressText = it
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 13.sp,
                        fontFamily = englishFont
                    ),
                    placeholder = {
                        Text(
                            "آدرس سایت یا جست‌وجو",
                            fontFamily = persianFont,
                            color = Color.LightGray
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            openPage(addressText)
                            keyboard?.hide()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZenoTeal,
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = ZenoTeal
                    )
                )

                TextButton(
                    onClick = {
                        openPage(addressText)
                        keyboard?.hide()
                    }
                ) {
                    Text("برو", color = ZenoTeal)
                }
            }
                        AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                factory = { ctx ->
                    WebView(ctx).apply {

                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadsImagesAutomatically = true

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(
                                view: WebView?,
                                url: String?
                            ) {
                                super.onPageFinished(view, url)

                                if (url != null) {
                                    addressText = url
                                }
                            }
                        }

                        webChromeClient = WebChromeClient()

                        tag = browserUrl
                        loadUrl(browserUrl!!)
                        webView = this
                    }
                },

                update = { view ->
                    if (view.tag != browserUrl) {
                        view.tag = browserUrl
                        view.loadUrl(browserUrl!!)
                    }

                    webView = view
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZenoCard)
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = {
                        if (webView?.canGoBack() == true) {
                            webView?.goBack()
                        }
                    }
                ) {
                    Text("‹", fontSize = 26.sp, color = Color.White)
                }

                TextButton(
                    onClick = {
                        if (webView?.canGoForward() == true) {
                            webView?.goForward()
                        }
                    }
                ) {
                    Text("›", fontSize = 26.sp, color = Color.White)
                }

                TextButton(
                    onClick = {
                        webView?.reload()
                    }
                ) {
                    Text("⟳", fontSize = 23.sp, color = ZenoTeal)
                }

                TextButton(
                    onClick = {
                        closeBrowser()
                    }
                ) {
                    Text("⌂", fontSize = 23.sp, color = ZenoTeal)
                }
            }
        }

    } else {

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
                        fontFamily = englishFont,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 5.sp
                    )

                    Text(
                        text = "زنو، به وسعت جهان",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontFamily = persianFont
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
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = searchFont
                ),
                placeholder = {
                    Text(
                        text = "جست‌وجو در وب...",
                        color = Color.LightGray,
                        fontFamily = persianFont
                    )
                },
                leadingIcon = {
                    Text("⌕", fontSize = 27.sp)
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            openPage(searchText)
                            keyboard?.hide()
                        }
                    ) {
                        Text(
                            "⌕",
                            fontSize = 25.sp,
                            color = ZenoTeal
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        openPage(searchText)
                        keyboard?.hide()
                    }
                ),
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
                ShortcutItem("G", "Google", englishFont)
                ShortcutItem("▶", "YouTube", englishFont)
                ShortcutItem("W", "Wikipedia", englishFont)
                ShortcutItem("✈", "Telegram", englishFont)
                ShortcutItem("+", "افزودن", persianFont)
            }

            Spacer(modifier = Modifier.height(22.dp))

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
                        fontWeight = FontWeight.Bold,
                        fontFamily = persianFont
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "جهان وب را کشف کنید.",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontFamily = persianFont
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZenoCard)
                    .navigationBarsPadding()
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomItem("⌂", "خانه", true, persianFont)
                BottomItem("▦", "دسته‌بندی", false, persianFont)
                BottomItem("♧", "بوکمارک‌ها", false, persianFont)
                BottomItem("↓", "دانلودها", false, persianFont)
                BottomItem("☰", "بیشتر", false, persianFont)
            }
        }
    }
}

@Composable
fun ShortcutItem(
    symbol: String,
    label: String,
    font: FontFamily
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

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontFamily = font
        )
    }
}

@Composable
fun BottomItem(
    symbol: String,
    label: String,
    selected: Boolean,
    font: FontFamily
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = symbol,
            color = if (selected) ZenoTeal else Color.LightGray,
            fontSize = 23.sp
        )

        Text(
            text = label,
            color = if (selected) ZenoTeal else Color.LightGray,
            fontSize = 10.sp,
            fontFamily = font
        )
    }
}
