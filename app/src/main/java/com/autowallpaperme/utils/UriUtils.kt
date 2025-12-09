package com.autowallpaperme.utils

import android.content.Context
import android.content.Intent
import android.net.Uri

object UriUtils {
    
    /**
     * Persist URI permissions so we can access the folder later
     */
    fun takePersistableUriPermission(context: Context, uri: Uri) {
        val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        try {
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
    
    /**
     * Release URI permissions
     */
    fun releasePersistableUriPermission(context: Context, uri: Uri) {
        val releaseFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        try {
            context.contentResolver.releasePersistableUriPermission(uri, releaseFlags)
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
    
    /**
     * Check if we have persisted permissions for a URI
     */
    fun hasPersistedPermission(context: Context, uri: Uri): Boolean {
        val persistedUris = context.contentResolver.persistedUriPermissions
        return persistedUris.any { it.uri == uri && it.isReadPermission }
    }
}
