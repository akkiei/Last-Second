package com.akkiei.lastsecond

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class BrandTest {
    @Test fun renderStoreArtAndReadSharedPng() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val art = PosterArt(context)
        val folder = File(context.cacheDir, "store").apply { mkdirs() }
        fun export(name: String, image: Bitmap, w: Int, h: Int) {
            assertEquals(w, image.width)
            assertEquals(h, image.height)
            File(folder, "$name.png").outputStream().use {
                assertTrue(image.compress(Bitmap.CompressFormat.PNG,100,it))
            }
            image.recycle()
        }
        export("icon", art.icon(), 512,512)
        val feature = art.feature()
        assertFalse(feature.hasAlpha())
        export("feature", feature, 1024,500)
        val intent = shareIntent(context, CardScore(20812, 910, 6000, 10, 4, true))
        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("image/png", intent.type)
        assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, intent.flags)
        val uri = intent.clipData!!.getItemAt(0).uri
        assertEquals(context.packageName + ".scores", uri.authority)
        context.contentResolver.openInputStream(uri)!!.use {
            export("sample", BitmapFactory.decodeStream(it),1080,1350)
        }
    }
}
