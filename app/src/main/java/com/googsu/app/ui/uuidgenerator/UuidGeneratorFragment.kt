package com.googsu.app.ui.uuidgenerator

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
import com.googsu.app.databinding.FragmentUuidGeneratorBinding

class UuidGeneratorFragment : Fragment() {

    private var _binding: FragmentUuidGeneratorBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: UuidGeneratorViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this)[UuidGeneratorViewModel::class.java]
        _binding = FragmentUuidGeneratorBinding.inflate(inflater, container, false)

        setupViews()
        observeViewModel()

        return binding.root
    }

    private fun setupViews() {
        binding.buttonGenerate.setOnClickListener {
            viewModel.generate(
                binding.editCount.text.toString(),
                binding.checkboxUppercase.isChecked,
                binding.checkboxWithoutHyphen.isChecked
            )
        }

        binding.buttonClear.setOnClickListener {
            binding.editCount.setText("1")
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
        clipboard.setPrimaryClip(ClipData.newPlainText("uuid_result", text))
        Toast.makeText(context, "결과를 복사했습니다.", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
