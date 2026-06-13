package com.googsu.app.ui.urlcodec

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.googsu.app.databinding.FragmentUrlcodecBinding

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
            urlCodecViewModel.encodeUrl(input)
        }

        buttonDecode.setOnClickListener {
            val input = editTextInput.text.toString()
            urlCodecViewModel.decodeUrl(input)
        }

        buttonClear.setOnClickListener {
            editTextInput.text.clear()
            urlCodecViewModel.clearResult()
        }

        binding.buttonCopyResult.setOnClickListener {
            copyToClipboard("url_codec_result", binding.textResult.text.toString())
        }

        binding.buttonCopyHistory.setOnClickListener {
            copyToClipboard("url_codec_history", binding.textHistory.text.toString())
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

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "복사했습니다.", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 
