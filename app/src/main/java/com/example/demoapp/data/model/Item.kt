package com.example.demoapp.data.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Item(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val timestamp: Long = 0L
)
