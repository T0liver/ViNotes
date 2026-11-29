package hu.toliver.vinotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.os.LocaleListCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import hu.toliver.vinotes.domain.model.enums.AppLanguage
import hu.toliver.vinotes.domain.model.enums.ThemeMode
import hu.toliver.vinotes.domain.repository.AppPreferencesRepository
import hu.toliver.vinotes.ui.navigation.VinNoteNavGraph
import hu.toliver.vinotes.ui.screen.settings.ThemeViewModel
import hu.toliver.vinotes.ui.theme.ViNotesTheme
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var appPreferences: AppPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val (initialTheme, initialLanguage) = runBlocking(Dispatchers.IO) {
            appPreferences.themeMode.first() to appPreferences.appLanguage.first()
        }
        AppCompatDelegate.setApplicationLocales(initialLanguage.toLocaleListCompat())
        setContent {
            MainActivityContent(
                initialTheme = initialTheme,
                initialLanguage = initialLanguage,
            )
        }
    }
}

@Preview
@Composable
private fun MainActivityContent(
    initialTheme: ThemeMode = ThemeMode.SYSTEM,
    initialLanguage: AppLanguage = AppLanguage.SYSTEM,
) {
    val vm: ThemeViewModel = hiltViewModel()
    val themeFromStore by vm.themeMode.collectAsStateWithLifecycle()
    val languageFromStore by vm.appLanguage.collectAsStateWithLifecycle()

    val theme = remember(themeFromStore, initialTheme) {
        if (themeFromStore == ThemeMode.SYSTEM && initialTheme != ThemeMode.SYSTEM) {
            initialTheme
        } else {
            themeFromStore
        }
    }
    val language = remember(languageFromStore, initialLanguage) {
        if (languageFromStore == AppLanguage.SYSTEM && initialLanguage != AppLanguage.SYSTEM) {
            initialLanguage
        } else {
            languageFromStore
        }
    }

    LaunchedEffect(language) {
        AppCompatDelegate.setApplicationLocales(language.toLocaleListCompat())
    }

    val dark = when (theme) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    ViNotesTheme(darkTheme = dark) {
        VinNoteNavGraph()
    }
}

private fun AppLanguage.toLocaleListCompat(): LocaleListCompat =
    when (this) {
        AppLanguage.SYSTEM -> LocaleListCompat.getEmptyLocaleList()
        AppLanguage.ENGLISH -> LocaleListCompat.forLanguageTags("en")
        AppLanguage.HUNGARIAN -> LocaleListCompat.forLanguageTags("hu")
    }
