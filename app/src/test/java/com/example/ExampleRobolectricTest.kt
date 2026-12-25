package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AudioMediaUri
import com.example.data.MusicRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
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

  @Test
  fun `song display mode is persisted`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    MusicRepository.saveSongDisplayMode(context, "grid")

    assertEquals("grid", MusicRepository.loadSongDisplayMode(context))

    MusicRepository.saveSongDisplayMode(context, "standard")
  }

  @Test
  fun `audio URI must reference an external MediaStore audio item`() {
    val validUri = "content://media/external/audio/media/42"
    assertEquals(validUri, AudioMediaUri.parse(validUri).toString())

    assertThrows(IllegalArgumentException::class.java) {
      AudioMediaUri.parse("file:///storage/emulated/0/Music/track.mp3")
    }
    assertThrows(IllegalArgumentException::class.java) {
      AudioMediaUri.parse("content://media/external/audio/media/not-a-number")
    }
  }
}
