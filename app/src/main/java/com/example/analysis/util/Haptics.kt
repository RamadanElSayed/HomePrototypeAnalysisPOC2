package com.example.analysis.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * One-shot vibration helper. Centralised so MainActivity (welcome buzz) and
 * the grid (drop confirmation) share the same code path — no duplicated
 * SDK-version branches.
 *
 * Pure Android platform API. No external libraries.
 *
 * Caller must declare `<uses-permission android:name="android.permission.VIBRATE"/>`
 * in the manifest. No-op if the device has no vibrator.
 */
object Haptics {

    /** Short tick used for drop / confirm. Roughly the haptic feel of a switch click. */
    const val TICK_MS: Long = 30L

    /** Slightly longer pulse used for the welcome buzz on app launch. */
    const val WELCOME_MS: Long = 40L

    fun oneShot(context: Context, millis: Long) {
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(millis)
        }
    }

    private fun vibrator(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
                as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
}
