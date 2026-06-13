package com.googsu.app.ui.qrscan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.*
import org.jsoup.Jsoup

class QRScanViewModel : ViewModel() {

    private val _scannedUrl = MutableLiveData<String>().apply {
        value = ""
    }
    val scannedUrl: LiveData<String> = _scannedUrl

    private val _analysisResult = MutableLiveData<String>().apply {
        value = "QR코드를 스캔하고 URL을 분석해보세요."
    }
    val analysisResult: LiveData<String> = _analysisResult

    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    fun setScannedUrl(url: String) {
        _scannedUrl.value = url
    }

    fun analyzeUrl(url: String) {
        if (url.isBlank()) {
            _analysisResult.value = "URL이 비어있습니다."
            return
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            _analysisResult.value = "올바른 URL 형식이 아닙니다."
            return
        }

        _analysisResult.value = "URL 메타데이터를 분석 중..."
        
        coroutineScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    try {
                        val doc = Jsoup.connect(url)
                            .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                            .timeout(10000)
                            .get()
                        
                        val result = StringBuilder()
                        result.append("🌐 URL 메타데이터 분석 결과\n\n")
                        result.append("📍 URL: $url\n\n")
                        result.append("🔐 보안 연결: ${if (url.startsWith("https://")) "HTTPS" else "HTTP"}\n\n")
                        
                        // 제목
                        val title = doc.title()
                        if (title.isNotBlank()) {
                            result.append("📝 제목: $title\n\n")
                        }
                        
                        // 메타 태그들
                        val metaTags = doc.select("meta")
                        
                        // 설명
                        val description = metaTags.select("[name=description], [property=og:description]").firstOrNull()?.attr("content")
                        if (!description.isNullOrBlank()) {
                            result.append("📄 설명: $description\n\n")
                        }
                        
                        // 키워드
                        val keywords = metaTags.select("[name=keywords]").firstOrNull()?.attr("content")
                        if (!keywords.isNullOrBlank()) {
                            result.append("🏷️ 키워드: $keywords\n\n")
                        }
                        
                        // Open Graph 태그들
                        val ogTitle = metaTags.select("[property=og:title]").firstOrNull()?.attr("content")
                        if (!ogTitle.isNullOrBlank()) {
                            result.append("📱 OG 제목: $ogTitle\n\n")
                        }
                        
                        val ogImage = metaTags.select("[property=og:image]").firstOrNull()?.attr("content")
                        if (!ogImage.isNullOrBlank()) {
                            result.append("🖼️ OG 이미지: $ogImage\n\n")
                        }
                        
                        val ogType = metaTags.select("[property=og:type]").firstOrNull()?.attr("content")
                        if (!ogType.isNullOrBlank()) {
                            result.append("📋 OG 타입: $ogType\n\n")
                        }
                        
                        // Twitter Card 태그들
                        val twitterCard = metaTags.select("[name=twitter:card]").firstOrNull()?.attr("content")
                        if (!twitterCard.isNullOrBlank()) {
                            result.append("🐦 Twitter Card: $twitterCard\n\n")
                        }
                        
                        val twitterTitle = metaTags.select("[name=twitter:title]").firstOrNull()?.attr("content")
                        if (!twitterTitle.isNullOrBlank()) {
                            result.append("🐦 Twitter 제목: $twitterTitle\n\n")
                        }
                        
                        // 인코딩
                        val charset = metaTags.select("[charset]").firstOrNull()?.attr("charset")
                        if (!charset.isNullOrBlank()) {
                            result.append("🔤 인코딩: $charset\n\n")
                        }
                        
                        // 뷰포트
                        val viewport = metaTags.select("[name=viewport]").firstOrNull()?.attr("content")
                        if (!viewport.isNullOrBlank()) {
                            result.append("📱 뷰포트: $viewport\n\n")
                        }
                        
                        // 로봇
                        val robots = metaTags.select("[name=robots]").firstOrNull()?.attr("content")
                        if (!robots.isNullOrBlank()) {
                            result.append("🤖 로봇: $robots\n\n")
                        }
                        
                        // 추가 정보
                        val h1Tags = doc.select("h1")
                        if (h1Tags.isNotEmpty()) {
                            result.append("📌 H1 태그들:\n")
                            h1Tags.take(3).forEach { h1 ->
                                result.append("  • ${h1.text()}\n")
                            }
                            result.append("\n")
                        }
                        
                        // 링크 수
                        val links = doc.select("a[href]")
                        result.append("🔗 링크 수: ${links.size}개\n\n")
                        
                        // 이미지 수
                        val images = doc.select("img")
                        result.append("🖼️ 이미지 수: ${images.size}개\n\n")
                        
                        result.toString()
                        
                    } catch (e: Exception) {
                        "URL 분석에 실패했습니다. 주소가 유효한지, 외부 접속이 가능한지 확인해주세요.\n\n상세: ${e.message}"
                    }
                }
                _analysisResult.value = result
            } catch (e: Exception) {
                _analysisResult.value = "오류가 발생했습니다: ${e.message}"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        coroutineScope.cancel()
    }
} 
