package com.plantpal.app.util

import android.view.View
import androidx.core.view.isVisible

/**
 * Useful Kotlin extension functions for View state and UI helpers.
 */
fun View.show() {
    this.isVisible = true
}

fun View.hide() {
    this.isVisible = false
}

fun View.setGone(gone: Boolean) {
    this.isVisible = !gone
}
