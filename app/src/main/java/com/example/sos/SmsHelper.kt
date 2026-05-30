
// SmsHelper.kt
package com.example.sos

import android.content.Context
import android.telephony.SmsManager
import com.example.sos.Contact

object SmsHelper {
    fun sendSms(context: Context, contacts: List<Contact>, message: String) {
        val smsManager = SmsManager.getDefault()
        for (contact in contacts) {
            smsManager.sendTextMessage(contact.number, null, message, null, null)
        }
    }
}
