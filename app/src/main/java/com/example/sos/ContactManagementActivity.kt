package com.example.sos
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.sos.Contact
import com.example.sos.ContactStorage


class ContactManagementActivity : AppCompatActivity() {

    private lateinit var contactName: EditText
    private lateinit var contactNumber: EditText
    private lateinit var saveBtn: Button
    private lateinit var contactListContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)

        contactName = findViewById(R.id.contactName)
        contactNumber = findViewById(R.id.contactNumber)
        saveBtn = findViewById(R.id.saveButton)
        contactListContainer = findViewById(R.id.contactListContainer)

        updateList()

        saveBtn.setOnClickListener {
            val name = contactName.text.toString().trim()
            val number = contactNumber.text.toString().trim()

            if (name.isNotBlank() && number.isNotBlank()) {
                ContactStorage.addContact(this, Contact(name, number))
                contactName.text.clear()
                contactNumber.text.clear()
                updateList()
                Toast.makeText(this, "Contact saved!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Enter name and number", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateList() {
        contactListContainer.removeAllViews()
        val contacts = ContactStorage.getContacts(this)

        if (contacts.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "No contacts saved."
                textSize = 16f
            }
            contactListContainer.addView(emptyText)
            return
        }

        for (contact in contacts) {
            val contactCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 24, 24, 24)
                background = ContextCompat.getDrawable(this@ContactManagementActivity, R.drawable.contact_card_bg)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, 24)
                layoutParams = params
            }

            val infoRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val contactText = TextView(this).apply {
                text = "${contact.name}:\n${contact.number}"
                textSize = 16f
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val editIcon = ImageView(this).apply {
                setImageResource(android.R.drawable.ic_menu_edit)
                setPadding(16, 0, 16, 0)
                setOnClickListener {
                    contactName.setText(contact.name)
                    contactNumber.setText(contact.number)

                    // Remove old contact and wait for save click
                    ContactStorage.deleteContact(this@ContactManagementActivity, contact)
                    updateList()

                    Toast.makeText(this@ContactManagementActivity, "Edit the contact and press Save", Toast.LENGTH_SHORT).show()
                }
            }

            val deleteIcon = ImageView(this).apply {
                setImageResource(android.R.drawable.ic_menu_delete)
                setPadding(16, 0, 16, 0)
                setOnClickListener {
                    AlertDialog.Builder(this@ContactManagementActivity)
                        .setTitle("Delete Contact")
                        .setMessage("Are you sure you want to delete ${contact.name}?")
                        .setPositiveButton("Yes") { _, _ ->
                            ContactStorage.deleteContact(this@ContactManagementActivity, contact)
                            updateList()
                            Toast.makeText(this@ContactManagementActivity, "Contact deleted", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }

            infoRow.addView(contactText)
            infoRow.addView(editIcon)
            infoRow.addView(deleteIcon)

            contactCard.addView(infoRow)
            contactListContainer.addView(contactCard)
        }
    }

}
