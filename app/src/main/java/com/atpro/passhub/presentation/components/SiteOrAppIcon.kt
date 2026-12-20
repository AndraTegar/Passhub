package com.atpro.passhub.presentation.components

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.atpro.passhub.ui.theme.CoklatGelap
import com.atpro.passhub.ui.theme.PutihPure
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

@Composable
fun SiteOrAppIcon(
    siteName: String,
    containerSize: Dp = 40.dp,
    iconSize: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(siteName) {
        mutableStateOf(IconResolver.getCachedIcon(siteName))
    }

    LaunchedEffect(siteName) {
        if (bitmap == null) {
            bitmap = IconResolver.resolveIcon(context, siteName)
        }
    }

    Box(
        modifier = modifier
            .size(containerSize)
            .clip(CircleShape)
            .background(PutihPure),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = siteName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(iconSize)
                    .clip(CircleShape)
            )
        } else {
            // Ikon default
            Icon(
                imageVector = Icons.Outlined.Public,
                contentDescription = "Default Globe Icon",
                tint = CoklatGelap,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

private object IconResolver {
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()
    private val notFoundCache = ConcurrentHashMap.newKeySet<String>()
    @Volatile
    private var appIndex: Map<String, String>? = null

    fun getCachedIcon(siteName: String): ImageBitmap? {
        return iconCache[siteName.trim().lowercase()]
    }

    suspend fun resolveIcon(context: Context, siteName: String): ImageBitmap? =
        withContext(Dispatchers.IO) {
            val key = siteName.trim().lowercase()
            if (key.isEmpty() || notFoundCache.contains(key)) return@withContext null
            iconCache[key]?.let { return@withContext it }

            // 1. Coba cari dari aplikasi yang terpasang di HP
            val appIcon = loadInstalledAppIcon(context, key)
            if (appIcon != null) {
                iconCache[key] = appIcon
                return@withContext appIcon
            }

            // 2. Jika berbentuk domain/website, ambil favicon-nya
            val domain = extractDomain(key)
            if (domain != null) {
                val favicon = loadWebsiteFavicon(domain)
                if (favicon != null) {
                    iconCache[key] = favicon
                    return@withContext favicon
                }
            }

            // 3. Tandai gagal agar tidak terus mengulang request saat di-scroll
            notFoundCache.add(key)
            null
        }

    private fun loadInstalledAppIcon(context: Context, queryLower: String): ImageBitmap? {
        val pm = context.packageManager

        // Bangun indeks aplikasi sekali saja
        val index = appIndex ?: run {
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }

            buildMap {
                resolveInfos.forEach { info ->
                    val label = info.loadLabel(pm).toString().trim().lowercase()
                    val pkg = info.activityInfo.packageName
                    put(label, pkg)
                    put(pkg.lowercase(), pkg)
                }
            }.also { appIndex = it }
        }

        val matchedPackage = index[queryLower] ?: return null
        return try {
            pm.getApplicationIcon(matchedPackage)
                .toBitmap(width = 96, height = 96)
                .asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun extractDomain(raw: String): String? {
        val cleaned = raw
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
            .substringBefore("?")
            .substringBefore(":")
            .trim()
        return if (cleaned.contains(".") && !cleaned.contains(" ") && cleaned.length >= 4) {
            cleaned
        } else {
            null
        }
    }

    private fun loadWebsiteFavicon(domain: String): ImageBitmap? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL("https://www.google.com/s2/favicons?domain=$domain&sz=128")
            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                instanceFollowRedirects = true
            }

            // Hanya terima jika status 200 OK
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
