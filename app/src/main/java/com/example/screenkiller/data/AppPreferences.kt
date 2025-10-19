package com.example.screenkiller.data

import android.content.Context
import android.content.SharedPreferences

object AppPreferences {
    private const val FILE = "app_prefs"
    private const val KEY_OVERLAY_ENABLED = "overlay_enabled"
    private const val KEY_AUTO_START = "auto_start"
    private const val KEY_HANDLE_X = "handle_x"
    private const val KEY_HANDLE_Y = "handle_y"

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun setOverlayEnabled(ctx: Context, enabled: Boolean) =
        prefs(ctx).edit().putBoolean(KEY_OVERLAY_ENABLED, enabled).apply()
    fun isOverlayEnabled(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_OVERLAY_ENABLED, true)

    fun setAutoStart(ctx: Context, enabled: Boolean) =
        prefs(ctx).edit().putBoolean(KEY_AUTO_START, enabled).apply()
    fun isAutoStart(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_AUTO_START, true)

    fun setHandlePosition(ctx: Context, x: Int, y: Int) =
        prefs(ctx).edit().putInt(KEY_HANDLE_X, x).putInt(KEY_HANDLE_Y, y).apply()
    fun getHandleX(ctx: Context): Int = prefs(ctx).getInt(KEY_HANDLE_X, 50)
    fun getHandleY(ctx: Context): Int = prefs(ctx).getInt(KEY_HANDLE_Y, 300)
}
