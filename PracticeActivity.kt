package vn.gdqpan.akcheck

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.SurfaceTexture
import android.hardware.usb.UsbDevice
import android.os.Bundle
import android.view.KeyEvent
import android.view.TextureView
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.herohan.uvcapp.CameraHelper
import com.herohan.uvcapp.ICameraHelper
import vn.gdqpan.akcheck.databinding.ActivityPracticeBinding

class PracticeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPracticeBinding
    private lateinit var db: DatabaseHelper
    private lateinit var soundManager: SoundManager

    private var cameraHelper: ICameraHelper? = null
    private var isUsbCameraOpen = false
    private var currentZoom = 1.0f
    private var isOfficialMode = false
    private var students: List<Student> = emptyList()
    private var selectedStudentId: Long = -1L

    private val prefs by lazy { getSharedPreferences("ak_check_cal", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPracticeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        soundManager = SoundManager(this)

        binding.crosshairOverlay.offsetX = prefs.getFloat("cal_x", 0f)
        binding.crosshairOverlay.offsetY = prefs.getFloat("cal_y", 0f)
        updateCalLabel()

        selectedStudentId = intent.getLongExtra("student_id", -1L)
        if (selectedStudentId != -1L) {
            isOfficialMode = true
        }

        setupControls()
        loadStudentsSpinner()
        updateModeUI()
        requestCameraPermissionAndInitUsb()
    }

    private fun setupControls() {
        binding.btnBackMenu.setOnClickListener { finish() }

        binding.btnFreeMode.setOnClickListener {
            isOfficialMode = false
            updateModeUI()
            Toast.makeText(this, "Chế độ Bắn tập tự do (không lưu điểm)", Toast.LENGTH_SHORT).show()
        }

        binding.btnStartOfficial.setOnClickListener {
            if (students.isEmpty()) {
                Toast.makeText(this, "Vui lòng thêm học sinh ở mục Quản lý - Thống kê", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            isOfficialMode = !isOfficialMode
            updateModeUI()
        }

        binding.seekZoom.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentZoom = 1.0f + (progress / 10.0f)
                binding.tvZoomLabel.text = String.format("Zoom: %.1fx", currentZoom)
                binding.uvcTextureView.scaleX = currentZoom
                binding.uvcTextureView.scaleY = currentZoom
                binding.ivFallbackTarget.scaleX = currentZoom
                binding.ivFallbackTarget.scaleY = currentZoom
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        val step = 6f
        binding.btnCalUp.setOnClickListener { nudgeCrosshair(0f, -step) }
        binding.btnCalDown.setOnClickListener { nudgeCrosshair(0f, step) }
        binding.btnCalLeft.setOnClickListener { nudgeCrosshair(-step, 0f) }
        binding.btnCalRight.setOnClickListener { nudgeCrosshair(step, 0f) }
        binding.btnCalReset.setOnClickListener {
            binding.crosshairOverlay.offsetX = 0f
            binding.crosshairOverlay.offsetY = 0f
            saveCal()
        }

        binding.btnManualFire.setOnClickListener { triggerShot() }

        binding.uvcTextureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                if (isUsbCameraOpen) {
                    cameraHelper?.addSurface(surface, false)
                }
            }
            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                cameraHelper?.removeSurface(surface)
                return true
            }
            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
        }
    }

    private fun nudgeCrosshair(dx: Float, dy: Float) {
        val maxOff = 220f
        binding.crosshairOverlay.offsetX = (binding.crosshairOverlay.offsetX + dx).coerceIn(-maxOff, maxOff)
        binding.crosshairOverlay.offsetY = (binding.crosshairOverlay.offsetY + dy).coerceIn(-maxOff, maxOff)
        saveCal()
    }

    private fun saveCal() {
        prefs.edit()
            .putFloat("cal_x", binding.crosshairOverlay.offsetX)
            .putFloat("cal_y", binding.crosshairOverlay.offsetY)
            .apply()
        updateCalLabel()
    }

    private fun updateCalLabel() {
        val x = binding.crosshairOverlay.offsetX.toInt()
        val y = binding.crosshairOverlay.offsetY.toInt()
        binding.tvCalLabel.text = "Hiệu chỉnh (+) $x, $y"
    }

    private fun loadStudentsSpinner() {
        students = db.getAllStudents()
        val labels = if (students.isEmpty()) {
            listOf("Chưa có học sinh")
        } else {
            students.map { "${it.name} (${it.className}) • ${it.shots.size} phát" }
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        binding.spinnerShooter.adapter = adapter

        val selIdx = students.indexOfFirst { it.id == selectedStudentId }
        if (selIdx >= 0) {
            binding.spinnerShooter.setSelection(selIdx)
        } else if (students.isNotEmpty()) {
            selectedStudentId = students[0].id
        }

        binding.spinnerShooter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in students.indices) {
                    selectedStudentId = students[position].id
                    updateModeUI()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun updateModeUI() {
        val st = students.firstOrNull { it.id == selectedStudentId }
        if (isOfficialMode && st != null) {
            binding.btnStartOfficial.text = "Kết thúc"
            binding.tvModeStatus.text = "ĐANG TÍNH ĐIỂM: ${st.name} (${st.className}) — Không giới hạn số lần bắn"
        } else {
            binding.btnStartOfficial.text = "Bắt đầu"
            binding.tvModeStatus.text = "Chế độ: Bắn tập tự do (không lưu kết quả)"
        }
    }

    private fun requestCameraPermissionAndInitUsb() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 101)
        } else {
            initUsbCameraHelper()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            initUsbCameraHelper()
        }
    }

    private fun initUsbCameraHelper() {
        cameraHelper = CameraHelper().apply {
            setStateCallback(object : ICameraHelper.StateCallback {
                override fun onAttach(device: UsbDevice) {
                    runOnUiThread { binding.tvUsbStatus.text = "USB-C: Đang kết nối..." }
                    selectDevice(device)
                }

                override fun onDeviceOpen(device: UsbDevice, isFirstOpen: Boolean) {
                    openCamera()
                }

                override fun onCameraOpen(device: UsbDevice) {
                    isUsbCameraOpen = true
                    startPreview()
                    runOnUiThread {
                        binding.ivFallbackTarget.visibility = View.GONE
                        binding.uvcTextureView.visibility = View.VISIBLE
                        binding.tvUsbStatus.text = "USB-C: ĐÃ KẾT NỐI"
                        binding.uvcTextureView.surfaceTexture?.let { st ->
                            addSurface(st, false)
                        }
                    }
                }

                override fun onCameraClose(device: UsbDevice) {
                    isUsbCameraOpen = false
                    runOnUiThread {
                        binding.uvcTextureView.surfaceTexture?.let { st -> removeSurface(st) }
                        binding.uvcTextureView.visibility = View.GONE
                        binding.ivFallbackTarget.visibility = View.VISIBLE
                        binding.tvUsbStatus.text = "USB-C: Ngắt kết nối"
                    }
                }

                override fun onDeviceClose(device: UsbDevice) {}
                override fun onDetach(device: UsbDevice) {
                    runOnUiThread { binding.tvUsbStatus.text = "USB-C: Đã rút camera" }
                }
                override fun onCancel(device: UsbDevice) {}
            })
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event?.repeatCount == 0) {
                triggerShot()
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun captureCurrentFrame(): Bitmap {
        val w = binding.cameraContainer.width.coerceAtLeast(320)
        val h = binding.cameraContainer.height.coerceAtLeast(240)
        if (isUsbCameraOpen && binding.uvcTextureView.isAvailable) {
            val raw = binding.uvcTextureView.getBitmap(w, h)
            if (raw != null) return raw
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        binding.ivFallbackTarget.draw(canvas)
        return bmp
    }

    private fun triggerShot() {
        val frame = captureCurrentFrame()
        val crossX = frame.width / 2f + binding.crosshairOverlay.offsetX
        val crossY = frame.height / 2f + binding.crosshairOverlay.offsetY

        val eval = TargetScorer.evaluate(frame, crossX, crossY, currentZoom)

        binding.crosshairOverlay.detectedCenterX = eval.targetCenterX
        binding.crosshairOverlay.detectedCenterY = eval.targetCenterY
        binding.crosshairOverlay.ring10RadiusPx = eval.ring10Radius

        soundManager.playShotAndScore(eval.score)

        binding.ivShotSnapshot.setImageBitmap(eval.annotatedSnapshot)
        binding.tvScoreBanner.text = if (eval.score == 0) {
            "0 ĐIỂM — TRƯỢT BIA (${eval.directionHint})"
        } else {
            "${eval.score} ĐIỂM — ${eval.directionHint}"
        }
        binding.tvLastShotInfo.text = "Điểm: ${eval.score} • ${eval.directionHint}"

        if (isOfficialMode && selectedStudentId != -1L) {
            db.addShot(selectedStudentId, eval.score)
            loadStudentsSpinner()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.releasePlayers()
        cameraHelper?.release()
    }
}
