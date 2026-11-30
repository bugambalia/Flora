package com.example.audio

import android.net.Uri
import com.example.data.local.TrackEntity
import java.text.Normalizer
import kotlin.math.abs

data class TrackFingerprint(
  val uri: String,
  val mediaStoreId: String?,
  val relativePath: String?,
  val displayNameLower: String,
  val fileSizeBytes: Long,
  val normTitle: String,
  val normArtist: String,
  val normAlbum: String,
  val normSourceFolder: String,
  val durationMs: Long,
  val isBundled: Boolean,
)

data class DuplicateMergePlan(
  val winner: TrackEntity,
  val loserIds: List<Long>,
)

object TrackIdentity {

  private val genericArtists = setOf("", "artista local", "artista desconocido", "<unknown>", "unknown")
  private val genericAlbums = setOf("", "sin album", "<unknown>", "unknown")

  fun isGenericArtist(normalizedArtist: String): Boolean = normalizedArtist in genericArtists

  fun isGenericOrFolderAlbum(normalizedAlbum: String, normalizedSourceFolder: String): Boolean =
    normalizedAlbum in genericAlbums ||
      (normalizedSourceFolder.isNotBlank() && normalizedAlbum == normalizedSourceFolder)

  fun extractMediaStoreId(uriString: String): String? {
    val parsed = runCatching { Uri.parse(uriString) }.getOrNull() ?: return null
    val authority = parsed.authority.orEmpty()
    val path = parsed.path.orEmpty()
    if (authority == "media" && path.contains("/audio/media/")) {
      val segment = parsed.lastPathSegment
      if (!segment.isNullOrBlank() && segment.all { it.isDigit() }) {
        return segment
      }
    }
    if (authority == "com.android.providers.media.documents") {
      val docId = Uri.decode(parsed.lastPathSegment.orEmpty())
      if (docId.startsWith("audio:")) {
        val id = docId.removePrefix("audio:")
        if (id.isNotBlank() && id.all { it.isDigit() }) {
          return id
        }
      }
    }
    return null
  }

  fun extractRelativePathFromUri(uriString: String): String? {
    val parsed = runCatching { Uri.parse(uriString) }.getOrNull() ?: return null
    if (parsed.scheme == "file") {
      return extractRelativePathFromFilePath(parsed.path.orEmpty())
    }
    if (parsed.authority == "com.android.externalstorage.documents") {
      val decoded = Uri.decode(uriString)
      val docPart = decoded.substringAfter("/document/", "")
      if (docPart.isNotBlank()) {
        return extractRelativePathFromDocumentId(docPart)
      }
    }
    return null
  }

  fun extractRelativePathFromDocumentId(documentId: String): String? {
    val decoded = Uri.decode(documentId).trim()
    if (decoded.isBlank()) return null
    val afterColon = decoded.substringAfter(':', decoded)
    val clean = afterColon.replace('\\', '/').trim('/')
    return clean.takeIf { it.isNotBlank() }?.lowercase()
  }

  fun extractRelativePathFromFilePath(filePath: String): String? {
    val normalized = filePath.replace('\\', '/').trim()
    if (normalized.isBlank()) return null
    val prefixes = listOf("/storage/emulated/0/", "/sdcard/", "/storage/self/primary/")
    for (prefix in prefixes) {
      val idx = normalized.indexOf(prefix, ignoreCase = true)
      if (idx >= 0) {
        val rel = normalized.substring(idx + prefix.length).trim('/')
        if (rel.isNotBlank()) return rel.lowercase()
      }
    }
    val storageMatch = Regex("^/storage/[^/]+/(.+)$", RegexOption.IGNORE_CASE).find(normalized)
    if (storageMatch != null) {
      return storageMatch.groupValues[1].trim('/').lowercase()
    }
    return normalized.trim('/').lowercase()
  }

  fun combineRelativePath(folderRelPath: String?, displayName: String?): String? {
    val name = displayName?.trim()?.trim('/')?.takeIf { it.isNotBlank() } ?: return null
    val folder = folderRelPath?.replace('\\', '/')?.trim('/')?.takeIf { it.isNotBlank() }
    return if (folder != null) {
      "$folder/$name".lowercase()
    } else {
      name.lowercase()
    }
  }

  fun extractDisplayNameFromUri(uriString: String): String {
    val authority = runCatching { Uri.parse(uriString).authority.orEmpty() }.getOrDefault("")
    if (authority == "media" || authority == "com.android.providers.media.documents") {
      return ""
    }
    val decoded = runCatching { Uri.decode(uriString) }.getOrDefault(uriString)
    val segment = decoded.substringAfterLast('/').substringAfterLast(':')
    return segment.trim()
  }

