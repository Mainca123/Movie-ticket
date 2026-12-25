package com.example.myapplication.data.repository

import android.util.Log
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.remote.GeminiApiService

class ChatRepository(
    private val movieRepository: MovieRepository,
    private val geminiApiService: GeminiApiService
) {

    suspend fun askAiAssistant(userQuery: String): Pair<String, List<Movie>> {
        if (!geminiApiService.isApiKeyValid()) {
            Log.e("GeminiAPI", "API Key is missing or invalid. Check local.properties.")
            return "Lỗi cấu hình API Key. Vui lòng kiểm tra lại file local.properties." to emptyList()
        }

        val movieCatalog = movieRepository.getAllMovies()
        val catalogContext = movieCatalog.joinToString("\n") {
            "- ${it.title} (${it.genre}): ${it.description.take(100)}..."
        }

        val promptText = """
            Bạn là trợ lý ảo thân thiện của rạp phim HAUI Cinemas. 
            Đây là danh sách phim đang chiếu tại rạp:
            $catalogContext
            
            Nhiệm vụ:
            1. Trả lời câu hỏi của khách hàng một cách tự nhiên, ngắn gọn và hữu ích.
            2. Nếu khách hỏi về phim, hãy nhiệt tình giới thiệu các phim phù hợp.
            3. Khi giới thiệu phim từ danh sách, hãy luôn viết tên phim chính xác như trong danh sách và để trong dấu ngoặc kép hoặc in đậm (ví dụ: "Avengers: Endgame").
            4. KHÔNG trả lời các vấn đề ngoài lề rạp phim.
            5. Luôn giữ thái độ lịch sự, chuyên nghiệp.
            
            Câu hỏi của khách hàng: "$userQuery"
        """.trimIndent()

        return try {
            val responseText = geminiApiService.generateContent(promptText)
            val suggestedMovies = movieCatalog.filter { movie ->
                responseText.contains(movie.title, ignoreCase = true) ||
                    userQuery.contains(movie.title, ignoreCase = true)
            }
            responseText to suggestedMovies
        } catch (e: Exception) {
            Log.e("GeminiAPI", "Error calling AI REST API: ${e.message}", e)
            "Rất tiếc, hệ thống AI đang bận. Bạn vui lòng thử lại sau nhé!" to emptyList()
        }
    }
}
