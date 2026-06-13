package com.googsu.app.ui.urlcodec

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.*

class URLCodecViewModel : ViewModel() {

    private val _result = MutableLiveData<String>().apply {
        value = "URL 문자열을 입력하고 인코딩 또는 디코딩을 선택하세요."
    }
    val result: LiveData<String> = _result

    private val _history = MutableLiveData<String>().apply {
        value = "최근 변환 기록"
    }
    val history: LiveData<String> = _history

    private val conversionHistory = mutableListOf<String>()
    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun encodeUrl(input: String) {
        if (input.isBlank()) {
            _result.value = "인코딩할 URL 문자열을 입력해주세요."
            return
        }

        try {
            val encoded = URLEncoder.encode(input, StandardCharsets.UTF_8.toString())
            _result.value = "🔗 URL 인코딩 결과:\n\n$encoded"
            
            addToHistory("인코딩", input, encoded)
        } catch (e: Exception) {
            _result.value = "❌ 인코딩 중 오류가 발생했습니다: ${e.message}"
        }
    }

    fun decodeUrl(input: String) {
        if (input.isBlank()) {
            _result.value = "디코딩할 URL 문자열을 입력해주세요."
            return
        }

        try {
            val decoded = URLDecoder.decode(input, StandardCharsets.UTF_8.toString())
            _result.value = "🔗 URL 디코딩 결과:\n\n$decoded"
            
            addToHistory("디코딩", input, decoded)
        } catch (e: Exception) {
            _result.value = "❌ 디코딩 중 오류가 발생했습니다: ${e.message}"
        }
    }

    fun clearResult() {
        _result.value = "URL 문자열을 입력하고 인코딩 또는 디코딩을 선택하세요."
        conversionHistory.clear()
        updateHistoryDisplay()
    }

    private fun addToHistory(operation: String, original: String, result: String) {
        val timestamp = dateFormat.format(Date())
        val historyEntry = "[$timestamp] $operation\n원본: $original\n결과: $result\n"
        
        conversionHistory.add(0, historyEntry)
        
        // 최근 10개만 유지
        if (conversionHistory.size > 10) {
            conversionHistory.removeAt(conversionHistory.size - 1)
        }
        
        updateHistoryDisplay()
    }

    private fun updateHistoryDisplay() {
        val historyText = StringBuilder("📋 최근 변환 기록\n\n")
        
        if (conversionHistory.isEmpty()) {
            historyText.append("변환 기록이 없습니다.")
        } else {
            conversionHistory.forEach { entry ->
                historyText.append(entry).append("\n")
            }
        }
        
        _history.value = historyText.toString()
    }
} 
