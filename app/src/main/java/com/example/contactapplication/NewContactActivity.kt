package com.example.contactapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class NewContactActivity : AppCompatActivity() {

    // Declare late-initialized variables for the user input fields (EditText) and the confirm button (Button).
    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnAdd: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Connect this activity to 'activity_new_contact.xml'.
        setContentView(R.layout.activity_new_contact)

        // Find the UI elements from the XML by their IDs.
        etName  = findViewById(R.id.et_Name)
        etPhone = findViewById(R.id.et_Phone)
        btnAdd  = findViewById(R.id.btn_Add)

        // 'btnAdd.setOnClickListener {' defines what happens when the Add button is clicked.
        btnAdd.setOnClickListener {
            // 'etName.text.toString()' gets the raw text typed by the user and converts it to a standard Kotlin String.
            val name  = etName.text.toString()
            val phone = etPhone.text.toString()

            // 'if (name.isNotEmpty() && phone.isNotEmpty())' checks that the user didn't leave the fields blank.
            if (name.isNotEmpty() && phone.isNotEmpty()) {
                val db = DatabaseHelper(this)
                // Attempt to insert. 'insertContact' returns true if successful.
                if (db.insertContact(name, phone))
                    Toast.makeText(this, "Contact added successfully", Toast.LENGTH_SHORT).show()
                else
                    Toast.makeText(this, "An error occurred", Toast.LENGTH_SHORT).show()
            } else {
                // If either field was empty, warn the user.
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}