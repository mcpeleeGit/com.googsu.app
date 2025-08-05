package com.googsu.app.ui.qrscan

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.googsu.app.databinding.FragmentQrscanBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class QRScanFragment : Fragment() {

    private var _binding: FragmentQrscanBinding? = null
    private val binding get() = _binding!!
    private lateinit var qrScanViewModel: QRScanViewModel
    
    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null
    private var camera: Camera? = null
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(context, "카메라 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        qrScanViewModel = ViewModelProvider(this).get(QRScanViewModel::class.java)
        _binding = FragmentQrscanBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupViews()
        observeViewModel()
        setupCamera()

        return root
    }

    private fun setupViews() {
        val buttonScan: Button = binding.buttonScan
        val buttonAnalyze: Button = binding.buttonAnalyze

        buttonScan.setOnClickListener {
            if (allPermissionsGranted()) {
                startCamera()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        buttonAnalyze.setOnClickListener {
            val url = qrScanViewModel.scannedUrl.value
            if (!url.isNullOrBlank()) {
                qrScanViewModel.analyzeUrl(url)
            } else {
                Toast.makeText(context, "먼저 QR코드를 스캔해주세요.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        val textScannedUrl: TextView = binding.textScannedUrl
        val textResult: TextView = binding.textResult

        qrScanViewModel.scannedUrl.observe(viewLifecycleOwner) { url ->
            textScannedUrl.text = url.ifBlank { "스캔된 URL이 없습니다." }
        }

        qrScanViewModel.analysisResult.observe(viewLifecycleOwner) { result ->
            textResult.text = result
        }
    }

    private fun setupCamera() {
        cameraExecutor = Executors.newSingleThreadExecutor()
        
        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, QRCodeAnalyzer { qrCode ->
                        qrScanViewModel.setScannedUrl(qrCode)
                        Toast.makeText(context, "QR코드 스캔 완료: $qrCode", Toast.LENGTH_SHORT).show()
                    })
                }

            try {
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture,
                    imageAnalyzer
                )
            } catch (exc: Exception) {
                Toast.makeText(context, "카메라 시작에 실패했습니다.", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        _binding = null
    }

    private class QRCodeAnalyzer(private val onQRCodeDetected: (String) -> Unit) : ImageAnalysis.Analyzer {
        private val scanner = BarcodeScanning.getClient()

        @androidx.camera.core.ExperimentalGetImage
        override fun analyze(imageProxy: ImageProxy) {
            val mediaImage = imageProxy.image
            if (mediaImage != null) {
                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                
                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        for (barcode in barcodes) {
                            barcode.rawValue?.let { qrCode ->
                                if (qrCode.startsWith("http://") || qrCode.startsWith("https://")) {
                                    onQRCodeDetected(qrCode)
                                }
                            }
                        }
                    }
                    .addOnCompleteListener {
                        imageProxy.close()
                    }
            } else {
                imageProxy.close()
            }
        }
    }
} 