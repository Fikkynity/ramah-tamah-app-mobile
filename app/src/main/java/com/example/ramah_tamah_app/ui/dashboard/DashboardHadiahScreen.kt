package com.example.ramah_tamah_app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ramah_tamah_app.data.model.User
import com.example.ramah_tamah_app.data.model.WinnerItem
import com.example.ramah_tamah_app.ui.theme.GradientEnd
import com.example.ramah_tamah_app.ui.theme.GradientStart
import com.example.ramah_tamah_app.ui.theme.Primary
import com.example.ramah_tamah_app.viewmodel.AuthViewModel

@Composable
fun DashboardHadiahScreen(
    user: User,
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val dashboardStats by viewModel.dashboardStats.collectAsState(initial = null)
    val winners by viewModel.winners.collectAsState(initial = emptyList())
    val attendance by viewModel.attendance.collectAsState(initial = emptyList())

    // Check if current user is a winner
    val userWinner = winners.find { it.nik == user.nik }
    val isAttended = attendance.any { it.nik == user.nik }
    val isWinnerTaken = userWinner?.statusPengambilan.equals("DIAMBIL", ignoreCase = true)

    // Muat data terbaru setiap dashboard dibuka
    LaunchedEffect(Unit) {
        viewModel.loadWinners()
        viewModel.loadAttendance()
        if (user.isAdministrator || user.isDrawer || user.isScanner) {
            viewModel.loadDashboardStats()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp)
        ) {
          item {
            Column(modifier = Modifier.fillMaxWidth()) {
            // Welcome Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(GradientStart, GradientEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "Halo, ${user.nama}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${user.nik} | ${user.departemen}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Status Card: Hadiah / Doorprize
            Text(
                text = "Status Lucky Draw / Hadiah",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (userWinner != null) {
                // Winner Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 8.dp, shape = RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isWinnerTaken) Color(0xFFE8F8F5) else Color(0xFFFEF9E7)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(if (isWinnerTaken) Color(0xFF27AE60) else Color(0xFFF1C40F)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isWinnerTaken) Icons.Default.CheckCircle else Icons.Default.EmojiEvents,
                                contentDescription = "Status",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (isWinnerTaken) "HADIAH SUDAH DIAMBIL" else "SELAMAT! ANDA MENANG!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isWinnerTaken) Color(0xFF1E8449) else Color(0xFFD4AC0D),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = userWinner.hadiah,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2C3E50),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Status Pengambilan
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isWinnerTaken) Color(0xFFD4EFDF) else Color(0xFFFCF3CF),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isWinnerTaken) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                                contentDescription = "Status",
                                tint = if (isWinnerTaken) Color(0xFF27AE60) else Color(0xFFF39C12)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isWinnerTaken) "Status: Hadiah Sudah Diambil" else "Status: Siap Diambil di Panitia",
                                fontWeight = FontWeight.Bold,
                                color = if (isWinnerTaken) Color(0xFF1E8449) else Color(0xFFB7950B)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Waktu menang: ${userWinner.waktuMenang ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Not a winner yet
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassEmpty,
                                contentDescription = "Waiting",
                                tint = Primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Menunggu Pengundian",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (isAttended)
                                "Anda sudah tercatat hadir. Semoga beruntung pada sesi Lucky Draw!"
                            else
                                "Silakan lakukan scan QR kehadiran Anda terlebih dahulu agar terdaftar di pengundian Lucky Draw.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Dashboard Stats (for admin/drawer/scanner)
            if (user.isAdministrator || user.isDrawer || user.isScanner) {
                dashboardStats?.let { stats ->
                    Text(
                        text = "Ringkasan Acara",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            title = "Total Peserta",
                            value = stats.totalPeserta.toString(),
                            icon = Icons.Default.Person,
                            color = Color(0xFF3498DB),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Hadir",
                            value = stats.totalHadir.toString(),
                            icon = Icons.Default.CheckCircle,
                            color = Color(0xFF27AE60),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Pemenang",
                            value = stats.totalPemenang.toString(),
                            icon = Icons.Default.EmojiEvents,
                            color = Color(0xFFF39C12),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Hadiah",
                            value = stats.totalHadiah.toString(),
                            icon = Icons.Default.CardGiftcard,
                            color = Color(0xFF9B59B6),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Info Card: QR Code Instruction
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = "QR Info",
                        tint = Primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Tunjukkan QR Peserta",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pindah ke tab 'Profil Saya' di bawah untuk menampilkan QR Code Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            }
          }

          // ===== Daftar Pemenang + status pengambilan =====
          item {
              Spacer(modifier = Modifier.height(24.dp))
              Text(
                  text = "Daftar Pemenang (${winners.size})",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground
              )
              Spacer(modifier = Modifier.height(12.dp))
          }

          if (winners.isEmpty()) {
              item {
                  Text(
                      text = "Belum ada pemenang.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                  )
              }
          } else {
              // Tanpa `key`: id pemenang bisa duplikat dan itu bikin crash di LazyColumn
              items(winners) { winner ->
                  WinnerStatusItem(winner = winner, isMe = winner.nik == user.nik)
                  Spacer(modifier = Modifier.height(10.dp))
              }
          }
        }
    }
}

// Warna status sesuai web: MENANG = kuning, DIAMBIL = hijau
private val StatusYellowBg = Color(0xFFFCF3CF)
private val StatusYellowText = Color(0xFFB7950B)
private val StatusYellowIcon = Color(0xFFF39C12)
private val StatusGreenBg = Color(0xFFD4EFDF)
private val StatusGreenText = Color(0xFF1E8449)
private val StatusGreenIcon = Color(0xFF27AE60)

@Composable
fun WinnerStatusItem(winner: WinnerItem, isMe: Boolean = false) {
    val isTaken = winner.statusPengambilan.equals("DIAMBIL", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isTaken) StatusGreenBg else StatusYellowBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isTaken) Icons.Default.CheckCircle else Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = if (isTaken) StatusGreenIcon else StatusYellowIcon,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMe) "${winner.nama} (Anda)" else winner.nama,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "NIK: ${winner.nik}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Hadiah: ${winner.hadiah}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary
                )
                if (isTaken && !winner.waktuPengambilan.isNullOrBlank()) {
                    Text(
                        text = "Diambil: ${winner.waktuPengambilan}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .background(
                        color = if (isTaken) StatusGreenBg else StatusYellowBg,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isTaken) "DIAMBIL" else "MENANG",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isTaken) StatusGreenText else StatusYellowText
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(80.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}