package com.example.torchapp

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var isTorchOn = false
    private lateinit var btnTorch: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnTorch = findViewById(R.id.btnTorch)
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager

        try {
            cameraId = cameraManager.cameraIdList.firstOrNull()
        } catch (e: CameraAccessException) {
            Toast.makeText(this, "Camera access failed", Toast.LENGTH_SHORT).show()
        }

        btnTorch.setOnClickListener {
            toggleTorch()
        }
    }

    private fun toggleTorch() {
        val id = cameraId
        if (id == null) {
            Toast.makeText(this, "Flashlight not available", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            isTorchOn = !isTorchOn
            cameraManager.setTorchMode(id, isTorchOn)
            btnTorch.text = if (isTorchOn) "Torch OFF" else "Torch ON"
        } catch (e: CameraAccessException) {
            Toast.makeText(this, "Unable to toggle torch", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStop() {
        super.onStop()
        cameraId?.let { id ->
            try {
                cameraManager.setTorchMode(id, false)
                isTorchOn = false
                btnTorch.text = "Torch ON"
            } catch (_: CameraAccessException) {
            }
        }
    }
}
