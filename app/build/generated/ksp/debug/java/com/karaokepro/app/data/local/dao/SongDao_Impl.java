package com.karaokepro.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteQuery;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.karaokepro.app.data.local.entity.CategoryEntity;
import com.karaokepro.app.data.local.entity.SongEntity;
import com.karaokepro.app.data.local.model.SongWithCategories;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SongDao_Impl implements SongDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SongEntity> __insertionAdapterOfSongEntity;

  private final EntityDeletionOrUpdateAdapter<SongEntity> __deletionAdapterOfSongEntity;

  private final EntityDeletionOrUpdateAdapter<SongEntity> __updateAdapterOfSongEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSongById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllSongs;

  private final SharedSQLiteStatement __preparedStmtOfIncrementPlayCount;

  public SongDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSongEntity = new EntityInsertionAdapter<SongEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `songs` (`id`,`song_number`,`title`,`artist`,`album`,`duration_ms`,`file_uri`,`file_path`,`file_name`,`file_size`,`file_extension`,`media_type`,`mime_type`,`video_width`,`video_height`,`year`,`raw_genre`,`lyrics_uri`,`content_fingerprint`,`normalized_title`,`normalized_artist`,`normalized_search`,`added_at`,`play_count`,`last_played_at`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SongEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSongNumber());
        statement.bindString(3, entity.getTitle());
        statement.bindString(4, entity.getArtist());
        statement.bindString(5, entity.getAlbum());
        statement.bindLong(6, entity.getDurationMs());
        statement.bindString(7, entity.getFileUri());
        statement.bindString(8, entity.getFilePath());
        statement.bindString(9, entity.getFileName());
        statement.bindLong(10, entity.getFileSize());
        statement.bindString(11, entity.getFileExtension());
        statement.bindString(12, entity.getMediaType());
        statement.bindString(13, entity.getMimeType());
        statement.bindLong(14, entity.getVideoWidth());
        statement.bindLong(15, entity.getVideoHeight());
        if (entity.getYear() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getYear());
        }
        statement.bindString(17, entity.getRawGenre());
        if (entity.getLyricsUri() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getLyricsUri());
        }
        statement.bindString(19, entity.getContentFingerprint());
        statement.bindString(20, entity.getNormalizedTitle());
        statement.bindString(21, entity.getNormalizedArtist());
        statement.bindString(22, entity.getNormalizedSearch());
        statement.bindLong(23, entity.getAddedAt());
        statement.bindLong(24, entity.getPlayCount());
        if (entity.getLastPlayedAt() == null) {
          statement.bindNull(25);
        } else {
          statement.bindLong(25, entity.getLastPlayedAt());
        }
      }
    };
    this.__deletionAdapterOfSongEntity = new EntityDeletionOrUpdateAdapter<SongEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `songs` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SongEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfSongEntity = new EntityDeletionOrUpdateAdapter<SongEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `songs` SET `id` = ?,`song_number` = ?,`title` = ?,`artist` = ?,`album` = ?,`duration_ms` = ?,`file_uri` = ?,`file_path` = ?,`file_name` = ?,`file_size` = ?,`file_extension` = ?,`media_type` = ?,`mime_type` = ?,`video_width` = ?,`video_height` = ?,`year` = ?,`raw_genre` = ?,`lyrics_uri` = ?,`content_fingerprint` = ?,`normalized_title` = ?,`normalized_artist` = ?,`normalized_search` = ?,`added_at` = ?,`play_count` = ?,`last_played_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SongEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSongNumber());
        statement.bindString(3, entity.getTitle());
        statement.bindString(4, entity.getArtist());
        statement.bindString(5, entity.getAlbum());
        statement.bindLong(6, entity.getDurationMs());
        statement.bindString(7, entity.getFileUri());
        statement.bindString(8, entity.getFilePath());
        statement.bindString(9, entity.getFileName());
        statement.bindLong(10, entity.getFileSize());
        statement.bindString(11, entity.getFileExtension());
        statement.bindString(12, entity.getMediaType());
        statement.bindString(13, entity.getMimeType());
        statement.bindLong(14, entity.getVideoWidth());
        statement.bindLong(15, entity.getVideoHeight());
        if (entity.getYear() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getYear());
        }
        statement.bindString(17, entity.getRawGenre());
        if (entity.getLyricsUri() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getLyricsUri());
        }
        statement.bindString(19, entity.getContentFingerprint());
        statement.bindString(20, entity.getNormalizedTitle());
        statement.bindString(21, entity.getNormalizedArtist());
        statement.bindString(22, entity.getNormalizedSearch());
        statement.bindLong(23, entity.getAddedAt());
        statement.bindLong(24, entity.getPlayCount());
        if (entity.getLastPlayedAt() == null) {
          statement.bindNull(25);
        } else {
          statement.bindLong(25, entity.getLastPlayedAt());
        }
        statement.bindLong(26, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteSongById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM songs WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllSongs = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM songs";
        return _query;
      }
    };
    this.__preparedStmtOfIncrementPlayCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE songs SET play_count = play_count + 1, last_played_at = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertSong(final SongEntity song, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSongEntity.insertAndReturnId(song);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSongs(final List<SongEntity> songs,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfSongEntity.insertAndReturnIdsList(songs);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSong(final SongEntity song, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSongEntity.handle(song);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSong(final SongEntity song, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSongEntity.handle(song);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSongById(final long songId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSongById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, songId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteSongById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllSongs(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllSongs.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllSongs.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementPlayCount(final long songId, final long playedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementPlayCount.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, playedAt);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, songId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfIncrementPlayCount.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getSongsPaged(final int limit, final int offset,
      final Continuation<? super List<SongWithCategories>> $completion) {
    final String _sql = "SELECT * FROM songs ORDER BY song_number ASC LIMIT ? OFFSET ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    _argIndex = 2;
    _statement.bindLong(_argIndex, offset);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<SongWithCategories>>() {
      @Override
      @NonNull
      public List<SongWithCategories> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final List<SongWithCategories> _result = new ArrayList<SongWithCategories>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SongWithCategories _item;
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _item = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllSongsWithCategories(
      final Continuation<? super List<SongWithCategories>> $completion) {
    final String _sql = "SELECT * FROM songs ORDER BY song_number ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<SongWithCategories>>() {
      @Override
      @NonNull
      public List<SongWithCategories> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final List<SongWithCategories> _result = new ArrayList<SongWithCategories>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SongWithCategories _item;
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _item = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllSongEntities(final Continuation<? super List<SongEntity>> $completion) {
    final String _sql = "SELECT * FROM songs ORDER BY song_number ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SongEntity>>() {
      @Override
      @NonNull
      public List<SongEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
          final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
          final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
          final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
          final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
          final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
          final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
          final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
          final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
          final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
          final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
          final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
          final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
          final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
          final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
          final List<SongEntity> _result = new ArrayList<SongEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SongEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpSongNumber;
            _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final String _tmpAlbum;
            _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpFileUri;
            _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final long _tmpFileSize;
            _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
            final String _tmpFileExtension;
            _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final int _tmpVideoWidth;
            _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
            final int _tmpVideoHeight;
            _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
            final Integer _tmpYear;
            if (_cursor.isNull(_cursorIndexOfYear)) {
              _tmpYear = null;
            } else {
              _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            }
            final String _tmpRawGenre;
            _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
            final String _tmpLyricsUri;
            if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
              _tmpLyricsUri = null;
            } else {
              _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
            }
            final String _tmpContentFingerprint;
            _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
            final String _tmpNormalizedTitle;
            _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
            final String _tmpNormalizedArtist;
            _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
            final String _tmpNormalizedSearch;
            _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            final int _tmpPlayCount;
            _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
            final Long _tmpLastPlayedAt;
            if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
              _tmpLastPlayedAt = null;
            } else {
              _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
            }
            _item = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SongWithCategories>> observeSongs(final int limit) {
    final String _sql = "SELECT * FROM songs ORDER BY song_number ASC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"song_categories", "categories",
        "songs"}, new Callable<List<SongWithCategories>>() {
      @Override
      @NonNull
      public List<SongWithCategories> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final List<SongWithCategories> _result = new ArrayList<SongWithCategories>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SongWithCategories _item;
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _item = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> observeSongCount() {
    final String _sql = "SELECT COUNT(*) FROM songs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"songs"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getSongCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM songs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getMaxSongNumber(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT MAX(song_number) FROM songs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getSongById(final long songId,
      final Continuation<? super SongWithCategories> $completion) {
    final String _sql = "SELECT * FROM songs WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, songId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<SongWithCategories>() {
      @Override
      @Nullable
      public SongWithCategories call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final SongWithCategories _result;
            if (_cursor.moveToFirst()) {
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _result = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getSongByNumber(final int songNumber,
      final Continuation<? super SongWithCategories> $completion) {
    final String _sql = "SELECT * FROM songs WHERE song_number = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, songNumber);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<SongWithCategories>() {
      @Override
      @Nullable
      public SongWithCategories call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final SongWithCategories _result;
            if (_cursor.moveToFirst()) {
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _result = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<SongWithCategories> observeSongByNumber(final int songNumber) {
    final String _sql = "SELECT * FROM songs WHERE song_number = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, songNumber);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"song_categories", "categories",
        "songs"}, new Callable<SongWithCategories>() {
      @Override
      @Nullable
      public SongWithCategories call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final SongWithCategories _result;
            if (_cursor.moveToFirst()) {
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _result = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllFileUris(final Continuation<? super List<String>> $completion) {
    final String _sql = "SELECT file_uri FROM songs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<String>>() {
      @Override
      @NonNull
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            _item = _cursor.getString(0);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllContentFingerprints(final Continuation<? super List<String>> $completion) {
    final String _sql = "SELECT content_fingerprint FROM songs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<String>>() {
      @Override
      @NonNull
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            _item = _cursor.getString(0);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object existsByUri(final String uri, final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT EXISTS(SELECT 1 FROM songs WHERE file_uri = ?)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, uri);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp != 0;
          } else {
            _result = false;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object existsByFingerprint(final String fingerprint,
      final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT EXISTS(SELECT 1 FROM songs WHERE content_fingerprint = ?)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, fingerprint);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp != 0;
          } else {
            _result = false;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getSongsByCategory(final long categoryId,
      final Continuation<? super List<SongWithCategories>> $completion) {
    final String _sql = "\n"
            + "        SELECT s.* FROM songs s\n"
            + "        INNER JOIN song_categories sc ON sc.song_id = s.id\n"
            + "        WHERE sc.category_id = ?\n"
            + "        ORDER BY s.song_number ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, categoryId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<SongWithCategories>>() {
      @Override
      @NonNull
      public List<SongWithCategories> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final List<SongWithCategories> _result = new ArrayList<SongWithCategories>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SongWithCategories _item;
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _item = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getUnidentifiedSongs(
      final Continuation<? super List<SongWithCategories>> $completion) {
    final String _sql = "\n"
            + "        SELECT s.* FROM songs s\n"
            + "        INNER JOIN song_categories sc ON sc.song_id = s.id\n"
            + "        INNER JOIN categories c ON c.id = sc.category_id\n"
            + "        WHERE c.is_unidentified = 1\n"
            + "        ORDER BY s.song_number ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<SongWithCategories>>() {
      @Override
      @NonNull
      public List<SongWithCategories> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndexOrThrow(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndexOrThrow(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndexOrThrow(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndexOrThrow(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndexOrThrow(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndexOrThrow(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final List<SongWithCategories> _result = new ArrayList<SongWithCategories>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SongWithCategories _item;
              final SongEntity _tmpSong;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final int _tmpSongNumber;
              _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpArtist;
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              final String _tmpAlbum;
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              final long _tmpDurationMs;
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              final String _tmpFileUri;
              _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              final String _tmpFilePath;
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final String _tmpFileExtension;
              _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              final String _tmpMediaType;
              _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              final String _tmpMimeType;
              _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              final int _tmpVideoWidth;
              _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              final int _tmpVideoHeight;
              _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              final Integer _tmpYear;
              if (_cursor.isNull(_cursorIndexOfYear)) {
                _tmpYear = null;
              } else {
                _tmpYear = _cursor.getInt(_cursorIndexOfYear);
              }
              final String _tmpRawGenre;
              _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              final String _tmpLyricsUri;
              if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                _tmpLyricsUri = null;
              } else {
                _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
              }
              final String _tmpContentFingerprint;
              _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              final String _tmpNormalizedTitle;
              _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              final String _tmpNormalizedArtist;
              _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              final String _tmpNormalizedSearch;
              _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              final int _tmpPlayCount;
              _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              final Long _tmpLastPlayedAt;
              if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                _tmpLastPlayedAt = null;
              } else {
                _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _item = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SongWithCategories>> searchSongsRawFlow(final SupportSQLiteQuery query) {
    return CoroutinesRoom.createFlow(__db, true, new String[] {"song_categories", "categories",
        "songs"}, new Callable<List<SongWithCategories>>() {
      @Override
      @NonNull
      public List<SongWithCategories> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, query, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndex(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndex(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndex(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndex(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndex(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndex(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndex(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndex(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndex(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndex(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndex(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndex(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndex(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndex(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndex(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndex(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndex(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndex(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndex(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndex(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndex(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndex(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndex(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndex(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndex(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final List<SongWithCategories> _result = new ArrayList<SongWithCategories>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SongWithCategories _item;
              final SongEntity _tmpSong;
              final long _tmpId;
              if (_cursorIndexOfId == -1) {
                _tmpId = 0;
              } else {
                _tmpId = _cursor.getLong(_cursorIndexOfId);
              }
              final int _tmpSongNumber;
              if (_cursorIndexOfSongNumber == -1) {
                _tmpSongNumber = 0;
              } else {
                _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              }
              final String _tmpTitle;
              if (_cursorIndexOfTitle == -1) {
                _tmpTitle = null;
              } else {
                _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              }
              final String _tmpArtist;
              if (_cursorIndexOfArtist == -1) {
                _tmpArtist = null;
              } else {
                _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              }
              final String _tmpAlbum;
              if (_cursorIndexOfAlbum == -1) {
                _tmpAlbum = null;
              } else {
                _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              }
              final long _tmpDurationMs;
              if (_cursorIndexOfDurationMs == -1) {
                _tmpDurationMs = 0;
              } else {
                _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              }
              final String _tmpFileUri;
              if (_cursorIndexOfFileUri == -1) {
                _tmpFileUri = null;
              } else {
                _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              }
              final String _tmpFilePath;
              if (_cursorIndexOfFilePath == -1) {
                _tmpFilePath = null;
              } else {
                _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              }
              final String _tmpFileName;
              if (_cursorIndexOfFileName == -1) {
                _tmpFileName = null;
              } else {
                _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              }
              final long _tmpFileSize;
              if (_cursorIndexOfFileSize == -1) {
                _tmpFileSize = 0;
              } else {
                _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              }
              final String _tmpFileExtension;
              if (_cursorIndexOfFileExtension == -1) {
                _tmpFileExtension = null;
              } else {
                _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              }
              final String _tmpMediaType;
              if (_cursorIndexOfMediaType == -1) {
                _tmpMediaType = null;
              } else {
                _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              }
              final String _tmpMimeType;
              if (_cursorIndexOfMimeType == -1) {
                _tmpMimeType = null;
              } else {
                _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              }
              final int _tmpVideoWidth;
              if (_cursorIndexOfVideoWidth == -1) {
                _tmpVideoWidth = 0;
              } else {
                _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              }
              final int _tmpVideoHeight;
              if (_cursorIndexOfVideoHeight == -1) {
                _tmpVideoHeight = 0;
              } else {
                _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              }
              final Integer _tmpYear;
              if (_cursorIndexOfYear == -1) {
                _tmpYear = null;
              } else {
                if (_cursor.isNull(_cursorIndexOfYear)) {
                  _tmpYear = null;
                } else {
                  _tmpYear = _cursor.getInt(_cursorIndexOfYear);
                }
              }
              final String _tmpRawGenre;
              if (_cursorIndexOfRawGenre == -1) {
                _tmpRawGenre = null;
              } else {
                _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              }
              final String _tmpLyricsUri;
              if (_cursorIndexOfLyricsUri == -1) {
                _tmpLyricsUri = null;
              } else {
                if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                  _tmpLyricsUri = null;
                } else {
                  _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
                }
              }
              final String _tmpContentFingerprint;
              if (_cursorIndexOfContentFingerprint == -1) {
                _tmpContentFingerprint = null;
              } else {
                _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              }
              final String _tmpNormalizedTitle;
              if (_cursorIndexOfNormalizedTitle == -1) {
                _tmpNormalizedTitle = null;
              } else {
                _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              }
              final String _tmpNormalizedArtist;
              if (_cursorIndexOfNormalizedArtist == -1) {
                _tmpNormalizedArtist = null;
              } else {
                _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              }
              final String _tmpNormalizedSearch;
              if (_cursorIndexOfNormalizedSearch == -1) {
                _tmpNormalizedSearch = null;
              } else {
                _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              }
              final long _tmpAddedAt;
              if (_cursorIndexOfAddedAt == -1) {
                _tmpAddedAt = 0;
              } else {
                _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              }
              final int _tmpPlayCount;
              if (_cursorIndexOfPlayCount == -1) {
                _tmpPlayCount = 0;
              } else {
                _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              }
              final Long _tmpLastPlayedAt;
              if (_cursorIndexOfLastPlayedAt == -1) {
                _tmpLastPlayedAt = null;
              } else {
                if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                  _tmpLastPlayedAt = null;
                } else {
                  _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
                }
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _item = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }
    });
  }

  @Override
  public Object searchSongsRaw(final SupportSQLiteQuery query,
      final Continuation<? super List<SongWithCategories>> $completion) {
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<SongWithCategories>>() {
      @Override
      @NonNull
      public List<SongWithCategories> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, query, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndex(_cursor, "id");
            final int _cursorIndexOfSongNumber = CursorUtil.getColumnIndex(_cursor, "song_number");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndex(_cursor, "title");
            final int _cursorIndexOfArtist = CursorUtil.getColumnIndex(_cursor, "artist");
            final int _cursorIndexOfAlbum = CursorUtil.getColumnIndex(_cursor, "album");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndex(_cursor, "duration_ms");
            final int _cursorIndexOfFileUri = CursorUtil.getColumnIndex(_cursor, "file_uri");
            final int _cursorIndexOfFilePath = CursorUtil.getColumnIndex(_cursor, "file_path");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndex(_cursor, "file_name");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndex(_cursor, "file_size");
            final int _cursorIndexOfFileExtension = CursorUtil.getColumnIndex(_cursor, "file_extension");
            final int _cursorIndexOfMediaType = CursorUtil.getColumnIndex(_cursor, "media_type");
            final int _cursorIndexOfMimeType = CursorUtil.getColumnIndex(_cursor, "mime_type");
            final int _cursorIndexOfVideoWidth = CursorUtil.getColumnIndex(_cursor, "video_width");
            final int _cursorIndexOfVideoHeight = CursorUtil.getColumnIndex(_cursor, "video_height");
            final int _cursorIndexOfYear = CursorUtil.getColumnIndex(_cursor, "year");
            final int _cursorIndexOfRawGenre = CursorUtil.getColumnIndex(_cursor, "raw_genre");
            final int _cursorIndexOfLyricsUri = CursorUtil.getColumnIndex(_cursor, "lyrics_uri");
            final int _cursorIndexOfContentFingerprint = CursorUtil.getColumnIndex(_cursor, "content_fingerprint");
            final int _cursorIndexOfNormalizedTitle = CursorUtil.getColumnIndex(_cursor, "normalized_title");
            final int _cursorIndexOfNormalizedArtist = CursorUtil.getColumnIndex(_cursor, "normalized_artist");
            final int _cursorIndexOfNormalizedSearch = CursorUtil.getColumnIndex(_cursor, "normalized_search");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndex(_cursor, "added_at");
            final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndex(_cursor, "play_count");
            final int _cursorIndexOfLastPlayedAt = CursorUtil.getColumnIndex(_cursor, "last_played_at");
            final LongSparseArray<ArrayList<CategoryEntity>> _collectionCategories = new LongSparseArray<ArrayList<CategoryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionCategories.containsKey(_tmpKey)) {
                _collectionCategories.put(_tmpKey, new ArrayList<CategoryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(_collectionCategories);
            final List<SongWithCategories> _result = new ArrayList<SongWithCategories>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SongWithCategories _item;
              final SongEntity _tmpSong;
              final long _tmpId;
              if (_cursorIndexOfId == -1) {
                _tmpId = 0;
              } else {
                _tmpId = _cursor.getLong(_cursorIndexOfId);
              }
              final int _tmpSongNumber;
              if (_cursorIndexOfSongNumber == -1) {
                _tmpSongNumber = 0;
              } else {
                _tmpSongNumber = _cursor.getInt(_cursorIndexOfSongNumber);
              }
              final String _tmpTitle;
              if (_cursorIndexOfTitle == -1) {
                _tmpTitle = null;
              } else {
                _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              }
              final String _tmpArtist;
              if (_cursorIndexOfArtist == -1) {
                _tmpArtist = null;
              } else {
                _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
              }
              final String _tmpAlbum;
              if (_cursorIndexOfAlbum == -1) {
                _tmpAlbum = null;
              } else {
                _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
              }
              final long _tmpDurationMs;
              if (_cursorIndexOfDurationMs == -1) {
                _tmpDurationMs = 0;
              } else {
                _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              }
              final String _tmpFileUri;
              if (_cursorIndexOfFileUri == -1) {
                _tmpFileUri = null;
              } else {
                _tmpFileUri = _cursor.getString(_cursorIndexOfFileUri);
              }
              final String _tmpFilePath;
              if (_cursorIndexOfFilePath == -1) {
                _tmpFilePath = null;
              } else {
                _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
              }
              final String _tmpFileName;
              if (_cursorIndexOfFileName == -1) {
                _tmpFileName = null;
              } else {
                _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              }
              final long _tmpFileSize;
              if (_cursorIndexOfFileSize == -1) {
                _tmpFileSize = 0;
              } else {
                _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              }
              final String _tmpFileExtension;
              if (_cursorIndexOfFileExtension == -1) {
                _tmpFileExtension = null;
              } else {
                _tmpFileExtension = _cursor.getString(_cursorIndexOfFileExtension);
              }
              final String _tmpMediaType;
              if (_cursorIndexOfMediaType == -1) {
                _tmpMediaType = null;
              } else {
                _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
              }
              final String _tmpMimeType;
              if (_cursorIndexOfMimeType == -1) {
                _tmpMimeType = null;
              } else {
                _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
              }
              final int _tmpVideoWidth;
              if (_cursorIndexOfVideoWidth == -1) {
                _tmpVideoWidth = 0;
              } else {
                _tmpVideoWidth = _cursor.getInt(_cursorIndexOfVideoWidth);
              }
              final int _tmpVideoHeight;
              if (_cursorIndexOfVideoHeight == -1) {
                _tmpVideoHeight = 0;
              } else {
                _tmpVideoHeight = _cursor.getInt(_cursorIndexOfVideoHeight);
              }
              final Integer _tmpYear;
              if (_cursorIndexOfYear == -1) {
                _tmpYear = null;
              } else {
                if (_cursor.isNull(_cursorIndexOfYear)) {
                  _tmpYear = null;
                } else {
                  _tmpYear = _cursor.getInt(_cursorIndexOfYear);
                }
              }
              final String _tmpRawGenre;
              if (_cursorIndexOfRawGenre == -1) {
                _tmpRawGenre = null;
              } else {
                _tmpRawGenre = _cursor.getString(_cursorIndexOfRawGenre);
              }
              final String _tmpLyricsUri;
              if (_cursorIndexOfLyricsUri == -1) {
                _tmpLyricsUri = null;
              } else {
                if (_cursor.isNull(_cursorIndexOfLyricsUri)) {
                  _tmpLyricsUri = null;
                } else {
                  _tmpLyricsUri = _cursor.getString(_cursorIndexOfLyricsUri);
                }
              }
              final String _tmpContentFingerprint;
              if (_cursorIndexOfContentFingerprint == -1) {
                _tmpContentFingerprint = null;
              } else {
                _tmpContentFingerprint = _cursor.getString(_cursorIndexOfContentFingerprint);
              }
              final String _tmpNormalizedTitle;
              if (_cursorIndexOfNormalizedTitle == -1) {
                _tmpNormalizedTitle = null;
              } else {
                _tmpNormalizedTitle = _cursor.getString(_cursorIndexOfNormalizedTitle);
              }
              final String _tmpNormalizedArtist;
              if (_cursorIndexOfNormalizedArtist == -1) {
                _tmpNormalizedArtist = null;
              } else {
                _tmpNormalizedArtist = _cursor.getString(_cursorIndexOfNormalizedArtist);
              }
              final String _tmpNormalizedSearch;
              if (_cursorIndexOfNormalizedSearch == -1) {
                _tmpNormalizedSearch = null;
              } else {
                _tmpNormalizedSearch = _cursor.getString(_cursorIndexOfNormalizedSearch);
              }
              final long _tmpAddedAt;
              if (_cursorIndexOfAddedAt == -1) {
                _tmpAddedAt = 0;
              } else {
                _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              }
              final int _tmpPlayCount;
              if (_cursorIndexOfPlayCount == -1) {
                _tmpPlayCount = 0;
              } else {
                _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
              }
              final Long _tmpLastPlayedAt;
              if (_cursorIndexOfLastPlayedAt == -1) {
                _tmpLastPlayedAt = null;
              } else {
                if (_cursor.isNull(_cursorIndexOfLastPlayedAt)) {
                  _tmpLastPlayedAt = null;
                } else {
                  _tmpLastPlayedAt = _cursor.getLong(_cursorIndexOfLastPlayedAt);
                }
              }
              _tmpSong = new SongEntity(_tmpId,_tmpSongNumber,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpDurationMs,_tmpFileUri,_tmpFilePath,_tmpFileName,_tmpFileSize,_tmpFileExtension,_tmpMediaType,_tmpMimeType,_tmpVideoWidth,_tmpVideoHeight,_tmpYear,_tmpRawGenre,_tmpLyricsUri,_tmpContentFingerprint,_tmpNormalizedTitle,_tmpNormalizedArtist,_tmpNormalizedSearch,_tmpAddedAt,_tmpPlayCount,_tmpLastPlayedAt);
              final ArrayList<CategoryEntity> _tmpCategoriesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_1);
              _item = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(
      @NonNull final LongSparseArray<ArrayList<CategoryEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipcategoriesAscomKaraokeproAppDataLocalEntityCategoryEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `categories`.`id` AS `id`,`categories`.`name` AS `name`,`categories`.`normalized_name` AS `normalized_name`,`categories`.`color_hex` AS `color_hex`,`categories`.`is_system` AS `is_system`,`categories`.`is_unidentified` AS `is_unidentified`,`categories`.`sort_order` AS `sort_order`,_junction.`song_id` FROM `song_categories` AS _junction INNER JOIN `categories` ON (_junction.`category_id` = `categories`.`id`) WHERE _junction.`song_id` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      // _junction.song_id;
      final int _itemKeyIndex = 7;
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfName = 1;
      final int _cursorIndexOfNormalizedName = 2;
      final int _cursorIndexOfColorHex = 3;
      final int _cursorIndexOfIsSystem = 4;
      final int _cursorIndexOfIsUnidentified = 5;
      final int _cursorIndexOfSortOrder = 6;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<CategoryEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final CategoryEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final String _tmpName;
          _tmpName = _cursor.getString(_cursorIndexOfName);
          final String _tmpNormalizedName;
          _tmpNormalizedName = _cursor.getString(_cursorIndexOfNormalizedName);
          final String _tmpColorHex;
          _tmpColorHex = _cursor.getString(_cursorIndexOfColorHex);
          final boolean _tmpIsSystem;
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfIsSystem);
          _tmpIsSystem = _tmp != 0;
          final boolean _tmpIsUnidentified;
          final int _tmp_1;
          _tmp_1 = _cursor.getInt(_cursorIndexOfIsUnidentified);
          _tmpIsUnidentified = _tmp_1 != 0;
          final int _tmpSortOrder;
          _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
          _item_1 = new CategoryEntity(_tmpId,_tmpName,_tmpNormalizedName,_tmpColorHex,_tmpIsSystem,_tmpIsUnidentified,_tmpSortOrder);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
