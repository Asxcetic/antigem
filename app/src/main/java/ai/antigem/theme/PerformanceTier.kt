package ai.antigem.theme

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Adaptive visual performance tier classified once at startup.
 *
 * - [HIGH]: API 31+ non-low-RAM devices (subtle translucency, hardware blur/backdrop where appropriate,
 *   spring micro-animations).
 * - [BALANCED]: Mid-tier fallback when explicitly tuned.
 * - [LOW]: API < 31, low-RAM devices, or user-selected Reduced Visual Effects (zero blur/backdrop passes,
 *   crisp solid tonal surfaces, 1dp hairline borders, instant/lightweight transitions).
 */
enum class PerformanceTier {
    HIGH,
    BALANCED,
    LOW;

    val supportsBlurAndBackdrop: Boolean
        get() = this == HIGH

    val supportsSpringAnimations: Boolean
        get() = this != LOW
}

/**
 * User-selectable visual effects override exposed in Appearance settings.
 */
enum class VisualEffectsMode(val prefValue: String) {
    AUTO("auto"),
    HIGH("high"),
    REDUCED("reduced");

    companion object {
        fun fromPref(raw: String?): VisualEffectsMode = when (raw?.lowercase()) {
            HIGH.prefValue -> HIGH
            REDUCED.prefValue -> REDUCED
            else -> AUTO
        }
    }
}

object PerformanceTierManager {
    private const val PREFS_NAME = "antigem_performance_tier"
    private const val KEY_VISUAL_EFFECTS_MODE = "visual_effects_mode"

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var hardwareTier: PerformanceTier = PerformanceTier.BALANCED

    var mode by mutableStateOf(VisualEffectsMode.AUTO)
        private set

    var tier by mutableStateOf(PerformanceTier.BALANCED)
        private set

    fun init(context: Context) {
        if (appContext != null) return
        synchronized(this) {
            if (appContext != null) return
            val app = context.applicationContext
            appContext = app
            hardwareTier = detectHardwareTier(app)
            val savedMode = runCatching {
                val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                VisualEffectsMode.fromPref(prefs.getString(KEY_VISUAL_EFFECTS_MODE, VisualEffectsMode.AUTO.prefValue))
            }.getOrDefault(VisualEffectsMode.AUTO)
            mode = savedMode
            tier = resolveTier(savedMode, hardwareTier)
        }
    }

    fun updateMode(newMode: VisualEffectsMode) {
        mode = newMode
        tier = resolveTier(newMode, hardwareTier)
        val app = appContext ?: return
        runCatching {
            app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_VISUAL_EFFECTS_MODE, newMode.prefValue)
                .apply()
        }
    }

    fun effectiveTier(context: Context? = null): PerformanceTier {
        if (appContext == null && context != null) {
            init(context)
        }
        return tier
    }

    private fun detectHardwareTier(context: Context): PerformanceTier {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return PerformanceTier.LOW
        }
        val isLowRam = runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            am?.isLowRamDevice == true
        }.getOrDefault(false)
        return if (isLowRam) PerformanceTier.LOW else PerformanceTier.HIGH
    }

    private fun resolveTier(mode: VisualEffectsMode, detected: PerformanceTier): PerformanceTier = when (mode) {
        VisualEffectsMode.AUTO -> detected
        VisualEffectsMode.HIGH -> PerformanceTier.HIGH
        VisualEffectsMode.REDUCED -> PerformanceTier.LOW
    }
}

val LocalPerformanceTier = staticCompositionLocalOf { PerformanceTier.BALANCED }
