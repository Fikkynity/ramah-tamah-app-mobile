package com.example.ramah_tamah_app.ui.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Menentukan judul kartu hasil scan berdasarkan pesan dari backend,
 * supaya pengguna langsung tahu penyebabnya (tidak ditemukan / bukan pemenang).
 */
internal fun scanErrorTitle(message: String): String {
    val text = message.lowercase()
    return when {
        text.contains("bukan") && text.contains("pemenang") -> "Bukan Pemenang"
        text.contains("tidak ditemukan") -> "Peserta Tidak Ditemukan"
        text.contains("sudah") -> "Sudah Diproses"
        text.contains("ditolak") -> "Akses Ditolak"
        text.contains("kosong") || text.contains("valid") -> "Data Tidak Valid"
        else -> "Scan Gagal"
    }
}

@Composable
internal fun ScanErrorCard(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFDEDEC)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = scanErrorTitle(message),
                color = MaterialTheme.colorScheme.error,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
