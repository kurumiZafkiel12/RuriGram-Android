/*
 * This is part of RuriGram for Android (GPL-3.0).
 * Dedicated RuriGram settings: Ghost Mode, Anti-Delete, Regex Filters, and Apple Liquid Glass.
 */

package com.exteragram.messenger.preferences

import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import com.exteragram.messenger.rurigram.RuriConfig
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.LayoutHelper
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class RuriPreferencesActivity : BasePreferencesActivity() {

    enum class RuriItem {
        GHOST_ENABLED,
        GHOST_NO_READ,
        GHOST_NO_TYPING,
        GHOST_OFFLINE,
        ANTI_DELETE,
        REGEX_ENABLED,
        REGEX_EDIT,
        LIQUID_GLASS,
        GLASS_BUBBLES;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = "RuriGram 专属设置"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        RuriConfig.ensureLoaded()

        items.add(UItem.asHeader("隐身模式 (Ghost Mode)"))
        items.add(
            uCheck(
                RuriItem.GHOST_ENABLED,
                "开启隐身模式总开关",
                RuriConfig.ghostModeEnabled,
                subtext = "启用后按下方细项拦截已读回执、正在输入并保持离线"
            )
        )
        items.add(
            uCheck(
                RuriItem.GHOST_NO_READ,
                "不发送已读回执",
                RuriConfig.ghostDontSendRead,
                subtext = "查看私聊、群组、频道与阅后即焚消息时不标记已读"
            )
        )
        items.add(
            uCheck(
                RuriItem.GHOST_NO_TYPING,
                "不发送正在输入状态",
                RuriConfig.ghostDontSendTyping,
                subtext = "输入文字、录音或上传媒体时不向对方展示输入提示"
            )
        )
        items.add(
            uCheck(
                RuriItem.GHOST_OFFLINE,
                "始终保持离线状态",
                RuriConfig.ghostAlwaysOffline,
                subtext = "将所有在线状态心跳强制改写为离线"
            )
        )
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("防撤回与消息过滤"))
        items.add(
            uCheck(
                RuriItem.ANTI_DELETE,
                "防撤回 / 消息留档",
                RuriConfig.antiDeleteEnabled,
                subtext = "拦截私聊与频道撤回指令，保留原消息并在时间旁标注「已撤回」"
            )
        )
        items.add(
            uCheck(
                RuriItem.REGEX_ENABLED,
                "关键词与正则过滤",
                RuriConfig.regexFilterEnabled,
                subtext = "自动折叠命中规则的垃圾或广告消息"
            )
        )
        val ruleCount = RuriConfig.regexFilterPatterns.lines().count { it.isNotBlank() }
        items.add(
            uButton(
                RuriItem.REGEX_EDIT,
                "编辑过滤规则",
                R.drawable.msg_edit,
                value = if (ruleCount == 0) "未设置" else "$ruleCount 条规则",
                showDivider = false
            )
        )
        items.add(UItem.asShadow("每行一条关键词或正则表达式（忽略大小写），命中后自动折叠为「[RuriGram 已过滤]」。"))

        items.add(UItem.asHeader("Apple Liquid Glass 液态玻璃"))
        items.add(
            uCheck(
                RuriItem.LIQUID_GLASS,
                "强化液态玻璃折射 (Android 13+)",
                RuriConfig.liquidGlassEnabled,
                subtext = "增强 AGSL GPU 液态玻璃折射深度、厚度与 142° 菲涅耳连续高光描边"
            )
        )
        items.add(
            uCheck(
                RuriItem.GLASS_BUBBLES,
                "半透明液态玻璃聊天气泡",
                RuriConfig.liquidGlassBubbles,
                subtext = "聊天气泡启用半透明通透材质与 1.25dp 玻璃边缘高光，透出聊天壁纸"
            )
        )
        items.add(UItem.asShadow("提示：液态玻璃视觉开关切换后，重新进入聊天界面即可看到最新效果。"))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > RuriItem.entries.size) return
        when (RuriItem.entries[item.id - 1]) {
            RuriItem.GHOST_ENABLED -> {
                RuriConfig.setGhostModeEnabled(!RuriConfig.ghostModeEnabled)
                listView.adapter?.update(true)
            }
            RuriItem.GHOST_NO_READ -> {
                RuriConfig.setGhostDontSendRead(!RuriConfig.ghostDontSendRead)
                listView.adapter?.update(true)
            }
            RuriItem.GHOST_NO_TYPING -> {
                RuriConfig.setGhostDontSendTyping(!RuriConfig.ghostDontSendTyping)
                listView.adapter?.update(true)
            }
            RuriItem.GHOST_OFFLINE -> {
                RuriConfig.setGhostAlwaysOffline(!RuriConfig.ghostAlwaysOffline)
                listView.adapter?.update(true)
            }
            RuriItem.ANTI_DELETE -> {
                RuriConfig.setAntiDeleteEnabled(!RuriConfig.antiDeleteEnabled)
                listView.adapter?.update(true)
            }
            RuriItem.REGEX_ENABLED -> {
                RuriConfig.setRegexFilterEnabled(!RuriConfig.regexFilterEnabled)
                listView.adapter?.update(true)
            }
            RuriItem.REGEX_EDIT -> showRegexEditorDialog()
            RuriItem.LIQUID_GLASS -> {
                RuriConfig.setLiquidGlassEnabled(!RuriConfig.liquidGlassEnabled)
                listView.adapter?.update(true)
            }
            RuriItem.GLASS_BUBBLES -> {
                RuriConfig.setLiquidGlassBubbles(!RuriConfig.liquidGlassBubbles)
                listView.adapter?.update(true)
            }
        }
    }

    private fun showRegexEditorDialog() {
        val context = parentActivity ?: return
        val container = FrameLayout(context)
        val editText = EditText(context).apply {
            setText(RuriConfig.regexFilterPatterns)
            hint = "每行输入一个关键词或正则表达式\n例如：\n免费领\n^广告.*$"
            setTextColor(Theme.getColor(Theme.key_dialogTextBlack))
            setHintTextColor(Theme.getColor(Theme.key_dialogTextHint))
            gravity = Gravity.TOP or Gravity.START
            minLines = 5
            maxLines = 10
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            isSingleLine = false
            setPadding(
                AndroidUtilities.dp(12f),
                AndroidUtilities.dp(10f),
                AndroidUtilities.dp(12f),
                AndroidUtilities.dp(10f)
            )
        }
        container.addView(
            editText,
            LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT,
                LayoutHelper.WRAP_CONTENT.toFloat(),
                Gravity.TOP,
                20f,
                8f,
                20f,
                8f
            )
        )

        val builder = AlertDialog.Builder(context, resourceProvider)
        builder.setTitle("编辑关键词与正则过滤规则")
        builder.setView(container)
        builder.setPositiveButton("保存") { _, _ ->
            RuriConfig.setRegexFilterPatterns(editText.text?.toString() ?: "")
            listView.adapter?.update(true)
        }
        builder.setNegativeButton("取消", null)
        showDialog(builder.create())
    }
}
