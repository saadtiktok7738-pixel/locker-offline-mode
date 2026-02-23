package com.example.locker.sync

import android.content.Context
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

internal fun Context.screen(vararg views: View): View {
    val column = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(48, 64, 48, 48)
        views.forEach { addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 24 }) }
    }
    return ScrollView(this).apply { addView(column) }
}

internal fun Context.button(text: String, onClick: () -> Unit) =
    Button(this).apply {
        this.text = text
        setOnClickListener { onClick() }
    }

internal fun Context.label(text: String = "") =
    TextView(this).apply {
        this.text = text
        textSize = 16f
    }
