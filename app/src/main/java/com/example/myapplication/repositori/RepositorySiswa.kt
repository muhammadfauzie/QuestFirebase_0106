
package com.example.myapplication.repositori

import com.example.myfirebase.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editSatuSiswa(id: Long, siswa: Siswa)
    suspend fun hapusSatuSiswa(id: Long)
}

class FirebaseRepositorySiswa : RepositorySiswa {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("siswa")

    // Mengambil semua data siswa
    override suspend fun getDataSiswa(): List<Siswa> {
        return try {
            collection.get().await().documents.map { doc ->
                Siswa(
                    id = doc.getLong("id") ?: 0L,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Menambahkan data siswa
    override suspend fun postDataSiswa(siswa: Siswa) {
        val id = if (siswa.id == 0L) {
            System.currentTimeMillis()
        } else {
            siswa.id
        }

        val data = hashMapOf(
            "id" to id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )

        collection.document(id.toString()).set(data).await()
    }

    // Mengambil satu data siswa berdasarkan ID
    override suspend fun getSatuSiswa(id: Long): Siswa? {
        return try {
            val doc = collection.document(id.toString()).get().await()

            if (doc.exists()) {
                Siswa(
                    id = doc.getLong("id") ?: 0L,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // Mengedit data siswa
    override suspend fun editSatuSiswa(id: Long, siswa: Siswa) {
        val data = hashMapOf(
            "id" to id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )

        collection.document(id.toString()).set(data).await()
    }

    // Menghapus data siswa
    override suspend fun hapusSatuSiswa(id: Long) {
        collection.document(id.toString()).delete().await()
    }
}
