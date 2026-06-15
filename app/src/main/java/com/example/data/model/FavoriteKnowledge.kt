package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_knowledge")
data class FavoriteKnowledge(
    @PrimaryKey val articleId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)
