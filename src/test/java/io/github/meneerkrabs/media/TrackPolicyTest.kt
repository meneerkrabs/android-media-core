package io.github.meneerkrabs.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackPolicyTest {
  @Test
  fun subtitleMimeUsesDescriptorFormatBeforeUrlGuessing() {
    assertEquals("text/vtt", TrackPolicy.subtitleMime("webvtt", "https://example.invalid/subtitle"))
    assertEquals("application/ttml+xml", TrackPolicy.subtitleMime("ttml", "https://example.invalid/subtitle.vtt"))
    assertEquals("application/ttml+xml", TrackPolicy.subtitleMime("xml", "https://example.invalid/subtitle"))
    assertEquals("application/x-subrip", TrackPolicy.subtitleMime("srt", "https://example.invalid/subtitle"))
    assertEquals("text/x-ssa", TrackPolicy.subtitleMime("ass", "https://example.invalid/subtitle"))
  }

  @Test
  fun subtitleMimeFallsBackToUrlExtensionAndThenWebVtt() {
    assertEquals("application/ttml+xml", TrackPolicy.subtitleMime("", "https://example.invalid/subtitle.dfxp?lang=en"))
    assertEquals("application/x-subrip", TrackPolicy.subtitleMime("unknown", "https://example.invalid/subtitle.srt"))
    assertEquals("text/vtt", TrackPolicy.subtitleMime("", "https://example.invalid/subtitle"))
  }

  @Test
  fun malformedSubtitleRetriesOnceWithoutSideLoadedText() {
    val fingerprint = listOf("SubtitleParser failed", "Expected WEBVTT. Got <?xml version=\"1.0\"?>")

    assertTrue(TrackPolicy.shouldRetryWithoutSubtitles(
      hasSideLoadedSubtitles = true,
      alreadyRetried = false,
      failureFingerprint = fingerprint,
    ))
    assertFalse(TrackPolicy.shouldRetryWithoutSubtitles(
      hasSideLoadedSubtitles = true,
      alreadyRetried = true,
      failureFingerprint = fingerprint,
    ))
    assertFalse(TrackPolicy.shouldRetryWithoutSubtitles(
      hasSideLoadedSubtitles = false,
      alreadyRetried = false,
      failureFingerprint = fingerprint,
    ))
    assertFalse(TrackPolicy.shouldRetryWithoutSubtitles(
      hasSideLoadedSubtitles = true,
      alreadyRetried = false,
      failureFingerprint = listOf("DASH manifest is malformed"),
    ))
  }

  @Test
  fun parseTrackRefAcceptsWellFormedTypedIds() {
    assertEquals(TrackPolicy.TrackRef(0, 2), TrackPolicy.parseTrackRef("audio:0:2", "audio"))
    assertEquals(TrackPolicy.TrackRef(3, 0), TrackPolicy.parseTrackRef(" text:3:0 ", "text"))
  }

  @Test
  fun parseTrackRefRejectsWrongTypeBlankAndMalformedIds() {
    // Wrong type prefix — an audio id must not resolve on the text channel.
    assertNull(TrackPolicy.parseTrackRef("audio:0:1", "text"))
    assertNull(TrackPolicy.parseTrackRef("text:0:1", "audio"))
    // Blank / null → caller ignores (text also treats blank as "off").
    assertNull(TrackPolicy.parseTrackRef("", "audio"))
    assertNull(TrackPolicy.parseTrackRef(null, "text"))
    // Malformed shapes.
    assertNull(TrackPolicy.parseTrackRef("audio:0", "audio"))
    assertNull(TrackPolicy.parseTrackRef("audio:0:1:2", "audio"))
    assertNull(TrackPolicy.parseTrackRef("audio:x:1", "audio"))
    assertNull(TrackPolicy.parseTrackRef("audio:-1:0", "audio"))
    assertNull(TrackPolicy.parseTrackRef("audio:0:-2", "audio"))
  }

  @Test
  fun isDisableTextSelectionOnlyForBlankIds() {
    assertTrue(TrackPolicy.isDisableTextSelection(null))
    assertTrue(TrackPolicy.isDisableTextSelection(""))
    assertTrue(TrackPolicy.isDisableTextSelection("   "))
    assertFalse(TrackPolicy.isDisableTextSelection("text:0:0"))
  }

  @Test
  fun videoIndicesMustFitSignedIntegers() {
    assertEquals(TrackPolicy.TrackRef(Int.MAX_VALUE, 0), TrackPolicy.parseTrackRef("video:2147483647:0", "video"))
    assertNull(TrackPolicy.parseTrackRef("video:0:2147483648", "video"))
  }

  @Test
  fun ignoresFragmentAndRecognizesSplitFailureMessages() {
    assertEquals("text/x-ssa", TrackPolicy.subtitleMime(null, "track.SSA#preview.srt"))
    assertTrue(TrackPolicy.shouldRetryWithoutSubtitles(true, false, listOf("Malformed", "SUBTITLE")))
  }
}
