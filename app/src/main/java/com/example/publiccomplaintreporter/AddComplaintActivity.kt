package com.example.publiccomplaintreporter

import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.util.Log
import com.google.firebase.firestore.SetOptions
import java.util.*

/**
 * Activity for creating and uploading a new complaint with an image.
 */
class AddComplaintActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_CODE_PICK_IMAGE = 1001
        private const val REQUEST_CODE_READ_STORAGE = 2001
    }

    private var selectedImageUri: Uri? = null

    private lateinit var ivPreview: ImageView
    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etLocation: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnSelectImage: Button
    private lateinit var btnSubmit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseUtils.init(this)
        setContentView(R.layout.activity_add_complaint)

        ivPreview = findViewById(R.id.ivPreview)
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etLocation = findViewById(R.id.etLocation)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        btnSubmit = findViewById(R.id.btnSubmit)

        // Populate categories simple list
        val categories = listOf("Water Leak", "Broken Road", "Trash", "Electricity", "Other")
        spinnerCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        btnSelectImage.setOnClickListener { checkPermissionAndPickImage() }

        btnSubmit.setOnClickListener { submitComplaint() }
    }

    private fun checkPermissionAndPickImage() {
        // For Android 13+ (API 33) apps should request READ_MEDIA_IMAGES, but we request READ_EXTERNAL_STORAGE for simplicity
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE), REQUEST_CODE_READ_STORAGE)
        } else {
            pickImageFromGallery()
        }
    }

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_READ_STORAGE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickImageFromGallery()
            } else {
                Toast.makeText(this, "Permission required to pick image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK) {
            selectedImageUri = data?.data
            if (selectedImageUri != null) {
                ivPreview.setImageURI(selectedImageUri)
            }
        }
    }

    private fun submitComplaint() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val category = spinnerCategory.selectedItem?.toString() ?: "Other"

        if (title.isEmpty()) { etTitle.error = "Required"; return }
        if (description.isEmpty()) { etDescription.error = "Required"; return }
        if (location.isEmpty()) { etLocation.error = "Required"; return }
        if (selectedImageUri == null) { Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show(); return }

        val progress = ProgressDialog(this)
        progress.setMessage("Uploading complaint...")
        progress.setCancelable(false)
        progress.show()

        // Create a new document reference with generated id so we can use the id for storage file name
        val db = FirebaseUtils.firestore()
        val docRef = db.collection("complaints").document()
        val docId = docRef.id

        // Storage path: complaint_images/{docId}.jpg
        val storageRef = FirebaseUtils.storageRef().child("complaint_images/$docId.jpg")

        selectedImageUri?.let { uri ->
            val uploadTask = storageRef.putFile(uri)
            uploadTask.addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    val complaint = Complaint(
                        id = docId,
                        title = title,
                        description = description,
                        location = location,
                        category = category,
                        imageUrl = downloadUri.toString(),
                        status = "Pending",
                        timestamp = System.currentTimeMillis()
                    )

                    // Save to Firestore
                    docRef.set(complaint, SetOptions.merge())
                        .addOnSuccessListener {
                            progress.dismiss()
                            Toast.makeText(this, "Complaint submitted", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener { e ->
                            progress.dismiss()
                            Toast.makeText(this, "Failed to save complaint: ${e.message}", Toast.LENGTH_LONG).show()
                        }

                }.addOnFailureListener { e ->
                    progress.dismiss()
                        Log.e("AddComplaint", "Failed to get image URL", e)
                        Toast.makeText(this, "Failed to get image URL: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }.addOnFailureListener { e ->
                progress.dismiss()
                    Log.e("AddComplaint", "Image upload failed", e)
                    Toast.makeText(this, "Image upload failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
