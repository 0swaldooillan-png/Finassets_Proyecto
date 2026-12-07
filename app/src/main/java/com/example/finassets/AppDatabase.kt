package com.example.finassets

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


private val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Tarjeta ADD COLUMN banco TEXT NOT NULL DEFAULT 'OTRO'")
    }
}


private val MIGRACION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Movimiento ADD COLUMN fechaMillis INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE Movimiento ADD COLUMN categoria TEXT NOT NULL DEFAULT 'OTROS'")
        db.execSQL("UPDATE Movimiento SET fechaMillis = ${System.currentTimeMillis()}")
    }
}

@Database(
    entities = [Tarjeta::class, Movimiento::class, MetaAhorro::class],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dao(): FinanzasDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null


        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finassets.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
                    .build().also { instancia = it }
            }
    }
}