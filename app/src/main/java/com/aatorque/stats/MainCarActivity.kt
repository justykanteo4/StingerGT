package com.aatorque.stats

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.apps.auto.sdk.CarActivity
import androidx.activity.ComponentActivity

class MainCarActivity : CarActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent { AndroidAutoDashboard() }
        })
        setIgnoreConfigChanges(0xFFFF)
    }

    companion object {
        const val MENU_DASHBOARD = "dashboard"
        const val MENU_CREDITS = "credits"
        const val MENU_STOPWATCH = "stopwatch"
    }
}

class PhoneMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(5, 7, 6)
        window.navigationBarColor = android.graphics.Color.rgb(5, 7, 6)
        setContent { StingerTheme { PhoneHome(this) { requestObdConnection() } } }
    }

    private fun requestObdConnection() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 83)
            return
        }
        showPairedAdapters()
    }

    @Suppress("MissingPermission")
    private fun showPairedAdapters() {
        val adapter = BluetoothAdapter.getDefaultAdapter()
        if (adapter == null) {
            Toast.makeText(this, "Este móvil no ofrece Bluetooth clásico.", Toast.LENGTH_LONG).show()
            return
        }
        val devices = try { adapter.bondedDevices.toList() } catch (_: SecurityException) { emptyList() }
        if (devices.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Empareja el ELM327")
                .setMessage("Vincula primero el adaptador ELM327 desde los ajustes Bluetooth del móvil y vuelve a conectar.")
                .setPositiveButton("Abrir Bluetooth") { _, _ -> startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
                .setNegativeButton("Cancelar", null)
                .show()
            return
        }
        val labels = devices.map { "${it.name ?: "ELM327"} · ${it.address}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Selecciona el adaptador OBD2")
            .setItems(labels) { _, index ->
                val service = Intent(this, ObdForegroundService::class.java)
                    .putExtra(ObdForegroundService.EXTRA_ADDRESS, devices[index].address)
                ContextCompat.startForegroundService(this, service)
                Toast.makeText(this, "Conectando al ELM327…", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 83 && grantResults.firstOrNull() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            showPairedAdapters()
        } else if (requestCode == 83) {
            Toast.makeText(this, "Hace falta permiso Bluetooth para conectarse al ELM327.", Toast.LENGTH_LONG).show()
        }
    }
}
