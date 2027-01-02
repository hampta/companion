package tools.fmc.companion

import android.content.Context
import tools.fmc.companion.wire.KeyValueStore

/** The two apps this copy is made for. The store has neither, so their names, icons and settings pages come from here. */
object MyApps {
    class Mine(val title: String, val icon: Int)

    val all = mapOf("zmina" to Mine("Зміна", R.drawable.my_zmina), "badge" to Mine("Бейдж", R.drawable.my_badge))

    fun title(pkg: String) = all[pkg]?.title

    /** Their settings pages come with the app: they open without the internet too. */
    fun load(context: Context) {
        all.keys.forEach { pkg ->
            StoreApps.settingsPages[pkg] = context.assets.open("settings/$pkg.html").use { it.readBytes().decodeToString() }
        }
        val prefs = context.getSharedPreferences("my-apps", Context.MODE_PRIVATE)
        fun once(flag: String, move: (KeyValueStore) -> Unit) {
            if (prefs.getBoolean(flag, false)) return
            runCatching { move(appStorage(context)) }.onSuccess { prefs.edit().putBoolean(flag, true).apply() }
        }
        once("badge-moved", ::moveCards)
        once("zmina-moved", ::moveTrips)
    }

    /** Зміна went by the name of the store's Did I Already? before. Its trips go with it, once: left there, they would be
     *  that app's things to do. */
    fun moveTrips(store: KeyValueStore) {
        val old = store.get("did-i-already", "items") ?: return
        if (store.get("zmina", "items") == null) store.put("zmina", "items", old)
        store.delete("did-i-already", "items")
    }

    /** Бейдж went by the name of the store's Wallet before. Its cards go with it, once: a password left there would be
     *  Wallet's to show, and Wallet has no PIN. */
    fun moveCards(store: KeyValueStore) {
        val old = (1..8).map { "card$it" }.mapNotNull { key -> store.get("wallet", key)?.let { key to it } }
        if ((1..8).none { store.get("badge", "card$it") != null }) old.forEach { (key, value) -> store.put("badge", key, value) }
        old.forEach { (key, _) -> store.delete("wallet", key) }
    }
}
