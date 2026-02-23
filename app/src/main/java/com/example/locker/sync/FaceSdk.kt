package com.example.locker.sync

import android.content.Context
import com.facesdk.facerecognitionsdk.kit.FaceEngine

/** One place that starts the engine, so the rest of the app only asks whether it is ready. */
object FaceSdk {
    @Volatile
    var ready = false
        private set

    fun start(context: Context, onState: (Boolean, String) -> Unit = { _, _ -> }) {
        val license = BuildConfig.FACE_LICENSE
        if (license.isBlank()) {
            onState(false, "no licence: add face.license to local.properties")
            return
        }
        FaceEngine.start(context.applicationContext, license) { code ->
            ready = code == 0
            onState(ready, if (ready) "ready" else FaceEngine.stateMessage())
        }
    }

    /** Needed when you ask for a licence. */
    fun machineCode(context: Context): String = FaceEngine.machineCode(context)
}
