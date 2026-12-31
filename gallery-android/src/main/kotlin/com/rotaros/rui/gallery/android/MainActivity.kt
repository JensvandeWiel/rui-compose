package com.rotaros.rui.gallery.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.rotaros.rui.gallery.Gallery
import com.rotaros.rui.gallery.PlainGallery

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // `adb shell am start -n com.rotaros.rui.gallery/.android.MainActivity --es page DataTable` opens a page.
        val start = intent.getStringExtra("page") ?: "Button"
        setContent {
            var plain by rememberSaveable { mutableStateOf(false) }
            var selected by rememberSaveable { mutableStateOf<String?>(null) }
            if (plain) {
                BackHandler(enabled = selected != null) { selected = null }
                PlainGallery(selected, { selected = it }, { plain = false })
            } else {
                Gallery(start, onPlainList = { plain = true })
            }
        }
    }
}
