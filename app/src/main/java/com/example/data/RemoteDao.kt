package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RemoteDao {
    // --- Devices ---
    @Query("SELECT * FROM connected_devices ORDER BY lastConnected DESC")
    fun getAllDevices(): Flow<List<ConnectedDevice>>

    @Query("SELECT * FROM connected_devices WHERE isFavorite = 1 ORDER BY lastConnected DESC")
    fun getFavoriteDevices(): Flow<List<ConnectedDevice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: ConnectedDevice): Long

    @Update
    suspend fun updateDevice(device: ConnectedDevice)

    @Query("DELETE FROM connected_devices WHERE id = :deviceId")
    suspend fun deleteDeviceById(deviceId: Int)

    @Query("SELECT * FROM connected_devices WHERE id = :deviceId LIMIT 1")
    suspend fun getDeviceById(deviceId: Int): ConnectedDevice?

    // --- Routines ---
    @Query("SELECT * FROM smart_routines ORDER BY id ASC")
    fun getAllRoutines(): Flow<List<SmartRoutine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: SmartRoutine): Long

    @Update
    suspend fun updateRoutine(routine: SmartRoutine)

    @Query("DELETE FROM smart_routines WHERE id = :routineId")
    suspend fun deleteRoutineById(routineId: Int)

    @Query("SELECT * FROM smart_routines WHERE id = :routineId LIMIT 1")
    suspend fun getRoutineById(routineId: Int): SmartRoutine?

    // --- AI logs ---
    @Query("SELECT * FROM ai_assistant_calls ORDER BY timestamp DESC LIMIT 20")
    fun getRecentAiCalls(): Flow<List<AiAssistantCall>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiCall(call: AiAssistantCall): Long

    @Query("DELETE FROM ai_assistant_calls")
    suspend fun clearAiHistory()

    // --- Remote Profiles ---
    @Query("SELECT * FROM remote_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<RemoteProfile>>

    @Query("SELECT * FROM remote_profiles WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteProfiles(): Flow<List<RemoteProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: RemoteProfile): Long

    @Update
    suspend fun updateProfile(profile: RemoteProfile)

    @Query("DELETE FROM remote_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Int)

    @Query("SELECT * FROM remote_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileById(profileId: Int): RemoteProfile?

    // --- IR Device Mappings ---
    @Query("SELECT * FROM ir_device_mappings WHERE profileId = :profileId")
    fun getMappingsForProfile(profileId: Int): Flow<List<IrDeviceMapping>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMapping(mapping: IrDeviceMapping): Long

    @Query("DELETE FROM ir_device_mappings WHERE id = :mappingId")
    suspend fun deleteMappingById(mappingId: Int)

    @Query("DELETE FROM ir_device_mappings WHERE profileId = :profileId")
    suspend fun deleteMappingsForProfile(profileId: Int)
}

