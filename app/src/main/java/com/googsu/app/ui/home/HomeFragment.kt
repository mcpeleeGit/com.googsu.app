package com.googsu.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.googsu.app.R
import com.googsu.app.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val homeViewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupMenuButtons()
        return root
    }

    private fun setupMenuButtons() {
        val buttonTextCompare: Button = binding.buttonTextCompare
        val buttonIpInfo: Button = binding.buttonIpInfo
        val buttonQrScan: Button = binding.buttonQrScan
        val buttonUrlCodec: Button = binding.buttonUrlCodec
        val buttonJsonFormatter: Button = binding.buttonJsonFormatter
        val buttonBase64Codec: Button = binding.buttonBase64Codec
        val buttonHashGenerator: Button = binding.buttonHashGenerator
        val buttonTimestampConverter: Button = binding.buttonTimestampConverter
        val buttonUuidGenerator: Button = binding.buttonUuidGenerator

        buttonTextCompare.setOnClickListener {
            findNavController().navigate(R.id.nav_gallery)
        }

        buttonIpInfo.setOnClickListener {
            findNavController().navigate(R.id.nav_slideshow)
        }

        buttonQrScan.setOnClickListener {
            findNavController().navigate(R.id.nav_qrscan)
        }

        buttonUrlCodec.setOnClickListener {
            findNavController().navigate(R.id.nav_urlcodec)
        }

        buttonJsonFormatter.setOnClickListener {
            findNavController().navigate(R.id.nav_jsonformatter)
        }

        buttonBase64Codec.setOnClickListener {
            findNavController().navigate(R.id.nav_base64codec)
        }

        buttonHashGenerator.setOnClickListener {
            findNavController().navigate(R.id.nav_hashgenerator)
        }

        buttonTimestampConverter.setOnClickListener {
            findNavController().navigate(R.id.nav_timestampconverter)
        }

        buttonUuidGenerator.setOnClickListener {
            findNavController().navigate(R.id.nav_uuidgenerator)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
