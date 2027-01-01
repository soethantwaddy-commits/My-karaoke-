package com.mykaraoke.app

import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class LrcEditor(private val activity: MainActivity) {
    private lateinit var timeView: TextView
    private lateinit var editor: EditText

    fun showLrcEditor(
        currentPosition: () -> Int,
        onSave: (String) -> Unit,
        onBack: () -> Unit
    ): View {
        val root = ThemeHelper.root(activity)
        root.addView(
            ThemeHelper.text(activity, "LRC Editor", 24f, ThemeHelper.Mint, true),
            ThemeHelper.params()
        )

        timeView = ThemeHelper.text(activity, "00:00.00", 18f,
            ThemeHelper.Highlight, true)
        root.addView(timeView, ThemeHelper.params())

        editor = EditText(activity).apply {
            setTextColor(ThemeHelper.Gray)
            setHintTextColor(ThemeHelper.Gray)
            hint = "Type lyrics here, then place the cursor and mark each line."
            textSize = ThemeHelper.sf(activity, 16f)
            setBackgroundColor(ThemeHelper.Panel)
            gravity = android.view.Gravity.TOP or android.view.Gravity.START
            minLines = 8
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setSingleLine(false)
        }
        val scroll = ScrollView(activity)
        scroll.addView(editor)
        root.addView(scroll, ThemeHelper.params(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        addButton(root, "Mark Time") {
            val position = currentPosition().coerceAtLeast(0)
            val line = LrcParser.formatLine(position.toLong(), "")
            val start = editor.selectionStart.coerceAtLeast(0)
            val end = editor.selectionEnd.coerceAtLeast(start)
            val before = editor.text.substring(0, start)
            val after = editor.text.substring(end)
            val prefix = if (before.isNotEmpty() && !before.endsWith("\n")) "\n" else ""
            editor.text.replace(start, end, prefix + line)
            editor.setSelection((start + prefix.length + line.length).coerceAtMost(editor.length()))
        }
        addButton(root, "Delete Last") {
            val value = editor.text.toString().trimEnd()
            val lastBreak = value.lastIndexOf('\n')
            editor.setText(if (lastBreak >= 0) value.substring(0, lastBreak) else "")
            editor.setSelection(editor.length())
        }
        addButton(root, "Save LRC") {
            onSave(editor.text.toString())
        }
        root.addView(
            ThemeHelper.negativeBtn(activity, "Back") { onBack() },
            ThemeHelper.params()
        )
        updateTime(currentPosition())
        return root
    }

    fun updateTime(positionMs: Int) {
        if (!::timeView.isInitialized) return
        val time = LrcParser.formatLine(positionMs.toLong(), "")
            .substringBefore("]")
            .removePrefix("[")
        timeView.text = time
    }

    private fun addButton(root: LinearLayout, label: String, action: () -> Unit) {
        root.addView(ThemeHelper.btn(activity, label) { action() },
            ThemeHelper.params().apply { topMargin = dp(8) })
    }

    private fun dp(value: Int): Int =
        ThemeHelper.dp(activity, value.toFloat())
}
