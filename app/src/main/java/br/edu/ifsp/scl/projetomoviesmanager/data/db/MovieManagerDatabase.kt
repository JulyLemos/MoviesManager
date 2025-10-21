package br.edu.ifsp.scl.projetomoviesmanager.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Genre
import br.edu.ifsp.scl.projetomoviesmanager.data.model.Movie

@Database(entities = [Movie::class, Genre::class], version = 1, exportSchema = false)
abstract class MovieManagerDatabase : RoomDatabase() {
    abstract fun movieDap(): MovieDao
    abstract fun genreDao(): GenreDao

    companion object {
        @Volatile
        private var INSTANCE: MovieManagerDatabase? = null

        fun getDatabase(context: Context): MovieManagerDatabase{
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MovieManagerDatabase::class.java,
                    "movie_manager_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}