  fun normalizeText(value: String?): String {
    if (value.isNullOrBlank()) return ""
    val decomposed = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
    val stripped = decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    return stripped.lowercase().replace(Regex("\\s+"), " ").trim()
  }

  fun resolveCanonicalFilePath(uriString: String, relativePath: String = ""): String {
    val cleanRel = relativePath.trim()
      .takeIf { it.isNotBlank() }
      ?.let { extractRelativePathFromFilePath(it) ?: it.replace('\\', '/').trim('/').lowercase() }
      ?.takeIf { it.isNotBlank() }
    if (cleanRel != null) return cleanRel

    val fromUri = extractRelativePathFromUri(uriString)
    if (!fromUri.isNullOrBlank()) return fromUri

    val mediaId = extractMediaStoreId(uriString)
    if (!mediaId.isNullOrBlank()) return "mediastore:$mediaId"

    return uriString.trim()
  }

  fun fromTrackEntity(entity: TrackEntity): TrackFingerprint {
    val inferredDisplayName = entity.displayName.ifBlank {
      extractDisplayNameFromUri(entity.uri)
    }
    val inferredRelPath = entity.relativePath.ifBlank {
      entity.filePath
        .takeIf { it.isNotBlank() && !it.startsWith("mediastore:") && !it.contains("://") }
        ?: extractRelativePathFromUri(entity.uri).orEmpty()
    }.lowercase().takeIf { it.isNotBlank() }

    return TrackFingerprint(
      uri = entity.uri,
      mediaStoreId = extractMediaStoreId(entity.uri),
      relativePath = inferredRelPath,
      displayNameLower = inferredDisplayName.trim().lowercase(),
      fileSizeBytes = entity.fileSizeBytes,
      normTitle = normalizeText(entity.title),
      normArtist = normalizeText(entity.artist),
      normAlbum = normalizeText(entity.album),
      normSourceFolder = normalizeText(entity.sourceFolder),
      durationMs = entity.durationMs,
      isBundled = entity.isBundled,
    )
  }

  fun fromCandidate(
    candidate: ScannedAudioCandidate,
    folderName: String,
  ): TrackFingerprint {
    val rawDisplayName = candidate.fileNameWithExt.ifBlank {
      extractDisplayNameFromUri(candidate.uri).ifBlank { candidate.displayName }
    }
    val relPath = candidate.relativePath.ifBlank {
      extractRelativePathFromUri(candidate.uri).orEmpty()
    }.lowercase().takeIf { it.isNotBlank() }

    return TrackFingerprint(
      uri = candidate.uri,
      mediaStoreId = extractMediaStoreId(candidate.uri),
      relativePath = relPath,
      displayNameLower = rawDisplayName.trim().lowercase(),
      fileSizeBytes = candidate.sizeBytes,
      normTitle = normalizeText(candidate.title ?: candidate.displayName),
      normArtist = normalizeText(candidate.artist ?: "Artista Local"),
      normAlbum = normalizeText(candidate.album ?: folderName),
      normSourceFolder = normalizeText(folderName),
      durationMs = candidate.durationMs,
      isBundled = false,
    )
  }

  fun matches(a: TrackFingerprint, b: TrackFingerprint): Boolean {
    if (a.uri == b.uri) return true
    if (a.isBundled != b.isBundled) return false
    if (a.mediaStoreId != null && a.mediaStoreId == b.mediaStoreId) return true

    val durationsCompatible = a.durationMs <= 0L ||
      b.durationMs <= 0L ||
      abs(a.durationMs - b.durationMs) <= 1500L
    val sizesCompatible = a.fileSizeBytes <= 0L ||
      b.fileSizeBytes <= 0L ||
      a.fileSizeBytes == b.fileSizeBytes

    if (a.relativePath != null &&
      b.relativePath != null &&
      a.relativePath == b.relativePath &&
      durationsCompatible &&
      sizesCompatible
    ) {
      return true
    }

    if (a.fileSizeBytes > 0L &&
      a.fileSizeBytes == b.fileSizeBytes &&
      a.displayNameLower.isNotBlank() &&
      a.displayNameLower == b.displayNameLower &&
      durationsCompatible
    ) {
      return true
    }

    if (a.normTitle.isNotBlank() &&
      a.normTitle == b.normTitle &&
      a.durationMs > 0L &&
      b.durationMs > 0L &&
      abs(a.durationMs - b.durationMs) <= 1500L
    ) {
      val aRealArtist = !isGenericArtist(a.normArtist)
      val bRealArtist = !isGenericArtist(b.normArtist)
      if (aRealArtist && bRealArtist) {
        if (a.normArtist == b.normArtist) {
          val albumMatches = a.normAlbum == b.normAlbum ||
            isGenericOrFolderAlbum(a.normAlbum, a.normSourceFolder) ||
            isGenericOrFolderAlbum(b.normAlbum, b.normSourceFolder)
          if (albumMatches && sizesCompatible) return true
        }
      } else if (a.normArtist == b.normArtist) {
        val nameMatches = a.displayNameLower.isNotBlank() && a.displayNameLower == b.displayNameLower
        val albumMatches = a.normAlbum.isNotBlank() && a.normAlbum == b.normAlbum
        if ((nameMatches || albumMatches) && sizesCompatible) return true
      }
    }

    return false
  }

