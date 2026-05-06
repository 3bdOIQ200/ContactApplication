
package com.example.contactapplication

// Imports for handling permissions, navigating between screens, UI elements, and core Android features.
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

// 'class MainActivity : AppCompatActivity()' creates our main screen, inheriting standard Android UI behavior.
class MainActivity : AppCompatActivity() {

    // 'private lateinit var lvContacts: ListView'
    // 'private' means it can only be used inside this class.
    // 'lateinit' tells Kotlin: "I will assign a value to this variable later, before I use it. Don't worry about it being null."
    // 'var' is a mutable variable. 'lvContacts' is its name, and 'ListView' is its UI type.
    private lateinit var lvContacts: ListView
    // 'private var selectedPosition = -1' tracks which item in the list the user clicked. -1 means nothing is selected yet.
    private var selectedPosition = -1
    // 'private lateinit var contactList: ArrayList<String>' will hold the data retrieved from the database.
    private lateinit var contactList: ArrayList<String>

    // 'companion object' holds constants for the class.
    companion object {
        // 'private const val CALL_CODE = 20' is an arbitrary number we use to identify our phone call permission request.
        private const val CALL_CODE = 20
    }

    // 'override fun onCreate(savedInstanceState: Bundle?)' is the entry point of the screen lifecycle.
    override fun onCreate(savedInstanceState: Bundle?) {
        // 'super.onCreate(savedInstanceState)' runs the parent class's setup code.
        super.onCreate(savedInstanceState)
        // 'setContentView(R.layout.activity_main)' links this code to the XML layout file 'activity_main.xml'.
        setContentView(R.layout.activity_main)

        // 'findViewById(R.id.lv_Contacts)' searches the XML layout for a view with the ID 'lv_Contacts' and assigns it to our variable.
        lvContacts = findViewById(R.id.lv_Contacts)
        // 'loadContacts()' calls our custom method defined below to fetch and display the data.
        loadContacts()

        // 'lvContacts.setOnItemClickListener { _, _, position, _ ->' sets up a listener that triggers when a user taps an item in the list.
        // The lambda provides 4 variables. We use '_' to ignore the ones we don't need (parent, view, id). We only need 'position'.
        lvContacts.setOnItemClickListener { _, _, position, _ ->
            // Update our tracker variable with the tapped position.
            selectedPosition = position
            // 'Toast.makeText(...).show()' creates and displays a small pop-up message at the bottom of the screen.
            // It shows the text from our array at the 'position' the user tapped.
            Toast.makeText(this, "Selected: ${contactList[position]}", Toast.LENGTH_SHORT).show()
        }
    }

    // 'override fun onResume()' triggers every time the user comes back to this screen (e.g., after adding a new contact).
    override fun onResume() {
        super.onResume()
        // We reload the list so any new changes are visible immediately.
        loadContacts()
    }

