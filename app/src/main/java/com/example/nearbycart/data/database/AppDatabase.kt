package com.example.nearbycart.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.example.nearbycart.data.Store
import com.example.nearbycart.data.User
import com.example.nearbycart.data.SearchHistory
import com.example.nearbycart.data.Favorite
import com.example.nearbycart.data.SavedItem
import com.example.nearbycart.data.Converters
import com.example.nearbycart.data.dao.StoreDao
import com.example.nearbycart.data.dao.UserDao
import com.example.nearbycart.data.dao.FavoritesDao
import com.example.nearbycart.data.dao.SavedItemsDao

@Database(
    entities = [Store::class, User::class, SearchHistory::class, Favorite::class, SavedItem::class],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun storeDao(): StoreDao
    abstract fun userDao(): UserDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun savedItemsDao(): SavedItemsDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE stores ADD COLUMN photoUrl TEXT")
            }
        }
        
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DROP TABLE IF EXISTS search_history")
                database.execSQL("""
                    CREATE TABLE search_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        query TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        location TEXT
                    )
                """)
                database.execSQL("CREATE UNIQUE INDEX index_search_history_query ON search_history(query)")
            }
        }
        
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE users ADD COLUMN lastLocationLat REAL")
                database.execSQL("ALTER TABLE users ADD COLUMN lastLocationLng REAL")
                database.execSQL("ALTER TABLE users ADD COLUMN lastLocationName TEXT")
            }
        }
        
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE favorites (
                        storeId TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        vicinity TEXT NOT NULL,
                        lat REAL NOT NULL,
                        lng REAL NOT NULL,
                        rating REAL,
                        icon TEXT,
                        photoUrl TEXT,
                        types TEXT NOT NULL,
                        priceLevel INTEGER,
                        distance REAL,
                        addedAt INTEGER NOT NULL
                    )
                """)
            }
        }
        
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE saved_items (
                        storeId TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        vicinity TEXT NOT NULL,
                        lat REAL NOT NULL,
                        lng REAL NOT NULL,
                        rating REAL,
                        icon TEXT,
                        photoUrl TEXT,
                        types TEXT NOT NULL,
                        priceLevel INTEGER,
                        distance REAL,
                        savedAt INTEGER NOT NULL,
                        syncedToFirestore INTEGER NOT NULL DEFAULT 0
                    )
                """)
            }
        }
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
