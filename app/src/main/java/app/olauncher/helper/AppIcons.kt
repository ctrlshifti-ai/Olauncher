package app.olauncher.helper

import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import android.widget.TextView
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

// Loads app icons for the "Show app icon" setting.
// Icons load on a background thread and are cached, so scrolling stays smooth.
object AppIcons {
    private val cache = ConcurrentHashMap<String, Drawable>()
    private val loading = ConcurrentHashMap.newKeySet<String>()
    private val loader = Executors.newSingleThreadExecutor()
    private val mainThread = Handler(Looper.getMainLooper())

    private fun key(packageName: String, user: UserHandle) = "$packageName|$user"

    // Returns the icon if it is already loaded, otherwise null
    fun getCached(packageName: String, user: UserHandle): Drawable? = cache[key(packageName, user)]

    // Loads the icon in the background, then calls onLoaded on the main thread.
    // onLoaded is not called if the icon can't be loaded, so a failure never causes a reload loop.
    fun loadAsync(context: Context, packageName: String, user: UserHandle, onLoaded: () -> Unit) {
        if (packageName.isEmpty()) return
        val key = key(packageName, user)
        if (cache.containsKey(key) || !loading.add(key)) return

        val appContext = context.applicationContext
        loader.execute {
            // Failed loads are not cached, so they are retried next time (e.g. once a paused work profile is back)
            val icon = load(appContext, packageName, user)
            if (icon != null) cache[key] = icon
            loading.remove(key)
            if (icon != null) mainThread.post(onLoaded)
        }
    }

    // Drops the cached icons of a package, so an updated or reinstalled app gets its new icon
    fun forget(packageName: String) {
        cache.keys.removeAll { it.startsWith("$packageName|") }
    }

    private fun load(context: Context, packageName: String, user: UserHandle): Drawable? {
        return try {
            // LauncherApps gives the right icon for work profile apps, with the work badge
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            launcherApps.getActivityList(packageName, user).firstOrNull()?.getBadgedIcon(0)
        } catch (e: Exception) {
            null
        }
    }
}

// Shows the icon right before the text, so it follows the text's alignment.
fun TextView.setTextWithIcon(label: CharSequence, icon: Drawable?) {
    if (icon == null) {
        text = label
        return
    }
    val size = (textSize * 1.1f).toInt()
    val iconCopy = icon.constantState?.newDrawable()?.mutate() ?: icon
    iconCopy.setBounds(0, 0, size, size)

    val align = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ImageSpan.ALIGN_CENTER else ImageSpan.ALIGN_BOTTOM
    // First character becomes the icon; the two spaces after it are the gap before the name
    val textWithIcon = SpannableStringBuilder("   ").append(label)
    textWithIcon.setSpan(ImageSpan(iconCopy, align), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    text = textWithIcon
}
