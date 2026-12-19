package com.karaokepro.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.karaokepro.app.data.local.entity.AppSequenceEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.ranges.IntRange;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SequenceDao_Impl implements SequenceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AppSequenceEntity> __insertionAdapterOfAppSequenceEntity;

  public SequenceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAppSequenceEntity = new EntityInsertionAdapter<AppSequenceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `app_sequences` (`seq_key`,`next_value`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppSequenceEntity entity) {
        statement.bindString(1, entity.getSeqKey());
        statement.bindLong(2, entity.getNextValue());
      }
    };
  }

  @Override
  public Object upsertSequence(final AppSequenceEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppSequenceEntity.insert(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object allocateSongNumbers(final int count, final int currentMaxSongNumber,
      final Continuation<? super IntRange> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> SequenceDao.DefaultImpls.allocateSongNumbers(SequenceDao_Impl.this, count, currentMaxSongNumber, __cont), $completion);
  }

  @Override
  public Object ensureAtLeast(final int minNextValue,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> SequenceDao.DefaultImpls.ensureAtLeast(SequenceDao_Impl.this, minNextValue, __cont), $completion);
  }

  @Override
  public Object getSequence(final String key,
      final Continuation<? super AppSequenceEntity> $completion) {
    final String _sql = "SELECT * FROM app_sequences WHERE seq_key = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, key);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<AppSequenceEntity>() {
      @Override
      @Nullable
      public AppSequenceEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSeqKey = CursorUtil.getColumnIndexOrThrow(_cursor, "seq_key");
          final int _cursorIndexOfNextValue = CursorUtil.getColumnIndexOrThrow(_cursor, "next_value");
          final AppSequenceEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpSeqKey;
            _tmpSeqKey = _cursor.getString(_cursorIndexOfSeqKey);
            final int _tmpNextValue;
            _tmpNextValue = _cursor.getInt(_cursorIndexOfNextValue);
            _result = new AppSequenceEntity(_tmpSeqKey,_tmpNextValue);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
