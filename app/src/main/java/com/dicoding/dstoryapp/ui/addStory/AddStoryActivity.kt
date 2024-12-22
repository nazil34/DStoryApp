package com.dicoding.dstoryapp.ui.addStory

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.dicoding.dstoryapp.R
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.data.local.StorySession
import com.dicoding.dstoryapp.data.remote.response.LoginResult
import com.dicoding.dstoryapp.databinding.ActivityAddStoryBinding
import com.dicoding.dstoryapp.ui.main.MainActivity
import com.dicoding.dstoryapp.utils.createCustomTempFile
import com.dicoding.dstoryapp.utils.reduceFileImage
import com.dicoding.dstoryapp.utils.uriToFile
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AddStoryActivity : AppCompatActivity() {

    private var _binding: ActivityAddStoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var currentPhotoPath: String
    private var getFile: File? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAddStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Menampilkan tombol kembali dan mengatur judul ActionBar
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)  // Tombol kembali
            "Post Story"  // Judul ActionBar
            setBackgroundDrawable(ContextCompat.getDrawable(this@AddStoryActivity, R.color.white)) // Perbaikan di sini
        }

        val user: LoginResult = StorySession(this).getToken()
        val factory: AddStoryViewModelFactory = AddStoryViewModelFactory.getInstance(this)
        val viewModel: AddStoryViewModel by viewModels {
            factory
        }

        if (!allPermissionsGranted()) {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }

        binding.progressBar.visibility = View.GONE

        binding.apply {
            btnUploadCamera.setOnClickListener {
                @SuppressLint("QueryPermissionsNeeded")
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                intent.resolveActivity(packageManager)

                createCustomTempFile(application).also {
                    val photoURI: Uri = FileProvider.getUriForFile(
                        this@AddStoryActivity,
                        "com.dicoding.dstoryapp",
                        it
                    )
                    currentPhotoPath = it.absolutePath
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                    launcherIntentCamera.launch(intent)
                }
            }

            btnUploadGallery.setOnClickListener {
                val intent = Intent()
                intent.action = Intent.ACTION_GET_CONTENT
                intent.type = "image/*"
                val chooser = Intent.createChooser(intent, "Choose a Picture")
                launcherIntentGallery.launch(chooser)
            }

            btnUpload.setOnClickListener {
                if (getFile != null && edItemDesc.text.toString().isNotEmpty()) {
                    val file = reduceFileImage(getFile as File)
                    val description = edItemDesc.text.toString().toRequestBody("text/plain".toMediaType())
                    val requestImageFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                    val imageMultipart: MultipartBody.Part = MultipartBody.Part.createFormData(
                        "photo",
                        file.name,
                        requestImageFile
                    )

                    viewModel.addNewStory("Bearer ${user.token}", imageMultipart, description)
                        .observe(this@AddStoryActivity) {
                            if (it != null) {
                                when (it) {
                                    is Result.Loading -> {
                                        binding.progressBar.visibility = View.VISIBLE
                                    }
                                    is Result.Success -> {
                                        binding.progressBar.visibility = View.GONE
                                        val intent = Intent(this@AddStoryActivity, MainActivity::class.java)
                                        intent.flags =
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                                        startActivity(intent)
                                        finish()
                                        Toast.makeText(
                                            this@AddStoryActivity,
                                            "Post Story Berhasil",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    is Result.Error -> {
                                        binding.progressBar.visibility = View.GONE
                                        Toast.makeText(
                                            this@AddStoryActivity,
                                            "Post Story Gagal",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                } else {
                    Toast.makeText(
                        this@AddStoryActivity,
                        "Anda harus melengkapi semua form",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (!allPermissionsGranted()) {
                Toast.makeText(
                    this,
                    "Tidak ada izin",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    private val launcherIntentCamera = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == RESULT_OK) {
            val myFile = File(currentPhotoPath)
            getFile = myFile
            val result = com.dicoding.dstoryapp.utils.rotateBitmap(
                BitmapFactory.decodeFile(getFile?.path)
            )
            binding.imagePlaceholder.setImageBitmap(result)
        }
    }

    private val launcherIntentGallery = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == RESULT_OK) {
            val selectedImg: Uri = it.data?.data as Uri
            val myFile = uriToFile(selectedImg, this@AddStoryActivity)
            getFile = myFile
            binding.imagePlaceholder.setImageURI(selectedImg)
        }
    }

    companion object {
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
        private const val REQUEST_CODE_PERMISSIONS = 10
    }
}
