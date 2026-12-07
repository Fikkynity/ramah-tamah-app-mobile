package com.example.ramah_tamah_app.data.local.dao

import androidx.room.*
import com.example.ramah_tamah_app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE nik = :nik LIMIT 1")
    fun getUserByNik(nik: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE nik = :nik LIMIT 1")
    suspend fun getUserByNikSync(nik: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Dipakai untuk daftar user (admin): jangan menimpa flag is_current
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(user: UserEntity): Long

    @Query("""UPDATE users SET user_id = :userId, nama = :nama, departemen = :departemen, role = :role,
        created_at = :createdAt, updated_at = :updatedAt, last_synced = :syncedAt WHERE nik = :nik""")
    suspend fun updateFromList(
        nik: String, userId: Long, nama: String, departemen: String, role: String,
        createdAt: String?, updatedAt: String?, syncedAt: Long
    )

    @Query("UPDATE users SET is_current = 0")
    suspend fun clearCurrentFlag()

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET nama = :nama, departemen = :departemen WHERE nik = :nik")
    suspend fun updateProfile(nik: String, nama: String, departemen: String)

    @Query("DELETE FROM users WHERE nik = :nik")
    suspend fun deleteByNik(nik: String)

    @Query("DELETE FROM users")
    suspend fun clearAll()

    @Query("SELECT * FROM users ORDER BY last_synced DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY nama ASC, nik ASC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = :role ORDER BY nama ASC, nik ASC")
    fun getUsersByRole(role: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE is_current = 1 LIMIT 1")
    fun getCurrentUserFlow(): Flow<UserEntity?>
}