package com.sinaseyfi.advancedcardviewsample

import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.widget.SeekBar
import com.google.android.material.animation.ArgbEvaluatorCompat
import com.sinaseyfi.advancedcardviewsample.databinding.ActivityLiftItUpBinding
import kotlin.math.max

class LiftItUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLiftItUpBinding

    private var maxShadow = 16f
    private val alpha = 0.2f
    private val backgroundColor = Color.rgb(239, 239, 239)
    private val positiveLiftColor = Color.rgb(255, 255, 255)
    private val negativeLiftColor = Color.rgb(231, 231, 231)
    private val argbEvaluatorCompat = ArgbEvaluatorCompat()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLiftItUpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        maxShadow = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, maxShadow, resources.displayMetrics)
        binding.liftAmount.setOnSeekBarChangeListener(onLiftChanged)
    }

    private fun setShadow(progress: Int) {
        var positiveFraction = ((progress - 100) / 100f)
        var negativeFraction = ((100 - progress) / 100f)
        if(progress > 100) {
            binding.card.setShadowInnerAlpha(0, 0f)
            binding.card.setShadowInnerBlur(0, 0f)
            binding.card.setShadowOuterAlpha(0, alpha)
            binding.card.setShadowOuterBlur(0, positiveFraction * maxShadow)
            binding.card.background_Color = argbEvaluatorCompat.evaluate(positiveFraction, backgroundColor, positiveLiftColor)
        } else if(progress == 100) {
            binding.card.setShadowInnerAlpha(0, 0f)
            binding.card.setShadowOuterAlpha(0, 0f)
        } else {
            binding.card.setShadowOuterAlpha(0, 0f)
            binding.card.setShadowOuterBlur(0, 0f)
            binding.card.setShadowInnerAlpha(0, alpha)
            binding.card.setShadowInnerBlur(0, negativeFraction * maxShadow)
            binding.card.background_Color = argbEvaluatorCompat.evaluate(negativeFraction, backgroundColor, negativeLiftColor)
        }
        binding.card.invalidate()
    }

    private val onLiftChanged = object: SeekBar.OnSeekBarChangeListener {

        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            setShadow(progress)
            Log.d("TAGGGGG", progress.toString())
        }

        override fun onStartTrackingTouch(seekBar: SeekBar?) {}

        override fun onStopTrackingTouch(seekBar: SeekBar?) {}

    }

}
