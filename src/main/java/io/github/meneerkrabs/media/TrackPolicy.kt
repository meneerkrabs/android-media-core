package io.github.meneerkrabs.media

/** Pure track-policy helpers shared by the Media3 player and JVM contract tests. */
object TrackPolicy {
  private const val WEBVTT = "text/vtt"
  private const val TTML = "application/ttml+xml"
  private const val SUBRIP = "application/x-subrip"
  private const val SSA = "text/x-ssa"

  /** A parsed `<type>:<groupIndex>:<trackIndex>` selection id. */
  data class TrackRef(val groupIndex: Int, val trackIndex: Int)

  /**
   * Parse a video/audio/subtitle track-selection id. [expectedPrefix] is "video", "audio" or
   * "text". Returns null for a blank id, a malformed id, a wrong-type prefix, or
   * negative indices — the caller then ignores the request (a blank TEXT id is
   * handled separately by [isDisableTextSelection] as an explicit "subtitles off").
   */
  fun parseTrackRef(id: String?, expectedPrefix: String): TrackRef? {
    val raw = id?.trim().orEmpty()
    if (raw.isEmpty()) return null
    val parts = raw.split(":")
    if (parts.size != 3) return null
    if (parts[0] != expectedPrefix) return null
    val groupIndex = parts[1].toIntOrNull() ?: return null
    val trackIndex = parts[2].toIntOrNull() ?: return null
    if (groupIndex < 0 || trackIndex < 0) return null
    return TrackRef(groupIndex, trackIndex)
  }

  /** A blank / absent id on the TEXT channel means "turn subtitles off". */
  fun isDisableTextSelection(id: String?): Boolean = id.isNullOrBlank()

  fun subtitleMime(format: String?, url: String?): String {
    val normalized = format.orEmpty().trim().lowercase()
    when {
      normalized == WEBVTT || normalized in setOf("vtt", "webvtt") -> return WEBVTT
      normalized == TTML || normalized in setOf("ttml", "ttmlv2", "dfxp", "xml") -> return TTML
      normalized == SUBRIP || normalized in setOf("srt", "subrip") -> return SUBRIP
      normalized == SSA || normalized in setOf("ass", "ssa") -> return SSA
    }

    val path = url.orEmpty().substringBefore('?').substringBefore('#').lowercase()
    return when {
      path.endsWith(".ttml") || path.endsWith(".dfxp") || path.endsWith(".xml") -> TTML
      path.endsWith(".srt") -> SUBRIP
      path.endsWith(".ass") || path.endsWith(".ssa") -> SSA
      else -> WEBVTT
    }
  }

  fun shouldRetryWithoutSubtitles(
    hasSideLoadedSubtitles: Boolean,
    alreadyRetried: Boolean,
    failureFingerprint: List<String>,
  ): Boolean {
    if (!hasSideLoadedSubtitles || alreadyRetried) return false
    val failure = failureFingerprint.joinToString(" ").lowercase()
    return failure.contains("subtitleparser") ||
      failure.contains("expected webvtt") ||
      (failure.contains("subtitle") && failure.contains("malformed"))
  }
}
