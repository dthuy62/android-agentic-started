#!/usr/bin/env bash
# Usage: scripts/new-feature.sh <name> [--mvi]   (name: lowercase, e.g. profile)
# Creates feature/<name>/api (its NavKey) and feature/<name>/impl (screen, ViewModel, nav entry, test), includes
# both in settings.gradle.kts and registers the entry in :app. Default is MVVM-lite; --mvi uses MviViewModel.
set -euo pipefail
NAME="${1:?feature name required, e.g. profile}"
STYLE="${2:-}"
[[ "$NAME" =~ ^[a-z][a-z0-9]*$ ]] || { echo "name must be lowercase letters/digits"; exit 1; }
[[ -z "$STYLE" || "$STYLE" == "--mvi" ]] || { echo "unknown option: $STYLE (only --mvi is supported)"; exit 1; }
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
GRADLE="$ROOT/app/build.gradle.kts"
BASE_PKG="$(sed -nE 's/^[[:space:]]*namespace[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' "$GRADLE" | head -n 1)"
[[ -n "$BASE_PKG" ]] || { echo "namespace not found in app/build.gradle.kts"; exit 1; }
MODULE="$ROOT/feature/$NAME"
[[ -e "$MODULE" ]] && { echo "feature/$NAME already exists"; exit 1; }
NAV_GRAPH="$ROOT/app/src/main/kotlin/${BASE_PKG//.//}/navigation/NavGraph.kt"
grep -q "entryProvider = entryProvider {" "$NAV_GRAPH" || { echo "entryProvider block not found in $NAV_GRAPH"; exit 1; }
CAP="$(tr '[:lower:]' '[:upper:]' <<< "${NAME:0:1}")${NAME:1}"
API_PKG="$BASE_PKG.feature.$NAME.api"
PKG="$BASE_PKG.feature.$NAME.impl"
API_DIR="$MODULE/api/src/main/kotlin/${API_PKG//.//}"
DIR="$MODULE/impl/src/main/kotlin/${PKG//.//}"
TEST_DIR="$MODULE/impl/src/test/kotlin/${PKG//.//}"
mkdir -p "$API_DIR" "$DIR" "$TEST_DIR"

cat > "$MODULE/api/build.gradle.kts" <<KT
plugins {
    alias(libs.plugins.agentic.android.feature.api)
}

android {
    namespace = "$API_PKG"
}
KT

cat > "$MODULE/impl/build.gradle.kts" <<KT
plugins {
    alias(libs.plugins.agentic.android.feature.impl)
}

android {
    namespace = "$PKG"
}

dependencies {
    implementation(projects.feature.$NAME.api)
}
KT

cat > "$API_DIR/${CAP}Route.kt" <<KT
package $API_PKG

import $BASE_PKG.core.navigation.Navigator
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object ${CAP}Route : NavKey

/** Other features open this one through here; they depend on this api module, never on the impl. */
fun Navigator.navigateTo${CAP}() = navigate(${CAP}Route)
KT

cat > "$DIR/${CAP}Entry.kt" <<KT
package $PKG

import $BASE_PKG.core.navigation.Navigator
import $API_PKG.${CAP}Route
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

fun EntryProviderScope<NavKey>.${NAME}Entry(navigator: Navigator) {
    entry<${CAP}Route> { ${CAP}Screen(onBack = navigator::goBack) }
}
KT

mkdir -p "$MODULE/impl/src/main/res/values"
cat > "$MODULE/impl/src/main/res/values/strings.xml" <<KT
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="${NAME}_title">${CAP}</string>
</resources>
KT

# A tile on Home. Delete this file if the feature is a screen of another mini-app, not one of its own.
cat > "$DIR/${CAP}MiniAppModule.kt" <<KT
package $PKG

import $BASE_PKG.core.ui.miniapp.MiniApp
import $API_PKG.${CAP}Route
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/** Puts $NAME on the Home grid. Delete this module to keep the feature off Home. */
@Module
@InstallIn(SingletonComponent::class)
object ${CAP}MiniAppModule {
    @Provides
    @IntoSet
    fun miniApp() = MiniApp(title = R.string.${NAME}_title, icon = Icons.Default.Star, route = ${CAP}Route, order = 50)
}
KT

if [[ "$STYLE" == "--mvi" ]]; then
cat > "$DIR/${CAP}Contract.kt" <<KT
package $PKG

