package com.example.demoapp.data

import com.example.demoapp.data.model.Item
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object FirebaseDatabaseHelper {
    // Initialize Firebase Database
    // Note: Make sure Firebase Realtime Database is created in Firebase Console
    // The URL format is: https://PROJECT_ID-default-rtdb.REGION.firebasedatabase.app/
    private val database = FirebaseDatabase.getInstance()
    private val itemsRef = database.getReference("items")

    // CREATE
    fun addItem(item: Item, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val itemRef = if (item.id.isEmpty()) {
            itemsRef.push()
        } else {
            itemsRef.child(item.id)
        }
        
        val itemToSave = item.copy(id = itemRef.key ?: item.id)
        itemRef.setValue(itemToSave)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // READ
    fun getAllItems(onSuccess: (List<Item>) -> Unit, onFailure: (Exception) -> Unit) {
        itemsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = mutableListOf<Item>()
                snapshot.children.forEach { child ->
                    try {
                        val item = child.getValue(Item::class.java)
                        item?.let { items.add(it) }
                    } catch (e: Exception) {
                        // Handle deserialization error
                        e.printStackTrace()
                    }
                }
                onSuccess(items)
            }

            override fun onCancelled(error: DatabaseError) {
                onFailure(error.toException())
            }
        })
    }

    fun getItemsOnce(onSuccess: (List<Item>) -> Unit, onFailure: (Exception) -> Unit) {
        try {
            itemsRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val items = mutableListOf<Item>()
                    
                    // Handle empty database case
                    if (!snapshot.exists()) {
                        onSuccess(emptyList())
                        return
                    }
                    
                    snapshot.children.forEach { child ->
                        try {
                            val item = child.getValue(Item::class.java)
                            item?.let { items.add(it) }
                        } catch (e: Exception) {
                            // Handle deserialization error
                            e.printStackTrace()
                        }
                    }
                    onSuccess(items)
                }

                override fun onCancelled(error: DatabaseError) {
                    onFailure(error.toException())
                }
            })
        } catch (e: Exception) {
            onFailure(e)
        }
    }

    // UPDATE
    fun updateItem(item: Item, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        itemsRef.child(item.id).setValue(item)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // DELETE
    fun deleteItem(itemId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        itemsRef.child(itemId).removeValue()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}
