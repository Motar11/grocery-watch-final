package git.motar11.android.grocerylistapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
class MainActivity : AppCompatActivity() {

    private lateinit var createListButton: Button
    private lateinit var loadListButton: Button
    private lateinit var storage: GroceryStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bannerText: TextView = findViewById(R.id.bannerText)
        createListButton = findViewById(R.id.buttonCreateList)
        loadListButton = findViewById(R.id.buttonLoadList)

        storage = GroceryStorage(this)

        bannerText.text = getString(R.string.app_name)

        createListButton.setOnClickListener { openListScreen() }
        loadListButton.setOnClickListener { showLoadListPicker() }
    }

    private fun openListScreen(name: String? = null) {
        val intent = Intent(this, GroceryListActivity::class.java)
        if (!name.isNullOrEmpty()) {
            intent.putExtra(GroceryListActivity.EXTRA_LIST_NAME, name)
        }
        startActivity(intent)
    }

    private fun showLoadListPicker() {
        val names = storage.listNames()
        if (names.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_no_saved_lists), Toast.LENGTH_SHORT).show()
            return
        }

        if (names.size == 1) {
            openListScreen(names.first())
            return
        }

        val itemsArray = names.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_load_title)
            .setItems(itemsArray) { _, which ->
                openListScreen(itemsArray[which])
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
