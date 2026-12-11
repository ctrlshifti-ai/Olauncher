package app.olauncher.helper

import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.UserHandle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import android.widget.TextView

// Loads app icons for the "Show app icon" setting, cached so scrolling stays smooth.
object AppIcons {
    private val cache = HashMap<String, Drawable?>()

    fun get(context: Context, packageName: String, user: UserHandle): Drawable? {
        if (packageName.isEmpty()) return null
        return cache.getOrPut("$packageName|$user") { load(context, packageName, user) }
    }

    private fun load(context: Context, packageName: String, user: UserHandle): Drawable? {
        return try {
            // LauncherApps gives the right icon for work profile apps too
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            launcherApps.getActivityList(packageName, user).firstOrNull()?.getBadgedIcon(0)
                ?: context.packageManager.getApplicationIcon(packageName)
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
