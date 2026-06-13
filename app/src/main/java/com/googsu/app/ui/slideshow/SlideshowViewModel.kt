package com.googsu.app.ui.slideshow

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.*
import java.net.URL
import java.net.HttpURLConnection
import org.json.JSONObject

class SlideshowViewModel : ViewModel() {

    private val _myIpAddress = MutableLiveData<String>().apply {
        value = "IP 주소를 확인 중..."
    }
    val myIpAddress: LiveData<String> = _myIpAddress

    private val _ipInfoResult = MutableLiveData<String>().apply {
        value = "IP 주소를 입력하고 'IP 정보 확인' 버튼을 클릭하세요."
    }
    val ipInfoResult: LiveData<String> = _ipInfoResult

    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    init {
        getMyPublicIP()
    }

    private fun getMyPublicIP() {
        coroutineScope.launch {
            try {
                val ip = withContext(Dispatchers.IO) {
                    try {
                        val url = URL("https://api.ipify.org")
                        val connection = url.openConnection() as HttpURLConnection
                        connection.requestMethod = "GET"
                        connection.connectTimeout = 5000
                        connection.readTimeout = 5000
                        
                        val response = connection.inputStream.bufferedReader().use { it.readText() }
                        connection.disconnect()
                        response
                    } catch (e: Exception) {
                        "확인 실패"
                    }
                }
                _myIpAddress.value = ip
            } catch (e: Exception) {
                _myIpAddress.value = "확인 실패: ${e.message}"
            }
        }
    }

    fun checkIpInfo(ipAddress: String) {
        val targetIp = ipAddress.ifBlank { _myIpAddress.value.orEmpty() }

        if (targetIp.isBlank() || targetIp == "확인 실패") {
            _ipInfoResult.value = "IP 주소를 입력해주세요."
            return
        }

        if (!isValidIpAddress(targetIp)) {
            _ipInfoResult.value = "올바른 IP 주소 형식을 입력해주세요. (예: 8.8.8.8)"
            return
        }

        _ipInfoResult.value = "IP 정보를 조회 중..."
        
        coroutineScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    try {
                        val url = URL("https://ipwho.is/$targetIp")
                        val connection = url.openConnection() as HttpURLConnection
                        connection.requestMethod = "GET"
                        connection.connectTimeout = 10000
                        connection.readTimeout = 10000
                        
                        val response = connection.inputStream.bufferedReader().use { it.readText() }
                        connection.disconnect()
                        
                        parseIpInfo(response)
                    } catch (e: Exception) {
                        "IP 정보 조회에 실패했습니다: ${e.message}"
                    }
                }
                _ipInfoResult.value = result
            } catch (e: Exception) {
                _ipInfoResult.value = "오류가 발생했습니다: ${e.message}"
            }
        }
    }

    private fun parseIpInfo(jsonResponse: String): String {
        return try {
            val json = JSONObject(jsonResponse)
            
            if (json.optBoolean("success", false)) {
                val connection = json.optJSONObject("connection")
                val security = json.optJSONObject("security")
                val result = StringBuilder()
                result.append("🌍 IP 정보 조회 결과\n\n")
                result.append("📍 IP 주소: ${json.optString("ip", "N/A")}\n")
                result.append("🌎 국가: ${json.optString("country", "N/A")} (${json.optString("countryCode", "N/A")})\n")
                result.append("🏙️ 지역: ${json.optString("region", "N/A")}\n")
                result.append("🏘️ 도시: ${json.optString("city", "N/A")}\n")
                result.append("📮 우편번호: ${json.optString("postal", "N/A")}\n")
                result.append("🌐 시간대: ${json.optString("timezone", "N/A")}\n")
                result.append("📡 ISP: ${connection?.optString("isp", "N/A") ?: "N/A"}\n")
                result.append("🏢 조직: ${connection?.optString("org", "N/A") ?: "N/A"}\n")
                result.append("🔄 AS: ${connection?.optString("asn", "N/A") ?: "N/A"}\n")
                result.append("🛡️ 프록시: ${if (security?.optBoolean("proxy", false) == true) "예" else "아니오"}\n")
                result.append("☁️ VPN: ${if (security?.optBoolean("vpn", false) == true) "예" else "아니오"}\n")
                result.append("🧭 타입: ${json.optString("type", "N/A")}\n")
                result.append("📍 좌표: ${json.optDouble("lat", 0.0)}, ${json.optDouble("lon", 0.0)}\n")
                
                result.toString()
            } else {
                "IP 정보 조회에 실패했습니다: ${json.optString("message", "알 수 없는 오류")}"
            }
        } catch (e: Exception) {
            "응답 파싱에 실패했습니다: ${e.message}"
        }
    }

    private fun isValidIpAddress(ip: String): Boolean {
        val ipPattern = Regex("^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$")
        return ipPattern.matches(ip)
    }

    override fun onCleared() {
        super.onCleared()
        coroutineScope.cancel()
    }
}
