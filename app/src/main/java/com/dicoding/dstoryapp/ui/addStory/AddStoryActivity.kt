package com.dicoding.dstoryapp.ui.addStory

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.dicoding.dstoryapp.R
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.databinding.ActivityAddStoryBinding
import com.dicoding.dstoryapp.utils.ViewModelFactory
import com.dicoding.dstoryapp.utils.createCustomTempFile
import com.dicoding.dstoryapp.utils.reduceFileImage
import com.dicoding.dstoryapp.utils.uriToFile
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AddStoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddStoryBinding
    private var uploadImage: File? = null

    private val assStroryViewModel: AddStoryViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    private lateinit var currentPhotoPath: String

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startUploadPhoto()
            } else {
                Toast.makeText(
                    this,
                    "Permission Denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val launcherIntentCamera = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == RESULT_OK) {
            val file = File(currentPhotoPath)
            uploadImage = file
            binding.imagePlaceholder.setImageBitmap(BitmapFactory.decodeFile(file.path))
        }
    }

    private val launcherIntentGallery = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == RESULT_OK) {
            val selectedImage = it.data?.data
            selectedImage?.let { uri ->
                val file = uriToFile(uri, this)
                uploadImage = file
                binding.imagePlaceholder.setImageURI(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setActionBar()
        binding.progressBar.visibility = View.GONE

        setupButtons()
    }

    private fun setupButtons() {
        binding.btnUploadCamera.setOnClickListener { checkPermission(Manifest.permission.CAMERA) }
        binding.btnUploadGallery.setOnClickListener { pickPhotoFromGallery() }
        binding.btnUpload.setOnClickListener { uploadImage() }
    }

    private fun checkPermission(permission: String) {
        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                startUploadPhoto()
            }
            else -> {
                permissionLauncher.launch(permission)
            }
        }
    }

    private fun startUploadPhoto() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val file = createCustomTempFile(application)
        val uri = FileProvider.getUriForFile(
            this,
            "com.dicoding.dstoryapp",
            file
        )
        currentPhotoPath = file.absolutePath
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
        launcherIntentCamera.launch(intent)
    }

    private fun pickPhotoFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        launcherIntentGallery.launch(intent)
    }

    private fun uploadImage() {
        if (uploadImage != null) {
            binding.progressBar.visibility = View.VISIBLE
            val file = reduceFileImage(uploadImage as File)
            val imageMultipart = MultipartBody.Part.createFormData(
                "photo", file.name, file.asRequestBody("image/jpeg".toMediaType())
            )
            val description = binding.edItemDesc.text.toString()
                .toRequestBody("text/plain".toMediaType())

            assStroryViewModel.addStoryByToken(imageMultipart, description).observe(this) { result ->
                binding.progressBar.visibility = View.GONE
                when (result) {
                    is Result.Loading -> binding.progressBar.visibility = View.VISIBLE
                    is Result.Success -> {
                        Toast.makeText(this, "upload sukses", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    is Result.Error -> Toast.makeText(this, "upload failed", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(this, "required image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setActionBar() {
        supportActionBar?.setBackgroundDrawable(ContextCompat.getDrawable(this, R.drawable.white_bg_action_bar))
        supportActionBar?.elevation = 0f
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayShowCustomEnabled(true)
        supportActionBar?.apply {
            val textView = TextView(this@AddStoryActivity).apply {
                text = context.getString(R.string.kembali)
                textSize = 16f
                setTypeface(typeface, Typeface.NORMAL)
                setTextColor(ContextCompat.getColor(context, R.color.black))
                setBackgroundColor(ContextCompat.getColor(context, R.color.white))
                gravity = Gravity.START
            }
            setCustomView(
                textView,
                ActionBar.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT,
                    ActionBar.LayoutParams.WRAP_CONTENT,
                    Gravity.START
                )

            )
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}