package com.aatorque.stats

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import java.io.IOException
import java.util.Locale
import java.util.UUID
import kotlin.concurrent.thread

/** Read-only SAE J1979 polling over a paired ELM327 SPP adapter. No ECU write commands are sent. */
class ObdForegroundService : Service() {
    @Volatile private var running = false
    @Volatile private var socket: BluetoothSocket? = null
    private var worker: Thread? = null
    private val sppUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(NotificationChannel("stinger_obd", "Conexión OBD2", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = Notification.Builder(this, "stinger_obd")
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle("Stinger GT Performance")
            .setContentText("Lectura OBD2 activa · solo lectura")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(83, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
        } else {
            startForeground(83, notification)
        }
    }

    @SuppressLint("MissingPermission")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val address = intent?.getStringExtra(EXTRA_ADDRESS)
        if (address.isNullOrBlank()) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        closeSocket()
        running = true
        worker = thread(name = "Stinger-ELM327", isDaemon = true) { connectAndPoll(address) }
        return START_NOT_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun connectAndPoll(address: String) {
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter() ?: throw IOException("Bluetooth no disponible")
            val device = adapter.getRemoteDevice(address)
            socket = device.createRfcommSocketToServiceRecord(sppUuid).also { it.connect() }
            socket?.soTimeout = 900
            setConnection(true)
            listOf("ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0").forEach { command(it) }
            val supported = mutableMapOf<Int, Long>()
            for (base in listOf(0x00, 0x20, 0x40, 0x60)) {
                val response = command(String.format(Locale.US, "01%02X", base))
                val marker = String.format(Locale.US, "41%02X", base)
                val data = response.replace(Regex("[^0-9A-F]"), "").substringAfter(marker, "").take(8)
                if (data.length == 8) supported[base] = data.toLong(16)
            }
            while (running && socket?.isConnected == true) {
                val rpm = if (supports(supported, 0x0C)) readPid(0x0C)?.let { ((it[0] * 256 + it[1]) / 4.0).toInt().toString() } else null
                val speed = if (supports(supported, 0x0D)) readPid(0x0D)?.get(0)?.toString() else null
                val coolant = if (supports(supported, 0x05)) readPid(0x05)?.get(0)?.let { (it - 40).toString() } else null
                val oil = if (supports(supported, 0x5C)) readPid(0x5C)?.get(0)?.let { (it - 40).toString() } else null
                val mapKpa = if (supports(supported, 0x0B)) readPid(0x0B)?.get(0) else null
                val baroKpa = if (supports(supported, 0x33)) readPid(0x33)?.get(0) else null
                val boost = if (mapKpa != null && baroKpa != null) String.format(Locale("es", "ES"), "%.2f", (mapKpa - baroKpa) / 100.0) else null
                val values = StingerPrefs.store(this).edit()
                values.putBoolean("obd_connected", true)
                values.putString("obd_rpm", rpm ?: "—")
                values.putString("obd_speed", speed ?: "—")
                values.putString("obd_coolant", coolant ?: "—")
                values.putString("obd_oil", oil ?: "—")
                values.putString("obd_boost", boost ?: "—")
                values.putLong("obd_last_update", System.currentTimeMillis())
                values.apply()
                Thread.sleep(300)
            }
        } catch (_: SecurityException) {
            setConnection(false)
        } catch (_: Exception) {
            setConnection(false)
        } finally {
            closeSocket()
            setConnection(false)
            stopSelf()
        }
    }

    private fun supports(bitmapPages: Map<Int, Long>, pid: Int): Boolean {
        val base = ((pid - 1) / 32) * 32
        val bitmap = bitmapPages[base] ?: return false
        val bit = 32 - (pid - base)
        return bit in 0..31 && (bitmap and (1L shl bit)) != 0L
    }

    private fun readPid(pid: Int): List<Int>? {
        val response = command(String.format(Locale.US, "01%02X", pid))
        val marker = String.format(Locale.US, "41%02X", pid)
        val hex = response.replace(Regex("[^0-9A-F]"), "")
        val start = hex.indexOf(marker)
        if (start < 0 || hex.length < start + marker.length + 2) return null
        val bytes = hex.substring(start + marker.length).chunked(2).takeWhile { it.length == 2 }
        return bytes.mapNotNull { it.toIntOrNull(16) }.takeIf { it.isNotEmpty() }
    }

    private fun command(value: String): String {
        val active = socket ?: return ""
        val output = active.outputStream
        val input = active.inputStream
        val result = StringBuilder()
        return try {
            output.write((value + "\r").toByteArray(Charsets.US_ASCII))
            output.flush()
            val deadline = System.currentTimeMillis() + 1800
            while (System.currentTimeMillis() < deadline) {
                try {
                    val char = input.read()
                    if (char < 0 || char.toChar() == '>') break
                    result.append(char.toChar().uppercaseChar())
                } catch (_: java.net.SocketTimeoutException) {
                    break
                }
            }
            result.toString()
        } catch (_: Exception) {
            ""
        }
    }

    private fun setConnection(connected: Boolean) {
        StingerPrefs.store(this).edit().putBoolean("obd_connected", connected).apply()
    }

    private fun closeSocket() {
        try { socket?.close() } catch (_: Exception) { }
        socket = null
    }

    override fun onDestroy() {
        running = false
        closeSocket()
        setConnection(false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val EXTRA_ADDRESS = "bluetooth_address"
    }
}
