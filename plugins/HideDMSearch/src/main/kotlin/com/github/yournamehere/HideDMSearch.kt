package com.github.yournamehere

import android.content.Context
import android.view.View
import com.aliucord.Utils
import com.aliucord.annotations.AliucordPlugin
import com.aliucord.entities.Plugin
import com.aliucord.patcher.Hook
import com.discord.widgets.channels.list.WidgetChannelsList

@AliucordPlugin(
    requiresRestart = true,
)
@Suppress("unused")
class MyFirstKotlinPlugin : Plugin() {
    override fun start(context: Context) {
        val searchId = Utils.getResId("channels_list_search", "id")
        if (searchId == 0) {
            logger.warn("Could not resolve resource id channels_list_search")
            return
        }

        val targetNames = setOf("onViewBound", "onViewBoundOrOnResume", "configureUI")
        val methods = WidgetChannelsList::class.java.declaredMethods.filter {
            it.name in targetNames
        }

        if (methods.isEmpty()) {
            logger.warn("No target methods found in WidgetChannelsList")
            return
        }

        val hideSearchBar = Hook { param ->
            val widget = param.thisObject as? WidgetChannelsList
            val rootView = (param.args.firstOrNull { it is View } as? View)
                ?: widget?.view
                ?: return@Hook

            val searchView = rootView.findViewById<View>(searchId)
            if (searchView != null) {
                searchView.visibility = View.GONE
            }
        }

        for (method in methods) {
            patcher.patch(method, hideSearchBar)
        }
    }

    override fun stop(context: Context) {
        patcher.unpatchAll()
    }
}
