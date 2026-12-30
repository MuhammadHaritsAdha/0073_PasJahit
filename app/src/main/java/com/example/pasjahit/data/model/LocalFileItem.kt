package com.example.pasjahit.data.model

import java.io.File

data class LocalFileItem(
    val name: String,
    val path: String,
    val extension: String,
    val sizeKb: Long,
    val lastModified: Long,
    val file: File
)