    // 'private fun loadContacts()' is a helper method to handle the database-to-UI logic.
    private fun loadContacts() {
        // 'val db = DatabaseHelper(this)' creates an instance of our helper, passing 'this' (the MainActivity) as the context.
        val db = DatabaseHelper(this)
        // We call our 'getAllContacts()' function from the helper and store the result in 'contactList'.
        contactList = db.getAllContacts()
        // 'val adapter = ArrayAdapter(...)' creates a bridge between our data ('contactList') and our UI ('ListView').
        // 'android.R.layout.simple_list_item_1' is a built-in Android layout for a simple text list item.
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, contactList)
        // 'lvContacts.adapter = adapter' plugs the bridge into the ListView, displaying the data.
        lvContacts.adapter = adapter
    }

    // 'override fun onCreateOptionsMenu(menu: Menu?): Boolean' links our custom menu XML file to the activity's top bar.
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // 'menuInflater.inflate(R.menu.option_menu, menu)' reads the 'option_menu.xml' file and builds the menu items.
        menuInflater.inflate(R.menu.option_menu, menu)
        // 'return true' tells Android we successfully created a menu.
        return true
    }

    // 'override fun onOptionsItemSelected(item: MenuItem): Boolean' triggers when the user taps a menu button.
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // 'when (item.itemId) {' is like a switch statement. It checks WHICH menu item was clicked based on its ID.
        when (item.itemId) {
            // If the ID is 'item_NewContact':
            R.id.item_NewContact -> {
                // 'startActivity(Intent(this, NewContactActivity::class.java))' creates an Intent to navigate from 'this' screen to 'NewContactActivity' and starts it.
                startActivity(Intent(this, NewContactActivity::class.java))
            }
            // If the ID is 'item_Exit':
            R.id.item_Exit -> {
                // 'finish()' destroys the current activity, effectively closing the app or screen.
                finish()
            }
            // If the ID is 'item_UpdateContact':
            R.id.item_UpdateContact -> {
                // Check if a list item was actually selected first.
                if (selectedPosition == -1)
                    Toast.makeText(this, "Please select a contact first", Toast.LENGTH_SHORT).show()
                else {
                    // Create an Intent to go to 'UpdateContactActivity'.
                    val intent = Intent(this, UpdateContactActivity::class.java)
                    // '.putExtra("POSITION", selectedPosition)' bundles extra data (the chosen index) into the intent so the next screen knows WHAT to update.
                    intent.putExtra("POSITION", selectedPosition)
                    // Launch the activity with the bundled data.
                    startActivity(intent)
                }
            }
            // If the ID is 'item_DeleteContact':
            R.id.item_DeleteContact -> {
                if (selectedPosition == -1) {
                    Toast.makeText(this, "Please select a contact first", Toast.LENGTH_SHORT).show()
                } else {
                    val db = DatabaseHelper(this)
                    // Call our delete function. If it returns true...
                    if (db.deleteContactByPosition(selectedPosition))
                        Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show()
                    else // If it returns false...
                        Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
                    // Reset the selection tracker since the item is gone.
                    selectedPosition = -1
                    // Refresh the visual list.
                    loadContacts()
                }
            }
            // If the ID is 'item_Call':
            R.id.item_Call -> {
                if (selectedPosition == -1)
                    Toast.makeText(this, "Please select a contact first", Toast.LENGTH_SHORT).show()
                else
                // Call our custom phone call method.
                    callSelectedContact()
            }
        }
        // 'return true' signals that we successfully handled the menu click.
        return true
    }

    // 'private fun callSelectedContact()' handles the logic for making an actual phone call.
    private fun callSelectedContact() {
        val db = DatabaseHelper(this)
        // Get the specific phone number string from the database using our helper method.
        val phone = db.getPhoneByPosition(selectedPosition)
        // 'val callIntent = Intent(Intent.ACTION_CALL)' creates an intent explicitly for initiating a phone call.
        val callIntent = Intent(Intent.ACTION_CALL)
        // '.data = Uri.parse("tel:$phone")' formats the phone string into a URI format ("tel:123456") that the Android dialer understands.
        callIntent.data = Uri.parse("tel:$phone")

        // Security check: We must verify if the user has granted the CALL_PHONE permission.
        // 'ActivityCompat.checkSelfPermission(...)' checks the status.
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            // '== PackageManager.PERMISSION_GRANTED' means they gave permission.
            == PackageManager.PERMISSION_GRANTED) {
            // We are allowed, so we start the call.
            startActivity(callIntent)
        } else {
            // If they haven't granted permission, we must ask for it.
            // 'ActivityCompat.requestPermissions(...)' triggers the system dialog asking the user to allow calls.
            // We pass our unique 'CALL_CODE' so we can identify the response later.
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.CALL_PHONE), CALL_CODE
            )
        }
    }

    // '@Deprecated' is an annotation noting that this specific override is older, but it still functions for our purpose here.
    @Deprecated("Deprecated in Java")
    // 'override fun onRequestPermissionsResult(...)' is triggered immediately after the user taps "Allow" or "Deny" on the permission popup.
    override fun onRequestPermissionsResult(
        // 'requestCode' is the code we sent (CALL_CODE).
        // 'permissions' is an array of the permissions asked.
        // 'grantResults' is an array holding whether they were GRANTED or DENIED.
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        // Run the parent class's standard code first.
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // 'if (requestCode == CALL_CODE)' ensures we are reacting to the correct permission request.
        if (requestCode == CALL_CODE) {
            // Check if the results array is not empty AND if the first result is GRANTED.
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            // They clicked allow! Proceed with the call.
                callSelectedContact()
            else
            // They clicked deny. Show an error message.
                Toast.makeText(applicationContext, "Permission denied: cannot make call", Toast.LENGTH_SHORT).show()
        }
    }
}