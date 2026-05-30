// CallHelper.kt
package com.example.sos

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.ActivityCompat

object CallHelper {
    fun callNumber(context: Context, number: String) {
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.CALL_PHONE) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED) {
            context.startActivity(intent)
        }
    }
}