  /**
   * Deduplicates scanned candidates across overlapping sources (SAF trees, MediaStore, local dirs),
   * preferring candidates with richer MediaStore metadata while retaining size/path metadata.
   */
  fun deduplicateCandidates(candidates: List<ScannedAudioCandidate>): List<ScannedAudioCandidate> {
    if (candidates.size <= 1) return candidates
    val unique = ArrayList<ScannedAudioCandidate>(candidates.size)
    val fingerprints = ArrayList<TrackFingerprint>(candidates.size)

    for (candidate in candidates) {
      val fp = fromCandidate(candidate, candidate.folderName)
      val existingIdx = fingerprints.indexOfFirst { existing -> matches(existing, fp) }
      if (existingIdx < 0) {
        unique += candidate
        fingerprints += fp
      } else {
        val existing = unique[existingIdx]
        val merged = mergeCandidates(existing, candidate)
        unique[existingIdx] = merged
        fingerprints[existingIdx] = fromCandidate(merged, merged.folderName)
      }
    }
    return unique
  }

  private fun mergeCandidates(
    first: ScannedAudioCandidate,
    second: ScannedAudioCandidate,
  ): ScannedAudioCandidate {
    val preferSecond = candidatePriority(second) > candidatePriority(first)
    val primary = if (preferSecond) second else first
    val secondary = if (preferSecond) first else second
    return primary.copy(
      title = primary.title ?: secondary.title,
      artist = primary.artist ?: secondary.artist,
      album = primary.album ?: secondary.album,
      genre = primary.genre ?: secondary.genre,
      albumId = primary.albumId ?: secondary.albumId,
      durationMs = if (primary.durationMs > 0L) primary.durationMs else secondary.durationMs,
      fileNameWithExt = primary.fileNameWithExt.ifBlank { secondary.fileNameWithExt },
      sizeBytes = if (primary.sizeBytes > 0L) primary.sizeBytes else secondary.sizeBytes,
      relativePath = primary.relativePath.ifBlank { secondary.relativePath },
    )
  }

  private fun candidatePriority(candidate: ScannedAudioCandidate): Int {
    var score = 0
    if (candidate.hasCompleteMediaStoreMetadata) score += 100
    if (candidate.uri.startsWith("content://media/")) score += 40
    if (candidate.uri.startsWith("content://com.android.externalstorage.documents/")) score += 20
    if (candidate.albumId != null) score += 10
    if (!candidate.title.isNullOrBlank()) score += 5
    if (candidate.sizeBytes > 0L) score += 3
    return score
  }

  fun buildDuplicateMergePlans(tracks: List<TrackEntity>): List<DuplicateMergePlan> {
    if (tracks.size <= 1) return emptyList()
    val visited = BooleanArray(tracks.size)
    val fps = tracks.map { fromTrackEntity(it) }
    val plans = mutableListOf<DuplicateMergePlan>()

    for (i in tracks.indices) {
      if (visited[i]) continue
      visited[i] = true
      val cluster = mutableListOf(tracks[i])
      val clusterFps = mutableListOf(fps[i])

      var changed = true
      while (changed) {
        changed = false
        for (j in tracks.indices) {
          if (visited[j]) continue
          if (clusterFps.any { matches(it, fps[j]) }) {
            visited[j] = true
            cluster += tracks[j]
            clusterFps += fps[j]
            changed = true
          }
        }
      }

      if (cluster.size > 1) {
        val winnerBase = cluster.maxWithOrNull(
          compareBy<TrackEntity> { trackKeepPriority(it) }
            .thenByDescending { -it.id }
        ) ?: cluster.first()

        val mergedRelativePath = cluster.firstNotNullOfOrNull { it.relativePath.takeIf { r -> r.isNotBlank() } }
          ?: winnerBase.relativePath
        val mergedWinner = winnerBase.copy(
          playCount = cluster.sumOf { it.playCount },
          isFavorite = cluster.any { it.isFavorite },
          lyrics = cluster.firstNotNullOfOrNull { it.lyrics?.takeIf { l -> l.isNotBlank() } },
          coverPath = cluster
            .mapNotNull { it.coverPath?.takeIf { p -> p.isNotBlank() } }
            .maxByOrNull { path ->
              when {
                path.startsWith("/") -> 3
                path.startsWith("file://") -> 2
                else -> 1
              }
            },
          dateAdded = cluster.minOf { it.dateAdded },
          displayName = cluster.firstNotNullOfOrNull { it.displayName.takeIf { d -> d.isNotBlank() } }
            ?: winnerBase.displayName,
          fileSizeBytes = cluster.maxOf { it.fileSizeBytes },
          relativePath = mergedRelativePath,
          filePath = resolveCanonicalFilePath(winnerBase.uri, mergedRelativePath),
        )
        val loserIds = cluster.filter { it.id != winnerBase.id }.map { it.id }
        plans += DuplicateMergePlan(winner = mergedWinner, loserIds = loserIds)
      }
    }
    return plans
  }

