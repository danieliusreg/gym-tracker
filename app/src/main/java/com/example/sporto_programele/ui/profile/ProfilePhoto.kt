package com.example.sporto_programele.ui.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.example.sporto_programele.R
import java.io.File

/** Same file name as the original app, so an existing profile photo is kept. */
private const val PHOTO_FILE = "profilio_nuotrauka.jpg"

class ProfilePhotoState(
    val photo: ImageBitmap?,
    val takePhoto: () -> Unit,
    val deletePhoto: () -> Unit
)

/**
 * Profile photo stored in internal storage. Uses the system camera app through
 * TakePicturePreview, which needs no camera permission and returns a small bitmap.
 */
@Composable
fun rememberProfilePhoto(): ProfilePhotoState {
    val context = LocalContext.current
    val inPreview = LocalInspectionMode.current
    val saveError = stringResource(R.string.photo_save_error)
    val cameraError = stringResource(R.string.camera_unavailable)
    val deleteError = stringResource(R.string.photo_delete_error)

    val file = remember(context) { File(context.filesDir, PHOTO_FILE) }
    var version by remember { mutableIntStateOf(0) }
    val photo = remember(file, version, inPreview) { if (inPreview) null else readPhoto(file) }

    val launcher = if (inPreview) null else rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val saved = try {
                context.openFileOutput(PHOTO_FILE, Context.MODE_PRIVATE).use {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
                }
            } catch (_: Exception) {
                false
            }
            if (saved) version++ else Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
        }
    }

    return ProfilePhotoState(
        photo = photo,
        takePhoto = {
            try {
                launcher?.launch(null)
            } catch (_: Exception) {
                Toast.makeText(context, cameraError, Toast.LENGTH_LONG).show()
            }
        },
        deletePhoto = {
            if (file.delete()) version++ else Toast.makeText(context, deleteError, Toast.LENGTH_LONG).show()
        }
    )
}

private fun readPhoto(file: File): ImageBitmap? {
    if (!file.exists()) return null
    return try {
        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun Avatar(photo: ImageBitmap?, size: Dp, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.size(size)
    ) {
        if (photo != null) {
            Image(
                bitmap = photo,
                contentDescription = stringResource(R.string.profile_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(R.drawable.ic_person),
                    contentDescription = stringResource(R.string.profile_photo),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
        }
    }
}

