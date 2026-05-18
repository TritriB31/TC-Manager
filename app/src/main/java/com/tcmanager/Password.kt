package com.tcmanager

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passwords")
data class Password(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var name: String,
    var date: String,
    var username: String,
    var password: String,
    var url: String,
    var note: String,
    var favorite: Boolean,
    var application: String
)
