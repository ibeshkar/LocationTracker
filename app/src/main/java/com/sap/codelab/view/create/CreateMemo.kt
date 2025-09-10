package com.sap.codelab.view.create

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModelProvider
import com.sap.codelab.R
import com.sap.codelab.databinding.ActivityCreateMemoBinding
import com.sap.codelab.utils.extensions.empty
import com.sap.codelab.utils.location.NotificationHelper
import com.sap.codelab.utils.location.PermissionHelper
import com.sap.codelab.view.map.MapActivity

/**
 * Activity that allows a user to create a new Memo.
 */
internal class CreateMemo : AppCompatActivity() {

    private lateinit var binding: ActivityCreateMemoBinding
    private lateinit var model: CreateMemoViewModel

    private var pickedLat: Double? = null
    private var pickedLng: Double? = null

    private val requestFineLocation = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) openMapActivity()
        else Toast.makeText(
            this,
            "Location permission required to pick a place",
            Toast.LENGTH_SHORT
        ).show()
    }

    private val requestPostNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    private val pickLocationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.let { pickLocation(it) }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateMemoBinding.inflate(layoutInflater)
        NotificationHelper.ensureChannels(this)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        model = ViewModelProvider(this)[CreateMemoViewModel::class.java]

        binding.contentCreateMemo.btnPickLocation.setOnClickListener {
            if (PermissionHelper.hasFine(this)) {
                openMapActivity()
            } else {
                requestFineLocation.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    private fun openMapActivity() {
        pickLocationLauncher.launch(Intent(this, MapActivity::class.java))
    }

    private fun pickLocation(data: Intent) {
        pickedLat = data.getDoubleExtra("latitude", 0.0)
        pickedLng = data.getDoubleExtra("longitude", 0.0)
        if (pickedLat != null && pickedLng != null) {
            binding.contentCreateMemo.tvCoords.text =
                getString(R.string.selected_location_text).format(pickedLat, pickedLng)
        } else {
            binding.contentCreateMemo.tvCoords.text =
                getString(R.string.no_location_picked_title)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_create_memo, menu)
        return true
    }

    /**
     * Handles actionbar interactions.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_save -> {
                if (!PermissionHelper.hasPostNotifications(this)) {
                    requestPostNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                }

                ensureBackgroundLocationThenSave()

                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun ensureBackgroundLocationThenSave() {
        if (pickedLat == null || pickedLng == null) {
            binding.contentCreateMemo.tvCoords.text =
                getString(R.string.no_location_picked_title)
            return
        }

        // If Android 10+ and missing background, run separate flow
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !PermissionHelper.hasBackground(this)) {
            showBackgroundLocationRationale()
            return
        }

        saveMemo()
    }


    /**
     * Saves the memo if the input is valid; otherwise shows the corresponding error messages.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun saveMemo() {
        binding.contentCreateMemo.run {
            model.updateMemo(
                memoTitle.text.toString(),
                memoDescription.text.toString(),
                pickedLat!!,
                pickedLng!!
            )
            if (model.isMemoValid()) {
                model.saveMemo()
                setResult(RESULT_OK)
                finish()
            } else {
                memoTitleContainer.error =
                    getErrorMessage(model.hasTitleError(), R.string.memo_title_empty_error)
                memoDescription.error =
                    getErrorMessage(model.hasTextError(), R.string.memo_text_empty_error)
            }
        }
    }

    /**
     * Returns the error message if there is an error, or an empty string otherwise.
     *
     * @param hasError          - whether there is an error.
     * @param errorMessageResId - the resource id of the error message to show.
     * @return the error message if there is an error, or an empty string otherwise.
     */
    private fun getErrorMessage(hasError: Boolean, @StringRes errorMessageResId: Int): String {
        return if (hasError) {
            getString(errorMessageResId)
        } else {
            String.empty()
        }
    }

    private fun showBackgroundLocationRationale() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.allow_background_location))
            .setMessage(getString(R.string.in_app_permissions_desc))
            .setPositiveButton(getString(R.string.open_settings_caption)) { _, _ -> openAppSettings() }
            .setNegativeButton(getString(R.string.not_now_caption), null)
            .show()
    }

    private fun openAppSettings() {
        val uri = Uri.fromParts(getString(R.string.package_title), packageName, null)
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
    }
}
