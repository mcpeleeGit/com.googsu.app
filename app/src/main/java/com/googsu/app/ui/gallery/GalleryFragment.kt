package com.googsu.app.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.googsu.app.databinding.FragmentGalleryBinding

class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!
    private lateinit var galleryViewModel: GalleryViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        galleryViewModel = ViewModelProvider(this).get(GalleryViewModel::class.java)
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupViews()
        observeViewModel()

        return root
    }

    private fun setupViews() {
        val editText1: EditText = binding.editText1
        val editText2: EditText = binding.editText2
        val checkboxIgnoreCase: CheckBox = binding.checkboxIgnoreCase
        val checkboxIgnoreWhitespace: CheckBox = binding.checkboxIgnoreWhitespace
        val buttonCompare: Button = binding.buttonCompare
        val textResult: TextView = binding.textResult

        buttonCompare.setOnClickListener {
            val text1 = editText1.text.toString()
            val text2 = editText2.text.toString()
            val ignoreCase = checkboxIgnoreCase.isChecked
            val ignoreWhitespace = checkboxIgnoreWhitespace.isChecked

            galleryViewModel.compareTexts(text1, text2, ignoreCase, ignoreWhitespace)
        }
    }

    private fun observeViewModel() {
        val textResult: TextView = binding.textResult
        galleryViewModel.comparisonResult.observe(viewLifecycleOwner) { result ->
            textResult.text = result
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}