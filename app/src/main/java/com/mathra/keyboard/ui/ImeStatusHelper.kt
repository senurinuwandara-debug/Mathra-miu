package com.mathra.keyboard.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.mathra.keyboard.KeyboardService

data class ImeStatus(
    val isEnabled: Boolean = false,
    val isDefault: Boolean = false
) {
    val isReady: Boolean get() = isEnabled && isDefault
}

object ImeStatusHelper {

    fun checkStatus(context: Context): ImeStatus {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return ImeStatus()

        val expectedComponent = ComponentName(context, KeyboardService::class.java)
        val enabledList = runCatching { imm.enabledInputMethodList }.getOrDefault(emptyList())
        val isEnabled = enabledList.any { info ->
            info.packageName == context.packageName &&
                (info.serviceName == KeyboardService::class.java.name ||
                    info.id == expectedComponent.flattenToShortString())
        }

        val defaultId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }.getOrNull().orEmpty()

        val isDefault = defaultId == expectedComponent.flattenToShortString() ||
            defaultId == expectedComponent.flattenToString() ||
            defaultId.startsWith("${context.packageName}/") && defaultId.contains("KeyboardService")

        return ImeStatus(isEnabled = isEnabled, isDefault = isDefault)
    }

    fun openEnableKeyboardSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun showKeyboardPicker(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }
}
