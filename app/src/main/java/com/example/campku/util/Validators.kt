package com.example.campku.util

private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
private val PHONE_REGEX = Regex("^[0-9+\\-\\s]{8,25}$")

/** Aturan validasi form (FR-01, FR-13). Mengembalikan pesan error, atau null jika valid. */
object Validators {

    fun required(value: String, label: String, max: Int? = null): String? = when {
        value.isBlank() -> "$label wajib diisi"
        max != null && value.trim().length > max -> "$label maksimal $max karakter"
        else -> null
    }

    fun maxLength(value: String, label: String, max: Int): String? =
        if (value.trim().length > max) "$label maksimal $max karakter" else null

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi"
        value.trim().length > 150 -> "Email maksimal 150 karakter"
        !EMAIL_REGEX.matches(value.trim()) -> "Format email tidak valid"
        else -> null
    }

    fun phone(value: String): String? = when {
        value.isBlank() -> "Nomor HP wajib diisi"
        !PHONE_REGEX.matches(value.trim()) -> "Nomor HP tidak valid (8-25 digit)"
        else -> null
    }

    /** FR-01: password minimal 6 karakter (tidak boleh hanya spasi). */
    fun password(value: String): String? = when {
        value.isBlank() -> "Password wajib diisi"
        value.trim().length < 6 -> "Password minimal 6 karakter"
        else -> null
    }

    /** Bilangan bulat tidak negatif (harga, stok) dengan batas maksimum opsional. */
    fun nonNegativeInt(value: String, label: String, max: Int = Int.MAX_VALUE): String? {
        if (value.isBlank()) return "$label wajib diisi"
        val n = value.trim().toIntOrNull() ?: return "$label harus berupa angka bulat"
        return when {
            n < 0 -> "$label tidak boleh negatif"
            n > max -> "$label melebihi batas maksimum ($max)"
            else -> null
        }
    }

    fun intRange(value: String, label: String, min: Int, max: Int): String? {
        if (value.isBlank()) return "$label wajib diisi"
        val n = value.trim().toIntOrNull() ?: return "$label harus berupa angka bulat"
        return if (n < min || n > max) "$label harus antara $min sampai $max" else null
    }

    fun positiveInt(value: String, label: String): String? {
        if (value.isBlank()) return "$label wajib diisi"
        val n = value.trim().toIntOrNull() ?: return "$label harus berupa angka bulat"
        return if (n < 1) "$label minimal 1" else null
    }
}

