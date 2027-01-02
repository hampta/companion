package tools.fmc.companion

import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels

class MainActivity : ComponentActivity() {
    private val model: AppModel by viewModels()
    private val nav = Nav()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) Analytics.start(this)
        if (savedInstanceState == null) handle(intent)
        setContent { FmcTheme { App(model, nav); KeyAskDialog() } }
    }

    /** Not only in onCreate: Android may have ended or refused the service while the app was out of sight. */
    override fun onStart() {
        super.onStart()
        if (model.services) RpcService.start(this)
    }

    /** Back from the browser without an answer: the user closed the sign-in. AuthActivity comes first with one. */
    override fun onResume() {
        super.onResume()
        Logins.back(null)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    /** A link to a face opens it. */
    private fun handle(intent: Intent) {
        intent.dataString?.let(FaceLink::watchface)?.let {
            nav.tab = 0
            if (model.runsFigos) {
                nav.root()
                nav.figosLink = true
                return@let
            }
            nav.signingIn = false
            nav.face = it
        }
        // the ask notification (with the package) and the service's (without); in DEBUG also for screenshots:
        // adb shell am start -n … --ez apps true [--es app <package>]
        if (intent.getBooleanExtra("apps", false)) {
            nav.root()
            nav.tab = 2
            nav.app = intent.getStringExtra("app")
        }
        // Screenshots and manual checks: adb shell am start -n … --ei tab 1 --ez check true
        if (BuildConfig.DEBUG) {
            if (intent.hasExtra("tab")) nav.tab = intent.getIntExtra("tab", 0)
            if (intent.getBooleanExtra("signin", false)) nav.signingIn = true
            if (intent.getBooleanExtra("check", false)) model.check()
            if (intent.hasExtra("keyask")) lifecycleScope.launch { KeyAsk.ask(intent.getBooleanExtra("keyask", false)) }
            intent.getStringExtra("widgets")?.let { device ->
                nav.root()
                nav.tab = 1
                nav.widgets = true
                WidgetsModel.demo(device)
            }
            intent.getStringExtra("demo")?.let { state ->
                if (!intent.hasExtra("widgets")) nav.root()
                if (!nav.widgets) nav.tab = 2
                lifecycleScope.launch { AppsDemo.start(this@MainActivity, model, state) }
            }
        }
    }
}