import androidx.compose.runtime.Immutable
import $BASE_PKG.core.ui.mvi.UiIntent
import $BASE_PKG.core.ui.mvi.UiState

@Immutable
data class ${CAP}State(val title: String = "$CAP", val refreshCount: Int = 0) : UiState

sealed interface ${CAP}Intent : UiIntent {
    data object Refresh : ${CAP}Intent
}
KT

cat > "$DIR/${CAP}ViewModel.kt" <<KT
package $PKG

import $BASE_PKG.core.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** MVI: use when state is interdependent, async work needs ordering, or async work streams into the state. */
@HiltViewModel
class ${CAP}ViewModel @Inject constructor() : MviViewModel<${CAP}State, ${CAP}Intent>(${CAP}State()) {
    override fun handleIntent(intent: ${CAP}Intent) {
        when (intent) {
            ${CAP}Intent.Refresh -> setState { copy(refreshCount = refreshCount + 1) }
        }
    }
}
KT

cat > "$DIR/${CAP}Screen.kt" <<KT
package $PKG

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
@Suppress("UnusedParameter") // onBack: wire it to a back or close button when the screen gets one.
fun ${CAP}Screen(onBack: () -> Unit, viewModel: ${CAP}ViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ${CAP}Content(state, onIntent = viewModel::onIntent)
}

@Composable
fun ${CAP}Content(state: ${CAP}State, onIntent: (${CAP}Intent) -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().clickable { onIntent(${CAP}Intent.Refresh) },
        contentAlignment = Alignment.Center,
    ) {
        Text(state.title)
    }
}
KT

cat > "$TEST_DIR/${CAP}ViewModelTest.kt" <<KT
package $PKG

import org.junit.Assert.assertEquals
import org.junit.Test

class ${CAP}ViewModelTest {
    @Test
    fun \`initial state shows the title\`() {
        assertEquals("$CAP", ${CAP}ViewModel().state.value.title)
    }
}
KT
else
cat > "$DIR/${CAP}ViewModel.kt" <<KT
package $PKG

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class ${CAP}UiState(val title: String = "$CAP")

/** MVVM-lite by default. Switch to MviViewModel only if the screen needs it (see AGENTS.md). */
@HiltViewModel
class ${CAP}ViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(${CAP}UiState())
    val uiState: StateFlow<${CAP}UiState> = _uiState.asStateFlow()
}
KT

cat > "$DIR/${CAP}Screen.kt" <<KT
package $PKG

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
@Suppress("UnusedParameter") // onBack: wire it to a back or close button when the screen gets one.
fun ${CAP}Screen(onBack: () -> Unit, viewModel: ${CAP}ViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ${CAP}Content(state)
}

@Composable
fun ${CAP}Content(state: ${CAP}UiState, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(state.title)
    }
}
KT

cat > "$TEST_DIR/${CAP}ViewModelTest.kt" <<KT
package $PKG

import org.junit.Assert.assertEquals
import org.junit.Test

class ${CAP}ViewModelTest {
    @Test
    fun \`initial state shows the title\`() {
        assertEquals("$CAP", ${CAP}ViewModel().uiState.value.title)
    }
}
KT
fi


# Register the modules and the nav entry. Only :app knows every feature impl.
printf 'include(":feature:%s:api")\ninclude(":feature:%s:impl")\n' "$NAME" "$NAME" >> "$ROOT/settings.gradle.kts"
perl -0pi -e "s/(    implementation\(projects\.core\.navigation\)\n)/\$1    implementation(projects.feature.$NAME.impl)\n/" "$GRADLE"
perl -0pi -e "s/(import \Q$BASE_PKG\E\.core\.navigation\.Navigator\n)/\$1import $PKG.${NAME}Entry\n/; s/(entryProvider = entryProvider \{\n)/\$1            ${NAME}Entry(navigator)\n/" "$NAV_GRAPH"

echo "Created feature/$NAME/api and feature/$NAME/impl (${STYLE:---mvvm-lite}), registered them in settings.gradle.kts and :app, and added a Home tile (${CAP}MiniAppModule)."
echo "Open it from another feature: add implementation(projects.feature.$NAME.api) there and call navigator.navigateTo${CAP}()."
echo "Run ./gradlew ktlintFormat, then add light and dark screenshot tests for ${CAP}Content (see feature/chat/impl)."
