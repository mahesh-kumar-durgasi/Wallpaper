package com.autowallpaperme.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkManagerHelper {
    
    private const val WORK_NAME = "auto_wallpaper_work"
    
    /**
     * Schedule periodic wallpaper changes
     */
    fun scheduleWallpaperChange(context: Context, intervalMinutes: Int) {
        // For testing, no battery constraints
        val constraints = Constraints.Builder().build()
        
        // Calculate flex interval (must be less than repeat interval)
        val flexMinutes = if (intervalMinutes <= 15) {
            // For short intervals, use minimum flex
            intervalMinutes / 2
        } else {
            5
        }
        
        val workRequest = if (flexMinutes > 0 && intervalMinutes >= 15) {
            PeriodicWorkRequestBuilder<WallpaperWorker>(
                intervalMinutes.toLong(),
                TimeUnit.MINUTES,
                flexMinutes.toLong(),
                TimeUnit.MINUTES
            )
        } else {
            // For very short intervals, don't use flex
            PeriodicWorkRequestBuilder<WallpaperWorker>(
                intervalMinutes.toLong(),
                TimeUnit.MINUTES
            )
        }
            .setConstraints(constraints)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            workRequest
        )
    }
    
    /**
     * Cancel wallpaper change work
     */
    fun cancelWallpaperChange(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
    
    /**
     * Check if work is scheduled
     */
    fun isWorkScheduled(context: Context): Boolean {
        val workInfos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(WORK_NAME)
            .get()
        return workInfos.any { !it.state.isFinished }
    }
}
