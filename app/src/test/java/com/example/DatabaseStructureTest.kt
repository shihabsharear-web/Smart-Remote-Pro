package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseStructureTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: RemoteDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.remoteDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testRemoteProfileAndIrMappingsCycle() = runBlocking {
        // 1. Insert Profile
        val profile = RemoteProfile(
            profileName = "Bed Room Premium Heat AC",
            deviceType = "AC",
            communicationType = "IR",
            brand = "Daikin",
            customTheme = "Frosted Glass",
            isFavorite = true
        )
        val profileId = dao.insertProfile(profile)
        assertTrue(profileId > 0)

        // 2. Fetch Profiles & Verify Favorite Status
        val allProfiles = dao.getAllProfiles().first()
        assertEquals(1, allProfiles.size)
        assertEquals("Bed Room Premium Heat AC", allProfiles[0].profileName)
        assertTrue(allProfiles[0].isFavorite)

        val favorites = dao.getFavoriteProfiles().first()
        assertEquals(1, favorites.size)
        assertEquals(profileId.toInt(), favorites[0].id)

        // 3. Save Custom IR mapping
        val powerMapping = IrDeviceMapping(
            profileId = profileId.toInt(),
            buttonName = "COOL_MODE",
            customLabel = "Set Cool 18C",
            irHexCode = "0xAA5500FF",
            frequencyKhz = 38
        )
        val mappingId = dao.insertMapping(powerMapping)
        assertTrue(mappingId > 0)

        // 4. Retrieve button mapping
        val mappings = dao.getMappingsForProfile(profileId.toInt()).first()
        assertEquals(1, mappings.size)
        assertEquals("COOL_MODE", mappings[0].buttonName)
        assertEquals("0xAA5500FF", mappings[0].irHexCode)

        // 5. Delete mapped keys
        dao.deleteMappingById(mappingId.toInt())
        val mappingsAfterDeletion = dao.getMappingsForProfile(profileId.toInt()).first()
        assertTrue(mappingsAfterDeletion.isEmpty())
    }
}
