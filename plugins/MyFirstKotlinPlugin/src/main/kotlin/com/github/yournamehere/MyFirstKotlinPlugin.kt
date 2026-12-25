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

        val onViewBoundMethod = WidgetChannelsList::class.java.declaredMethods.firstOrNull {
            it.name == "onViewBound"
        }

        if (onViewBoundMethod == null) {
            logger.warn("WidgetChannelsList.onViewBound not found")
            return
        }

        patcher.patch(
            onViewBoundMethod,
            Hook { param ->
                val view = (param.thisObject as? View)
                    ?: (param.args.firstOrNull() as? View)
                    ?: return@Hook
                view.findViewById<View>(searchId)?.visibility = View.GONE
            },
        )
    }

    override fun stop(context: Context) {
        patcher.unpatchAll()
    }
}
