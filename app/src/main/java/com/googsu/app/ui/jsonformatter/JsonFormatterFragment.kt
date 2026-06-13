package com.googsu.app.ui.jsonformatter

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
import com.googsu.app.databinding.FragmentJsonformatterBinding

class JsonFormatterFragment : Fragment() {

    private var _binding: FragmentJsonformatterBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: JsonFormatterViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this)[JsonFormatterViewModel::class.java]
        _binding = FragmentJsonformatterBinding.inflate(inflater, container, false)

        setupViews()
        observeViewModel()

        return binding.root
    }

    private fun setupViews() {
        binding.buttonFormat.setOnClickListener {
            viewModel.formatJson(binding.editJsonInput.text.toString())
        }

        binding.buttonMinify.setOnClickListener {
            viewModel.minifyJson(binding.editJsonInput.text.toString())
        }

        binding.buttonClear.setOnClickListener {
            binding.editJsonInput.text.clear()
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
        clipboard.setPrimaryClip(ClipData.newPlainText("json_result", text))
        Toast.makeText(context, "결과를 복사했습니다.", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
