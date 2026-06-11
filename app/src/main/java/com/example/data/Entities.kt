package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "connected_devices")
data class ConnectedDevice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "WIFI" or "IR"
    val ipAddress: String? = null,
    val hardwareBrand: String,
    val deviceType: String, // "TV", "AC", "Fan", "Projector", "DVD", "STB"
    val isFavorite: Boolean = false,
    val lastConnected: Long = System.currentTimeMillis(),
    val port: Int = 8001
) : Serializable

@Entity(tableName = "smart_routines")
data class SmartRoutine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val iconName: String,
    val triggerTime: String, // e.g. "23:00" or "In 30 mins"
    val actionType: String, // "POWER_OFF", "SLEEP_TIMER", "ONE_TAP_NETFLIX", "ONE_TAP_YOUTUBE", "CINEMA_MODE"
    val isEnabled: Boolean = true
) : Serializable

@Entity(tableName = "ai_assistant_calls")
data class AiAssistantCall(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prompt: String,
    val response: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isVoice: Boolean = false
) : Serializable

@Entity(tableName = "remote_profiles")
data class RemoteProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileName: String,
    val deviceType: String, // "TV", "AC", "Fan", "Projector", "STB", "Custom"
    val communicationType: String, // "WIFI" or "IR"
    val brand: String,
    val customTheme: String = "Frosted Glass",
    val gridColumns: Int = 3,
    val isFavorite: Boolean = false,
    val ipAddress: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "ir_device_mappings")
data class IrDeviceMapping(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileId: Int, // Relates to RemoteProfile ID (or fallback device)
    val buttonName: String, // e.g. "POWER", "VOL_UP", "CH_UP", "TEMP_UP"
    val customLabel: String? = null,
    val irHexCode: String, // e.g. "0x00FF38C7"
    val frequencyKhz: Int = 38
) : Serializable
