package com.googsu.app.ui.slideshow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.googsu.app.databinding.FragmentSlideshowBinding

class SlideshowFragment : Fragment() {

    private var _binding: FragmentSlideshowBinding? = null
    private val binding get() = _binding!!
    private lateinit var slideshowViewModel: SlideshowViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        slideshowViewModel = ViewModelProvider(this).get(SlideshowViewModel::class.java)
        _binding = FragmentSlideshowBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupViews()
        observeViewModel()

        return root
    }

    private fun setupViews() {
        val editIpAddress: EditText = binding.editIpAddress
        val buttonCheckIp: Button = binding.buttonCheckIp

        buttonCheckIp.setOnClickListener {
            val ipAddress = editIpAddress.text.toString().trim()
            slideshowViewModel.checkIpInfo(ipAddress)
        }
    }

    private fun observeViewModel() {
        val textMyIp: TextView = binding.textMyIp
        val textResult: TextView = binding.textResult

        slideshowViewModel.myIpAddress.observe(viewLifecycleOwner) { ip ->
            textMyIp.text = ip
        }

        slideshowViewModel.ipInfoResult.observe(viewLifecycleOwner) { result ->
            textResult.text = result
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}