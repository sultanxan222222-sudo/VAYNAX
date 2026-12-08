package com.vaynax.messenger

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val MAX_PACKAGE = "ru.oneme.app"
private const val PRIVATE_DNS_HOST = "dns.adguard-dns.com"
private val Ink = Color(0xFF101820)
private val Navy = Color(0xFF172B3A)
private val Blue = Color(0xFF247BA0)
private val Pale = Color(0xFFF2F6F8)
private val Green = Color(0xFF26734D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { MaxPrivacyScreen() } }
    }
}

@Composable
private fun MaxPrivacyScreen() {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Защита не меняет сам MAX. Настройки применяются только после твоего подтверждения в Android.") }
    val installed = remember {
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                context.packageManager.getPackageInfo(MAX_PACKAGE, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(MAX_PACKAGE, 0)
            }
            true
        } catch (_: Exception) { false }
    }

    fun openIntent(intent: Intent, success: String) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            status = success
        } catch (_: Exception) {
            status = "Android не открыл этот раздел. Открой настройки вручную: Настройки → Приложения → MAX."
        }
    }

    fun openMaxAppInfo() {
        openIntent(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$MAX_PACKAGE")),
            "Открыты системные настройки MAX. Проверь разрешения камеры и микрофона."
        )
    }

    fun copyDns() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Private DNS", PRIVATE_DNS_HOST))
        status = "Адрес DNS скопирован. Вставь его в настройках Частного DNS и сохрани."
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Pale) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(22.dp)).padding(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text("MAX PRIVACY", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                Text("Панель защиты приватности", color = Color(0xFFB9D7E5), fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Surface(color = if (installed) Color(0xFF1E6848) else Color(0xFF8A4A25), shape = RoundedCornerShape(50)) {
                    Text(
                        if (installed) "MAX обнаружен на устройстве" else "MAX не найден — проверь установку",
                        color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 12.sp
                    )
                }
            }

            SectionCard("1. Камера и микрофон", "Приложение-помощник не запрашивает доступ к камере, микрофону, контактам или файлам. Разрешения MAX меняются только в системных настройках.") {
                ActionButton("Открыть разрешения MAX", ::openMaxAppInfo)
                SmallHint("В разделе «Разрешения» установи для камеры и микрофона «Спрашивать каждый раз» или «Разрешать только во время использования», если Android предлагает этот вариант. Не выдавай разрешения постоянно без необходимости.")
                ActionButton("Открыть панель конфиденциальности Android", {
                    openIntent(Intent(Settings.ACTION_PRIVACY_SETTINGS), "Открыта панель конфиденциальности Android.")
                }, secondary = true)
                SmallHint("На Android 12 и новее можно также отключить системные переключатели доступа к камере и микрофону в быстрых настройках.")
            }

            SectionCard("2. Фоновая передача данных", "Android позволяет ограничить фоновую передачу данных для MAX. Это может задерживать сообщения и уведомления, пока приложение не открыто.") {
                ActionButton("Открыть настройки MAX", ::openMaxAppInfo)
                SmallHint("В карточке MAX открой «Мобильные данные и Wi‑Fi» и отключи фоновую передачу данных, если готов получать уведомления с задержкой.")
            }

            SectionCard("3. Фильтрация известных рекламных и трекерных доменов", "Частный DNS с фильтрацией может блокировать часть известных рекламных и аналитических доменов. Это системная настройка Android и она действует не только на MAX, а на все приложения.") {
                ActionButton("Скопировать DNS-адрес", ::copyDns)
                Text(PRIVATE_DNS_HOST, color = Blue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                ActionButton("Открыть настройки Частного DNS", {
                    if (Build.VERSION.SDK_INT >= 28) {
                        openIntent(Intent("android.settings.PRIVATE_DNS_SETTINGS"), "Открыты настройки Частного DNS. Выбери имя хоста провайдера и вставь скопированный адрес.")
                    } else {
                        status = "Частный DNS поддерживается начиная с Android 9. На этой версии используй системные настройки сети или DNS-фильтр."
                    }
                }, secondary = true)
                SmallHint("Выбери «Имя хоста провайдера частного DNS», вставь адрес и сохрани. Это не гарантирует блокировку всех трекеров и может влиять на доступность отдельных сайтов.")
            }

            SectionCard("4. Уведомления MAX", "Уведомления можно настраивать отдельно, не предоставляя доступ к камере или микрофону.") {
                ActionButton("Открыть настройки уведомлений MAX", {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, MAX_PACKAGE)
                    openIntent(intent, "Открыты настройки уведомлений MAX.")
                }, secondary = true)
            }

            Column(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("Текущий статус", color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(status, color = Color(0xFF44535D), fontSize = 13.sp, lineHeight = 19.sp)
            }

            Text(
                "Честное ограничение: это companion-приложение, а не перепакованный MAX и не перехватчик сетевого трафика. Оно помогает открыть системные настройки и включить DNS-фильтрацию. Оно не может проверить или запретить серверную обработку данных на стороне MAX.",
                color = Color(0xFF59666E), fontSize = 12.sp, lineHeight = 17.sp
            )
            Text("MAX Privacy Control • без сбора данных самим помощником", color = Color(0xFF77838A), fontSize = 11.sp)
        }
    }
}

@Composable
private fun SectionCard(title: String, description: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(description, color = Color(0xFF59666E), fontSize = 13.sp, lineHeight = 18.sp)
            content()
        }
    }
}

@Composable
private fun ActionButton(text: String, action: () -> Unit, secondary: Boolean = false) {
    Button(
        onClick = action,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (secondary) Color(0xFFE8F0F4) else Blue,
            contentColor = if (secondary) Navy else Color.White
        )
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun SmallHint(text: String) {
    Text(text, color = Color(0xFF68757D), fontSize = 12.sp, lineHeight = 17.sp)
}
