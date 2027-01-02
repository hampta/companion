package tools.fmc.companion

import android.content.Context

/** This copy counts nothing: the numbers belong to the original app. */
object Analytics {
    fun start(context: Context) = Unit
    fun track(name: String, props: Map<String, String> = emptyMap()) = Unit
}
