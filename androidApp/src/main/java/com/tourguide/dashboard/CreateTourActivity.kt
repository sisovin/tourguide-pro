package com.tourguide.dashboard

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.tourguide.R
import kotlinx.coroutines.launch

class CreateTourActivity : AppCompatActivity() {

    private lateinit var editTextTitle: TextInputEditText
    private lateinit var editTextDescription: TextInputEditText
    private lateinit var editTextLocation: TextInputEditText
    private lateinit var editTextPrice: TextInputEditText
    private lateinit var editTextDuration: TextInputEditText
    private lateinit var editTextMaxParticipants: TextInputEditText
    private lateinit var buttonSelectLocation: MaterialButton
    private lateinit var buttonSelectImages: MaterialButton
    private lateinit var buttonCreateTour: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var gridViewImages: GridView

    private val viewModel: CreateTourViewModel by viewModels()
    private val selectedImages = mutableListOf<Uri>()

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let { data ->
                val clipData = data.clipData
                if (clipData != null) {
                    // Multiple images selected
                    for (i in 0 until clipData.itemCount) {
                        val uri = clipData.getItemAt(i).uri
                        selectedImages.add(uri)
                    }
                } else {
                    // Single image selected
                    data.data?.let { uri ->
                        selectedImages.add(uri)
                    }
                }
                updateImageGrid()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_tour)

        initializeViews()
        setupListeners()
        observeViewModel()
    }

    private fun initializeViews() {
        editTextTitle = findViewById(R.id.editTextTitle)
        editTextDescription = findViewById(R.id.editTextDescription)
        editTextLocation = findViewById(R.id.editTextLocation)
        editTextPrice = findViewById(R.id.editTextPrice)
        editTextDuration = findViewById(R.id.editTextDuration)
        editTextMaxParticipants = findViewById(R.id.editTextMaxParticipants)
        buttonSelectLocation = findViewById(R.id.buttonSelectLocation)
        buttonSelectImages = findViewById(R.id.buttonSelectImages)
        buttonCreateTour = findViewById(R.id.buttonCreateTour)
        progressBar = findViewById(R.id.progressBar)
        gridViewImages = findViewById(R.id.gridViewImages)
    }

    private fun setupListeners() {
        buttonSelectLocation.setOnClickListener {
            // TODO: Implement location picker (could use Google Places API or map picker)
            Toast.makeText(this, "Location picker not implemented yet", Toast.LENGTH_SHORT).show()
        }

        buttonSelectImages.setOnClickListener {
            openImagePicker()
        }

        buttonCreateTour.setOnClickListener {
            createTour()
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        imagePickerLauncher.launch(Intent.createChooser(intent, "Select Images"))
    }

    private fun updateImageGrid() {
        val adapter = ImageAdapter(this, selectedImages)
        gridViewImages.adapter = adapter
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                buttonCreateTour.isEnabled = !isLoading
            }
        }

        lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Toast.makeText(this@CreateTourActivity, it, Toast.LENGTH_LONG).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.tourCreated.collect { created ->
                if (created) {
                    Toast.makeText(this@CreateTourActivity, "Tour created successfully!", Toast.LENGTH_SHORT).show()
                    finish() // Close activity and return to dashboard
                }
            }
        }
    }

    private fun createTour() {
        val title = editTextTitle.text.toString().trim()
        val description = editTextDescription.text.toString().trim()
        val location = editTextLocation.text.toString().trim()
        val price = editTextPrice.text.toString().toDoubleOrNull()
        val duration = editTextDuration.text.toString().toIntOrNull()
        val maxParticipants = editTextMaxParticipants.text.toString().toIntOrNull()

        // Basic validation
        if (title.isEmpty()) {
            editTextTitle.error = "Title is required"
            return
        }

        if (description.isEmpty()) {
            editTextDescription.error = "Description is required"
            return
        }

        if (location.isEmpty()) {
            editTextLocation.error = "Location is required"
            return
        }

        if (price == null || price <= 0) {
            editTextPrice.error = "Valid price is required"
            return
        }

        if (duration == null || duration <= 0) {
            editTextDuration.error = "Valid duration is required"
            return
        }

        if (maxParticipants == null || maxParticipants <= 0) {
            editTextMaxParticipants.error = "Valid max participants is required"
            return
        }

        // Create tour data
        val tourData = mapOf(
            "title" to title,
            "description" to description,
            "location" to location,
            "latitude" to 0.0, // TODO: Get from location picker
            "longitude" to 0.0, // TODO: Get from location picker
            "price" to price,
            "duration" to duration,
            "maxParticipants" to maxParticipants,
            "multimedia" to emptyList<String>() // TODO: Upload images first
        )

        viewModel.createTour(tourData)
    }
}
