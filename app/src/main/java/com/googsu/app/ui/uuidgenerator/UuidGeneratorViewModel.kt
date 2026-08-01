package com.googsu.app.ui.uuidgenerator

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.util.Locale
import java.util.UUID

class UuidGeneratorViewModel : ViewModel() {

    private val _result = MutableLiveData<String>().apply {
        value = "생성할 UUID 개수를 입력하고 생성 버튼을 누르세요."
    }
    val result: LiveData<String> = _result

    fun generate(countInput: String, uppercase: Boolean, withoutHyphen: Boolean) {
        val count = countInput.toIntOrNull()?.coerceIn(1, 50) ?: 1
        val uuids = (1..count).joinToString("\n") {
            var uuid = UUID.randomUUID().toString()
            if (withoutHyphen) uuid = uuid.replace("-", "")
            if (uppercase) uuid = uuid.uppercase(Locale.US)
            uuid
        }

        _result.value = "UUID v4 생성 결과\n\n$uuids"
    }

    fun clearResult() {
        _result.value = "생성할 UUID 개수를 입력하고 생성 버튼을 누르세요."
    }
}
