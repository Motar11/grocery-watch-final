package git.motar11.android.grocerylistapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class GroceryListActivity : AppCompatActivity() {

    private lateinit var itemInput: EditText
    private lateinit var addButton: Button
    private lateinit var saveListButton: Button
    private lateinit var homeButton: Button
    private lateinit var listView: ListView
    private lateinit var adapter: GroceryAdapter

    private val items = mutableListOf<String>()
    private var currentListName: String = ""

    private lateinit var storage: GroceryStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grocery_list)

        itemInput = findViewById(R.id.editTextItem)
        addButton = findViewById(R.id.buttonAddItem)
        saveListButton = findViewById(R.id.buttonSaveList)
        homeButton = findViewById(R.id.buttonBackHome)
        listView = findViewById(R.id.listViewItems)

        storage = GroceryStorage(this)

        setupList()
        val requestedName = intent.getStringExtra(EXTRA_LIST_NAME)
        restoreSavedList(requestedName)
        setupButtons()
    }

    private fun setupList() {
        adapter = GroceryAdapter(this, items)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            removeItem(position)
        }
    }

    private fun setupButtons() {
        addButton.setOnClickListener {
            addItemFromInput()
        }

        saveListButton.setOnClickListener {
            promptForListName()
        }

        homeButton.setOnClickListener {
            goToHomeScreen(this)
        }
    }

    private fun addItemFromInput() {
        val newItem = itemInput.text.toString().trim()
        if (newItem.isEmpty()) {
            Toast.makeText(this, "Please type something first", Toast.LENGTH_SHORT).show()
            return
        }

        addItem(newItem)
    }

    private fun addItem(item: String) {
        items.add(item)
        adapter.notifyDataSetChanged()
        itemInput.text.clear()
    }

    private fun removeItem(position: Int) {
        items.removeAt(position)
        adapter.notifyDataSetChanged()

        if (items.isEmpty()) {
            Toast.makeText(this, "All items cleared", Toast.LENGTH_SHORT).show()
            goToHomeScreen(this)
        }
    }

    private fun restoreSavedList(name: String? = null) {
        val saved = storage.load(name)
        currentListName = saved.name

        items.clear()
        items.addAll(saved.items)
        adapter.notifyDataSetChanged()
    }

    private fun promptForListName() {
        if (items.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_add_items_first), Toast.LENGTH_SHORT).show()
            return
        }

        val input = EditText(this)
        input.hint = getString(R.string.dialog_save_hint)
        input.setText(currentListName)

        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_save_title)
            .setView(input)
            .setPositiveButton(R.string.dialog_save_confirm) { _, _ ->
                val name = input.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, getString(R.string.toast_name_required), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                currentListName = name
                storage.save(name, items)
                Toast.makeText(this, getString(R.string.toast_saved_list, name), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    companion object {
        const val EXTRA_LIST_NAME = "extra_list_name"
    }
}
