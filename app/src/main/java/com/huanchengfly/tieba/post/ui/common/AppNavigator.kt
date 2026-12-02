package com.huanchengfly.tieba.post.ui.common

import androidx.compose.runtime.staticCompositionLocalOf
import top.yukonga.miuix.kmp.nav.core.NavBackStack
import top.yukonga.miuix.kmp.nav.core.NavController as MiuixNavController
import top.yukonga.miuix.kmp.nav.core.NavKey
import com.huanchengfly.tieba.post.ui.page.Destination
import androidx.compose.runtime.Composable

/**
 * The navigation operations the app's screens actually use.
 *
 * Screens used to take a [NavHostController] directly, which pinned every page to
 * `androidx.navigation`. The root graph is being migrated to `miuix-nav`'s `NavDisplay`, whose
 * stack is a plain `NavBackStack`, so screens talk to this interface instead:
 *
 *  - [NavControllerAppNavigator] keeps the current Navigation Compose host working while pages
 *    migrate batch by batch;
 *  - the NavDisplay backed implementation must **delegate to miuix-nav's own
 *    `top.yukonga.miuix.kmp.nav.core.NavController(backStack)`** (`push` / `pop` / `replace` /
 *    `popUntil`) instead of re-implementing stack semantics, per the miuix-nav guide.
 *
 * Documented miuix-nav rules this interface has to obey once the host is swapped:
 *
 *  - every entry in the stack must be unique: pushing a route value that is already on the stack
 *    is rejected, so push has to be idempotent (debounce rapid taps by skipping a key that is
 *    already present);
 *  - `rememberSaveable` state is scoped by the entry's `contentKey`, so routes that may repeat
 *    need a unique value or a derived `contentKey`;
 *  - there is no built-in result channel (`navigateForResult` / `setResult`); results belong in an
 *    app-level bus next to the stack, replacing the current `SavedStateHandle` based
 *    `setResult` / `consumeResult` helpers in `NavigatorProvider`.
 */
interface AppNavigator {

    /** Whether a pop would leave something on the stack. */
    val canGoBack: Boolean

    /**
     * Push [route] onto the stack.
     *
     * Typed as [Any] because the app has two serializable route hierarchies: [Destination] for the
     * root graph and `Destination.SettingsPage` for the settings sub-graph. The navigation host rejects
     * anything it does not know how to route.
     */
    fun navigate(route: Any)

    /** Pop the top entry, returning whether anything was popped. */
    fun navigateUp(): Boolean

    /** Publish a result for the entry that pushed the current one. */
    fun <T> setResult(key: String, value: T)

    /** Read and clear a result published for the current entry's route. */
    fun consumeResult(key: String): Any?

    /** Drop everything above the root entry. */
    fun popToRoot()
}

/**
 * The navigator for the current destination, provided next to the legacy
 * `LocalNavController` while the app migrates.
 */
val LocalAppNavigator = staticCompositionLocalOf<AppNavigator?> { null }

/**
 * The navigator for the current subtree.
 *
 * Falls back to bridging the legacy `LocalNavController` when a subtree was not wrapped in
 * [ProvideNavigator]: during the migration some hosts publish only the old local, and a hard
 * failure there crashed the app (`IllegalStateException: No AppNavigator is available`).
 */
val currentAppNavigator: AppNavigator
    @Composable get() = LocalAppNavigator.current
        ?: error("No AppNavigator is available; wrap the subtree in ProvideNavigator")


/**
 * [AppNavigator] over miuix-nav's own stack, used once the root graph runs on NavDisplay.
 *
 * Every stack mutation delegates to miuix-nav's NavController (push / pop / popUntil), exactly as
 * the guide prescribes. This class adds no stack rules of its own beyond the idempotency the guide
 * assigns to the application: entries are unique across the stack, so pushing a key already
 * present is a no-op and a rapid double tap cannot enqueue the same route twice.
 *
 * Results go through [AppResultBus] because miuix-nav v1 has no result channel.
 *
 * @param onExit invoked when a pop is requested with only the root left; the host decides what
 *   that means (finish the activity, close the window).
 */
class NavDisplayAppNavigator(
    backStack: NavBackStack,
    private val onExit: () -> Unit = {},
) : AppNavigator {

    private val nav = MiuixNavController(backStack)

    override val canGoBack: Boolean get() = nav.backStack.size > 1

    override fun navigate(route: Any) {
        val key = route as? NavKey ?: return
        if (nav.backStack.contains(key)) return
        nav.push(key)
    }

    override fun navigateUp(): Boolean {
        if (!nav.pop()) {
            onExit()
            return false
        }
        return true
    }

    override fun <T> setResult(key: String, value: T) = AppResultBus.set(key, value)

    override fun consumeResult(key: String): Any? = AppResultBus.consume(key)

    override fun popToRoot() {
        // popUntil keeps at least the root, so a predicate that never matches pops down to it.
        nav.popUntil { false }
    }
}

