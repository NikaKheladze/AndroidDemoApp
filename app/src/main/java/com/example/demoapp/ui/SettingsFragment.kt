package com.example.demoapp.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.demoapp.R
import com.example.demoapp.data.model.Item
import com.example.demoapp.databinding.FragmentSettingsBinding
import com.example.demoapp.db.DatabaseHelper
import com.example.demoapp.utils.NotificationHelper
import java.util.UUID

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        databaseHelper = DatabaseHelper(requireContext())
        updateDataCount()

        binding.btnAddSampleData.setOnClickListener {
            addSampleData()
        }

        binding.btnViewData.setOnClickListener {
            viewData()
        }

        binding.btnClearData.setOnClickListener {
            clearData()
        }

        binding.btnTriggerNotification.setOnClickListener {
            triggerNotification()
        }
    }

    private fun addSampleData() {
        val sampleItems = listOf(
            Item(UUID.randomUUID().toString(), "Sample Item 1", "This is a sample item from SQLite", System.currentTimeMillis()),
            Item(UUID.randomUUID().toString(), "Sample Item 2", "Another sample item", System.currentTimeMillis() + 1000),
            Item(UUID.randomUUID().toString(), "Sample Item 3", "Yet another sample item", System.currentTimeMillis() + 2000)
        )

        sampleItems.forEach { item ->
            databaseHelper.insertItem(item)
        }

        Toast.makeText(requireContext(), "Added ${sampleItems.size} sample items", Toast.LENGTH_SHORT).show()
        updateDataCount()
    }

    private fun viewData() {
        val items = databaseHelper.getAllItems()
        val message = if (items.isEmpty()) {
            "No items in database"
        } else {
            "Found ${items.size} items:\n" + items.joinToString("\n") { "${it.title}: ${it.description}" }
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    private fun clearData() {
        val deletedCount = databaseHelper.deleteAllItems()
        Toast.makeText(requireContext(), "Deleted $deletedCount items", Toast.LENGTH_SHORT).show()
        updateDataCount()
    }

    private fun updateDataCount() {
        val count = databaseHelper.getAllItems().size
        binding.tvDataCount.text = "Items in database: $count"
    }

    private fun triggerNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
                Toast.makeText(
                    requireContext(),
                    "Please grant notification permission",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        NotificationHelper.showNotification(
            requireContext(),
            "Demo App Notification",
            "This is a test notification from the Demo App!",
            System.currentTimeMillis().toInt()
        )
        Toast.makeText(requireContext(), "Notification triggered", Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            triggerNotification()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
