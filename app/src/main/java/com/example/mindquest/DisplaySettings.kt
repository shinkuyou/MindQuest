package com.example.mindquest

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

internal object DisplaySettings {
    fun prefs(context: Context) = context.getSharedPreferences("display", Context.MODE_PRIVATE)

    fun language(context: Context) = prefs(context).getString("language", "ru") ?: "ru"

    fun applyTheme(context: Context) {
        val dark = prefs(context).getBoolean("dark", false)
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}

abstract class QuestActivity : AppCompatActivity() {
    private lateinit var screenLanguage: String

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
        val prefs = DisplaySettings.prefs(this)
        val dark = prefs.getBoolean("dark", false)
        val choices = arrayOf(
            getString(R.string.language_setting) + " · " + if (screenLanguage == "ru") "Русский" else "English",
            getString(R.string.theme_setting) + " · " + getString(if (dark) R.string.theme_dark else R.string.theme_light)
        )
        MaterialAlertDialogBuilder(this).setTitle(R.string.display_settings)
            .setItems(choices) { _, selected ->
                if (selected == 0) {
                    MaterialAlertDialogBuilder(this).setTitle(R.string.language_setting)
                        .setSingleChoiceItems(arrayOf("Русский", "English"), if (screenLanguage == "ru") 0 else 1) { dialog, index ->
                            dialog.dismiss()
                            val language = if (index == 0) "ru" else "en"
                            if (language != screenLanguage) {
                                prefs.edit().putString("language", language).apply()
                                recreate()
                            }
                        }.setNegativeButton(R.string.cancel_label, null).show()
                } else {
                    val themes = arrayOf(getString(R.string.theme_light), getString(R.string.theme_dark))
                    MaterialAlertDialogBuilder(this).setTitle(R.string.theme_setting)
                        .setSingleChoiceItems(themes, if (dark) 1 else 0) { dialog, index ->
                            dialog.dismiss()
                            prefs.edit().putBoolean("dark", index == 1).apply()
                            DisplaySettings.applyTheme(this)
                        }.setNegativeButton(R.string.cancel_label, null).show()
                }
            }.setNegativeButton(R.string.close_label, null).show()
    }
}