  private fun trackKeepPriority(track: TrackEntity): Int {
    var score = 0
    if (track.uri.startsWith("content://media/")) score += 50
    else if (track.uri.startsWith("content://com.android.externalstorage.documents/tree/")) score += 40
    else if (track.uri.startsWith("file://")) score += 30
    if (track.fileSizeBytes > 0L) score += 10
    if (track.relativePath.isNotBlank()) score += 8
    if (!track.coverPath.isNullOrBlank()) score += 5
    if (!isGenericArtist(normalizeText(track.artist))) score += 4
    if (track.isFavorite) score += 2
    if (track.playCount > 0) score += 2
    return score
  }
}

class TrackDuplicateIndex(initialTracks: List<TrackEntity> = emptyList()) {
  private val uris = HashSet<String>(initialTracks.size * 2 + 16)
  private val mediaStoreIds = HashSet<String>(initialTracks.size + 16)
  private val byRelativePath = HashMap<String, MutableList<TrackFingerprint>>()
  private val byNameAndSize = HashMap<String, MutableList<TrackFingerprint>>()
  private val byNormTitle = HashMap<String, MutableList<TrackFingerprint>>()

  init {
    initialTracks.forEach { addFingerprint(TrackIdentity.fromTrackEntity(it)) }
  }

  fun containsCandidate(candidate: ScannedAudioCandidate, folderName: String): Boolean {
    return containsFingerprint(TrackIdentity.fromCandidate(candidate, folderName))
  }

  fun containsTrack(entity: TrackEntity): Boolean {
    return containsFingerprint(TrackIdentity.fromTrackEntity(entity))
  }

  fun addIfUnique(entity: TrackEntity): Boolean {
    val fp = TrackIdentity.fromTrackEntity(entity)
    if (containsFingerprint(fp)) return false
    addFingerprint(fp)
    return true
  }

  private fun containsFingerprint(fp: TrackFingerprint): Boolean {
    if (fp.uri in uris) return true
    if (fp.mediaStoreId != null && fp.mediaStoreId in mediaStoreIds) return true
    if (fp.relativePath != null) {
      val candidates = byRelativePath[fp.relativePath]
      if (candidates != null && candidates.any { TrackIdentity.matches(it, fp) }) return true
    }
    if (fp.fileSizeBytes > 0L && fp.displayNameLower.isNotBlank()) {
      val key = "${fp.displayNameLower}|${fp.fileSizeBytes}"
      val candidates = byNameAndSize[key]
      if (candidates != null && candidates.any { TrackIdentity.matches(it, fp) }) return true
    }
    if (fp.normTitle.isNotBlank()) {
      val candidates = byNormTitle[fp.normTitle]
      if (candidates != null && candidates.any { TrackIdentity.matches(it, fp) }) return true
    }
    return false
  }

  private fun addFingerprint(fp: TrackFingerprint) {
    uris += fp.uri
    fp.mediaStoreId?.let { mediaStoreIds += it }
    fp.relativePath?.let { byRelativePath.getOrPut(it) { mutableListOf() }.add(fp) }
    if (fp.fileSizeBytes > 0L && fp.displayNameLower.isNotBlank()) {
      byNameAndSize.getOrPut("${fp.displayNameLower}|${fp.fileSizeBytes}") { mutableListOf() }.add(fp)
    }
    if (fp.normTitle.isNotBlank()) {
      byNormTitle.getOrPut(fp.normTitle) { mutableListOf() }.add(fp)
    }
  }
}
