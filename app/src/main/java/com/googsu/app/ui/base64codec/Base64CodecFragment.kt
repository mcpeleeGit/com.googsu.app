package com.googsu.app.ui.base64codec

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.googsu.app.databinding.FragmentBase64codecBinding

class Base64CodecFragment : Fragment() {

    private var _binding: FragmentBase64codecBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: Base64CodecViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this)[Base64CodecViewModel::class.java]
        _binding = FragmentBase64codecBinding.inflate(inflater, container, false)

        setupViews()
        observeViewModel()

        return binding.root
    }

    private fun setupViews() {
        binding.buttonEncode.setOnClickListener {
            viewModel.encode(binding.editTextInput.text.toString(), binding.checkboxUrlSafe.isChecked)
        }

        binding.buttonDecode.setOnClickListener {
            viewModel.decode(binding.editTextInput.text.toString(), binding.checkboxUrlSafe.isChecked)
        }

        binding.buttonClear.setOnClickListener {
            binding.editTextInput.text.clear()
            viewModel.clearResult()
        }

        binding.buttonCopyResult.setOnClickListener {
            copyToClipboard(binding.textResult.text.toString())
        }
    }

    private fun observeViewModel() {
        viewModel.result.observe(viewLifecycleOwner) { result ->
            binding.textResult.text = result
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("base64_result", text))
        Toast.makeText(context, "결과를 복사했습니다.", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
