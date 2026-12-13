package com.ulgentube.app.ui.components

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PIN yönetim akışı modları.
 */
enum class PinFlowMode {
    /** İlk kez 4 haneli PIN belirleme (2 adım: Gir + Onayla). */
    CREATE,
    /** Mevcut PIN'i değiştirme (3 adım: Mevcut Doğrula + Yeni Gir + Yeni Onayla). */
    CHANGE,
    /** Kilidi kapatma veya PIN kaldırma öncesi mevcut PIN / biyometri doğrulaması (1 adım). */
    VERIFY_TO_DISABLE
}

/**
 * Uygulama kilidi ve Özel Kasa PIN karma (PBKDF2WithHmacSHA256 + rastgele tuz) yardımcısı.
 * Eski 2 parçalı SHA-256 kayıtlarıyla geriye dönük tam uyumludur.
 * [hashPin] ve [verifyPin] Android bağımlılığı olmadan birim testlerde doğrudan kullanılabilir.
 */
object PinHashUtil {

    private const val PREFS_NAME = "ulgentube_lock_prefs"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val PBKDF2_PREFIX = "pbkdf2"
    private const val PBKDF2_ITERATIONS = 10_000
    private const val PBKDF2_KEY_BITS = 256

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPin(pin: String, salt: String = generateSalt()): String {
        val pbkdf2Hex = runCatching {
            val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(Charsets.UTF_8), PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val bytes = factory.generateSecret(spec).encoded
            spec.clearPassword()
            bytes.joinToString("") { "%02x".format(it) }
        }.getOrNull()
        if (!pbkdf2Hex.isNullOrBlank()) {
            return "$PBKDF2_PREFIX:$salt:$pbkdf2Hex"
        }
        return hashLegacySha256(pin, salt)
    }

    private fun hashLegacySha256(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        val hex = hashed.joinToString("") { "%02x".format(it) }
        return "$salt:$hex"
    }

    fun verifyPin(pin: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        return when {
            parts.size == 3 && parts[0] == PBKDF2_PREFIX && parts[1].isNotBlank() && parts[2].isNotBlank() -> {
                val expected = hashPin(pin, parts[1])
                MessageDigest.isEqual(
                    expected.toByteArray(Charsets.UTF_8),
                    storedHash.toByteArray(Charsets.UTF_8)
                )
            }
            parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank() -> {
                val expected = hashLegacySha256(pin, parts[0])
                MessageDigest.isEqual(
                    expected.toByteArray(Charsets.UTF_8),
                    storedHash.toByteArray(Charsets.UTF_8)
                )
            }
            else -> false
        }
    }

    fun hasPinConfigured(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank()
    }

    fun savePin(context: Context, pin: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PIN_HASH, hashPin(pin)).apply()
    }

    fun verifyStoredPin(context: Context, pin: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return verifyPin(pin, stored)
    }

    fun clearPin(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_PIN_HASH).apply()
    }
}

/**
 * Tam ekran PIN ve Cihaz Kilidi / Biyometri doğrulama katmanı.
 */
