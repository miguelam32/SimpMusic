package com.maxrave.simpmusic.extension

import android.annotation.SuppressLint

@SuppressLint("PrivateApi", "DiscouragedPrivateApi")
private fun findEyeLight(): Boolean =
    runCatching {
        Class.forName("android.os.ServiceManager").getMethod("getService", String::class.java).invoke(null, "ColorfulLightService") != null
    }.getOrDefault(false)

actual val hasEyeLight: Boolean by lazy { findEyeLight() }
