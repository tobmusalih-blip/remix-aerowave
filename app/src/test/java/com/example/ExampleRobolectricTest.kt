package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MusicRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `last played song id is persisted and can be cleared`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    MusicRepository.saveLastPlayedSongId(context, "device-song-42")

    assertEquals("device-song-42", MusicRepository.loadLastPlayedSongId(context))

    MusicRepository.saveLastPlayedSongId(context, null)
    assertNull(MusicRepository.loadLastPlayedSongId(context))
  }
}
