package com.googsu.app.ui.timestampconverter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class TimestampConverterViewModel : ViewModel() {

    private val zoneId = ZoneId.systemDefault()
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    private val _result = MutableLiveData<String>().apply {
        value = "현재 시간 확인 또는 타임스탬프 변환을 선택하세요."
    }
    val result: LiveData<String> = _result

    fun showCurrentTime() {
        _result.value = formatInstant(Instant.now())
    }

    fun convertTimestamp(input: String) {
        if (input.isBlank()) {
            _result.value = "변환할 Unix timestamp를 입력해주세요."
            return
        }

        try {
            val raw = input.trim().toLong()
            val millis = if (raw.toString().length <= 10) raw * 1000 else raw
            _result.value = formatInstant(Instant.ofEpochMilli(millis))
        } catch (e: Exception) {
            _result.value = "타임스탬프 변환에 실패했습니다.\n\n숫자만 입력해주세요."
        }
    }

    fun convertDateTime(input: String) {
        if (input.isBlank()) {
            _result.value = "변환할 날짜와 시간을 입력해주세요."
            return
        }

        try {
            val localDateTime = LocalDateTime.parse(input.trim(), formatter)
            val instant = localDateTime.atZone(zoneId).toInstant()
            _result.value = formatInstant(instant)
        } catch (e: Exception) {
            _result.value = "날짜 변환에 실패했습니다.\n\n예: 2026-07-25 14:30:00"
        }
    }

    fun clearResult() {
        _result.value = "현재 시간 확인 또는 타임스탬프 변환을 선택하세요."
    }

    private fun formatInstant(instant: Instant): String {
        val localDateTime = LocalDateTime.ofInstant(instant, zoneId)
        return """
            변환 결과

            로컬 시간: ${formatter.format(localDateTime)}
            타임존: $zoneId
            Unix 초: ${instant.epochSecond}
            Unix 밀리초: ${instant.toEpochMilli()}
            ISO-8601: $instant
        """.trimIndent()
    }
}
