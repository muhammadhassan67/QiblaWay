package com.qiblaapp.qiblaway

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.qiblaapp.qiblaway.databinding.FragmentTasbeehBinding

class TasbeehFragment : Fragment() {

    private var _binding: FragmentTasbeehBinding? = null
    private val binding get() = _binding!!

    private var count = 0
    private var target = 33
    private var totalCount = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasbeehBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateUI()

        // Main counter button
        binding.btnCount.setOnClickListener {
            count++
            totalCount++

            if (count >= target) {
                // Target reached - vibrate long
                vibrate(500)
                count = 0
                showTargetReached()
            } else {
                // Normal tap - short vibrate
                vibrate(50)
            }
            updateUI()
        }

        // Reset button
        binding.btnReset.setOnClickListener {
            count = 0
            totalCount = 0
            binding.tvTargetReached.visibility = View.GONE
            updateUI()
        }

        // Target 33 button
        binding.btn33.setOnClickListener {
            target = 33
            count = 0
            binding.tvTargetReached.visibility = View.GONE
            updateUI()
        }

        // Target 99 button
        binding.btn99.setOnClickListener {
            target = 99
            count = 0
            binding.tvTargetReached.visibility = View.GONE
            updateUI()
        }

        // Target 100 button
        binding.btn100.setOnClickListener {
            target = 100
            count = 0
            binding.tvTargetReached.visibility = View.GONE
            updateUI()
        }
    }

    private fun updateUI() {
        binding.tvCount.text = count.toString()
        binding.tvTotal.text = "Total: $totalCount"
        binding.tvTarget.text = "Target: $target"

        // Progress
        val progress = (count.toFloat() / target * 100).toInt()
        binding.progressTasbeeh.progress = progress

        // Tasbeeh label
        binding.tvTasbeehLabel.text = when {
            count < target / 3 -> "سُبْحَانَ اللَّه\nSubhan Allah"
            count < (target * 2) / 3 -> "اَلْحَمْدُ لِلَّه\nAlhamdulillah"
            else -> "اللَّهُ أَكْبَر\nAllahu Akbar"
        }
    }

    private fun showTargetReached() {
        binding.tvTargetReached.visibility = View.VISIBLE
        binding.tvTargetReached.text = "MashaAllah! $target completed ✓"
    }

    private fun vibrate(duration: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = requireContext()
                .getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(
                VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val v = requireContext()
                .getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(duration)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}