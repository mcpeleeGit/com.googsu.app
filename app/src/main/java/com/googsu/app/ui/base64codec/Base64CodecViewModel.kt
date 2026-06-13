package com.googsu.app.ui.base64codec

import android.util.Base64
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.nio.charset.StandardCharsets

class Base64CodecViewModel : ViewModel() {

    private val _result = MutableLiveData<String>().apply {
        value = "텍스트를 입력하고 인코딩 또는 디코딩을 선택하세요."
    }
    val result: LiveData<String> = _result

    fun encode(input: String, urlSafe: Boolean) {
        if (input.isBlank()) {
            _result.value = "인코딩할 텍스트를 입력해주세요."
            return
        }

        val flags = base64Flags(urlSafe)
        val encoded = Base64.encodeToString(input.toByteArray(StandardCharsets.UTF_8), flags)
        _result.value = "✅ Base64 인코딩 결과\n\n$encoded"
    }

    fun decode(input: String, urlSafe: Boolean) {
        if (input.isBlank()) {
            _result.value = "디코딩할 Base64 문자열을 입력해주세요."
            return
        }

        try {
            val flags = base64Flags(urlSafe)
            val decodedBytes = Base64.decode(input.trim(), flags)
            val decoded = String(decodedBytes, StandardCharsets.UTF_8)
            _result.value = "✅ Base64 디코딩 결과\n\n$decoded"
        } catch (e: Exception) {
            _result.value = "❌ Base64 디코딩에 실패했습니다.\n\n상세: ${e.message}"
        }
    }

    fun clearResult() {
        _result.value = "텍스트를 입력하고 인코딩 또는 디코딩을 선택하세요."
    }

    private fun base64Flags(urlSafe: Boolean): Int {
        val baseFlags = Base64.NO_WRAP
        return if (urlSafe) baseFlags or Base64.URL_SAFE else baseFlags
    }
}
