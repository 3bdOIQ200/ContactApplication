
package com.example.contactapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class UpdateContactActivity : AppCompatActivity() {

    // Declare variables for the UI elements specific to the update screen.
    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnUpdate: Button
    // 'private var position = -1' will hold the index of the list item the user wants to update.
    private var position = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Link to the update layout XML.
        setContentView(R.layout.activity_update_contact)

        // Bind the UI elements.
        etName    = findViewById(R.id.et_UpdateName)
        etPhone   = findViewById(R.id.et_UpdatePhone)
        btnUpdate = findViewById(R.id.btn_Update)

        // 'intent' refers to the Intent that started this activity.
        // '.getIntExtra("POSITION", -1)' attempts to retrieve the integer we bundled earlier under the key "POSITION".
        // The '-1' is the default value; if the intent failed to pass a number, it will default to -1.
        position = intent.getIntExtra("POSITION", -1)

        // Set the behavior for when the update button is pressed.
        btnUpdate.setOnClickListener {
            // Get the new text typed by the user.
            val newName  = etName.text.toString()
            val newPhone = etPhone.text.toString()

            // Verify they aren't empty.
            if (newName.isNotEmpty() && newPhone.isNotEmpty()) {
                val db = DatabaseHelper(this)
                // Call our update method, passing the position we received from the intent, plus the new data.
                if (db.updateContactByPosition(position, newName, newPhone))
                    Toast.makeText(this, "Contact updated successfully", Toast.LENGTH_SHORT).show()
                else
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}