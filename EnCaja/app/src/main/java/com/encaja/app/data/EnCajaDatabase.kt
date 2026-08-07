package com.encaja.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ShiftEntity::class, SaleEntity::class, CashMovementEntity::class],
    version = 2,
    exportSchema = false
)
abstract class EnCajaDatabase : RoomDatabase() {

    abstract fun dao(): EnCajaDao

    companion object {
        /** V1.1 -> V1.2: anulación de ventas y arqueo de cierre. Conserva los datos existentes. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sales ADD COLUMN voided INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE shifts ADD COLUMN expectedCash REAL")
                db.execSQL("ALTER TABLE shifts ADD COLUMN difference REAL")
                db.execSQL("ALTER TABLE shifts ADD COLUMN note TEXT")
            }
        }

        @Volatile private var instance: EnCajaDatabase? = null

        fun get(context: Context): EnCajaDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                EnCajaDatabase::class.java,
                "encaja.db"
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
