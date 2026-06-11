package com.example.data

import kotlinx.coroutines.flow.Flow

class RemoteRepository(private val remoteDao: RemoteDao) {
    val allDevices: Flow<List<ConnectedDevice>> = remoteDao.getAllDevices()
    val favoriteDevices: Flow<List<ConnectedDevice>> = remoteDao.getFavoriteDevices()
    val allRoutines: Flow<List<SmartRoutine>> = remoteDao.getAllRoutines()
    val recentAiCalls: Flow<List<AiAssistantCall>> = remoteDao.getRecentAiCalls()

    suspend fun insertDevice(device: ConnectedDevice): Long {
        return remoteDao.insertDevice(device)
    }

    suspend fun updateDevice(device: ConnectedDevice) {
        remoteDao.updateDevice(device)
    }

    suspend fun deleteDeviceById(deviceId: Int) {
        remoteDao.deleteDeviceById(deviceId)
    }

    suspend fun getDeviceById(deviceId: Int): ConnectedDevice? {
        return remoteDao.getDeviceById(deviceId)
    }

    suspend fun insertRoutine(routine: SmartRoutine): Long {
        return remoteDao.insertRoutine(routine)
    }

    suspend fun updateRoutine(routine: SmartRoutine) {
        remoteDao.updateRoutine(routine)
    }

    suspend fun deleteRoutineById(routineId: Int) {
        remoteDao.deleteRoutineById(routineId)
    }

    suspend fun getRoutineById(routineId: Int): SmartRoutine? {
        return remoteDao.getRoutineById(routineId)
    }

    suspend fun insertAiCall(call: AiAssistantCall): Long {
        return remoteDao.insertAiCall(call)
    }

    suspend fun clearAiHistory() {
        remoteDao.clearAiHistory()
    }

    // --- Remote Profiles ---
    val allProfiles: Flow<List<RemoteProfile>> = remoteDao.getAllProfiles()
    val favoriteProfiles: Flow<List<RemoteProfile>> = remoteDao.getFavoriteProfiles()

    suspend fun insertProfile(profile: RemoteProfile): Long {
        return remoteDao.insertProfile(profile)
    }

    suspend fun updateProfile(profile: RemoteProfile) {
        remoteDao.updateProfile(profile)
    }

    suspend fun deleteProfileById(profileId: Int) {
        remoteDao.deleteProfileById(profileId)
    }

    suspend fun getProfileById(profileId: Int): RemoteProfile? {
        return remoteDao.getProfileById(profileId)
    }

    // --- IR Device Mappings ---
    fun getMappingsForProfile(profileId: Int): Flow<List<IrDeviceMapping>> {
        return remoteDao.getMappingsForProfile(profileId)
    }

    suspend fun insertMapping(mapping: IrDeviceMapping): Long {
        return remoteDao.insertMapping(mapping)
    }

    suspend fun deleteMappingById(mappingId: Int) {
        remoteDao.deleteMappingById(mappingId)
    }

    suspend fun deleteMappingsForProfile(profileId: Int) {
        remoteDao.deleteMappingsForProfile(profileId)
    }
}
