package com.karaokepro.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.karaokepro.app.data.local.entity.CategoryEntity;
import com.karaokepro.app.data.local.entity.QueueItemEntity;
import com.karaokepro.app.data.local.entity.SongEntity;
import com.karaokepro.app.data.local.model.QueueEntryWithSong;
import com.karaokepro.app.data.local.model.SongWithCategories;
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
public final class QueueDao_Impl implements QueueDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<QueueItemEntity> __insertionAdapterOfQueueItemEntity;

  private final EntityDeletionOrUpdateAdapter<QueueItemEntity> __updateAdapterOfQueueItemEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfClearQueue;

  public QueueDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfQueueItemEntity = new EntityInsertionAdapter<QueueItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `queue_items` (`id`,`song_id`,`position`,`singer_name`,`added_at`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QueueItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSongId());
        statement.bindLong(3, entity.getPosition());
        statement.bindString(4, entity.getSingerName());
        statement.bindLong(5, entity.getAddedAt());
      }
    };
    this.__updateAdapterOfQueueItemEntity = new EntityDeletionOrUpdateAdapter<QueueItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `queue_items` SET `id` = ?,`song_id` = ?,`position` = ?,`singer_name` = ?,`added_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QueueItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSongId());
        statement.bindLong(3, entity.getPosition());
        statement.bindString(4, entity.getSingerName());
        statement.bindLong(5, entity.getAddedAt());
        statement.bindLong(6, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM queue_items WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearQueue = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM queue_items";
        return _query;
      }
    };
  }

  @Override
  public Object insertQueueItem(final QueueItemEntity item,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfQueueItemEntity.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertQueueItems(final List<QueueItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQueueItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateQueueItems(final List<QueueItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfQueueItemEntity.handleMultiple(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object enqueueSong(final long songId, final String singerName,
      final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> QueueDao.DefaultImpls.enqueueSong(QueueDao_Impl.this, songId, singerName, __cont), $completion);
  }

  @Override
  public Object enqueueNext(final long songId, final String singerName,
      final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> QueueDao.DefaultImpls.enqueueNext(QueueDao_Impl.this, songId, singerName, __cont), $completion);
  }

  @Override
  public Object popFirst(final Continuation<? super QueueEntryWithSong> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> QueueDao.DefaultImpls.popFirst(QueueDao_Impl.this, __cont), $completion);
  }

  @Override
  public Object removeAndNormalize(final long queueItemId,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> QueueDao.DefaultImpls.removeAndNormalize(QueueDao_Impl.this, queueItemId, __cont), $completion);
  }

  @Override
  public Object moveItem(final int fromIndex, final int toIndex,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> QueueDao.DefaultImpls.moveItem(QueueDao_Impl.this, fromIndex, toIndex, __cont), $completion);
  }

  @Override
  public Object normalizePositions(final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> QueueDao.DefaultImpls.normalizePositions(QueueDao_Impl.this, __cont), $completion);
  }

  @Override
  public Object deleteById(final long queueItemId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, queueItemId);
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearQueue(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearQueue.acquire();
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
          __preparedStmtOfClearQueue.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<QueueEntryWithSong>> observeQueue() {
    final String _sql = "SELECT * FROM queue_items ORDER BY position ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"song_categories", "categories",
        "songs", "queue_items"}, new Callable<List<QueueEntryWithSong>>() {
      @Override
      @NonNull
      public List<QueueEntryWithSong> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongId = CursorUtil.getColumnIndexOrThrow(_cursor, "song_id");
            final int _cursorIndexOfPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "position");
            final int _cursorIndexOfSingerName = CursorUtil.getColumnIndexOrThrow(_cursor, "singer_name");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final LongSparseArray<SongWithCategories> _collectionSongWithCategories = new LongSparseArray<SongWithCategories>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfSongId);
              _collectionSongWithCategories.put(_tmpKey, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsongsAscomKaraokeproAppDataLocalModelSongWithCategories(_collectionSongWithCategories);
            final List<QueueEntryWithSong> _result = new ArrayList<QueueEntryWithSong>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final QueueEntryWithSong _item;
              final QueueItemEntity _tmpQueueItem;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpSongId;
              _tmpSongId = _cursor.getLong(_cursorIndexOfSongId);
              final int _tmpPosition;
              _tmpPosition = _cursor.getInt(_cursorIndexOfPosition);
              final String _tmpSingerName;
              _tmpSingerName = _cursor.getString(_cursorIndexOfSingerName);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              _tmpQueueItem = new QueueItemEntity(_tmpId,_tmpSongId,_tmpPosition,_tmpSingerName,_tmpAddedAt);
              final SongWithCategories _tmpSongWithCategories;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfSongId);
              _tmpSongWithCategories = _collectionSongWithCategories.get(_tmpKey_1);
              _item = new QueueEntryWithSong(_tmpQueueItem,_tmpSongWithCategories);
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
  public Object getQueueEntries(final Continuation<? super List<QueueEntryWithSong>> $completion) {
    final String _sql = "SELECT * FROM queue_items ORDER BY position ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<QueueEntryWithSong>>() {
      @Override
      @NonNull
      public List<QueueEntryWithSong> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSongId = CursorUtil.getColumnIndexOrThrow(_cursor, "song_id");
            final int _cursorIndexOfPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "position");
            final int _cursorIndexOfSingerName = CursorUtil.getColumnIndexOrThrow(_cursor, "singer_name");
            final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
            final LongSparseArray<SongWithCategories> _collectionSongWithCategories = new LongSparseArray<SongWithCategories>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfSongId);
              _collectionSongWithCategories.put(_tmpKey, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsongsAscomKaraokeproAppDataLocalModelSongWithCategories(_collectionSongWithCategories);
            final List<QueueEntryWithSong> _result = new ArrayList<QueueEntryWithSong>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final QueueEntryWithSong _item;
              final QueueItemEntity _tmpQueueItem;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpSongId;
              _tmpSongId = _cursor.getLong(_cursorIndexOfSongId);
              final int _tmpPosition;
              _tmpPosition = _cursor.getInt(_cursorIndexOfPosition);
              final String _tmpSingerName;
              _tmpSingerName = _cursor.getString(_cursorIndexOfSingerName);
              final long _tmpAddedAt;
              _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
              _tmpQueueItem = new QueueItemEntity(_tmpId,_tmpSongId,_tmpPosition,_tmpSingerName,_tmpAddedAt);
              final SongWithCategories _tmpSongWithCategories;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfSongId);
              _tmpSongWithCategories = _collectionSongWithCategories.get(_tmpKey_1);
              _item = new QueueEntryWithSong(_tmpQueueItem,_tmpSongWithCategories);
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
  public Object getRawQueueItems(final Continuation<? super List<QueueItemEntity>> $completion) {
    final String _sql = "SELECT * FROM queue_items ORDER BY position ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QueueItemEntity>>() {
      @Override
      @NonNull
      public List<QueueItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSongId = CursorUtil.getColumnIndexOrThrow(_cursor, "song_id");
          final int _cursorIndexOfPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "position");
          final int _cursorIndexOfSingerName = CursorUtil.getColumnIndexOrThrow(_cursor, "singer_name");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "added_at");
          final List<QueueItemEntity> _result = new ArrayList<QueueItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QueueItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSongId;
            _tmpSongId = _cursor.getLong(_cursorIndexOfSongId);
            final int _tmpPosition;
            _tmpPosition = _cursor.getInt(_cursorIndexOfPosition);
            final String _tmpSingerName;
            _tmpSingerName = _cursor.getString(_cursorIndexOfSingerName);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            _item = new QueueItemEntity(_tmpId,_tmpSongId,_tmpPosition,_tmpSingerName,_tmpAddedAt);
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
  public Flow<Integer> observeQueueCount() {
    final String _sql = "SELECT COUNT(*) FROM queue_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"queue_items"}, new Callable<Integer>() {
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
  public Object getQueueCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM queue_items";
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
  public Object getMaxPosition(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COALESCE(MAX(position), -1) FROM queue_items";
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

  private void __fetchRelationshipsongsAscomKaraokeproAppDataLocalModelSongWithCategories(
      @NonNull final LongSparseArray<SongWithCategories> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, false, (map) -> {
        __fetchRelationshipsongsAscomKaraokeproAppDataLocalModelSongWithCategories(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`song_number`,`title`,`artist`,`album`,`duration_ms`,`file_uri`,`file_path`,`file_name`,`file_size`,`file_extension`,`media_type`,`mime_type`,`video_width`,`video_height`,`year`,`raw_genre`,`lyrics_uri`,`content_fingerprint`,`normalized_title`,`normalized_artist`,`normalized_search`,`added_at`,`play_count`,`last_played_at` FROM `songs` WHERE `id` IN (");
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
    final Cursor _cursor = DBUtil.query(__db, _stmt, true, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "id");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfSongNumber = 1;
      final int _cursorIndexOfTitle = 2;
      final int _cursorIndexOfArtist = 3;
      final int _cursorIndexOfAlbum = 4;
      final int _cursorIndexOfDurationMs = 5;
      final int _cursorIndexOfFileUri = 6;
      final int _cursorIndexOfFilePath = 7;
      final int _cursorIndexOfFileName = 8;
      final int _cursorIndexOfFileSize = 9;
      final int _cursorIndexOfFileExtension = 10;
      final int _cursorIndexOfMediaType = 11;
      final int _cursorIndexOfMimeType = 12;
      final int _cursorIndexOfVideoWidth = 13;
      final int _cursorIndexOfVideoHeight = 14;
      final int _cursorIndexOfYear = 15;
      final int _cursorIndexOfRawGenre = 16;
      final int _cursorIndexOfLyricsUri = 17;
      final int _cursorIndexOfContentFingerprint = 18;
      final int _cursorIndexOfNormalizedTitle = 19;
      final int _cursorIndexOfNormalizedArtist = 20;
      final int _cursorIndexOfNormalizedSearch = 21;
      final int _cursorIndexOfAddedAt = 22;
      final int _cursorIndexOfPlayCount = 23;
      final int _cursorIndexOfLastPlayedAt = 24;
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
      while (_cursor.moveToNext()) {
        final long _tmpKey_1;
        _tmpKey_1 = _cursor.getLong(_itemKeyIndex);
        if (_map.containsKey(_tmpKey_1)) {
          final SongWithCategories _item_1;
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
          final long _tmpKey_2;
          _tmpKey_2 = _cursor.getLong(_cursorIndexOfId);
          _tmpCategoriesCollection = _collectionCategories.get(_tmpKey_2);
          _item_1 = new SongWithCategories(_tmpSong,_tmpCategoriesCollection);
          _map.put(_tmpKey_1, _item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
