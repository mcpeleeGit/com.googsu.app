package com.googsu.app.ui.hashgenerator

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.security.MessageDigest
import java.util.Locale

class HashGeneratorViewModel : ViewModel() {

    private val _result = MutableLiveData<String>().apply {
        value = "텍스트를 입력하고 해시 생성을 선택하세요."
    }
    val result: LiveData<String> = _result

    fun generate(input: String, uppercase: Boolean) {
        if (input.isBlank()) {
            _result.value = "해시를 생성할 텍스트를 입력해주세요."
            return
        }

        val algorithms = listOf("MD5", "SHA-1", "SHA-256", "SHA-512")
        val output = algorithms.joinToString(separator = "\n\n") { algorithm ->
            "$algorithm\n${hash(input, algorithm, uppercase)}"
        }

        _result.value = "해시 생성 결과\n\n$output"
    }

    fun clearResult() {
        _result.value = "텍스트를 입력하고 해시 생성을 선택하세요."
    }

    private fun hash(input: String, algorithm: String, uppercase: Boolean): String {
        val digest = MessageDigest.getInstance(algorithm)
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        return if (uppercase) digest.uppercase(Locale.US) else digest
    }
}
