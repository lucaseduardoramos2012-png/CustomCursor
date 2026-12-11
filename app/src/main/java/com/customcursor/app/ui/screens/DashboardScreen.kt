import android.content.Context
import android.provider.Settings

fun isAccOn(ctx: Context): Boolean {
    val expected = android.content.ComponentName(
        ctx,
        com.customcursor.app.accessibility.CursorAccessibilityService::class.java
    )

    val enabled = Settings.Secure.getString(
        ctx.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false

    return enabled.split(':').any {
        android.content.ComponentName.unflattenFromString(it) == expected
    }
}
