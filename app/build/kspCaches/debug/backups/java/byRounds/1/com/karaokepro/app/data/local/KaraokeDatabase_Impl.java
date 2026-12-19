package com.karaokepro.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.karaokepro.app.data.local.dao.CategoryDao;
import com.karaokepro.app.data.local.dao.CategoryDao_Impl;
import com.karaokepro.app.data.local.dao.QueueDao;
import com.karaokepro.app.data.local.dao.QueueDao_Impl;
import com.karaokepro.app.data.local.dao.SequenceDao;
import com.karaokepro.app.data.local.dao.SequenceDao_Impl;
import com.karaokepro.app.data.local.dao.SettingsDao;
import com.karaokepro.app.data.local.dao.SettingsDao_Impl;
import com.karaokepro.app.data.local.dao.SongDao;
import com.karaokepro.app.data.local.dao.SongDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class KaraokeDatabase_Impl extends KaraokeDatabase {
  private volatile SongDao _songDao;

  private volatile CategoryDao _categoryDao;

  private volatile QueueDao _queueDao;

  private volatile SequenceDao _sequenceDao;

  private volatile SettingsDao _settingsDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `songs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `song_number` INTEGER NOT NULL, `title` TEXT NOT NULL, `artist` TEXT NOT NULL, `album` TEXT NOT NULL, `duration_ms` INTEGER NOT NULL, `file_uri` TEXT NOT NULL, `file_path` TEXT NOT NULL, `file_name` TEXT NOT NULL, `file_size` INTEGER NOT NULL, `file_extension` TEXT NOT NULL, `media_type` TEXT NOT NULL, `mime_type` TEXT NOT NULL, `video_width` INTEGER NOT NULL, `video_height` INTEGER NOT NULL, `year` INTEGER, `raw_genre` TEXT NOT NULL, `lyrics_uri` TEXT, `content_fingerprint` TEXT NOT NULL, `normalized_title` TEXT NOT NULL, `normalized_artist` TEXT NOT NULL, `normalized_search` TEXT NOT NULL, `added_at` INTEGER NOT NULL, `play_count` INTEGER NOT NULL, `last_played_at` INTEGER)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_songs_song_number` ON `songs` (`song_number`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_songs_file_uri` ON `songs` (`file_uri`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_content_fingerprint` ON `songs` (`content_fingerprint`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_normalized_title` ON `songs` (`normalized_title`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_normalized_artist` ON `songs` (`normalized_artist`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_normalized_search` ON `songs` (`normalized_search`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_media_type` ON `songs` (`media_type`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `normalized_name` TEXT NOT NULL, `color_hex` TEXT NOT NULL, `is_system` INTEGER NOT NULL, `is_unidentified` INTEGER NOT NULL, `sort_order` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_categories_normalized_name` ON `categories` (`normalized_name`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `song_categories` (`song_id` INTEGER NOT NULL, `category_id` INTEGER NOT NULL, `is_manual` INTEGER NOT NULL, `confidence` REAL NOT NULL, PRIMARY KEY(`song_id`, `category_id`), FOREIGN KEY(`song_id`) REFERENCES `songs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`category_id`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_song_categories_song_id` ON `song_categories` (`song_id`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_song_categories_category_id` ON `song_categories` (`category_id`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `queue_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `song_id` INTEGER NOT NULL, `position` INTEGER NOT NULL, `singer_name` TEXT NOT NULL, `added_at` INTEGER NOT NULL, FOREIGN KEY(`song_id`) REFERENCES `songs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_queue_items_song_id` ON `queue_items` (`song_id`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_queue_items_position` ON `queue_items` (`position`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_sequences` (`seq_key` TEXT NOT NULL, `next_value` INTEGER NOT NULL, PRIMARY KEY(`seq_key`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`setting_key` TEXT NOT NULL, `setting_value` TEXT NOT NULL, PRIMARY KEY(`setting_key`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8f2556890b540159e89623088c76b026')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `songs`");
        db.execSQL("DROP TABLE IF EXISTS `categories`");
        db.execSQL("DROP TABLE IF EXISTS `song_categories`");
        db.execSQL("DROP TABLE IF EXISTS `queue_items`");
        db.execSQL("DROP TABLE IF EXISTS `app_sequences`");
        db.execSQL("DROP TABLE IF EXISTS `app_settings`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsSongs = new HashMap<String, TableInfo.Column>(25);
        _columnsSongs.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("song_number", new TableInfo.Column("song_number", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("artist", new TableInfo.Column("artist", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("album", new TableInfo.Column("album", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("duration_ms", new TableInfo.Column("duration_ms", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("file_uri", new TableInfo.Column("file_uri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("file_path", new TableInfo.Column("file_path", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("file_name", new TableInfo.Column("file_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("file_size", new TableInfo.Column("file_size", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("file_extension", new TableInfo.Column("file_extension", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("media_type", new TableInfo.Column("media_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("mime_type", new TableInfo.Column("mime_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("video_width", new TableInfo.Column("video_width", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("video_height", new TableInfo.Column("video_height", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("year", new TableInfo.Column("year", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("raw_genre", new TableInfo.Column("raw_genre", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("lyrics_uri", new TableInfo.Column("lyrics_uri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("content_fingerprint", new TableInfo.Column("content_fingerprint", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("normalized_title", new TableInfo.Column("normalized_title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("normalized_artist", new TableInfo.Column("normalized_artist", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("normalized_search", new TableInfo.Column("normalized_search", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("added_at", new TableInfo.Column("added_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("play_count", new TableInfo.Column("play_count", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongs.put("last_played_at", new TableInfo.Column("last_played_at", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSongs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSongs = new HashSet<TableInfo.Index>(7);
        _indicesSongs.add(new TableInfo.Index("index_songs_song_number", true, Arrays.asList("song_number"), Arrays.asList("ASC")));
        _indicesSongs.add(new TableInfo.Index("index_songs_file_uri", true, Arrays.asList("file_uri"), Arrays.asList("ASC")));
        _indicesSongs.add(new TableInfo.Index("index_songs_content_fingerprint", false, Arrays.asList("content_fingerprint"), Arrays.asList("ASC")));
        _indicesSongs.add(new TableInfo.Index("index_songs_normalized_title", false, Arrays.asList("normalized_title"), Arrays.asList("ASC")));
        _indicesSongs.add(new TableInfo.Index("index_songs_normalized_artist", false, Arrays.asList("normalized_artist"), Arrays.asList("ASC")));
        _indicesSongs.add(new TableInfo.Index("index_songs_normalized_search", false, Arrays.asList("normalized_search"), Arrays.asList("ASC")));
        _indicesSongs.add(new TableInfo.Index("index_songs_media_type", false, Arrays.asList("media_type"), Arrays.asList("ASC")));
        final TableInfo _infoSongs = new TableInfo("songs", _columnsSongs, _foreignKeysSongs, _indicesSongs);
        final TableInfo _existingSongs = TableInfo.read(db, "songs");
        if (!_infoSongs.equals(_existingSongs)) {
          return new RoomOpenHelper.ValidationResult(false, "songs(com.karaokepro.app.data.local.entity.SongEntity).\n"
                  + " Expected:\n" + _infoSongs + "\n"
                  + " Found:\n" + _existingSongs);
        }
        final HashMap<String, TableInfo.Column> _columnsCategories = new HashMap<String, TableInfo.Column>(7);
        _columnsCategories.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("normalized_name", new TableInfo.Column("normalized_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("color_hex", new TableInfo.Column("color_hex", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("is_system", new TableInfo.Column("is_system", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("is_unidentified", new TableInfo.Column("is_unidentified", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("sort_order", new TableInfo.Column("sort_order", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCategories = new HashSet<TableInfo.Index>(1);
        _indicesCategories.add(new TableInfo.Index("index_categories_normalized_name", true, Arrays.asList("normalized_name"), Arrays.asList("ASC")));
        final TableInfo _infoCategories = new TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories);
        final TableInfo _existingCategories = TableInfo.read(db, "categories");
        if (!_infoCategories.equals(_existingCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "categories(com.karaokepro.app.data.local.entity.CategoryEntity).\n"
                  + " Expected:\n" + _infoCategories + "\n"
                  + " Found:\n" + _existingCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsSongCategories = new HashMap<String, TableInfo.Column>(4);
        _columnsSongCategories.put("song_id", new TableInfo.Column("song_id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongCategories.put("category_id", new TableInfo.Column("category_id", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongCategories.put("is_manual", new TableInfo.Column("is_manual", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSongCategories.put("confidence", new TableInfo.Column("confidence", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSongCategories = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysSongCategories.add(new TableInfo.ForeignKey("songs", "CASCADE", "NO ACTION", Arrays.asList("song_id"), Arrays.asList("id")));
        _foreignKeysSongCategories.add(new TableInfo.ForeignKey("categories", "CASCADE", "NO ACTION", Arrays.asList("category_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesSongCategories = new HashSet<TableInfo.Index>(2);
        _indicesSongCategories.add(new TableInfo.Index("index_song_categories_song_id", false, Arrays.asList("song_id"), Arrays.asList("ASC")));
        _indicesSongCategories.add(new TableInfo.Index("index_song_categories_category_id", false, Arrays.asList("category_id"), Arrays.asList("ASC")));
        final TableInfo _infoSongCategories = new TableInfo("song_categories", _columnsSongCategories, _foreignKeysSongCategories, _indicesSongCategories);
        final TableInfo _existingSongCategories = TableInfo.read(db, "song_categories");
        if (!_infoSongCategories.equals(_existingSongCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "song_categories(com.karaokepro.app.data.local.entity.SongCategoryCrossRef).\n"
                  + " Expected:\n" + _infoSongCategories + "\n"
                  + " Found:\n" + _existingSongCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsQueueItems = new HashMap<String, TableInfo.Column>(5);
        _columnsQueueItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQueueItems.put("song_id", new TableInfo.Column("song_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQueueItems.put("position", new TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQueueItems.put("singer_name", new TableInfo.Column("singer_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQueueItems.put("added_at", new TableInfo.Column("added_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysQueueItems = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysQueueItems.add(new TableInfo.ForeignKey("songs", "CASCADE", "NO ACTION", Arrays.asList("song_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesQueueItems = new HashSet<TableInfo.Index>(2);
        _indicesQueueItems.add(new TableInfo.Index("index_queue_items_song_id", false, Arrays.asList("song_id"), Arrays.asList("ASC")));
        _indicesQueueItems.add(new TableInfo.Index("index_queue_items_position", false, Arrays.asList("position"), Arrays.asList("ASC")));
        final TableInfo _infoQueueItems = new TableInfo("queue_items", _columnsQueueItems, _foreignKeysQueueItems, _indicesQueueItems);
        final TableInfo _existingQueueItems = TableInfo.read(db, "queue_items");
        if (!_infoQueueItems.equals(_existingQueueItems)) {
          return new RoomOpenHelper.ValidationResult(false, "queue_items(com.karaokepro.app.data.local.entity.QueueItemEntity).\n"
                  + " Expected:\n" + _infoQueueItems + "\n"
                  + " Found:\n" + _existingQueueItems);
        }
        final HashMap<String, TableInfo.Column> _columnsAppSequences = new HashMap<String, TableInfo.Column>(2);
        _columnsAppSequences.put("seq_key", new TableInfo.Column("seq_key", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSequences.put("next_value", new TableInfo.Column("next_value", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppSequences = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppSequences = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppSequences = new TableInfo("app_sequences", _columnsAppSequences, _foreignKeysAppSequences, _indicesAppSequences);
        final TableInfo _existingAppSequences = TableInfo.read(db, "app_sequences");
        if (!_infoAppSequences.equals(_existingAppSequences)) {
          return new RoomOpenHelper.ValidationResult(false, "app_sequences(com.karaokepro.app.data.local.entity.AppSequenceEntity).\n"
                  + " Expected:\n" + _infoAppSequences + "\n"
                  + " Found:\n" + _existingAppSequences);
        }
        final HashMap<String, TableInfo.Column> _columnsAppSettings = new HashMap<String, TableInfo.Column>(2);
        _columnsAppSettings.put("setting_key", new TableInfo.Column("setting_key", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("setting_value", new TableInfo.Column("setting_value", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppSettings = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppSettings = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppSettings = new TableInfo("app_settings", _columnsAppSettings, _foreignKeysAppSettings, _indicesAppSettings);
        final TableInfo _existingAppSettings = TableInfo.read(db, "app_settings");
        if (!_infoAppSettings.equals(_existingAppSettings)) {
          return new RoomOpenHelper.ValidationResult(false, "app_settings(com.karaokepro.app.data.local.entity.AppSettingEntity).\n"
                  + " Expected:\n" + _infoAppSettings + "\n"
                  + " Found:\n" + _existingAppSettings);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "8f2556890b540159e89623088c76b026", "1c86ff73755d0f73e258b54c01c51369");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "songs","categories","song_categories","queue_items","app_sequences","app_settings");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `songs`");
      _db.execSQL("DELETE FROM `categories`");
      _db.execSQL("DELETE FROM `song_categories`");
      _db.execSQL("DELETE FROM `queue_items`");
      _db.execSQL("DELETE FROM `app_sequences`");
      _db.execSQL("DELETE FROM `app_settings`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(SongDao.class, SongDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CategoryDao.class, CategoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(QueueDao.class, QueueDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SequenceDao.class, SequenceDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SettingsDao.class, SettingsDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public SongDao songDao() {
    if (_songDao != null) {
      return _songDao;
    } else {
      synchronized(this) {
        if(_songDao == null) {
          _songDao = new SongDao_Impl(this);
        }
        return _songDao;
      }
    }
  }

  @Override
  public CategoryDao categoryDao() {
    if (_categoryDao != null) {
      return _categoryDao;
    } else {
      synchronized(this) {
        if(_categoryDao == null) {
          _categoryDao = new CategoryDao_Impl(this);
        }
        return _categoryDao;
      }
    }
  }

  @Override
  public QueueDao queueDao() {
    if (_queueDao != null) {
      return _queueDao;
    } else {
      synchronized(this) {
        if(_queueDao == null) {
          _queueDao = new QueueDao_Impl(this);
        }
        return _queueDao;
      }
    }
  }

  @Override
  public SequenceDao sequenceDao() {
    if (_sequenceDao != null) {
      return _sequenceDao;
    } else {
      synchronized(this) {
        if(_sequenceDao == null) {
          _sequenceDao = new SequenceDao_Impl(this);
        }
        return _sequenceDao;
      }
    }
  }

  @Override
  public SettingsDao settingsDao() {
    if (_settingsDao != null) {
      return _settingsDao;
    } else {
      synchronized(this) {
        if(_settingsDao == null) {
          _settingsDao = new SettingsDao_Impl(this);
        }
        return _settingsDao;
      }
    }
  }
}
