package com.googsu.app.ui.urlcodec

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.googsu.app.databinding.FragmentUrlcodecBinding
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class URLCodecFragment : Fragment() {

    private var _binding: FragmentUrlcodecBinding? = null
    private val binding get() = _binding!!
    private lateinit var urlCodecViewModel: URLCodecViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        urlCodecViewModel = ViewModelProvider(this).get(URLCodecViewModel::class.java)
        _binding = FragmentUrlcodecBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupViews()
        observeViewModel()

        return root
    }

    private fun setupViews() {
        val editTextInput: EditText = binding.editTextInput
        val buttonEncode: Button = binding.buttonEncode
        val buttonDecode: Button = binding.buttonDecode
        val buttonClear: Button = binding.buttonClear

        buttonEncode.setOnClickListener {
            val input = editTextInput.text.toString()
            if (input.isNotBlank()) {
                urlCodecViewModel.encodeUrl(input)
            }
        }

        buttonDecode.setOnClickListener {
            val input = editTextInput.text.toString()
            if (input.isNotBlank()) {
                urlCodecViewModel.decodeUrl(input)
            }
        }

        buttonClear.setOnClickListener {
            editTextInput.text.clear()
            urlCodecViewModel.clearResult()
        }
    }

    private fun observeViewModel() {
        val textResult: TextView = binding.textResult
        val textHistory: TextView = binding.textHistory

        urlCodecViewModel.result.observe(viewLifecycleOwner) { result ->
            textResult.text = result
        }

        urlCodecViewModel.history.observe(viewLifecycleOwner) { history ->
            textHistory.text = history
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 