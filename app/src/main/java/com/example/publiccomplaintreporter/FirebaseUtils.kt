package com.example.publiccomplaintreporter

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import org.json.JSONObject
import android.util.Log

/**
 * Simple helper to initialize Firebase and provide instances for Firestore and Storage.
 * Call FirebaseUtils.init(context) once (for example from an Activity onCreate).
 */
object FirebaseUtils {
    private var initialized = false
    private var fallbackAppName: String? = null

    fun init(context: Context) {
        if (!initialized) {
            // Try the default automatic initialization first (requires google-services plugin generated resources).
            var app = FirebaseApp.initializeApp(context)
            if (app == null) {
                // Fallback: try to read a packaged google-services.json from assets and initialize programmatically.
                try {
                    val json = context.assets.open("google-services.json").bufferedReader().use { it.readText() }
                    val root = JSONObject(json)
                    val projectInfo = root.optJSONObject("project_info")
                    val projectId = projectInfo?.optString("project_id") ?: ""
                    var storageBucket = projectInfo?.optString("storage_bucket") ?: ""

                    val client = root.getJSONArray("client").getJSONObject(0)
                    val clientInfo = client.getJSONObject("client_info")
                    val applicationId = clientInfo.optString("mobilesdk_app_id")
                    val apiKey = client.getJSONArray("api_key").getJSONObject(0).optString("current_key")

                    if (applicationId.isNotEmpty() && apiKey.isNotEmpty()) {
                        // Normalize storage bucket: many consoles use either
                        // '<project>.appspot.com' or '<project>.firebasestorage.app'.
                        // Firebase Storage expects a bucket name like '<project>.appspot.com'.
                        if (storageBucket.contains(".firebasestorage.app")) {
                            storageBucket = storageBucket.replace(".firebasestorage.app", ".appspot.com")
                        }
                        if (storageBucket.isEmpty() && projectId.isNotEmpty()) {
                            storageBucket = "$projectId.appspot.com"
                        }

                        val options = FirebaseOptions.Builder()
                            .setApiKey(apiKey)
                            .setApplicationId(applicationId)
                            .setProjectId(projectId)
                            .setStorageBucket(storageBucket)
                            .build()

                        app = FirebaseApp.initializeApp(context, options)
                        Log.i("FirebaseUtils", "Programmatic Firebase init — storageBucket=$storageBucket, projectId=$projectId")
                    }
                } catch (e: Exception) {
                    Log.w("FirebaseUtils", "Programmatic Firebase init failed: ${e.message}")
                    // ignore: either no asset present or parsing failed
                }
            }

            // If automatic initialization succeeded earlier, log the configured bucket
            if (app != null) {
                try {
                    val bucket = app.options.storageBucket
                    Log.i("FirebaseUtils", "Firebase initialized successfully. storageBucket=${bucket}")

                    // If the configured bucket uses the newer '*.firebasestorage.app' host,
                    // also create a fallback FirebaseApp that uses an '*.appspot.com' bucket name.
                    // Some Storage endpoints and SDK behaviors expect an appspot.com bucket.
                    if (!bucket.isNullOrEmpty() && bucket.contains(".firebasestorage.app")) {
                        try {
                            val corrected = bucket.replace(".firebasestorage.app", ".appspot.com")
                            // Only create a fallback once
                            if (fallbackAppName == null) {
                                val correctedOptions = FirebaseOptions.Builder()
                                    .setApiKey(app.options.apiKey)
                                    .setApplicationId(app.options.applicationId)
                                    .setProjectId(app.options.projectId)
                                    .setStorageBucket(corrected)
                                    .build()

                                // Use an explicit name for the fallback app
                                val name = "fallback"
                                FirebaseApp.initializeApp(context, correctedOptions, name)
                                fallbackAppName = name
                                Log.i("FirebaseUtils", "Created fallback FirebaseApp with storageBucket=$corrected (name=$name)")
                            }
                        } catch (t: Throwable) {
                            Log.w("FirebaseUtils", "Could not create fallback FirebaseApp: ${t.message}")
                        }
                    }
                } catch (t: Throwable) {
                    Log.i("FirebaseUtils", "Firebase initialized but could not read storageBucket: ${t.message}")
                }
            }

            initialized = app != null
        }
    }

    fun firestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    fun storageRef(): StorageReference {
        return try {
            if (fallbackAppName != null) {
                val fb = FirebaseApp.getInstance(fallbackAppName!!)
                FirebaseStorage.getInstance(fb).reference
            } else {
                FirebaseStorage.getInstance().reference
            }
        } catch (t: Throwable) {
            Log.w("FirebaseUtils", "Falling back to default FirebaseStorage instance: ${t.message}")
            FirebaseStorage.getInstance().reference
        }
    }
}
