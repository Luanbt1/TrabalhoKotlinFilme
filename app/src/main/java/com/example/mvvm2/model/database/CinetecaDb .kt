package com.example.mvvm2.model.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mvvm2.model.dao.ObraDao
import com.example.mvvm2.model.dao.CineastaDao
import com.example.mvvm2.model.entity.Obra
import com.example.mvvm2.model.entity.Cineasta

@Database(entities = [Obra::class, Cineasta::class], version = 4)
abstract class CinetecaDb : RoomDatabase() {

    abstract fun obras(): ObraDao
    abstract fun cineastas(): CineastaDao

    companion object {
        @Volatile
        private var INSTANCE: CinetecaDb? = null

        fun instance(context: Context): CinetecaDb =
            INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    CinetecaDb::class.java,
                    "cineteca_db"
                )
                    // Em DEV você pode manter. Em PROD, remova e use somente migrações.
                    .fallbackToDestructiveMigration()
                    .addMigrations(MIG_1_2, MIG_2_3, MIG_3_4)
                    .build()
                INSTANCE = db
                db
            }

        /** 1 -> 2: recria tabela 'obra' com FK para 'cineasta' */
        private val MIG_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS obra_tmp (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        titulo TEXT NOT NULL,
                        cineastaId INTEGER NOT NULL,
                        FOREIGN KEY(cineastaId) REFERENCES cineasta(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                try {
                    database.execSQL(
                        """
                        INSERT INTO obra_tmp (id, titulo, cineastaId)
                        SELECT id, titulo, 0 FROM obra
                        """.trimIndent()
                    )
                } catch (_: Exception) { /* primeira instalação */ }

                database.execSQL("DROP TABLE IF EXISTS obra")
                database.execSQL("ALTER TABLE obra_tmp RENAME TO obra")
            }
        }

        /** 2 -> 3: adiciona colunas em 'obra' */
        private val MIG_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE obra ADD COLUMN genero TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE obra ADD COLUMN classificacao INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE obra ADD COLUMN anoLancamento INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** 3 -> 4: adiciona colunas em 'cineasta' */
        private val MIG_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE cineasta ADD COLUMN nacionalidade TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE cineasta ADD COLUMN avaliacao REAL NOT NULL DEFAULT 0")
            }
        }
    }
}