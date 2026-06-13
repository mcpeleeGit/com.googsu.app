package com.googsu.app.ui.jsonformatter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

class JsonFormatterViewModel : ViewModel() {

    private val _result = MutableLiveData<String>().apply {
        value = "JSON을 입력하고 정렬 또는 압축을 선택하세요."
    }
    val result: LiveData<String> = _result

    fun formatJson(input: String) {
        transformJson(input, pretty = true)
    }

    fun minifyJson(input: String) {
        transformJson(input, pretty = false)
    }

    fun clearResult() {
        _result.value = "JSON을 입력하고 정렬 또는 압축을 선택하세요."
    }

    private fun transformJson(input: String, pretty: Boolean) {
        if (input.isBlank()) {
            _result.value = "JSON 문자열을 입력해주세요."
            return
        }

        try {
            val parsed = JSONTokener(input).nextValue()
            val output = when (parsed) {
                is JSONObject -> if (pretty) parsed.toString(2) else parsed.toString()
                is JSONArray -> if (pretty) parsed.toString(2) else parsed.toString()
                else -> throw IllegalArgumentException("객체 또는 배열 JSON만 지원합니다.")
            }
            val mode = if (pretty) "정렬" else "압축"
            _result.value = "✅ JSON $mode 완료\n\n$output"
        } catch (e: Exception) {
            _result.value = "❌ JSON 형식이 올바르지 않습니다.\n\n상세: ${e.message}"
        }
    }
}
