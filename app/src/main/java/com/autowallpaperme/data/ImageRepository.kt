package com.autowallpaperme.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

class ImageRepository(private val context: Context) {
    
    private val supportedMimeTypes = setOf(
        "image/jpeg",
        "image/png",
        "image/webp"
    )
    
    private fun isImageFile(fileName: String): Boolean {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return extension in setOf("jpg", "jpeg", "png", "webp")
    }
    
    /**
     * Get all image URIs from the selected folder using SAF
     */
    fun getImagesFromFolder(folderUri: String): List<Uri> {
        val images = mutableListOf<Uri>()
        
        try {
            val treeUri = Uri.parse(folderUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            
            context.contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME
                ),
                null,
                null,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME + " ASC"
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val mimeColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val nameColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                
                while (cursor.moveToNext()) {
                    val documentId = cursor.getString(idColumn)
                    val mimeType = cursor.getString(mimeColumn)
                    val fileName = cursor.getString(nameColumn)
                    
                    // Filter by both MIME type and file extension
                    if (mimeType in supportedMimeTypes && isImageFile(fileName)) {
                        val documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
                        images.add(documentUri)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return images
    }
    
    /**
     * Get a specific image by index (with wrapping)
     */
    fun getImageAtIndex(folderUri: String, index: Int): Uri? {
        val images = getImagesFromFolder(folderUri)
        if (images.isEmpty()) return null
        
        val wrappedIndex = index % images.size
        return images[wrappedIndex]
    }
    
    /**
     * Count images in folder
     */
    fun getImageCount(folderUri: String): Int {
        return getImagesFromFolder(folderUri).size
    }
}
