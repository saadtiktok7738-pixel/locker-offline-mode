package com.example.locker.sync

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.FaceGallery
import com.facesdk.facerecognitionsdk.kit.IdentifyOutcome
import com.facesdk.facerecognitionsdk.kit.ImageUtils

class MainActivity : AppCompatActivity() {
    private val outbox by lazy { Outbox(this) }
    private val status by lazy { label("Pick a photo to identify. Works offline.") }
    private val queued by lazy { label() }

    private val pick = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { identify(ImageUtils.decodeUri(this, it)) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            screen(
                label("Parcel locker"),
                button("Identify a photo") { pick.launch("image/*") },
                button("Sync now") { SyncWorker.schedule(this); status.text = "Sync scheduled" },
                status,
                queued,
            )
        )
        refresh()
    }

    private fun identify(photo: android.graphics.Bitmap) {
        FaceEngine.worker.execute {
            val gallery = FaceGallery.get(applicationContext)
            val text = when (val o = gallery.identify(photo, Policy.limits, livenessOn = true)) {
                is IdentifyOutcome.Rejected -> { outbox.enqueue(null, "rejected", 0f); "Rejected: ${o.reason}" }
                is IdentifyOutcome.Done -> {
                    val best = o.result.primary?.best
                    val ok = best != null && Policy.limits.matches(best.similarity)
                    outbox.enqueue(if (ok) best?.id else null, if (ok) "match" else "no_match", best?.similarity ?: 0f)
                    if (ok) "Match: ${best?.name}" else "No match"
                }
            }
            SyncWorker.schedule(applicationContext)
            runOnUiThread { status.text = text; refresh() }
        }
    }

    private fun refresh() { queued.text = "Waiting to sync: ${outbox.size()}" }
}
