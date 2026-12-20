package com.example.taskfin.ui

import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.taskfin.R
import com.example.taskfin.databinding.FragmentIntroAppBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class IntroAppFragment : Fragment() {

    private var _binding: FragmentIntroAppBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIntroAppBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        applyLogoGradient()
        runEntranceAnimation()

        viewLifecycleOwner.lifecycleScope.launch {
            delay(4000L)
            if (_binding != null) {
                findNavController().navigate(R.id.action_toSplashRoot)
            }
        }
    }

    /** Gradasi biru -> hijau pada teks "TaskFin", sama seperti di header Dashboard. */
    private fun applyLogoGradient() {
        binding.tvIntroLogo.doOnLayout { v ->
            val tv = v as TextView
            val width = tv.paint.measureText(tv.text.toString())
            tv.paint.shader = LinearGradient(
                0f, 0f, width, tv.textSize,
                intArrayOf(0xFF3525CD.toInt(), 0xFF006C49.toInt()),
                null, Shader.TileMode.CLAMP
            )
            tv.invalidate()
        }
    }

    /** Ikon masuk dari kiri ke kanan, teks masuk dari bawah ke atas. */
    private fun runEntranceAnimation() {
        val icon = binding.imgIntroIcon
        val text = binding.layoutIntroText

        icon.translationX = -200f
        icon.alpha = 0f
        text.translationY = 150f
        text.alpha = 0f

        icon.animate()
            .translationX(0f)
            .alpha(1f)
            .setDuration(650L)
            .setInterpolator(DecelerateInterpolator())
            .start()

        text.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(650L)
            .setStartDelay(100L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}