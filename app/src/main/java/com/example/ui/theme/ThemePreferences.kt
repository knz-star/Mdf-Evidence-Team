package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppearanceMode(val label: String) {
    SYSTEM("System (Default)"),
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

enum class AccentTheme(val label: String, val description: String) {
    MIDNIGHT("Midnight", "Deep navy, restrained contrast, cool blue accent"),
    LIGHT_PRO("Light Pro", "Refined graphite & clean iOS blue accent"),
    EMERALD("Emerald", "Green accent, calm and trustworthy"),
    GLASS("Glass", "Strong frosted glass aesthetics, clean silver accent"),
    AURORA("Aurora", "Controlled electric violet & magenta gradient accents")
}

enum class ButtonStyleOption(val label: String) {
    PILL("Pill (Default)"),
    ROUNDED("Rounded (16dp)"),
    SQUARE("Squircle (8dp)"),
    GLASS("Glass Specular")
}

enum class HomeTemplate(val label: String, val subtitle: String) {
    CLASSIC("Classic Dashboard", "Full overview with primary actions and batches"),
    FOCUS("Focus Dashboard", "Minimized clutter with direct resume hero action"),
    COMPACT("Compact Dashboard", "Dense status view optimized for fast triage")
}

enum class LinksTemplate(val label: String, val subtitle: String) {
    FOCUS("Focus Mode", "Large active cards with immediate resume"),
    COMPACT("Compact List", "Dense table list view for rapid scanning"),
    MULTI_CARD("Multi-Card View", "Visual grid with live progress badges")
}

enum class EvidenceTemplate(val label: String, val subtitle: String) {
    GUIDED("Guided Workflow", "Step-by-step wizard keeping attention on current action"),
    COMPACT("Compact Form", "Single-scroll responsive sheet with inline evidence"),
    FOCUS("Focus Form", "High-contrast distraction-free form prioritizing quick save")
}

data class ZipActionsConfig(
    val keepArchive: Boolean = true,
    val shareArchive: Boolean = true,
    val locateArchive: Boolean = true,
    val exportAndRemove: Boolean = false
)

object ThemePreferences {
    private const val PREFS_NAME = "mf_appearance_prefs"
    private const val KEY_APPEARANCE = "pref_appearance_mode"
    private const val KEY_THEME = "pref_accent_theme"
    private const val KEY_BUTTON_STYLE = "pref_button_style"
    private const val KEY_HOME_TEMPLATE = "pref_home_template"
    private const val KEY_LINKS_TEMPLATE = "pref_links_template"
    private const val KEY_EVIDENCE_TEMPLATE = "pref_evidence_template"
    private const val KEY_REDUCE_TRANSPARENCY = "pref_reduce_transparency"

    private const val KEY_ZIP_KEEP = "pref_zip_keep"
    private const val KEY_ZIP_SHARE = "pref_zip_share"
    private const val KEY_ZIP_LOCATE = "pref_zip_locate"
    private const val KEY_ZIP_EXPORT_REMOVE = "pref_zip_export_remove"

    private val _appearanceFlow = MutableStateFlow(AppearanceMode.DARK)
    val appearanceFlow: StateFlow<AppearanceMode> = _appearanceFlow.asStateFlow()

    private val _themeFlow = MutableStateFlow(AccentTheme.MIDNIGHT)
    val themeFlow: StateFlow<AccentTheme> = _themeFlow.asStateFlow()

    private val _buttonStyleFlow = MutableStateFlow(ButtonStyleOption.PILL)
    val buttonStyleFlow: StateFlow<ButtonStyleOption> = _buttonStyleFlow.asStateFlow()

    private val _homeTemplateFlow = MutableStateFlow(HomeTemplate.CLASSIC)
    val homeTemplateFlow: StateFlow<HomeTemplate> = _homeTemplateFlow.asStateFlow()

    private val _linksTemplateFlow = MutableStateFlow(LinksTemplate.FOCUS)
    val linksTemplateFlow: StateFlow<LinksTemplate> = _linksTemplateFlow.asStateFlow()

    private val _evidenceTemplateFlow = MutableStateFlow(EvidenceTemplate.GUIDED)
    val evidenceTemplateFlow: StateFlow<EvidenceTemplate> = _evidenceTemplateFlow.asStateFlow()

    private val _reduceTransparencyFlow = MutableStateFlow(false)
    val reduceTransparencyFlow: StateFlow<Boolean> = _reduceTransparencyFlow.asStateFlow()

    private val _zipActionsFlow = MutableStateFlow(ZipActionsConfig())
    val zipActionsFlow: StateFlow<ZipActionsConfig> = _zipActionsFlow.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val appModeStr = prefs.getString(KEY_APPEARANCE, AppearanceMode.DARK.name) ?: AppearanceMode.DARK.name
        _appearanceFlow.value = try { AppearanceMode.valueOf(appModeStr) } catch (_: Exception) { AppearanceMode.DARK }

        val themeStr = prefs.getString(KEY_THEME, AccentTheme.MIDNIGHT.name) ?: AccentTheme.MIDNIGHT.name
        _themeFlow.value = try { AccentTheme.valueOf(themeStr) } catch (_: Exception) { AccentTheme.MIDNIGHT }

        val btnStr = prefs.getString(KEY_BUTTON_STYLE, ButtonStyleOption.PILL.name) ?: ButtonStyleOption.PILL.name
        _buttonStyleFlow.value = try { ButtonStyleOption.valueOf(btnStr) } catch (_: Exception) { ButtonStyleOption.PILL }

        val homeTmplStr = prefs.getString(KEY_HOME_TEMPLATE, HomeTemplate.CLASSIC.name) ?: HomeTemplate.CLASSIC.name
        _homeTemplateFlow.value = try { HomeTemplate.valueOf(homeTmplStr) } catch (_: Exception) { HomeTemplate.CLASSIC }

        val linksTmplStr = prefs.getString(KEY_LINKS_TEMPLATE, LinksTemplate.FOCUS.name) ?: LinksTemplate.FOCUS.name
        _linksTemplateFlow.value = try { LinksTemplate.valueOf(linksTmplStr) } catch (_: Exception) { LinksTemplate.FOCUS }

        val evTmplStr = prefs.getString(KEY_EVIDENCE_TEMPLATE, EvidenceTemplate.GUIDED.name) ?: EvidenceTemplate.GUIDED.name
        _evidenceTemplateFlow.value = try { EvidenceTemplate.valueOf(evTmplStr) } catch (_: Exception) { EvidenceTemplate.GUIDED }

        _reduceTransparencyFlow.value = prefs.getBoolean(KEY_REDUCE_TRANSPARENCY, false)

        _zipActionsFlow.value = ZipActionsConfig(
            keepArchive = prefs.getBoolean(KEY_ZIP_KEEP, true),
            shareArchive = prefs.getBoolean(KEY_ZIP_SHARE, true),
            locateArchive = prefs.getBoolean(KEY_ZIP_LOCATE, true),
            exportAndRemove = prefs.getBoolean(KEY_ZIP_EXPORT_REMOVE, false)
        )
    }

    fun setAppearanceMode(context: Context, mode: AppearanceMode) {
        _appearanceFlow.value = mode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_APPEARANCE, mode.name).apply()
    }

    fun setAccentTheme(context: Context, theme: AccentTheme) {
        _themeFlow.value = theme
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, theme.name).apply()
    }

    fun setButtonStyle(context: Context, style: ButtonStyleOption) {
        _buttonStyleFlow.value = style
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_BUTTON_STYLE, style.name).apply()
    }

    fun setHomeTemplate(context: Context, template: HomeTemplate) {
        _homeTemplateFlow.value = template
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_HOME_TEMPLATE, template.name).apply()
    }

    fun setLinksTemplate(context: Context, template: LinksTemplate) {
        _linksTemplateFlow.value = template
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_LINKS_TEMPLATE, template.name).apply()
    }

    fun setEvidenceTemplate(context: Context, template: EvidenceTemplate) {
        _evidenceTemplateFlow.value = template
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_EVIDENCE_TEMPLATE, template.name).apply()
    }

    fun setReduceTransparency(context: Context, enabled: Boolean) {
        _reduceTransparencyFlow.value = enabled
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_REDUCE_TRANSPARENCY, enabled).apply()
    }

    fun setZipActions(context: Context, config: ZipActionsConfig) {
        _zipActionsFlow.value = config
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ZIP_KEEP, config.keepArchive)
            .putBoolean(KEY_ZIP_SHARE, config.shareArchive)
            .putBoolean(KEY_ZIP_LOCATE, config.locateArchive)
            .putBoolean(KEY_ZIP_EXPORT_REMOVE, config.exportAndRemove)
            .apply()
    }

    fun resetToDefaults(context: Context) {
        setAppearanceMode(context, AppearanceMode.DARK)
        setAccentTheme(context, AccentTheme.MIDNIGHT)
        setButtonStyle(context, ButtonStyleOption.PILL)
        setHomeTemplate(context, HomeTemplate.CLASSIC)
        setLinksTemplate(context, LinksTemplate.FOCUS)
        setEvidenceTemplate(context, EvidenceTemplate.GUIDED)
        setReduceTransparency(context, false)
        setZipActions(context, ZipActionsConfig())
    }
}
