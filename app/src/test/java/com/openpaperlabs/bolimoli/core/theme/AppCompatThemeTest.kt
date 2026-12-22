package com.openpaperlabs.bolimoli.core.theme

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class AppCompatThemeTest {
    @Test
    fun activityThemeDescendsFromAppCompat() {
        val projectRoot = File(System.getProperty("user.dir") ?: ".").let {
            if (it.name == "app") it.parentFile else it
        }
        val themes = File(projectRoot, "app/src/main/res/values/themes.xml")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(themes)
        val styles = document.getElementsByTagName("style")
        val bolimoli = (0 until styles.length)
            .map { styles.item(it) }
            .first { it.attributes.getNamedItem("name")?.nodeValue == "Theme.BoliMoli" }
        val parent = bolimoli.attributes.getNamedItem("parent")?.nodeValue
        assertTrue(parent == "Theme.AppCompat.DayNight.NoActionBar")
    }
}
