package com.example.ramah_tamah_app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.BlurredEdgeTreatment
import android.os.Build
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ramah_tamah_app.data.model.DrawResponse
import com.example.ramah_tamah_app.data.model.User
import com.example.ramah_tamah_app.data.model.WinnerInfo
import com.example.ramah_tamah_app.data.repository.RepoResult
import com.example.ramah_tamah_app.ui.theme.GradientEnd
import com.example.ramah_tamah_app.ui.theme.GradientStart
import com.example.ramah_tamah_app.ui.theme.Primary
import com.example.ramah_tamah_app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import kotlin.math.ceil

// Blur nama yang sedang berputar: 80% dari radius maksimum.
private const val ROLLING_BLUR_PERCENT = 0.8f
private val ROLLING_BLUR_MAX_RADIUS = 10.dp

/**
 * Lucky Draw
 *
 * - Auto   : isi hadiah, interval (detik) dan banyak pemenang. Animasi acak jalan selama
 *            interval, berhenti otomatis, lalu langsung menarik N pemenang sekaligus (batch).
 * - Manual : isi hadiah. Tombol "Draw" berubah jadi "Stop"; saat Stop ditekan, ditarik 1 pemenang.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuckyDrawScreen(
    user: User,
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    var isAutoMode by remember { mutableStateOf(true) }
    var hadiah by remember { mutableStateOf("") }
    var intervalText by remember { mutableStateOf("30") }
    var countText by remember { mutableStateOf("1") }

    var isRolling by remember { mutableStateOf(false) }   // animasi acak berjalan
    var isDrawing by remember { mutableStateOf(false) }   // menunggu respons server
    var remaining by remember { mutableIntStateOf(0) }    // sisa detik (mode auto)
    var rollingName by remember { mutableStateOf("") }
    var runIntervalSec by remember { mutableIntStateOf(30) }
    var runCount by remember { mutableIntStateOf(1) }

    var drawWinners by remember { mutableStateOf<List<WinnerInfo>>(emptyList()) }
    var showWinnerDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Nama peserta hadir dipakai untuk animasi acak
    val attendance by viewModel.attendance.collectAsState(initial = emptyList())
    val namePool by rememberUpdatedState(attendance.map { it.nama }.filter { it.isNotBlank() })
    LaunchedEffect(Unit) { viewModel.loadAttendance() }

    val busy = isRolling || isDrawing

    fun handleDrawResult(result: RepoResult<DrawResponse>) {
        isDrawing = false
        val body = result.value
        if (result.isSuccess && body != null) {
            val winners = body.winners?.takeIf { it.isNotEmpty() } ?: listOfNotNull(body.winner)
            if (winners.isNotEmpty()) {
                drawWinners = winners
                showWinnerDialog = true
                successMessage = body.message ?: "Undian berhasil: ${winners.size} pemenang"
            } else {
                errorMessage = body.message ?: "Tidak ada pemenang yang terpilih"
            }
        } else {
            errorMessage = result.exception?.message ?: "Undian gagal"
        }
    }

    // Animasi acak. Mode auto berhenti sendiri saat interval habis, lalu menarik batch.
    LaunchedEffect(isRolling) {
        if (!isRolling) return@LaunchedEffect
        val tickMs = 80L
        val totalMs = if (isAutoMode) runIntervalSec * 1000L else Long.MAX_VALUE
        var elapsed = 0L
        while (elapsed < totalMs) {
            val pool = namePool
            if (pool.isNotEmpty()) rollingName = pool.random()
            delay(tickMs)
            elapsed += tickMs
            if (isAutoMode) remaining = ceil((totalMs - elapsed) / 1000.0).toInt().coerceAtLeast(0)
        }
        // Hanya sampai sini untuk mode auto (interval habis)
        isRolling = false
        isDrawing = true
        viewModel.drawBatch(hadiah.trim(), runCount) { handleDrawResult(it) }
    }

    fun startDraw() {
        errorMessage = null
        successMessage = null
        drawWinners = emptyList()
        if (hadiah.isBlank()) {
            errorMessage = "Isi hadiah terlebih dahulu"
            return
        }
        if (isAutoMode) {
            val interval = intervalText.toIntOrNull() ?: 0
            val count = countText.toIntOrNull() ?: 0
            if (interval < 1) { errorMessage = "Interval minimal 1 detik"; return }
            if (count < 1) { errorMessage = "Jumlah pemenang minimal 1"; return }
            runIntervalSec = interval
            runCount = count
            remaining = interval
        }
        isRolling = true
    }

    fun stopManual() {
        // Manual: hanya 1 pemenang, bukan batch
        isRolling = false
        isDrawing = true
        viewModel.drawManual(hadiah.trim()) { handleDrawResult(it) }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(brush = Brush.linearGradient(colors = listOf(GradientStart, GradientEnd))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Lucky Draw",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Lucky Draw",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (isAutoMode) "Auto: berhenti otomatis lalu tarik semua pemenang"
                else "Manual: tekan Stop untuk menarik 1 pemenang",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mode
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Mode Undian", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { isAutoMode = true },
                            enabled = !busy,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isAutoMode) Primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = if (isAutoMode) Primary else MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Auto", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { isAutoMode = false },
                            enabled = !busy,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (!isAutoMode) Primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = if (!isAutoMode) Primary else MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manual", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Isian
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = hadiah,
                        onValueChange = { hadiah = it },
                        label = { Text("Hadiah") },
                        leadingIcon = { Icon(Icons.Default.CardGiftcard, contentDescription = null) },
                        singleLine = true,
                        enabled = !busy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isAutoMode) {
                        OutlinedTextField(
                            value = intervalText,
                            onValueChange = { intervalText = it.filter { c -> c.isDigit() }.take(5) },
                            label = { Text("Interval (detik)") },
                            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) },
                            singleLine = true,
                            enabled = !busy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = countText,
                            onValueChange = { countText = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Banyak pemenang") },
                            leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
                            singleLine = true,
                            enabled = !busy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Tampilan animasi acak
            if (busy) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Primary.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isDrawing) {
                            CircularProgressIndicator(color = Primary, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Mengambil pemenang...", fontWeight = FontWeight.Medium)
                        } else {
                            // Modifier.blur hanya berefek di Android 12+ (API 31); di bawah itu
                            // dipakai pudar (alpha) sebagai pengganti.
                            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur(
                                    radius = ROLLING_BLUR_MAX_RADIUS * ROLLING_BLUR_PERCENT,
                                    edgeTreatment = BlurredEdgeTreatment.Unbounded
                                )
                            } else {
                                Modifier.alpha(1f - ROLLING_BLUR_PERCENT)
                            }
                            Text(
                                text = rollingName.ifBlank { "..." },
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Primary,
                                textAlign = TextAlign.Center,
                                modifier = blurModifier
                            )
                            if (isAutoMode) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Berhenti otomatis dalam ${remaining} detik • $runCount pemenang",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tombol utama
            when {
                isDrawing -> Button(
                    onClick = {}, enabled = false,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Memproses...", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                isRolling && isAutoMode -> Button(
                    onClick = {}, enabled = false,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Mengundi... ${remaining}s", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                isRolling -> Button(
                    onClick = { stopManual() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE74C3C)),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Stop", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                else -> Button(
                    onClick = { startDraw() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isAutoMode) "Mulai Undian Auto" else "Draw",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White
                    )
                }
            }

            errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFDEDEC))) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    )
                }
            }

            successMessage?.let { msg ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F8F5))) {
                    Text(
                        text = msg,
                        color = Color(0xFF27AE60),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    )
                }
            }

            if (showWinnerDialog) {
                WinnerDialog(
                    winners = drawWinners,
                    onDismiss = {
                        showWinnerDialog = false
                        drawWinners = emptyList()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WinnerDialog(
    winners: List<com.example.ramah_tamah_app.data.model.WinnerInfo>,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Winner",
                    tint = Color(0xFFF5A623),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "SELAMAT!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5A623),
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                winners.forEachIndexed { index, w ->
                    if (index > 0) Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "${w.nama}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${w.nik} - ${w.departemen}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Memungut: ${w.hadiah}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Primary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Tutup", fontWeight = FontWeight.Bold)
            }
        }
    )
}