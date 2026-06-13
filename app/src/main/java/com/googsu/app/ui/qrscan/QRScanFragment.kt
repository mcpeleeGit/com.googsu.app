package com.googsu.app.ui.qrscan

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
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.googsu.app.databinding.FragmentQrscanBinding

class QRScanFragment : Fragment() {

    private var _binding: FragmentQrscanBinding? = null
    private val binding get() = _binding!!
    private lateinit var qrScanViewModel: QRScanViewModel
    private lateinit var scanner: GmsBarcodeScanner

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        qrScanViewModel = ViewModelProvider(this)[QRScanViewModel::class.java]
        _binding = FragmentQrscanBinding.inflate(inflater, container, false)

        setupScanner()
        setupViews()
        observeViewModel()

        return binding.root
    }

    private fun setupScanner() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
        scanner = GmsBarcodeScanning.getClient(requireActivity(), options)
    }

    private fun setupViews() {
        binding.buttonScan.setOnClickListener {
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val rawValue = barcode.rawValue.orEmpty()
                    if (rawValue.startsWith("http://") || rawValue.startsWith("https://")) {
                        qrScanViewModel.setScannedUrl(rawValue)
                        Toast.makeText(context, "QR코드 스캔 완료", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "URL QR코드만 분석할 수 있습니다.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnCanceledListener {
                    Toast.makeText(context, "스캔을 취소했습니다.", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, "스캔을 시작하지 못했습니다: ${error.message}", Toast.LENGTH_SHORT).show()
                }
        }

        binding.buttonAnalyze.setOnClickListener {
            val url = qrScanViewModel.scannedUrl.value
            if (!url.isNullOrBlank()) {
                qrScanViewModel.analyzeUrl(url)
            } else {
                Toast.makeText(context, "먼저 QR코드를 스캔해주세요.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonCopyResult.setOnClickListener {
            copyToClipboard(binding.textResult.text.toString())
        }
    }

    private fun observeViewModel() {
        qrScanViewModel.scannedUrl.observe(viewLifecycleOwner) { url ->
            binding.textScannedUrl.text = url.ifBlank { "스캔된 URL이 없습니다." }
        }

        qrScanViewModel.analysisResult.observe(viewLifecycleOwner) { result ->
            binding.textResult.text = result
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("qr_analysis_result", text))
        Toast.makeText(context, "결과를 복사했습니다.", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
