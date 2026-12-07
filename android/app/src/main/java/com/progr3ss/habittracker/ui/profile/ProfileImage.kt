package com.progr3ss.habittracker.ui.profile

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.progr3ss.habittracker.R
import java.nio.ByteBuffer
import kotlin.math.max

private const val MAX_SIDE_PX = 512

/**
 * Shows the given picture, or the placeholder icon if there is none or it
 * cannot be decoded.
 */
fun ImageView.showProfileImage(bytes: ByteArray?) {
    val bitmap = bytes?.let { decodeScaled(it) }
    if (bitmap == null) {
        setImageResource(R.drawable.ic_other)
        imageTintList = ContextCompat.getColorStateList(context, R.color.brand_text)
    } else {
        // The tint is only meant for the placeholder icon, it would paint over a photo
        imageTintList = null
        setImageBitmap(bitmap)
    }
}

private fun decodeScaled(bytes: ByteArray): Bitmap? =
    runCatching {
        val source = ImageDecoder.createSource(ByteBuffer.wrap(bytes))
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // Camera photos are too large to draw at full size
            val longest = max(info.size.width, info.size.height)
            val sample = max(1, longest / MAX_SIDE_PX)
            decoder.setTargetSampleSize(sample)
        }
    }.getOrNull()
