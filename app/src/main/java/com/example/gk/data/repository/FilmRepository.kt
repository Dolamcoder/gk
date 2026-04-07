package com.example.gk.data.repository

import android.util.Log
import com.example.gk.data.model.Film
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FilmRepository {

    private val db = FirebaseFirestore.getInstance()
    private val filmCollection = db.collection("films")
    private val TAG = "FilmRepository"

    suspend fun addFilm(film: Film): Result<String> {
        return try {
            val docRef = filmCollection.document()
            val filmWithId = film.copy(id = docRef.id)

            Log.d(TAG, "Adding film: $filmWithId")
            docRef.set(filmWithId).await()
            Log.d(TAG, "Film added successfully with ID: ${docRef.id}")
            Result.success(docRef.id)

        } catch (e: Exception) {
            Log.e(TAG, "Error adding film: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getAllFilms(): Result<List<Film>> {
        return try {
            Log.d(TAG, "Fetching all films...")
            val snapshot = filmCollection.get().await()
            val films = snapshot.toObjects(Film::class.java)
            Log.d(TAG, "Fetched ${films.size} films")
            Result.success(films)

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching films: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getFilmById(id: String): Result<Film?> {
        return try {
            Log.d(TAG, "Fetching film with ID: $id")
            val doc = filmCollection.document(id).get().await()
            val film = doc.toObject(Film::class.java)
            Log.d(TAG, "Fetched film: $film")
            Result.success(film)

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching film: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun updateFilm(film: Film): Result<Unit> {
        return try {
            Log.d(TAG, "Updating film: $film")
            filmCollection.document(film.id)
                .set(film)
                .await()

            Log.d(TAG, "Film updated successfully")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Error updating film: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteFilm(filmId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Deleting film with ID: $filmId")
            filmCollection.document(filmId)
                .delete()
                .await()

            Log.d(TAG, "Film deleted successfully")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Error deleting film: ${e.message}", e)
            Result.failure(e)
        }
    }
}
