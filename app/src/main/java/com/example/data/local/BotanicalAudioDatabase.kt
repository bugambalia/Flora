package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    TrackEntity::class,
    PlaylistEntity::class,
    PlaylistTrackCrossRef::class,
    BotanicalProgressEntity::class,
  ],
  version = 5,
  exportSchema = false,
)
abstract class BotanicalAudioDatabase : RoomDatabase() {
  abstract fun audioDao(): BotanicalAudioDao

  companion object {
    @Volatile
    private var INSTANCE: BotanicalAudioDatabase? = null

    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tracks ADD COLUMN sourceFolder TEXT NOT NULL DEFAULT 'Herbario'")
        db.execSQL("ALTER TABLE tracks ADD COLUMN sourcePath TEXT NOT NULL DEFAULT 'herbarium://bundled'")
      }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tracks ADD COLUMN lyrics TEXT")
      }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tracks ADD COLUMN displayName TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE tracks ADD COLUMN fileSizeBytes INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE tracks ADD COLUMN relativePath TEXT NOT NULL DEFAULT ''")

        db.execSQL(
          """
          UPDATE tracks
          SET isFavorite = COALESCE((SELECT MAX(t2.isFavorite) FROM tracks t2 WHERE t2.uri = tracks.uri), isFavorite),
              playCount = COALESCE((SELECT SUM(t2.playCount) FROM tracks t2 WHERE t2.uri = tracks.uri), playCount),
              lyrics = COALESCE(NULLIF(lyrics, ''), (SELECT t2.lyrics FROM tracks t2 WHERE t2.uri = tracks.uri AND t2.lyrics IS NOT NULL AND t2.lyrics != '' LIMIT 1)),
              coverPath = COALESCE(NULLIF(coverPath, ''), (SELECT t2.coverPath FROM tracks t2 WHERE t2.uri = tracks.uri AND t2.coverPath IS NOT NULL AND t2.coverPath != '' LIMIT 1))
          WHERE id IN (SELECT MIN(id) FROM tracks GROUP BY uri HAVING COUNT(*) > 1)
          """.trimIndent()
        )
        db.execSQL(
          """
          INSERT OR IGNORE INTO playlist_track_cross_ref (playlistId, trackId, position)
          SELECT p.playlistId, keep.keepId, p.position
          FROM playlist_track_cross_ref p
          JOIN tracks dup ON dup.id = p.trackId
          JOIN (SELECT uri, MIN(id) AS keepId FROM tracks GROUP BY uri HAVING COUNT(*) > 1) keep
            ON keep.uri = dup.uri
          WHERE dup.id != keep.keepId
          """.trimIndent()
        )
        db.execSQL(
          """
          DELETE FROM tracks
          WHERE id NOT IN (SELECT MIN(id) FROM tracks GROUP BY uri)
          """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_tracks_uri ON tracks(uri)")
      }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tracks ADD COLUMN filePath TEXT NOT NULL DEFAULT ''")
        db.execSQL(
          """
          UPDATE tracks
          SET filePath = CASE
            WHEN TRIM(REPLACE(relativePath, '\', '/'), '/') != '' THEN TRIM(LOWER(REPLACE(relativePath, '\', '/')), '/')
            ELSE uri
          END
          """.trimIndent()
        )
        db.execSQL(
          """
          UPDATE tracks
          SET isFavorite = COALESCE((SELECT MAX(t2.isFavorite) FROM tracks t2 WHERE t2.filePath = tracks.filePath), isFavorite),
              playCount = COALESCE((SELECT SUM(t2.playCount) FROM tracks t2 WHERE t2.filePath = tracks.filePath), playCount),
              lyrics = COALESCE(NULLIF(lyrics, ''), (SELECT t2.lyrics FROM tracks t2 WHERE t2.filePath = tracks.filePath AND t2.lyrics IS NOT NULL AND t2.lyrics != '' LIMIT 1)),
              coverPath = COALESCE(NULLIF(coverPath, ''), (SELECT t2.coverPath FROM tracks t2 WHERE t2.filePath = tracks.filePath AND t2.coverPath IS NOT NULL AND t2.coverPath != '' LIMIT 1))
          WHERE id IN (SELECT MIN(id) FROM tracks GROUP BY filePath HAVING COUNT(*) > 1)
          """.trimIndent()
        )
        db.execSQL(
          """
          INSERT OR IGNORE INTO playlist_track_cross_ref (playlistId, trackId, position)
          SELECT p.playlistId, keep.keepId, p.position
          FROM playlist_track_cross_ref p
          JOIN tracks dup ON dup.id = p.trackId
          JOIN (SELECT filePath, MIN(id) AS keepId FROM tracks GROUP BY filePath HAVING COUNT(*) > 1) keep
            ON keep.filePath = dup.filePath
          WHERE dup.id != keep.keepId
          """.trimIndent()
        )
        db.execSQL(
          """
          DELETE FROM tracks
          WHERE id NOT IN (SELECT MIN(id) FROM tracks GROUP BY filePath)
          """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_tracks_filePath ON tracks(filePath)")
      }
    }

    fun getInstance(context: Context): BotanicalAudioDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          BotanicalAudioDatabase::class.java,
          "herbarium_audio.db"
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
