package com.example.demoapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demoapp.R
import com.example.demoapp.adapters.ItemAdapter
import com.example.demoapp.data.FirebaseDatabaseHelper
import com.example.demoapp.data.model.Item
import com.example.demoapp.databinding.FragmentHomeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.UUID

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSwipeRefresh()
        loadItems()

        binding.fabAdd.setOnClickListener {
            showAddItemDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = ItemAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadItems()
        }
    }

    private fun loadItems() {
        binding.swipeRefreshLayout.isRefreshing = true
        
        // Add timeout handler
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val timeoutRunnable = Runnable {
            if (binding.swipeRefreshLayout.isRefreshing) {
                binding.swipeRefreshLayout.isRefreshing = false
                Toast.makeText(
                    requireContext(),
                    "Connection timeout. Please check your internet connection.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        
        // Set timeout to 10 seconds
        handler.postDelayed(timeoutRunnable, 10000)
        
        FirebaseDatabaseHelper.getItemsOnce(
            onSuccess = { items ->
                handler.removeCallbacks(timeoutRunnable)
                adapter.submitList(items)
                binding.swipeRefreshLayout.isRefreshing = false
                
                if (items.isEmpty()) {
                    // Show empty state message
                    Toast.makeText(
                        requireContext(),
                        "No items found. Tap + to add one!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onFailure = { error ->
                handler.removeCallbacks(timeoutRunnable)
                binding.swipeRefreshLayout.isRefreshing = false
                val errorMessage = when {
                    error.message?.contains("network", ignoreCase = true) == true -> 
                        "Network error. Please check your internet connection."
                    error.message?.contains("permission", ignoreCase = true) == true -> 
                        "Permission denied. Please check Firebase database rules."
                    else -> "Error loading items: ${error.message ?: "Unknown error"}"
                }
                Toast.makeText(
                    requireContext(),
                    errorMessage,
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    private fun showAddItemDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_item, null)
        val titleEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTitle)
        val descriptionEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDescription)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Item")
            .setView(dialogView)
            .setPositiveButton(R.string.add) { _, _ ->
                val title = titleEditText.text?.toString() ?: ""
                val description = descriptionEditText.text?.toString() ?: ""

                if (title.isNotEmpty()) {
                    val item = Item(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        description = description,
                        timestamp = System.currentTimeMillis()
                    )
                    FirebaseDatabaseHelper.addItem(
                        item,
                        onSuccess = {
                            Toast.makeText(requireContext(), "Item added", Toast.LENGTH_SHORT).show()
                            loadItems()
                        },
                        onFailure = { error ->
                            Toast.makeText(
                                requireContext(),
                                "Error adding item: ${error.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                } else {
                    Toast.makeText(requireContext(), "Title cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
