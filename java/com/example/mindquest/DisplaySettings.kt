package com.example.mindquest

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.WindowCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

internal object DisplaySettings {
    fun prefs(context: Context) = context.getSharedPreferences("display", Context.MODE_PRIVATE)

    fun language(context: Context) = prefs(context).getString("language", "ru") ?: "ru"

    private val modes = intArrayOf(AppCompatDelegate.MODE_NIGHT_NO,
        AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    val themeTitles = intArrayOf(R.string.theme_light, R.string.theme_dark, R.string.theme_system)

    fun themeIndex(context: Context): Int {
        val preferences = prefs(context)
        val previous = if (preferences.getBoolean("dark", false)) 1 else 0
        return preferences.getInt("themeMode", previous).coerceIn(0, modes.lastIndex)
    }

    fun selectTheme(context: Context, index: Int) {
        prefs(context).edit().putInt("themeMode", index).remove("dark").apply()
        applyTheme(context)
    }

    fun applyTheme(context: Context) {
        AppCompatDelegate.setDefaultNightMode(modes[themeIndex(context)])
    }
}

abstract class QuestActivity : AppCompatActivity() {
    private lateinit var screenLanguage: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val light = resources.getBoolean(R.bool.light_bars)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }

    override fun attachBaseContext(base: Context) {
        screenLanguage = DisplaySettings.language(base)
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(screenLanguage))
        super.attachBaseContext(base.createConfigurationContext(config))
    }

    override fun onResume() {
        super.onResume()
        if (screenLanguage != DisplaySettings.language(this)) recreate()
    }

    protected fun showDisplaySettings() {
        val options = arrayOf(
            getString(R.string.language_setting) + " · " + languageName(),
            getString(R.string.theme_setting) + " · " + getString(DisplaySettings.themeTitles[DisplaySettings.themeIndex(this)])
        )
        MaterialAlertDialogBuilder(this).setTitle(R.string.display_settings)
            .setItems(options) { _, selected -> if (selected == 0) selectLanguage() else selectTheme() }
            .setNegativeButton(R.string.close_label, null).show()
    }

    protected fun languageName() = if (screenLanguage == "ru") "Русский" else "English"

    protected fun selectLanguage() {
        MaterialAlertDialogBuilder(this).setTitle(R.string.language_setting)
            .setSingleChoiceItems(arrayOf("Русский", "English"), if (screenLanguage == "ru") 0 else 1) { dialog, index ->
                dialog.dismiss()
                val language = if (index == 0) "ru" else "en"
                if (language != screenLanguage) {
                    DisplaySettings.prefs(this).edit().putString("language", language).apply()
                    recreate()
                }
            }.setNegativeButton(R.string.cancel_label, null).show()
    }

    protected fun selectTheme(changed: () -> Unit = {}) {
        val titles = DisplaySettings.themeTitles.map(::getString).toTypedArray()
        MaterialAlertDialogBuilder(this).setTitle(R.string.theme_setting)
            .setSingleChoiceItems(titles, DisplaySettings.themeIndex(this)) { dialog, index ->
                dialog.dismiss()
                DisplaySettings.selectTheme(this, index)
                changed()
            }.setNegativeButton(R.string.cancel_label, null).show()
    }
}
