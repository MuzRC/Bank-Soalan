package com.muz.banksoalan.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.muz.banksoalan.data.QuestionImageRepository

@Composable
fun QuestionImageView(
    imageKey: String?,
    imageRepository: QuestionImageRepository,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    refreshToken: Int = 0
) {
    if (imageKey.isNullOrBlank()) return

    val effectiveToken = refreshToken + imageRepository.currentRevision()
    val imageBitmap = remember(imageKey, effectiveToken) {
        imageRepository.loadBitmapForKey(imageKey)?.asImageBitmap()
    }

    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        val vectorResId = remember(imageKey) {
            QuestionVectorArt.resolve(imageKey)
        }
        if (vectorResId != null) {
            Image(
                painter = painterResource(id = vectorResId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
    }
}
