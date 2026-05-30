package com.example.sos

import android.content.Context
//import com.google.firebase.crashlytics
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit


data class Contact(val name: String, val number: String)

object ContactStorage {
    private const val PREF_KEY = "emergency_contacts"

    fun getContacts(context: Context): List<Contact> {
        val json = context.getSharedPreferences("prefs", Context.MODE_PRIVATE).getString(PREF_KEY, "[]")
        val type = object : TypeToken<List<Contact>>() {}.type
        return Gson().fromJson(json, type)
    }

    fun addContact(context: Context, contact: Contact) {
        val contacts = getContacts(context).toMutableList()
        if (contacts.size >= 4) return
        contacts.add(contact)
        saveContacts(context, contacts)
    }

    fun deleteContact(context: Context, contact: Contact) {
        val contacts = getContacts(context).toMutableList()
        contacts.removeAll { it.name == contact.name && it.number == contact.number }
        saveContacts(context, contacts)
    }

    // 🔧 This was missing
    private fun saveContacts(context: Context, contacts: List<Contact>) {
        val json = Gson().toJson(contacts)
        context.getSharedPreferences("prefs", Context.MODE_PRIVATE)
            .edit {
                putString(PREF_KEY, json)
            }
    }
}
