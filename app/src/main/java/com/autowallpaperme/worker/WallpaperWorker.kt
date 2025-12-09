package com.autowallpaperme.worker

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.autowallpaperme.data.AppPreferences
import com.autowallpaperme.data.ImageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class WallpaperWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    private val preferences = AppPreferences(context)
    private val imageRepository = ImageRepository(context)
    private val wallpaperManager = WallpaperManager.getInstance(context)
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Get current settings
            val folderUri = preferences.folderUri.first() ?: return@withContext Result.failure()
            val currentIndex = preferences.currentIndex.first()
            
            // Get image at current index
            val imageUri = imageRepository.getImageAtIndex(folderUri, currentIndex)
                ?: return@withContext Result.failure()
            
            // Set wallpaper
            val success = setWallpaper(imageUri)
            
            if (success) {
                // Increment index for next time
                preferences.incrementIndex()
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
    
    private fun setWallpaper(imageUri: Uri): Boolean {
        return try {
            applicationContext.contentResolver.openInputStream(imageUri)?.use { inputStream ->
                val bitmap = BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    // Set wallpaper with proper scaling to fit screen
                    wallpaperManager.setBitmap(
                        bitmap,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    )
                    bitmap.recycle()
                    true
                } else {
                    false
                }
            } ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
