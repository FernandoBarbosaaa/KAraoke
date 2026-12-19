package com.karaokepro.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["normalized_name"], unique = true)
    ]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "normalized_name")
    val normalizedName: String,

    @ColumnInfo(name = "color_hex")
    val colorHex: String = "#06B6D4",

    @ColumnInfo(name = "is_system")
    val isSystem: Boolean = false,

    @ColumnInfo(name = "is_unidentified")
    val isUnidentified: Boolean = false,

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 100
) {
    companion object {
        const val UNIDENTIFIED_NAME = "Não identificado"
    }
}
