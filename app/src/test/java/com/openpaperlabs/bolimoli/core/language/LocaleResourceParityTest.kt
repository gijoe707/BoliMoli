package com.openpaperlabs.bolimoli.core.language

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LocaleResourceParityTest {
    @Test
    fun everySupportedLocaleResourceSetHasEnglishKeySet() {
        val projectRoot = File(System.getProperty("user.dir")).let {
            if (it.name == "app") it.parentFile else it
        }
        val res = File(projectRoot, "app/src/main/res")
        val englishKeys = resourceKeys(File(res, "values/strings.xml"))
        val locales = listOf(
            "values-as", "values-bn", "values-b+brx", "values-b+doi", "values-gu",
            "values-hi", "values-kn", "values-ks", "values-b+kok", "values-b+mai",
            "values-ml", "values-b+mni", "values-mr", "values-ne", "values-or",
            "values-pa", "values-sa", "values-b+sat", "values-sd", "values-ta",
            "values-te", "values-ur"
        )
        locales.forEach { locale ->
            val keys = resourceKeys(File(res, "$locale/strings.xml"))
            assertEquals("$locale key set", englishKeys, keys)
        }
        assertTrue(englishKeys.isNotEmpty())
    }

    private fun resourceKeys(file: File): Set<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName("string")
        return (0 until nodes.length).mapNotNull { nodes.item(it).attributes.getNamedItem("name")?.nodeValue }.toSet()
    }
}
