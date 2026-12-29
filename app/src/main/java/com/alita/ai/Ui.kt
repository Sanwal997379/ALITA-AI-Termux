package com.alita.ai

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun Context.box(fill: Int, stroke: Int, radiusDp: Int, kind: Int = GradientDrawable.RECTANGLE): GradientDrawable =
    GradientDrawable().apply {
        setShape(kind)
        setColor(fill)
        setStroke(dp(2), stroke)
        setCornerRadius(dp(radiusDp).toFloat())
    }

fun Context.label(s: String, size: Float, color: Int, bold: Boolean = false): TextView =
    TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

fun Context.button(s: String, onClick: () -> Unit): Button =
    Button(this).apply {
        text = s
        isAllCaps = false
        setTextColor(Theme.TEXT)
        background = box(Theme.CARD, Theme.NEON_BLUE, 14)
        setOnClickListener { onClick() }
    }

fun Context.iconButton(symbol: String, onClick: () -> Unit): TextView =
    label(symbol, 22f, Theme.NEON_BLUE).apply {
        setPadding(dp(14), dp(6), dp(14), dp(6))
        background = box(Theme.CARD, Theme.NEON_BLUE, 14)
        setOnClickListener { onClick() }
    }

fun Context.field(hintText: String, secret: Boolean = false): EditText =
    EditText(this).apply {
        hint = hintText
        setHintTextColor(Theme.SOFT)
        setTextColor(Theme.TEXT)
        background = box(Theme.CARD, Theme.PURPLE, 12)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        inputType = if (secret) {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT
        }
    }

fun Context.hrow(vararg views: View): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        views.forEach { v ->
            addView(
                v,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(dp(4), 0, dp(4), 0)
                }
            )
        }
    }

fun LinearLayout.add(v: View, topDp: Int = 12) {
    addView(
        v,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = v.context.dp(topDp) }
    )
}

fun Context.toast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
