package com.rotaros.rui.gallery

import com.rotaros.rui.gallery.pages.basicPages
import com.rotaros.rui.gallery.pages.consolePages
import com.rotaros.rui.gallery.pages.dataPages
import com.rotaros.rui.gallery.pages.displayPages
import com.rotaros.rui.gallery.pages.formPages
import com.rotaros.rui.gallery.pages.overlayPages
import com.rotaros.rui.gallery.pages.selectPages

val groups = listOf("Actions", "Content", "Forms", "Dates", "Data", "Navigation", "Overlays", "Feedback", "Brand")

val pages: List<Page> =
    (basicPages + formPages + selectPages + overlayPages + displayPages + dataPages + consolePages)
        .sortedWith(compareBy({ groups.indexOf(it.group) }, { it.name }))
