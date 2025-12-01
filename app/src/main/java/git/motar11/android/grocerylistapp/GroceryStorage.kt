package git.motar11.android.grocerylistapp

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class GroceryStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun load(name: String? = null): GroceryListData {
        val allLists = parseAllLists()
        val targetName = name
            ?: prefs.getString(KEY_LAST_NAME, "")?.takeIf { it.isNotEmpty() }
            ?: allLists.keys().asSequence().firstOrNull()
            ?: ""

        val parsedItems = mutableListOf<String>()
        val rawItems = allLists.optJSONArray(targetName) ?: JSONArray()
        for (i in 0 until rawItems.length()) {
            parsedItems.add(rawItems.optString(i))
        }

        return GroceryListData(name = targetName, items = parsedItems)
    }

    fun save(name: String, items: List<String>) {
        val json = parseAllLists()
        val itemsArray = JSONArray()
        items.forEach { itemsArray.put(it) }

        json.put(name, itemsArray)

        prefs.edit()
            .putString(KEY_ALL_LISTS, json.toString())
            .putString(KEY_LAST_NAME, name)
            .apply()
    }

    fun listNames(): List<String> {
        val json = parseAllLists()
        val names = mutableListOf<String>()
        json.keys().forEachRemaining { names.add(it) }
        return names.sorted()
    }

    private fun parseAllLists(): JSONObject {
        val raw = prefs.getString(KEY_ALL_LISTS, "{}") ?: "{}"
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    companion object {
        private const val PREF_NAME = "grocery_prefs"
        private const val KEY_ALL_LISTS = "grocery_lists"
        private const val KEY_LAST_NAME = "grocery_last_name"
    }
}

data class GroceryListData(
    val name: String,
    val items: List<String>
)
