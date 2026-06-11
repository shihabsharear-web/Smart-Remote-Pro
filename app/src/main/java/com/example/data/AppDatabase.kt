package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ConnectedDevice::class,
        SmartRoutine::class,
        AiAssistantCall::class,
        RemoteProfile::class,
        IrDeviceMapping::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun remoteDao(): RemoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_remote_pro_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.remoteDao())
                }
            }
        }

        suspend fun populateDatabase(dao: RemoteDao) {
            // Pre-populate with default smart routines
            dao.insertRoutine(SmartRoutine(name = "One-Tap Movie Mode", iconName = "movie", triggerTime = "Instant", actionType = "CINEMA_MODE"))
            dao.insertRoutine(SmartRoutine(name = "One-Tap Netflix Mode", iconName = "tv", triggerTime = "Instant", actionType = "ONE_TAP_NETFLIX"))
            dao.insertRoutine(SmartRoutine(name = "One-Tap YouTube Mode", iconName = "play_arrow", triggerTime = "Instant", actionType = "ONE_TAP_YOUTUBE"))
            dao.insertRoutine(SmartRoutine(name = "Auto Shutdown Timer", iconName = "timer", triggerTime = "In 45 mins", actionType = "SLEEP_TIMER"))

            // Pre-populate with a template TV & AC for IR brand demo
            dao.insertDevice(
                ConnectedDevice(
                    name = "Living Room Android TV",
                    type = "WIFI",
                    ipAddress = "192.168.1.100",
                    hardwareBrand = "Sony",
                    deviceType = "TV",
                    isFavorite = true
                )
            )
            dao.insertDevice(
                ConnectedDevice(
                    name = "Master Bedroom AC",
                    type = "IR",
                    hardwareBrand = "Panasonic",
                    deviceType = "AC",
                    isFavorite = false
                )
            )

            // Pre-seed user-configured remote profiles
            val profileIdAc = dao.insertProfile(
                RemoteProfile(
                    profileName = "Panasonic Guest AC",
                    deviceType = "AC",
                    communicationType = "IR",
                    brand = "Panasonic",
                    customTheme = "Frosted Glass",
                    isFavorite = true
                )
            ).toInt()

            val profileIdTv = dao.insertProfile(
                RemoteProfile(
                    profileName = "Main Living Room TV",
                    deviceType = "TV",
                    communicationType = "WIFI",
                    brand = "Sony",
                    customTheme = "Frosted Glass",
                    isFavorite = false,
                    ipAddress = "192.168.1.100"
                )
            ).toInt()

            // Pre-seed IR button/device mappings
            // Panasonic guest AC button templates
            dao.insertMapping(IrDeviceMapping(profileId = profileIdAc, buttonName = "POWER", irHexCode = "0x02FD48B7"))
            dao.insertMapping(IrDeviceMapping(profileId = profileIdAc, buttonName = "TEMP_UP", irHexCode = "0x02FD32CD"))
            dao.insertMapping(IrDeviceMapping(profileId = profileIdAc, buttonName = "TEMP_DOWN", irHexCode = "0x02FDA857"))
            dao.insertMapping(IrDeviceMapping(profileId = profileIdAc, buttonName = "SWING_AUTO", irHexCode = "0x02FD11EF"))
            
            // TV mapping templates
            dao.insertMapping(IrDeviceMapping(profileId = profileIdTv, buttonName = "POWER", irHexCode = "0x10EFC03F"))
            dao.insertMapping(IrDeviceMapping(profileId = profileIdTv, buttonName = "VOL_UP", irHexCode = "0x10EFD02F"))
            dao.insertMapping(IrDeviceMapping(profileId = profileIdTv, buttonName = "VOL_DOWN", irHexCode = "0x10EFC837"))
            dao.insertMapping(IrDeviceMapping(profileId = profileIdTv, buttonName = "MUTE", irHexCode = "0x10EF10EF"))
        }
    }
}
