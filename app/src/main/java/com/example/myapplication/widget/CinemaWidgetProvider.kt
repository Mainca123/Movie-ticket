package com.example.myapplication.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.util.Log
import android.widget.RemoteViews
import com.example.myapplication.R
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.SessionManager
import com.example.myapplication.ui.main.HomeActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class CinemaWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                for (appWidgetId in appWidgetIds) {
                    updateWidgetContent(context, appWidgetManager, appWidgetId, advanceIndex = false)
                }
            } catch (e: Exception) {
                Log.e("CinemaWidget", "Failed to update widget: ${e.message}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_NEXT_MOVIE || action == ACTION_REFRESH) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(context, CinemaWidgetProvider::class.java)
                    )
                    val advance = (action == ACTION_NEXT_MOVIE)
                    for (id in ids) {
                        updateWidgetContent(context, manager, id, advanceIndex = advance)
                    }
                } catch (e: Exception) {
                    Log.e("CinemaWidget", "Widget action error ($action): ${e.message}", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private suspend fun updateWidgetContent(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        advanceIndex: Boolean
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_cinema)

        val db = AppDatabase.getDatabase(context)
        val movies = db.movieDao().getAllMovies().map { it.toModel() }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Wire Refresh & Next action buttons
        views.setOnClickPendingIntent(
            R.id.btnWidgetRefresh,
            createBroadcastPendingIntent(context, ACTION_REFRESH, 1001)
        )
        views.setOnClickPendingIntent(
            R.id.btnWidgetNext,
            createBroadcastPendingIntent(context, ACTION_NEXT_MOVIE, 1002)
        )

        if (movies.isEmpty()) {
            views.setTextViewText(R.id.tvWidgetMovieTitle, "Chưa có phim đang chiếu")
            views.setTextViewText(R.id.tvWidgetMovieMeta, "Mở ứng dụng để khám phá")
            views.setTextViewText(R.id.tvWidgetShowtime, "HAUI Cinemas")
            views.setTextViewText(R.id.tvWidgetTicketStatus, "Chạm để mở app")

            val openAppIntent = createOpenAppPendingIntent(context, null, appWidgetId)
            views.setOnClickPendingIntent(R.id.widgetRoot, openAppIntent)
            views.setOnClickPendingIntent(R.id.btnWidgetBook, openAppIntent)
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val currentIndex = prefs.getInt(KEY_MOVIE_INDEX, 0)
        val nextIndex = if (advanceIndex) {
            (currentIndex + 1) % movies.size
        } else {
            currentIndex % movies.size
        }
        prefs.edit().putInt(KEY_MOVIE_INDEX, nextIndex).apply()

        val movie = movies[nextIndex]
        val showtimes = db.showtimeDao().getShowtimesByMovieId(movie.id).map { it.toModel() }
        val nextShowtime = showtimes.firstOrNull()

        val metaText = buildList {
            if (movie.genre.isNotBlank()) add(movie.genre)
            if (movie.duration > 0) add("${movie.duration} phút")
        }.joinToString(" • ")

        val currencyFormat = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        val showtimeText = if (nextShowtime != null) {
            val shortTime = nextShowtime.time.take(5).ifEmpty { nextShowtime.date }
            val priceStr = currencyFormat.format(nextShowtime.price.toLong())
            "Suất chiếu: $shortTime • ${priceStr}đ"
        } else {
            "Sắp có suất chiếu mới"
        }

        val session = SessionManager(context)
        val statusText = if (session.isLoggedIn && session.userId.isNotEmpty()) {
            val ticketCount = db.bookingDao().countTicketsByAccountId(session.userId)
            "Vé của bạn: $ticketCount • ${nextIndex + 1}/${movies.size}"
        } else {
            "Phim nổi bật ${nextIndex + 1}/${movies.size}"
        }

        views.setTextViewText(R.id.tvWidgetMovieTitle, movie.title)
        views.setTextViewText(R.id.tvWidgetMovieMeta, metaText.ifEmpty { "Đang chiếu tại rạp" })
        views.setTextViewText(R.id.tvWidgetShowtime, showtimeText)
        views.setTextViewText(R.id.tvWidgetTicketStatus, statusText)

        // Load rounded poster bitmap
        val posterBitmap = loadRoundedPosterBitmap(context, movie.image)
        if (posterBitmap != null) {
            views.setImageViewBitmap(R.id.ivWidgetPoster, posterBitmap)
        } else {
            views.setImageViewResource(R.id.ivWidgetPoster, R.drawable.ic_cinema_logo)
        }

        // Tap body or "Đặt vé" opens movie detail directly
        val openMovieIntent = createOpenAppPendingIntent(context, movie.id, appWidgetId + 2000)
        views.setOnClickPendingIntent(R.id.layoutWidgetMovieBody, openMovieIntent)
        views.setOnClickPendingIntent(R.id.btnWidgetBook, openMovieIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun createBroadcastPendingIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, CinemaWidgetProvider::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createOpenAppPendingIntent(
        context: Context,
        movieId: String?,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!movieId.isNullOrBlank()) {
                putExtra(HomeActivity.EXTRA_OPEN_MOVIE_ID, movieId)
            }
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun loadRoundedPosterBitmap(context: Context, rawImage: String): Bitmap? {
        return try {
            val cleanName = rawImage.replace("drawable:", "")
                .replace(".jpg", "")
                .replace(".png", "")
                .trim()
                .lowercase()
            val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)

            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            val sourceBitmap: Bitmap? = when {
                resId != 0 -> BitmapFactory.decodeResource(context.resources, resId, options)
                rawImage.isNotBlank() && File(rawImage).exists() ->
                    BitmapFactory.decodeFile(rawImage, options)
                else -> null
            }

            sourceBitmap?.let { bitmap ->
                val targetW = 180
                val targetH = 256
                val scaled = centerCropBitmap(bitmap, targetW, targetH)
                val rounded = roundCorners(scaled, 24f)
                if (scaled !== bitmap) scaled.recycle()
                bitmap.recycle()
                rounded
            }
        } catch (e: Exception) {
            Log.e("CinemaWidget", "Error loading poster: ${e.message}")
            null
        }
    }

    private fun centerCropBitmap(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()
        val cropW: Int
        val cropH: Int
        if (srcRatio > dstRatio) {
            cropH = src.height
            cropW = (src.height * dstRatio).toInt()
        } else {
            cropW = src.width
            cropH = (src.width / dstRatio).toInt()
        }
        val x = ((src.width - cropW) / 2).coerceAtLeast(0)
        val y = ((src.height - cropH) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(src, x, y, cropW.coerceAtMost(src.width), cropH.coerceAtMost(src.height))
        val scaled = Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
        if (cropped !== src && cropped !== scaled) cropped.recycle()
        return scaled
    }

    private fun roundCorners(bitmap: Bitmap, radiusPx: Float): Bitmap {
        val output = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, bitmap.width, bitmap.height)
        val rectF = RectF(rect)
        canvas.drawRoundRect(rectF, radiusPx, radiusPx, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmap, rect, rect, paint)
        return output
    }

    companion object {
        private const val PREFS_NAME = "CinemaWidgetPrefs"
        private const val KEY_MOVIE_INDEX = "current_movie_index"
        private const val ACTION_NEXT_MOVIE = "com.example.myapplication.widget.ACTION_NEXT_MOVIE"
        private const val ACTION_REFRESH = "com.example.myapplication.widget.ACTION_REFRESH"

        fun refreshAllWidgets(context: Context) {
            val intent = Intent(context, CinemaWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            context.sendBroadcast(intent)
        }
    }
}
