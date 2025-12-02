package com.rrr.adlibdemo

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.PathShape
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.AttributeSet
import android.view.ViewTreeObserver
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import kotlin.apply
import kotlin.collections.firstOrNull
import kotlin.let
import kotlin.ranges.coerceAtLeast
import kotlin.ranges.coerceIn
import androidx.core.graphics.scale

class BlurredBackgroundMediaView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet,
    defStyleAttr: Int = 0
) : MediaView(context, attrs, defStyleAttr) {

    private var blurRadius: Float = 25f
    private var scaleFactor: Float = 0.1f
    private var cornerRadius: Float = 16f
    private var blurredBitmap: Bitmap? = null

    init {
        if (width > 0 && height > 0) {
            applyBackgroundWithTopRoundCorners()
        } else {
            viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    if (width > 0 && height > 0) {
                        viewTreeObserver.removeOnGlobalLayoutListener(this)
                        applyBackgroundWithTopRoundCorners()
                    }
                }
            })
        }
    }

    fun setNativeAd(nativeAd: NativeAd) {
        nativeAd.images.firstOrNull()?.uri?.let { imageUri ->
            Glide.with(context)
                .asBitmap()
                .load(imageUri)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                        applyBlur(resource)
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {
                        // Do nothing
                    }
                })
        }
    }

    private fun applyBlur(inputBitmap: Bitmap) {
        val scaledBitmap = inputBitmap.scale(
            (inputBitmap.width * scaleFactor).toInt(),
            (inputBitmap.height * scaleFactor).toInt(),
            false
        )
        val outputBitmap = Bitmap.createBitmap(scaledBitmap)

        val rs = RenderScript.create(context)
        val intrinsicBlur = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
        val tmpIn = Allocation.createFromBitmap(rs, scaledBitmap)
        val tmpOut = Allocation.createFromBitmap(rs, outputBitmap)

        intrinsicBlur.setRadius(blurRadius)
        intrinsicBlur.setInput(tmpIn)
        intrinsicBlur.forEach(tmpOut)
        tmpOut.copyTo(outputBitmap)

        blurredBitmap = outputBitmap.scale(width.coerceAtLeast(1), height.coerceAtLeast(1))

        rs.destroy()

        applyBackgroundWithTopRoundCorners()
    }

    private fun applyBackgroundWithTopRoundCorners() {
        if (width <= 0 || height <= 0 || blurredBitmap == null) return

        // Create a path for top rounded corners
        val path = Path().apply {
            // Start from top-left
            moveTo(0f, cornerRadius)
            // Top-left corner
            quadTo(0f, 0f, cornerRadius, 0f)
            // Top edge
            lineTo(width - cornerRadius, 0f)
            // Top-right corner
            quadTo(width.toFloat(), 0f, width.toFloat(), cornerRadius)
            // Right edge
            lineTo(width.toFloat(), height.toFloat())
            // Bottom edge
            lineTo(0f, height.toFloat())
            // Left edge
            close()
        }

        // Create a ShapeDrawable with the custom path
        val shape = PathShape(path, width.toFloat(), height.toFloat())
        val shapeDrawable = ShapeDrawable(shape)

        // Set the paint of the shape drawable
        shapeDrawable.paint.apply {
            style = Paint.Style.FILL
            shader = BitmapShader(blurredBitmap!!, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }

        // Set the background to the shape drawable
        background = shapeDrawable
    }

    fun setBlurRadius(radius: Float) {
        blurRadius = radius.coerceIn(0f, 25f)
    }

    fun setScaleFactor(scale: Float) {
        scaleFactor = scale.coerceIn(0.1f, 1f)
    }

    fun setCornerRadius(radius: Float) {
        cornerRadius = radius.coerceAtLeast(0f)
        applyBackgroundWithTopRoundCorners()
    }
}