@Composable
fun AppLockOverlay(
    title: String = "UlgenTube Kilitli",
    onUnlocked: () -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var pinConfigured by remember { mutableStateOf(PinHashUtil.hasPinConfigured(context)) }
    var enteredPin by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var lockoutUntilMs by remember { mutableLongStateOf(0L) }

    val keyguardManager = remember(context) {
        context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    }
    val isDeviceSecure = remember(keyguardManager) {
        keyguardManager?.isDeviceSecure == true
    }

    val deviceCredentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            errorMessage = null
            onUnlocked()
        } else {
            errorMessage = "Cihaz kilidi doğrulaması iptal edildi."
        }
    }

    fun handleDigit(digit: String) {
        val now = System.currentTimeMillis()
        if (lockoutUntilMs > now) {
            val remainingSec = ((lockoutUntilMs - now) / 1000L).coerceAtLeast(1L)
            errorMessage = "Çok fazla hatalı deneme. $remainingSec sn bekleyin."
            return
        }
        if (enteredPin.length >= 4) return
        errorMessage = null
        val updated = enteredPin + digit
        enteredPin = updated

        if (updated.length == 4) {
            if (!pinConfigured) {
                val first = firstSetupPin
                if (first == null) {
                    firstSetupPin = updated
                    enteredPin = ""
                } else if (first == updated) {
                    PinHashUtil.savePin(context, updated)
                    pinConfigured = true
                    enteredPin = ""
                    firstSetupPin = null
                    failedAttempts = 0
                    lockoutUntilMs = 0L
                    onUnlocked()
                } else {
                    errorMessage = "PIN kodları eşleşmedi, tekrar deneyin."
                    firstSetupPin = null
                    enteredPin = ""
                }
            } else {
                if (PinHashUtil.verifyStoredPin(context, updated)) {
                    enteredPin = ""
                    failedAttempts = 0
                    lockoutUntilMs = 0L
                    onUnlocked()
                } else {
                    enteredPin = ""
                    failedAttempts++
                    if (failedAttempts >= 5) {
                        lockoutUntilMs = System.currentTimeMillis() + 30_000L
                        failedAttempts = 0
                        errorMessage = "5 hatalı deneme. 30 sn sonra tekrar deneyin."
                    } else {
                        errorMessage = "Hatalı PIN kodu. Tekrar deneyin."
                    }
                }
            }
        }
    }

    val setupStepLabel = when {
        !pinConfigured && firstSetupPin == null -> "Adım 1 / 2"
        !pinConfigured && firstSetupPin != null -> "Adım 2 / 2"
        else -> null
    }

    val subtitleText = when {
        !pinConfigured && firstSetupPin == null -> "Devam etmek için 4 haneli yeni bir PIN belirleyin"
        !pinConfigured && firstSetupPin != null -> "Onaylamak için PIN kodunuzu tekrar girin"
        else -> "Devam etmek için 4 haneli PIN kodunuzu girin"
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues()
        .calculateBottomPadding()
        .coerceAtLeast(36.dp)

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {}
            ),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 28.dp,
                    end = 28.dp,
                    top = 24.dp,
                    bottom = navBarBottom + 20.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (!pinConfigured) {
                StepProgressHeader(
                    stepIndex = if (firstSetupPin == null) 0 else 1,
                    totalSteps = 2,
                    stepLabel = setupStepLabel.orEmpty(),
                    onBackOrClose = if (firstSetupPin != null) {
                        {
                            firstSetupPin = null
                            enteredPin = ""
                            errorMessage = null
                        }
                    } else {
                        onCancel
                    },
                    isBackArrow = firstSetupPin != null
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Üst Kilit Logosu ve Başlık
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                PinDotsRow(
                    enteredCount = enteredPin.length,
                    isError = errorMessage != null && enteredPin.isEmpty()
                )

                AnimatedVisibility(visible = errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Sayısal PIN Tuş Takımı
            PinKeypad(
                leftActionLabel = when {
                    !pinConfigured && firstSetupPin != null -> "Geri"
                    onCancel != null -> "İptal"
                    else -> null
                },
                onLeftAction = {
                    if (!pinConfigured && firstSetupPin != null) {
                        firstSetupPin = null
                        enteredPin = ""
                        errorMessage = null
                    } else {
                        onCancel?.invoke()
                    }
                },
                onDigitClick = { handleDigit(it) },
                onBackspaceClick = {
                    if (enteredPin.isNotEmpty()) {
                        enteredPin = enteredPin.dropLast(1)
                    }
                }
            )

            // Biyometri / Cihaz Kilidi ile Aç Butonu
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isDeviceSecure) {
                    OutlinedButton(
                        onClick = {
                            @Suppress("DEPRECATION")
                            val intent = keyguardManager?.createConfirmDeviceCredentialIntent(
                                title,
                                "Devam etmek için cihaz kilidinizi doğrulayın"
                            )
                            if (intent != null) {
                                runCatching { deviceCredentialLauncher.launch(intent) }
                                    .onFailure {
                                        errorMessage = "Cihaz kilidi doğrulaması başlatılamadı."
                                    }
                            } else {
                                errorMessage = "Cihaz kilidi doğrulaması başlatılamadı."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Biyometri / Cihaz Kilidi ile Aç",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            "Cihaz ekran kilidi tanımlı değil, PIN ile açabilirsiniz."
                        } else {
                            "PIN kodu ile doğrulama yapabilirsiniz."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun StepProgressHeader(
    stepIndex: Int,
    totalSteps: Int,
    stepLabel: String,
    onBackOrClose: (() -> Unit)?,
    isBackArrow: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackOrClose != null) {
                IconButton(
                    onClick = onBackOrClose,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isBackArrow) {
                            Icons.AutoMirrored.Rounded.ArrowBack
                        } else {
                            Icons.Rounded.Close
                        },
                        contentDescription = if (isBackArrow) "Geri" else "Kapat",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(40.dp))
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Text(
                    text = stepLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.size(40.dp))
        }

        if (totalSteps > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(totalSteps) { index ->
                    val pillColor by animateColorAsState(
                        targetValue = when {
                            index < stepIndex -> MaterialTheme.colorScheme.primary
                            index == stepIndex -> MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        animationSpec = tween(220),
                        label = "step_pill_$index"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun PinDotsRow(
    enteredCount: Int,
    isError: Boolean
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            val filled = index < enteredCount
            val dotColor by animateColorAsState(
                targetValue = when {
                    isError -> MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                    filled -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                },
                animationSpec = tween(160),
                label = "pin_dot_$index"
            )
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
private fun PinKeypad(
    leftActionLabel: String?,
    onLeftAction: () -> Unit,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )
        rows.forEach { rowDigits ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowDigits.forEach { digit ->
                    PinDigitKey(
                        label = digit,
                        onClick = { onDigitClick(digit) }
                    )
                }
            }
        }

        // Alt Satır: Sol Aksiyon / 0 / Sil
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!leftActionLabel.isNullOrBlank()) {
                    TextButton(onClick = onLeftAction) {
                        Text(
                            text = leftActionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            PinDigitKey(
                label = "0",
                onClick = { onDigitClick("0") }
            )

            Surface(
                onClick = onBackspaceClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Sil",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.size(68.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Ayarlar ve Özel Kasa için 2 aşamalı PIN belirleme / 3 aşamalı PIN değiştirme / doğrulama diyaloğu.
 */
@Composable
fun PinSetupDialog(
    mode: PinFlowMode? = null,
    titleOverride: String? = null,
    subtitleOverride: String? = null,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val resolvedMode = remember(mode) {
        mode ?: if (PinHashUtil.hasPinConfigured(context)) PinFlowMode.CHANGE else PinFlowMode.CREATE
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        PinFlowOverlay(
            mode = resolvedMode,
            titleOverride = titleOverride,
            subtitleOverride = subtitleOverride,
            onSuccess = onSuccess,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun PinFlowOverlay(
    mode: PinFlowMode,
    titleOverride: String?,
    subtitleOverride: String?,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var stepIndex by remember(mode) { mutableIntStateOf(0) }
    var enteredPin by remember(mode) { mutableStateOf("") }
    var draftNewPin by remember(mode) { mutableStateOf<String?>(null) }
    var verifiedCurrentPin by remember(mode) { mutableStateOf<String?>(null) }
    var errorMessage by remember(mode) { mutableStateOf<String?>(null) }
    var failedAttempts by remember(mode) { mutableIntStateOf(0) }
    var lockoutUntilMs by remember(mode) { mutableLongStateOf(0L) }

    val totalSteps = when (mode) {
        PinFlowMode.CREATE -> 2
        PinFlowMode.CHANGE -> 3
        PinFlowMode.VERIFY_TO_DISABLE -> 1
    }

    val canGoBackStep = when (mode) {
        PinFlowMode.CREATE -> stepIndex == 1
        PinFlowMode.CHANGE -> stepIndex == 2
        PinFlowMode.VERIFY_TO_DISABLE -> false
    }

    fun stepBackOrDismiss() {
        when {
            mode == PinFlowMode.CREATE && stepIndex == 1 -> {
                stepIndex = 0
                draftNewPin = null
                enteredPin = ""
                errorMessage = null
            }
            mode == PinFlowMode.CHANGE && stepIndex == 2 -> {
                stepIndex = 1
                draftNewPin = null
                enteredPin = ""
                errorMessage = null
            }
            else -> onDismiss()
        }
    }

    BackHandler(onBack = ::stepBackOrDismiss)

    val keyguardManager = remember(context) {
        context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    }
    val isDeviceSecure = remember(keyguardManager) {
        keyguardManager?.isDeviceSecure == true
    }

    val deviceCredentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            errorMessage = null
            failedAttempts = 0
            lockoutUntilMs = 0L
            enteredPin = ""
            when (mode) {
                PinFlowMode.CHANGE -> {
                    verifiedCurrentPin = null
                    stepIndex = 1
                }
                PinFlowMode.VERIFY_TO_DISABLE -> onSuccess()
                PinFlowMode.CREATE -> Unit
            }
        } else {
            errorMessage = "Cihaz kilidi doğrulaması iptal edildi."
        }
    }

    fun verifyCurrentStepPin(updated: String): Boolean {
        val now = System.currentTimeMillis()
        if (lockoutUntilMs > now) {
            val remainingSec = ((lockoutUntilMs - now) / 1000L).coerceAtLeast(1L)
            errorMessage = "Çok fazla hatalı deneme. $remainingSec sn bekleyin."
            enteredPin = ""
            return false
        }
        return if (PinHashUtil.verifyStoredPin(context, updated)) {
            failedAttempts = 0
            lockoutUntilMs = 0L
            true
        } else {
            enteredPin = ""
            failedAttempts++
            if (failedAttempts >= 5) {
                lockoutUntilMs = System.currentTimeMillis() + 30_000L
                failedAttempts = 0
                errorMessage = "5 hatalı deneme. 30 sn sonra tekrar deneyin."
            } else {
                errorMessage = "Mevcut PIN hatalı. Tekrar deneyin."
            }
            false
        }
    }

    fun handleDigit(digit: String) {
        val now = System.currentTimeMillis()
        if (lockoutUntilMs > now && ((mode == PinFlowMode.CHANGE && stepIndex == 0) || mode == PinFlowMode.VERIFY_TO_DISABLE)) {
            val remainingSec = ((lockoutUntilMs - now) / 1000L).coerceAtLeast(1L)
            errorMessage = "Çok fazla hatalı deneme. $remainingSec sn bekleyin."
            return
        }
        if (enteredPin.length >= 4) return
        errorMessage = null
        val updated = enteredPin + digit
        enteredPin = updated

        if (updated.length < 4) return

        when (mode) {
            PinFlowMode.CREATE -> {
                if (stepIndex == 0) {
                    draftNewPin = updated
                    enteredPin = ""
                    stepIndex = 1
                } else {
                    if (draftNewPin == updated) {
                        PinHashUtil.savePin(context, updated)
                        enteredPin = ""
                        onSuccess()
                    } else {
                        errorMessage = "PIN kodları eşleşmiyor, tekrar deneyin."
                        enteredPin = ""
                    }
                }
            }

            PinFlowMode.CHANGE -> {
                when (stepIndex) {
                    0 -> {
                        if (verifyCurrentStepPin(updated)) {
                            verifiedCurrentPin = updated
                            enteredPin = ""
                            stepIndex = 1
                        }
                    }
                    1 -> {
                        val isSameAsCurrent = (verifiedCurrentPin != null && updated == verifiedCurrentPin) ||
                            PinHashUtil.verifyStoredPin(context, updated)
                        if (isSameAsCurrent) {
                            errorMessage = "Yeni PIN mevcut PIN ile aynı olamaz."
                            enteredPin = ""
                        } else {
                            draftNewPin = updated
                            enteredPin = ""
                            stepIndex = 2
                        }
                    }
                    else -> {
                        if (draftNewPin == updated) {
                            PinHashUtil.savePin(context, updated)
                            enteredPin = ""
                            onSuccess()
                        } else {
                            errorMessage = "PIN kodları eşleşmiyor, tekrar deneyin."
                            enteredPin = ""
                        }
                    }
                }
            }

            PinFlowMode.VERIFY_TO_DISABLE -> {
                if (verifyCurrentStepPin(updated)) {
                    enteredPin = ""
                    onSuccess()
                }
            }
        }
    }

    val stepTitle = when (mode) {
        PinFlowMode.CREATE -> if (stepIndex == 0) {
            titleOverride ?: "4 Haneli PIN Belirle"
        } else {
            "PIN Kodunu Onayla"
        }
        PinFlowMode.CHANGE -> when (stepIndex) {
            0 -> "Mevcut PIN'i Doğrula"
            1 -> "Yeni PIN Belirle"
            else -> "Yeni PIN'i Onayla"
        }
        PinFlowMode.VERIFY_TO_DISABLE -> titleOverride ?: "Mevcut PIN'i Doğrula"
    }

    val stepSubtitle = when (mode) {
        PinFlowMode.CREATE -> if (stepIndex == 0) {
            subtitleOverride ?: "Uygulama kilidi ve Özel Kasa erişimi için 4 haneli yeni bir PIN girin."
        } else {
            "Doğrulamak için az önce girdiğiniz PIN kodunu tekrar girin."
        }
        PinFlowMode.CHANGE -> when (stepIndex) {
            0 -> "Devam etmek için şu an kullandığınız 4 haneli PIN kodunu girin."
            1 -> "Mevcut PIN'den farklı 4 haneli yeni bir PIN belirleyin."
            else -> "Değişikliği tamamlamak için yeni PIN kodunuzu tekrar girin."
        }
        PinFlowMode.VERIFY_TO_DISABLE -> subtitleOverride
            ?: "Bu işlemi onaylamak için mevcut 4 haneli PIN kodunuzu girin."
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues()
        .calculateBottomPadding()
        .coerceAtLeast(36.dp)

    val showBiometricRecovery = isDeviceSecure && (
        mode == PinFlowMode.VERIFY_TO_DISABLE ||
            (mode == PinFlowMode.CHANGE && stepIndex == 0)
        )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {}
            ),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 16.dp,
                    bottom = navBarBottom + 20.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            StepProgressHeader(
                stepIndex = stepIndex,
                totalSteps = totalSteps,
                stepLabel = "Adım ${stepIndex + 1} / $totalSteps",
                onBackOrClose = ::stepBackOrDismiss,
                isBackArrow = canGoBackStep
            )

            AnimatedContent(
                targetState = stepIndex,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "pin_flow_step_header"
            ) { _ ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (mode) {
                                PinFlowMode.CHANGE -> Icons.Rounded.Key
                                else -> Icons.Rounded.Shield
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = stepTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stepSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    PinDotsRow(
                        enteredCount = enteredPin.length,
                        isError = errorMessage != null && enteredPin.isEmpty()
                    )

                    AnimatedVisibility(visible = errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            PinKeypad(
                leftActionLabel = if (canGoBackStep) "Geri" else "İptal",
                onLeftAction = ::stepBackOrDismiss,
                onDigitClick = { handleDigit(it) },
                onBackspaceClick = {
                    if (enteredPin.isNotEmpty()) {
                        enteredPin = enteredPin.dropLast(1)
                    }
                }
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showBiometricRecovery) {
                    OutlinedButton(
                        onClick = {
                            @Suppress("DEPRECATION")
                            val intent = keyguardManager?.createConfirmDeviceCredentialIntent(
                                stepTitle,
                                "Devam etmek için cihaz kilidinizi doğrulayın"
                            )
                            if (intent != null) {
                                runCatching { deviceCredentialLauncher.launch(intent) }
                                    .onFailure {
                                        errorMessage = "Cihaz kilidi doğrulaması başlatılamadı."
                                    }
                            } else {
                                errorMessage = "Cihaz kilidi doğrulaması başlatılamadı."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (mode == PinFlowMode.CHANGE) {
                                "Mevcut PIN'i Unuttum • Biyometri ile Doğrula"
                            } else {
                                "Biyometri / Cihaz Kilidi ile Doğrula"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
