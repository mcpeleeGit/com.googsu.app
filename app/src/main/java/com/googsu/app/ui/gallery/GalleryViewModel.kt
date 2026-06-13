package com.googsu.app.ui.gallery

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class GalleryViewModel : ViewModel() {

    private val _comparisonResult = MutableLiveData<String>().apply {
        value = "텍스트를 입력하고 비교하기 버튼을 눌러주세요."
    }
    val comparisonResult: LiveData<String> = _comparisonResult

    fun compareTexts(text1: String, text2: String, ignoreCase: Boolean, ignoreWhitespace: Boolean) {
        if (text1.isEmpty() && text2.isEmpty()) {
            _comparisonResult.value = "두 텍스트 모두 비어있습니다."
            return
        }

        var processedText1 = text1
        var processedText2 = text2

        // 공백 무시 옵션 처리
        if (ignoreWhitespace) {
            processedText1 = text1.replace("\\s+".toRegex(), "")
            processedText2 = text2.replace("\\s+".toRegex(), "")
        }

        // 대소문자 무시 옵션 처리
        if (ignoreCase) {
            processedText1 = processedText1.lowercase()
            processedText2 = processedText2.lowercase()
        }

        val result = StringBuilder()
        
        if (processedText1 == processedText2) {
            result.append("✅ 두 텍스트가 동일합니다.\n\n")
            result.append("원본 텍스트 1 길이: ${text1.length}자\n")
            result.append("원본 텍스트 2 길이: ${text2.length}자\n")
            result.append("줄 수: ${text1.lines().size}줄 / ${text2.lines().size}줄\n")
        } else {
            result.append("❌ 두 텍스트가 다릅니다.\n\n")
            
            // 차이점 분석
            result.append("📊 분석 결과:\n")
            result.append("텍스트 1 길이: ${text1.length}자\n")
            result.append("텍스트 2 길이: ${text2.length}자\n")
            result.append("줄 수: ${text1.lines().size}줄 / ${text2.lines().size}줄\n")
            result.append("일치율: ${calculateSimilarity(processedText1, processedText2)}%\n")
            
            if (ignoreWhitespace) {
                result.append("공백 제거 후 텍스트 1 길이: ${processedText1.length}자\n")
                result.append("공백 제거 후 텍스트 2 길이: ${processedText2.length}자\n")
            }
            
            // 첫 번째 차이점 위치 찾기
            val minLength = minOf(processedText1.length, processedText2.length)
            var firstDiffIndex = -1
            
            for (i in 0 until minLength) {
                if (processedText1[i] != processedText2[i]) {
                    firstDiffIndex = i
                    break
                }
            }
            
            if (firstDiffIndex != -1) {
                result.append("첫 번째 차이점 위치: ${firstDiffIndex + 1}번째 문자\n")
                
                // 차이점 주변 텍스트 표시
                val start = maxOf(0, firstDiffIndex - 10)
                val end1 = minOf(processedText1.length, firstDiffIndex + 10)
                val end2 = minOf(processedText2.length, firstDiffIndex + 10)
                
                result.append("텍스트 1: ...${processedText1.substring(start, end1)}...\n")
                result.append("텍스트 2: ...${processedText2.substring(start, end2)}...\n")
            } else if (processedText1.length != processedText2.length) {
                result.append("길이가 다릅니다. ${minLength + 1}번째 문자부터 차이가 발생합니다.\n")
            }
        }

        _comparisonResult.value = result.toString()
    }

    private fun calculateSimilarity(text1: String, text2: String): Int {
        val maxLength = maxOf(text1.length, text2.length)
        if (maxLength == 0) return 100

        val sameCount = text1.zip(text2).count { (left, right) -> left == right }
        return ((sameCount.toDouble() / maxLength) * 100).toInt()
    }
}
