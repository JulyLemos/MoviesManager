package br.edu.ifsp.scl.projetomoviesmanager.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie

@Database(entities = [Movie::class, Genre::class], version = 2, exportSchema = false)
abstract class MovieManagerDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun genreDao(): GenreDao

    companion object {
        @Volatile
        private var INSTANCE: MovieManagerDatabase? = null

        private val INITIAL_GENRES = listOf(
            "Ação", "Aventura", "Comédia", "Drama", "Romance",
            "Terror", "Ficção Científica", "Animação"
        )

        fun getDatabase(context: Context): MovieManagerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MovieManagerDatabase::class.java,
                    "movie_manager_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(seedCallback)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        // Popula os gêneros padrão apenas uma vez, na criação do banco.
        private val seedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INITIAL_GENRES.forEach { name ->
                    db.execSQL("INSERT INTO genre_table (name) VALUES ('${name.replace("'", "''")}')")
                }
            }
        }
    }
}