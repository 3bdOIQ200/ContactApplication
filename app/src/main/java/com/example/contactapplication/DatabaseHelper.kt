// 'package' defines the namespace or folder structure where this file lives.
// 'com.example.contactapplication' is the unique identifier for your app.
package com.example.contactapplication

// 'import' brings in external classes so you can use them in this file.
// 'android.content.ContentValues' is used to store values in key-value pairs for database inserts/updates.
import android.content.ContentValues
// 'android.content.Context' represents the current state of the application or activity.
import android.content.Context
// 'android.database.sqlite.SQLiteDatabase' provides methods to execute SQL commands.
import android.database.sqlite.SQLiteDatabase
// 'android.database.sqlite.SQLiteOpenHelper' is a helper class to manage database creation and version management.
import android.database.sqlite.SQLiteOpenHelper

// 'class' keyword defines a new blueprint. 'DatabaseHelper' is the name of our class.
// '(context: Context)' is the primary constructor. It takes a variable named 'context' of type 'Context'.
// ':' indicates inheritance. This class extends (inherits from) 'SQLiteOpenHelper'.
// 'SQLiteOpenHelper(context, DATABASE_NAME, null, 1)' calls the parent class's constructor.
// It passes the 'context', the name of the database, a CursorFactory (null means default), and the database version (1).
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, 1) {

    // 'companion object' is like 'static' in Java. Variables inside here belong to the class itself, not an instance.
    // '{' opens the block for the companion object.
    companion object {
        // 'const val' means a constant value that can never change (read-only) and is known at compile time.
        // 'DATABASE_NAME' is the variable name. '=' assigns the string "CONTACTS.DB" to it.
        const val DATABASE_NAME = "CONTACTS.DB"
        // 'TABLE_NAME' stores the name of our database table: "CONTACTS".
        const val TABLE_NAME   = "CONTACTS"
        // 'COL_ID' stores the column name for the ID: "ID".
        const val COL_ID       = "ID"
        // 'COL_NAME' stores the column name for the contact's name: "NAME_SURNAME".
        const val COL_NAME     = "NAME_SURNAME"
        // 'COL_PHONE' stores the column name for the phone number: "PHONE_NUMBER".
        const val COL_PHONE    = "PHONE_NUMBER"
    } // '}' closes the companion object block.

    // 'override' means we are providing our own implementation of a method from the parent class (SQLiteOpenHelper).
    // 'fun' declares a function. 'onCreate' is the function name. It is called when the database is created for the first time.
    // '(db: SQLiteDatabase?)' is the parameter. It gives us a nullable ('?') SQLiteDatabase object named 'db'.
    override fun onCreate(db: SQLiteDatabase?) {
        // 'val' declares a read-only variable named 'createTableQuery'.
        // '=' assigns it the value of a raw string (defined by triple quotes `"""`).
        // Inside the string, we write standard SQL to create a table.
        // '$TABLE_NAME' injects the value of the TABLE_NAME variable into the string.
        // '$COL_ID INTEGER PRIMARY KEY' makes the ID column an integer and the unique identifier for each row.
        // 'TEXT NOT NULL' means the column holds text and cannot be empty.
        // '.trimIndent()' is a string function that removes the extra leading spaces from the raw string.
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID    INTEGER PRIMARY KEY,
                $COL_NAME  TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL
            )""".trimIndent()

        // 'db?' uses the safe call operator. If 'db' is not null, it calls '.execSQL(...)'.
        // 'execSQL' executes a single SQL statement that is NOT a SELECT or any other SQL statement that returns data.
        db?.execSQL(createTableQuery)
    }

    // 'override fun onUpgrade' is called when the database version number changes (e.g., from 1 to 2).
    // It takes the 'db', the 'oldVersion' integer, and the 'newVersion' integer.
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // 'db?.execSQL' executes the SQL command to destroy ("DROP") the old table if it exists.
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        // 'onCreate(db)' calls our onCreate method above to recreate the table with the new schema.
        onCreate(db)
    }

    // 'fun insertContact' creates a function to add a new person.
    // It takes 'nameSurname' (String) and 'phoneNumber' (String).
    // ': Boolean' at the end means this function will return 'true' (success) or 'false' (failure).
    fun insertContact(nameSurname: String, phoneNumber: String): Boolean {
        // 'val db = writableDatabase' gets a reference to the database in read/write mode from the helper.
        val db = writableDatabase
        // 'val cursor =' declares a variable to hold the result of our query.
        // 'db.rawQuery' runs a custom SQL SELECT statement. We select everything ('*') from our table.
        // 'null' means we aren't passing any selection arguments right now.
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        // 'val id = cursor.count' gets the total number of rows currently in the database table to use as a manual ID.
        val id = cursor.count
        // 'cursor.close()' closes the cursor to free up system memory. Very important!
        cursor.close()

        // 'val record = ContentValues().apply {' creates a new ContentValues object.
        // '.apply' is a scope function that lets us configure the object right away.
        val record = ContentValues().apply {
            // 'put' inserts a key-value pair. The key is the column name, the value is what we want to save.
            // We manually set the ID to the current count + 1.
            put(COL_ID,    id + 1)
            // We save the 'nameSurname' variable into the NAME column.
            put(COL_NAME,  nameSurname)
            // We save the 'phoneNumber' variable into the PHONE column.
            put(COL_PHONE, phoneNumber)
        }

        // 'val result = db.insert(...)' attempts to insert the 'record' into 'TABLE_NAME'.
        // It returns the row ID of the newly inserted row, or -1 if an error occurred.
        val result = db.insert(TABLE_NAME, null, record)
        // 'db.close()' closes the database connection to prevent memory leaks.
        db.close()
        // 'return result != -1L' checks if 'result' is NOT equal to -1 Long.
        // If it isn't -1, it returns true (success). If it is -1, it returns false (failed).
        return result != -1L
    }

    // 'fun getAllContacts()' is a function that takes no parameters and returns an 'ArrayList' of 'String' objects.
    fun getAllContacts(): ArrayList<String> {
        // 'val db = readableDatabase' gets the database in read-only mode (faster, safer for reading).
        val db = readableDatabase
        // 'val cursor = ...' executes a query to get every row from the table.
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        // 'val contacts = ArrayList<String>()' creates an empty, resizable list to hold our formatted contact strings.
        val contacts = ArrayList<String>()

        // 'if (cursor.moveToFirst())' checks if the cursor has at least one row and moves to that first row.
        // If it's empty, this returns false and the block is skipped.
        if (cursor.moveToFirst()) {
            // 'do {' starts a loop that will execute at least once.
            do {
                // 'val name = cursor.getString(1)' gets the text value from the 2nd column (index 1), which is COL_NAME.
                val name  = cursor.getString(1)
                // 'val phone = cursor.getString(2)' gets the text value from the 3rd column (index 2), which is COL_PHONE.
                val phone = cursor.getString(2)
                // 'contacts.add("$name - $phone")' formats the strings together and adds them to our ArrayList.
                contacts.add("$name - $phone")
                // '} while (cursor.moveToNext())' tries to move to the next row. If successful, it loops again. If not (end of list), it stops.
            } while (cursor.moveToNext())
        }

        // Clean up resources.
        cursor.close()
        db.close()
        // 'return contacts' sends the filled ArrayList back to whoever called this function.
        return contacts
    }

    // 'fun getPhoneByPosition(position: Int): String' takes a list index (position) and returns the phone string.
    fun getPhoneByPosition(position: Int): String {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        // 'var phone = ""' creates a mutable (changeable) variable initialized to an empty string.
        var phone = ""

        if (cursor.moveToFirst()) {
            // 'var i = 0' creates a counter to keep track of which row we are on.
            var i = 0
            do {
                // 'if (i == position)' checks if our loop counter matches the requested list position.
                if (i == position) {
                    // If it matches, grab the phone string from index 2.
                    phone = cursor.getString(2);
                    // 'break' immediately exits the loop since we found what we needed.
                    break
                }
                // 'i++' increases our counter by 1 for the next loop iteration.
                i++
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        // Return the phone number (or empty string if not found).
        return phone
    }

    // 'fun deleteContactByPosition(position: Int): Boolean' takes a list position and tries to delete it, returning true/false.
    fun deleteContactByPosition(position: Int): Boolean {
        // Need 'writableDatabase' because we are making changes.
        val db = writableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        // 'var targetId = -1' sets a default dummy ID. If it stays -1, we know we didn't find the item.
        var targetId = -1

        if (cursor.moveToFirst()) {
            var i = 0
            do {
                // When we reach the right row based on the position...
                if (i == position) {
                    // We grab the actual database ID from column 0 (COL_ID) using 'getInt(0)'.
                    targetId = cursor.getInt(0);
                    break
                }
                i++
            } while (cursor.moveToNext())
        }
        cursor.close()

        // 'if (targetId == -1)' means we looped through and never found a match.
        // We close the DB and return 'false' (failure).
        if (targetId == -1) { db.close(); return false }

        // 'val result = db.delete(...)' actually performs the deletion.
        // TABLE_NAME is where to delete."$COL_ID = ?" is the WHERE clause. It says "Delete where the ID equals some v
        // alue".
        // 'arrayOf(targetId.toString())' provides that value safely to prevent SQL injection.
        val result = db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(targetId.toString()))
        db.close()
        // 'return result > 0' returns true if more than 0 rows were affected (meaning deletion worked).
        return result > 0
    }

    // 'fun updateContactByPosition(...)' takes the list position, and the new strings for name and phone.
    fun updateContactByPosition(position: Int, newName: String, newPhone: String): Boolean {
        val db = writableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        var targetId = -1

        // This exact same loop logic is used to find the true database ID based on the ListView position.
        if (cursor.moveToFirst()) {
            var i = 0
            do {
                if (i == position) { targetId = cursor.getInt(0); break }
                i++
            } while (cursor.moveToNext())
        }
        cursor.close()
        if (targetId == -1) { db.close(); return false }

        // We create a new 'ContentValues' object holding our updated data.
        val values = ContentValues().apply {
            put(COL_NAME,  newName)
            put(COL_PHONE, newPhone)
        }

        // 'db.update(...)' updates existing rows.
        // We pass the table, the new 'values', the condition ("$COL_ID = ?"), and the specific target ID.
        val result = db.update(TABLE_NAME, values, "$COL_ID = ?", arrayOf(targetId.toString()))
        db.close()
        return result > 0
    }
}