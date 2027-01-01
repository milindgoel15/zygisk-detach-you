package com.mgprojects.detachyou.ui.apps.components

import android.content.Context
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.data.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val ICON_SIZE = 44.dp

/** Keeps decoded icons so scrolling back costs nothing. */
private object IconCache : LruCache<String, ImageBitmap>(8 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
}

private fun loadIcon(context: Context, app: AppEntry, sizePx: Int): ImageBitmap? {
    val own = if (app.installed) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName) }.getOrNull()
    } else {
        null
    }
    return (own ?: context.getDrawable(R.mipmap.uninstalled_app))
        ?.toBitmap(sizePx, sizePx)
        ?.asImageBitmap()
        // Upload to the GPU ahead of the first draw.
        ?.also { it.prepareToDraw() }
}

@Composable
fun AppIcon(app: AppEntry) {
    val context = LocalContext.current.applicationContext
    val sizePx = with(LocalDensity.current) { ICON_SIZE.roundToPx() }
    val key = "${app.packageName}:$sizePx"
    val icon by produceState(IconCache.get(key), key) {
        if (value == null) {
            value = withContext(Dispatchers.IO) { loadIcon(context, app, sizePx) }
                ?.also { IconCache.put(key, it) }
        }
    }
    val modifier = Modifier.size(ICON_SIZE)
    icon?.let { Image(it, contentDescription = null, modifier = modifier) } ?: Box(modifier)
}
