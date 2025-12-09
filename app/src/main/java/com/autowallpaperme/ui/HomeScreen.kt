package com.autowallpaperme.ui

import android.app.WallpaperManager
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.autowallpaperme.R
import com.autowallpaperme.data.AppPreferences
import com.autowallpaperme.data.ImageRepository
import com.autowallpaperme.utils.UriUtils
import com.autowallpaperme.worker.WorkManagerHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }
    val imageRepository = remember { ImageRepository(context) }
    
    val isEnabled by preferences.isEnabled.collectAsState(initial = false)
    val intervalMinutes by preferences.intervalMinutes.collectAsState(initial = 30)
    val folderUri by preferences.folderUri.collectAsState(initial = null)
    val currentIndex by preferences.currentIndex.collectAsState(initial = 0)
    
    var imageCount by remember { mutableStateOf(0) }
    var showIntervalDialog by remember { mutableStateOf(false) }
    
    // Update image count when folder changes
    LaunchedEffect(folderUri) {
        folderUri?.let {
            withContext(Dispatchers.IO) {
                imageCount = imageRepository.getImageCount(it)
            }
        }
    }
    
    // Folder picker launcher
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            UriUtils.takePersistableUriPermission(context, it)
            scope.launch {
                preferences.setFolderUri(it.toString())
                preferences.setCurrentIndex(0)
            }
        }
    }
    
    // Handle enable/disable toggle
    fun toggleAutoWallpaper(enabled: Boolean) {
        scope.launch {
            if (enabled && folderUri != null) {
                preferences.setEnabled(true)
                WorkManagerHelper.scheduleWallpaperChange(context, intervalMinutes)
                Toast.makeText(context, "Auto wallpaper enabled", Toast.LENGTH_SHORT).show()
            } else if (!enabled) {
                preferences.setEnabled(false)
                WorkManagerHelper.cancelWallpaperChange(context)
                Toast.makeText(context, "Auto wallpaper disabled", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, context.getString(R.string.select_folder_first), Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    // Change wallpaper now
    fun changeWallpaperNow() {
        scope.launch {
            folderUri?.let { uri ->
                withContext(Dispatchers.IO) {
                    try {
                        val imageUri = imageRepository.getImageAtIndex(uri, currentIndex)
                        if (imageUri != null) {
                            context.contentResolver.openInputStream(imageUri)?.use { inputStream ->
                                val bitmap = BitmapFactory.decodeStream(inputStream)
                                if (bitmap != null) {
                                    val wallpaperManager = WallpaperManager.getInstance(context)
                                    // Set wallpaper with proper scaling
                                    wallpaperManager.setBitmap(
                                        bitmap,
                                        null,
                                        true,
                                        WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                                    )
                                    bitmap.recycle()
                                    preferences.incrementIndex()
                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(context, R.string.wallpaper_changed, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, R.string.no_images_found, Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, R.string.error_changing_wallpaper, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } ?: run {
                Toast.makeText(context, R.string.select_folder_first, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AutoWallpaperMe") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Auto Wallpaper Toggle Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isEnabled) 
                        MaterialTheme.colorScheme.primaryContainer 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto Wallpaper",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isEnabled) "Active" else "Inactive",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { toggleAutoWallpaper(it) }
                    )
                }
            }
            
            // Folder Selection Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Image Folder",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    
                    if (folderUri != null) {
                        Text(
                            text = context.getString(R.string.images_found, imageCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (imageCount > 0) {
                            Text(
                                text = context.getString(R.string.current_wallpaper, currentIndex + 1, imageCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = "No folder selected",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Button(
                        onClick = { folderPickerLauncher.launch(null) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Select Folder")
                    }
                }
            }
            
            // Interval Selection Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Change Interval",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    
                    Text(
                        text = "Every $intervalMinutes minutes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Button(
                        onClick = { showIntervalDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Change Interval")
                    }
                }
            }
            
            // Manual Change Button
            Button(
                onClick = { changeWallpaperNow() },
                modifier = Modifier.fillMaxWidth(),
                enabled = folderUri != null && imageCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.Wallpaper, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Change Wallpaper Now")
            }
            
            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Privacy & Battery",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "• Works offline\n• No internet required\n• Battery optimized\n• No data collection",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
    
    // Interval Selection Dialog
    if (showIntervalDialog) {
        AlertDialog(
            onDismissRequest = { showIntervalDialog = false },
            title = { Text("Select Interval") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Added 1 minute for testing purposes
                    listOf(1, 15, 30, 45, 60).forEach { minutes ->
                        TextButton(
                            onClick = {
                                scope.launch {
                                    preferences.setInterval(minutes)
                                    if (isEnabled) {
                                        WorkManagerHelper.scheduleWallpaperChange(context, minutes)
                                    }
                                    showIntervalDialog = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (minutes == 1) "$minutes minute (Testing)" else "$minutes minutes",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIntervalDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
