package com.ulgentube.app.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.ulgentube.app.BuildConfig
import com.ulgentube.app.util.NetworkSecurityGuard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.Locale

data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long
)

data class AppUpdateInfo(
    val latestVersion: String,
    val tagName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long
)

enum class InstallLaunchResult {
    LAUNCHED,
    NEEDS_UNKNOWN_SOURCES_PERMISSION,
    FAILED
}

/**
 * GitHub Releases (`ulgenzade/UlgenTube`) üzerinden yeni uygulama sürümünü denetler,
 * cihazın CPU mimarisine uygun APK'yı indirir ve Android yükleyicisini başlatır.
 */
class AppUpdateManager(
    private val context: Context,
    private val okHttpClient: OkHttpClient
) {

    suspend fun checkForUpdate(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(GITHUB_LATEST_RELEASE_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "UlgenTube-Android/${BuildConfig.VERSION_NAME}")
                .get()
                .build()

            val jsonBody = okHttpClient.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@runCatching null
                }
                if (!response.isSuccessful) {
                    throw IOException("Sürüm bilgisi alınamadı (HTTP ${response.code}).")
                }
                val body = response.body ?: throw IOException("Boş GitHub sürüm yanıtı.")
                if (body.contentLength() > MAX_API_RESPONSE_BYTES) {
                    throw IOException("GitHub API yanıtı beklenenden büyük.")
                }
                body.string()
            }

            val root = JSONObject(jsonBody)
            if (root.optBoolean("draft", false)) {
                return@runCatching null
            }

            val tagName = root.optString("tag_name").trim()
            if (tagName.isBlank()) {
                return@runCatching null
            }
            val normalizedLatest = tagName.removePrefix("v").removePrefix("V").trim()
            if (!isNewerVersion(normalizedLatest, currentVersion)) {
                return@runCatching null
            }

            val htmlUrl = root.optString("html_url")
                .takeIf { NetworkSecurityGuard.isSafePublicUrl(it) }
                ?: GITHUB_RELEASES_WEB_URL

            val releaseTitle = root.optString("name").trim().ifBlank { "UlgenTube $tagName" }
            val releaseNotes = root.optString("body").trim()
                .ifBlank { "Yeni sürüm iyileştirmeleri ve hata düzeltmeleri içerir." }

            val assetsArray = root.optJSONArray("assets")
            val apkAssets = buildList {
                if (assetsArray != null) {
                    for (i in 0 until assetsArray.length()) {
                        val obj = assetsArray.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim()
                        val dlUrl = obj.optString("browser_download_url").trim()
                        val size = obj.optLong("size", 0L).coerceAtLeast(0L)
                        if (name.endsWith(".apk", ignoreCase = true) &&
                            isAllowedGitHubDownloadUrl(dlUrl)
                        ) {
                            add(ReleaseAsset(name = name, downloadUrl = dlUrl, sizeBytes = size))
                        }
                    }
                }
            }

            val preferredAsset = pickBestApkAsset(
                assets = apkAssets,
                supportedAbis = Build.SUPPORTED_ABIS.toList()
            )

            AppUpdateInfo(
                latestVersion = normalizedLatest,
                tagName = tagName,
                releaseTitle = releaseTitle,
                releaseNotes = releaseNotes,
                htmlUrl = htmlUrl,
                apkDownloadUrl = preferredAsset?.downloadUrl,
                apkFileName = preferredAsset?.name,
                apkSizeBytes = preferredAsset?.sizeBytes ?: 0L
            )
        }
    }

    suspend fun downloadUpdateApk(
        info: AppUpdateInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val downloadUrl = info.apkDownloadUrl?.takeIf { isAllowedGitHubDownloadUrl(it) }
                ?: throw IllegalStateException("Bu sürüm için indirilebilir APK paketi bulunamadı.")

            val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME).apply { mkdirs() }
            val canonicalRoot = updatesDir.canonicalPath + File.separator
            updatesDir.listFiles()?.forEach { old -> runCatching { old.delete() } }

            val rawName = info.apkFileName
                ?.substringAfterLast('/')
                ?.replace(Regex("""[^A-Za-z0-9._-]"""), "_")
                ?.takeIf { it.endsWith(".apk", ignoreCase = true) }
                ?: "UlgenTube-${info.latestVersion}.apk"

            val partFile = File(updatesDir, "$rawName.part")
            val finalFile = File(updatesDir, rawName)
            if (!partFile.canonicalPath.startsWith(canonicalRoot) ||
                !finalFile.canonicalPath.startsWith(canonicalRoot)
            ) {
                throw SecurityException("Geçersiz güncelleme dosya yolu.")
            }

            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "UlgenTube-Android/${BuildConfig.VERSION_NAME}")
                .get()
                .build()

            onProgress(0f)
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Güncelleme APK'sı indirilemedi (HTTP ${response.code}).")
                }
                val body = response.body ?: throw IOException("Boş indirme yanıtı.")
                val declaredLength = body.contentLength().takeIf { it > 0L } ?: info.apkSizeBytes
                if (declaredLength > MAX_APK_DOWNLOAD_BYTES) {
                    throw IOException("Güncelleme paketi 300 MB güvenlik sınırını aşıyor.")
                }

                body.byteStream().use { input ->
                    partFile.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 4)
                        var totalRead = 0L
                        var lastReportedProgress = -1f
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            totalRead += read
                            if (totalRead > MAX_APK_DOWNLOAD_BYTES) {
                                throw IOException("Güncelleme paketi 300 MB güvenlik sınırını aşıyor.")
                            }
                            output.write(buffer, 0, read)
                            if (declaredLength > 0L) {
                                val pct = (totalRead.toFloat() / declaredLength.toFloat()).coerceIn(0f, 0.99f)
                                if (pct - lastReportedProgress >= 0.015f) {
                                    lastReportedProgress = pct
                                    onProgress(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (!partFile.exists() || partFile.length() <= 0L) {
                throw IOException("İndirilen güncelleme dosyası boş.")
            }
            if (finalFile.exists()) {
                finalFile.delete()
            }
            if (!partFile.renameTo(finalFile)) {
                partFile.copyTo(finalFile, overwrite = true)
                partFile.delete()
            }
            onProgress(1f)
            finalFile
        }
    }

    fun installApk(context: Context, apkFile: File): InstallLaunchResult {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return InstallLaunchResult.FAILED
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permissionIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return runCatching {
                context.startActivity(permissionIntent)
                InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION
            }.getOrDefault(InstallLaunchResult.FAILED)
        }

        return runCatching {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            InstallLaunchResult.LAUNCHED
        }.getOrDefault(InstallLaunchResult.FAILED)
    }

    companion object {
        internal fun isAllowedGitHubDownloadUrl(url: String?): Boolean {
            if (url.isNullOrBlank()) return false
            if (!url.startsWith("https://", ignoreCase = true)) return false
            if (!NetworkSecurityGuard.isSafePublicUrl(url)) return false
            val host = runCatching {
                java.net.URI(url.trim()).host?.lowercase(Locale.ROOT)
            }.getOrNull() ?: return false
            return host == "github.com" ||
                host.endsWith(".github.com") ||
                host == "githubusercontent.com" ||
                host.endsWith(".githubusercontent.com")
        }

        private const val GITHUB_LATEST_RELEASE_API =
            "https://api.github.com/repos/ulgenzade/UlgenTube/releases/latest"
        private const val GITHUB_RELEASES_WEB_URL =
            "https://github.com/ulgenzade/UlgenTube/releases/latest"
        private const val UPDATES_DIR_NAME = "updates"
        private const val MAX_API_RESPONSE_BYTES = 2L * 1024 * 1024
        private const val MAX_APK_DOWNLOAD_BYTES = 300L * 1024 * 1024

        /**
         * Semantik sürüm string'lerini (`v2.2.2`, `2.2.1`, `2.3.0-beta`) karşılaştırarak
         * [latestRaw] sürümünün [currentRaw] sürümünden gerçekten yeni olup olmadığını döndürür.
         */
        internal fun isNewerVersion(latestRaw: String, currentRaw: String): Boolean {
            fun parseParts(raw: String): List<Int> {
                val cleaned = raw.trim()
                    .removePrefix("v")
                    .removePrefix("V")
                    .substringBefore('-')
                    .substringBefore('+')
                return cleaned.split('.').map { seg ->
                    seg.filter(Char::isDigit).toIntOrNull() ?: 0
                }
            }

            val latestParts = parseParts(latestRaw)
            val currentParts = parseParts(currentRaw)
            if (latestParts.isEmpty() || latestParts.all { it == 0 }) return false

            val maxLen = maxOf(latestParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val l = latestParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }
            return false
        }

        /**
         * Cihazın desteklediği ABI sırasına (`SUPPORTED_ABIS`) göre en uygun `.apk` dosyasını,
         * eşleşme yoksa `universal` paketini, o da yoksa ilk `.apk` dosyasını seçer.
         */
        internal fun pickBestApkAsset(
            assets: List<ReleaseAsset>,
            supportedAbis: List<String>
        ): ReleaseAsset? {
            if (assets.isEmpty()) return null
            val apkAssets = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
            if (apkAssets.isEmpty()) return null

            for (abi in supportedAbis) {
                val normalizedAbi = abi.trim().lowercase(Locale.ROOT)
                if (normalizedAbi.isBlank()) continue
                val matched = apkAssets.firstOrNull { asset ->
                    asset.name.lowercase(Locale.ROOT).contains(normalizedAbi)
                }
                if (matched != null) return matched
            }

            return apkAssets.firstOrNull {
                it.name.lowercase(Locale.ROOT).contains("universal")
            } ?: apkAssets.firstOrNull()
        }
    }
}
