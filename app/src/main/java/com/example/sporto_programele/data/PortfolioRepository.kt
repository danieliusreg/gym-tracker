package com.example.sporto_programele.data

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class PortfolioProject(
    val title: String,
    val description: String,
    val link: String,
    val imageUrl: String = ""
)

/**
 * Portfolio entries. Uses exactly the same key ("portfolio_json") and JSON field names
 * as the original version, so projects saved before the update are still shown.
 */
class PortfolioRepository(private val prefs: SharedPreferences) {

    private val _projects = MutableStateFlow(read())
    val projects: StateFlow<List<PortfolioProject>> = _projects.asStateFlow()

    fun add(project: PortfolioProject) = save(_projects.value + project)

    fun remove(project: PortfolioProject) = save(_projects.value - project)

    private fun save(list: List<PortfolioProject>) {
        val array = JSONArray()
        list.forEach { p ->
            array.put(JSONObject().apply {
                put("pavadinimas", p.title)
                put("aprasymas", p.description)
                put("nuoroda", p.link)
                put("paveikslelioNuoroda", p.imageUrl)
            })
        }
        prefs.edit { putString(KEY, array.toString()) }
        _projects.value = list
    }

    private fun read(): List<PortfolioProject> {
        val text = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val array = JSONArray(text)
            List(array.length()) { i ->
                val o = array.getJSONObject(i)
                PortfolioProject(
                    title = o.optString("pavadinimas"),
                    description = o.optString("aprasymas"),
                    link = o.optString("nuoroda"),
                    imageUrl = o.optString("paveikslelioNuoroda")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        const val KEY = "portfolio_json"
    }
}
