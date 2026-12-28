package br.com.facil.launcher

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.telephony.SmsManager
import android.widget.Toast
import android.os.Bundle
import android.view.KeyEvent
import android.widget.ImageView
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.absoluteValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private data class Favorite(val name: String, val phone: String)
private enum class RingPreset { MUTE, MEDIUM, HIGH }

class MainActivity : ComponentActivity() {
    var onRingVolumeChanged: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.isStatusBarContrastEnforced = false
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        volumeControlStream = AudioManager.STREAM_RING
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        })
        setContent { LauncherScreen() }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val handled = super.dispatchKeyEvent(event)
        if (event.action == KeyEvent.ACTION_UP && (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            window.decorView.postDelayed({ onRingVolumeChanged?.invoke() }, 120)
        }
        return handled
    }
}

@Composable
private fun LauncherScreen() {
    val context = LocalContext.current
    val compactLayout = LocalConfiguration.current.screenHeightDp < 700
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var ringPreset by remember { mutableStateOf(readRingPreset(audioManager)) }
    val activity = context as? MainActivity
    DisposableEffect(activity, audioManager) {
        if (activity != null) activity.onRingVolumeChanged = { ringPreset = readRingPreset(audioManager) }
        onDispose { if (activity != null) activity.onRingVolumeChanged = null }
    }
    var batteryPercent by remember { mutableIntStateOf(readBatteryPercent(context)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                if (level >= 0 && scale > 0) batteryPercent = (level * 100 / scale).coerceIn(0, 100)
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val initial = ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        initial?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) batteryPercent = (level * 100 / scale).coerceIn(0, 100)
        }
        onDispose { context.unregisterReceiver(receiver) }
    }
    val prefs = remember { context.getSharedPreferences("favorites", Activity.MODE_PRIVATE) }
    val favorites = remember {
        mutableStateListOf<Favorite>().apply {
            for (i in 0..3) {
                val name = prefs.getString("name_$i", null)
                val phone = prefs.getString("phone_$i", null)
                if (name != null && phone != null) add(Favorite(name, phone))
            }
        }
    }
    var pendingSlot by remember { mutableStateOf(0) }
    var showAppDrawer by remember { mutableStateOf(false) }
    var showContactManager by remember { mutableStateOf(false) }
    var sendAfterPermission by rememberSaveable { mutableStateOf(false) }
    val saveFavorites = {
        prefs.edit().apply {
            for (i in 0..3) {
                val item = favorites.getOrNull(i)
                if (item == null) { remove("name_$i"); remove("phone_$i") }
                else { putString("name_$i", item.name); putString("phone_$i", item.phone) }
            }
        }.apply()
    }
    val sendSmsPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val shouldStart = sendAfterPermission
        sendAfterPermission = false
        if (shouldStart) {
            if (granted) sendEmergencyRequest(context, favorites)
            else {
                Toast.makeText(context, "Sem permissão para SMS. Abrindo o discador.", Toast.LENGTH_LONG).show()
                favorites.firstOrNull()?.let { dialWithMaxCallVolume(context, it.phone) }
            }
        }
    }
    val contactPicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                val favorite = readFavorite(context, uri)
                if (favorite != null) {
                    if (pendingSlot < favorites.size) favorites[pendingSlot] = favorite else favorites.add(favorite)
                    saveFavorites()
                }
            }
        }
    }
    val launchContactPicker: (Int) -> Unit = { slot ->
        pendingSlot = slot
        contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
    }
    var today by remember { mutableStateOf(LocalDate.now()) }
    val dateText = remember(today) {
        today.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("pt", "BR")))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("pt", "BR")) else it.toString() }
    }
    var timeText by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }
    LaunchedEffect(Unit) {
        while (true) {
            timeText = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            today = LocalDate.now()
            delay(1_000)
        }
    }

    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(
        primary = Color(0xFF003E7E), onPrimary = Color.White,
        background = Color(0xFFF6F7FC), surface = Color.White,
        onSurface = Color(0xFF1E2631)
    )) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF6F7FC)) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
                Column(
                    Modifier.fillMaxSize().padding(bottom = 76.dp).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(top = if (compactLayout) 5.dp else 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(timeText, fontSize = if (compactLayout) 37.sp else 43.sp, lineHeight = if (compactLayout) 40.sp else 46.sp, fontWeight = FontWeight.Bold, color = Color(0xFF171C23))
                            Text(dateText, fontSize = if (compactLayout) 14.sp else 15.sp, color = Color(0xFF4F5966), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(Modifier.background(Color.White, RoundedCornerShape(20.dp)).padding(horizontal = 11.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.BatteryStd, contentDescription = null, tint = Color(0xFF003E7E), modifier = Modifier.height(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("$batteryPercent%", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF202833), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    if (batteryPercent < 40) {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 6.dp).background(Color(0xFFFFE7D6), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.BatteryAlert, contentDescription = null, tint = Color(0xFF9A3412), modifier = Modifier.height(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bateria baixa: coloque para carregar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF7C2D12), maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(if (compactLayout) 7.dp else 12.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = Color(0xFF003E7E), modifier = Modifier.height(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Som do toque", fontSize = if (compactLayout) 14.sp else 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF313B49))
                        Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth().background(Color(0xFFE9EDF5), RoundedCornerShape(14.dp)).padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        RingPreset.entries.forEach { preset ->
                        RingPresetButton(preset, ringPreset == preset, Modifier.weight(1f), compactLayout) {
                                val applied = applyRingPreset(audioManager, preset)
                                if (applied) ringPreset = preset
                                else Toast.makeText(context, "O Android está mantendo o toque em silêncio ou Não Perturbe.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                    Spacer(Modifier.height(if (compactLayout) 10.dp else 22.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MainActionCard("Telefone", "Fazer ligação", Icons.Filled.Call, Color(0xFF003E7E), Modifier.weight(1f), compactLayout) { dialWithMaxCallVolume(context, null) }
                        MainActionCard("WhatsApp", "Conversas", Icons.Filled.Sms, Color(0xFF087443), Modifier.weight(1f), compactLayout) {
                            val launch = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                            if (launch != null) context.startActivity(launch)
                            else context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.whatsapp")))
                        }
                    }
                    Spacer(Modifier.height(if (compactLayout) 9.dp else 14.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFD8DDE7), RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F2F8))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(if (compactLayout) 10.dp else 13.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Pessoas favoritas", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF202630))
                                    Text("${favorites.size} de 4 contatos", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF526071))
                                }
                                TextButton(onClick = { showContactManager = true }) { Text("Editar contatos", fontSize = 13.sp, maxLines = 1) }
                            }
                            if (favorites.isEmpty()) {
                                Text("Toque em Editar contatos para adicionar pessoas.", modifier = Modifier.padding(top = 6.dp, bottom = 2.dp), fontSize = 13.sp, color = Color(0xFF586272))
                            } else {
                                Spacer(Modifier.height(6.dp))
                                favorites.chunked(2).forEach { rowContacts ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        rowContacts.forEach { favorite -> FavoriteCard(favorite, Modifier.weight(1f), compactLayout) {
                                            dialWithMaxCallVolume(context, favorite.phone)
                                        } }
                                        if (rowContacts.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                    Spacer(Modifier.height(7.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(if (compactLayout) 8.dp else 14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickAction("Câmera", Icons.Filled.CameraAlt, Modifier.weight(1f), compactLayout) { context.startActivity(Intent("android.media.action.IMAGE_CAPTURE")) }
                        QuickAction("Fotos", Icons.Filled.PhotoLibrary, Modifier.weight(1f), compactLayout) { context.startActivity(Intent(Intent.ACTION_GET_CONTENT).setType("image/*")) }
                    }
                    Spacer(Modifier.height(if (compactLayout) 5.dp else 8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickAction("Contatos", Icons.Filled.Contacts, Modifier.weight(1f), compactLayout) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI))
                        }
                        QuickAction("Outros apps", Icons.Filled.Apps, Modifier.weight(1f), compactLayout) { showAppDrawer = true }
                    }
                }
                EmergencyButton(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                    onTap = { Toast.makeText(context, "Aperte e segure para pedir ajuda.", Toast.LENGTH_SHORT).show() },
                    onHold = {
                        if (favorites.isEmpty()) Toast.makeText(context, "Adicione pelo menos um contato favorito.", Toast.LENGTH_LONG).show()
                            else if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) sendEmergencyRequest(context, favorites)
                        else { sendAfterPermission = true; sendSmsPermission.launch(android.Manifest.permission.SEND_SMS) }
                    }
                )
            }
        }
    }
    if (showAppDrawer) AppDrawerDialog(onDismiss = { showAppDrawer = false }) { appIntent ->
        showAppDrawer = false
        try {
            context.startActivity(appIntent)
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(context, "Não foi possível abrir este aplicativo.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "O Android não permitiu abrir este aplicativo.", Toast.LENGTH_LONG).show()
        }
    }
    if (showContactManager) {
        AlertDialog(
            onDismissRequest = { showContactManager = false },
            title = { Text("Contatos de ajuda") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Todos recebem SMS. A ligação abre para o primeiro contato.")
                    if (favorites.size < 4) {
                        TextButton(onClick = { showContactManager = false; launchContactPicker(favorites.size) }) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Adicionar contato")
                        }
                    }
                    favorites.toList().forEachIndexed { index, favorite ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(if (index == 0) "${favorite.name} · principal" else favorite.name, fontWeight = FontWeight.SemiBold)
                            Text(favorite.phone)
                            Row {
                                if (index != 0) TextButton(onClick = {
                                    favorites.removeAt(index); favorites.add(0, favorite); saveFavorites()
                                }) { Text("Principal") }
                                TextButton(onClick = {
                                    showContactManager = false; launchContactPicker(index)
                                }) { Text("Trocar") }
                                TextButton(onClick = { favorites.removeAt(index); saveFavorites() }) { Text("Remover") }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showContactManager = false }) { Text("Concluído") } }
        )
    }
}

private fun readBatteryPercent(context: Context): Int {
    val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
}

private fun readRingPreset(audioManager: AudioManager): RingPreset {
    if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return RingPreset.MUTE
    val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
    val current = audioManager.getStreamVolume(AudioManager.STREAM_RING)
    return when {
        current == 0 -> RingPreset.MUTE
        current * 2 <= max -> RingPreset.MEDIUM
        else -> RingPreset.HIGH
    }
}

private fun applyRingPreset(audioManager: AudioManager, preset: RingPreset): Boolean {
    if (audioManager.isVolumeFixed) return false
    return try {
        when (preset) {
            RingPreset.MUTE -> audioManager.setStreamVolume(AudioManager.STREAM_RING, 0, 0)
            RingPreset.MEDIUM, RingPreset.HIGH -> {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
                val target = if (preset == RingPreset.HIGH) max else (max / 2).coerceIn(1, max)
                audioManager.setStreamVolume(AudioManager.STREAM_RING, target, 0)
            }
        }
        readRingPreset(audioManager) == preset
    } catch (_: SecurityException) {
        false
    }
}

private fun dialWithMaxCallVolume(context: Context, phoneNumber: String?) {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    try {
        if (!audioManager.isVolumeFixed) {
            audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL), 0)
        }
    } catch (_: SecurityException) {
        // Continue to the dialer if the device restricts the stream adjustment.
    }
    val uri = phoneNumber?.let { Uri.parse("tel:${Uri.encode(it)}") }
    context.startActivity(Intent(Intent.ACTION_DIAL, uri))
}

private fun sendEmergencyRequest(context: Context, favorites: List<Favorite>) {
    val firstContact = favorites.firstOrNull() ?: return
    var attempted = 0
    var failed = 0
    val message = "Preciso de ajuda. Por favor, me ligue agora."
    try {
        val smsManager = context.getSystemService(SmsManager::class.java) ?: SmsManager.getDefault()
        favorites.forEachIndexed { index, contact ->
            try {
                val sentIntent = Intent(context, SmsResultReceiver::class.java).setAction("br.com.facil.launcher.SMS_SENT")
                    .putExtra("contact", contact.name)
                val sent = PendingIntent.getBroadcast(context, (System.currentTimeMillis() + index).toInt(), sentIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                smsManager.sendTextMessage(contact.phone, null, message, sent, null)
                attempted++
            } catch (_: Exception) {
                failed++
            }
        }
    } catch (_: Exception) {
        failed = favorites.size
    }

    val status = when {
        attempted == 0 -> "Não foi possível iniciar o envio dos SMS. Vou abrir o discador."
        failed > 0 -> "SMS solicitado para $attempted contato(s); $failed falhou. Vou abrir o discador."
        else -> "SMS solicitado para ${favorites.size} contato(s). Vou abrir o discador."
    }
    Toast.makeText(context, status, Toast.LENGTH_LONG).show()
    try {
        dialWithMaxCallVolume(context, firstContact.phone)
    } catch (_: Exception) {
        Toast.makeText(context, "Não foi possível abrir o discador.", Toast.LENGTH_LONG).show()
    }
}

class SmsResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra("contact") ?: "contato"
        val text = if (resultCode == Activity.RESULT_OK) "SMS enviado para $name." else "Falha ao enviar SMS para $name."
        Toast.makeText(context, text, Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun RingPresetButton(preset: RingPreset, selected: Boolean, modifier: Modifier = Modifier, compact: Boolean, onClick: () -> Unit) {
    val label = when (preset) {
        RingPreset.MUTE -> "Mudo"
        RingPreset.MEDIUM -> "Médio"
        RingPreset.HIGH -> "Alto"
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(if (compact) 34.dp else 38.dp),
        shape = RoundedCornerShape(11.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFF003E7E) else Color.Transparent,
            contentColor = if (selected) Color.White else Color(0xFF354151)
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)
    ) {
        Text(label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun MainActionCard(title: String, subtitle: String, icon: ImageVector, color: Color, modifier: Modifier, compact: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(if (compact) 108.dp else 126.dp), shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 15.dp, vertical = 12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.height(if (compact) 40.dp else 46.dp).width(if (compact) 40.dp else 46.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.height(23.dp), tint = Color.White)
            }
            Column {
                Text(title, fontSize = if (compact) 18.sp else 20.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                Text(subtitle, fontSize = 13.sp, color = Color.White.copy(alpha = 0.92f), maxLines = 1)
            }
        }
    }
}

@Composable
private fun FavoriteCard(favorite: Favorite, modifier: Modifier = Modifier, compact: Boolean = false, onClick: () -> Unit) {
    val colors = listOf(Color(0xFFB5D1C6), Color(0xFFB9C8DE), Color(0xFFE0C4B3), Color(0xFFD0C1DE))
    val avatarColor = colors[(favorite.name.hashCode().absoluteValue) % colors.size]
    val initials = favorite.name.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString("")
    Card(onClick = onClick, modifier = modifier.height(66.dp).border(1.dp, Color(0xFFDCE1EA), RoundedCornerShape(20.dp)), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxSize().padding(horizontal = if (compact) 7.dp else 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.height(if (compact) 30.dp else 34.dp).width(if (compact) 30.dp else 34.dp).clip(CircleShape).background(avatarColor), contentAlignment = Alignment.Center) {
                Text(initials, fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF283240))
            }
            Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
            Text(favorite.name, fontSize = if (compact) 15.sp else 17.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E2631), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, modifier: Modifier = Modifier, compact: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(if (compact) 45.dp else 54.dp).border(1.dp, Color(0xFFD5DBE5), RoundedCornerShape(16.dp)), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxSize().padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.height(if (compact) 19.dp else 21.dp), tint = Color(0xFF003E7E))
            Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
            Text(label, fontSize = if (compact) 13.sp else 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF202833), maxLines = 1)
        }
    }
}

@Composable
private fun EmergencyButton(modifier: Modifier = Modifier, onTap: () -> Unit, onHold: () -> Unit) {
    var holding by remember { mutableStateOf(false) }
    val currentTap by rememberUpdatedState(onTap)
    val currentHold by rememberUpdatedState(onHold)
    val progress by animateFloatAsState(if (holding) 1f else 0f, animationSpec = tween(if (holding) 2000 else 0, easing = LinearEasing), label = "progresso ajuda")
    Box(
        modifier = modifier.height(60.dp).clip(RoundedCornerShape(17.dp)).background(Color(0xFFD92D20))
            .semantics {
                role = Role.Button
                onClick(label = "Instruções de ajuda") { currentTap(); true }
                onLongClick(label = "Enviar pedido de ajuda") { currentHold(); true }
            }
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    coroutineScope {
                        var triggered = false
                        holding = true
                        val job = launch { delay(2_000); triggered = true; holding = false; currentHold() }
                        val released = tryAwaitRelease()
                        job.cancel()
                        holding = false
                        if (released && !triggered) currentTap()
                    }
                })
            },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.align(Alignment.CenterStart).fillMaxWidth(progress.coerceIn(0f, 1f)).height(60.dp).background(Color(0xFF9F1B13)))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Preciso de ajuda", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
            Text(if (holding) "Continue segurando..." else "Segure por 2 segundos", fontSize = 11.sp, color = Color.White, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AppDrawerDialog(onDismiss: () -> Unit, onAppSelected: (Intent) -> Unit) {
    val context = LocalContext.current
    var queryText by rememberSaveable { mutableStateOf("") }
    val apps = remember(context) {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        context.packageManager.queryIntentActivities(query, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .sortedBy { it.loadLabel(context.packageManager).toString().lowercase(Locale.getDefault()) }
    }
    val filteredApps = remember(apps, queryText) {
        apps.filter { it.loadLabel(context.packageManager).toString().contains(queryText.trim(), ignoreCase = true) }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF6F7FC)) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar para a tela inicial", tint = Color(0xFF003E7E))
                    }
                    Text("Aplicativos", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color(0xFF202833))
                }
                OutlinedTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                    placeholder = { Text("Pesquisar aplicativos") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF003E7E),
                        unfocusedBorderColor = Color(0xFFD8DDE6)
                    )
                )
                if (filteredApps.isEmpty()) {
                    Text("Nenhum aplicativo encontrado.", modifier = Modifier.padding(16.dp), color = Color(0xFF596270))
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredApps, key = { "${it.activityInfo.packageName}/${it.activityInfo.name}" }) { app ->
                            val label = remember(app) { app.loadLabel(context.packageManager).toString() }
                            val icon = remember(app) { app.loadIcon(context.packageManager) }
                            Column(
                                modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)).clickable {
                                    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                                        .setClassName(app.activityInfo.packageName, app.activityInfo.name)
                                    onAppSelected(intent)
                                }.padding(horizontal = 4.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Top
                            ) {
                                AndroidView(
                                    factory = { viewContext -> ImageView(viewContext).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
                                    update = { it.setImageDrawable(icon) },
                                    modifier = Modifier.size(55.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(label, textAlign = TextAlign.Center, color = Color(0xFF202833), fontSize = 15.sp, lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun readFavorite(context: android.content.Context, uri: Uri): Favorite? {
    return try {
        context.contentResolver.query(uri, arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val name = cursor.getString(0)?.trim().orEmpty()
                val phone = cursor.getString(1)?.trim().orEmpty()
                if (name.isNotEmpty() && phone.isNotEmpty()) Favorite(name, phone) else null
            } else null
        }
    } catch (_: SecurityException) { null }
}
