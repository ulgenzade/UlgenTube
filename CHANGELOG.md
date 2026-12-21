# Değişiklik Günlüğü (Changelog)

Bu projedeki tüm önemli değişiklikler bu dosyada belgelenir.

## [2.3.4] - 2026-12-21

### Düzeltmeler & İyileştirmeler
- **Instagram Çerezsiz Çoklu Fotoğraf (Carousel) Çıkarıcısı**: Instagram'ın anonim embed ve GraphQL uç noktalarını kısıtlaması nedeniyle tek kapak görseline düşen çoklu gönderiler için `SocialImageExtractor` başına Katman 0 olarak çerezsiz SSR `<script type="application/json">` (`carousel_media` / `image_versions2` / `video_versions`) ayrıştırıcısı eklendi; tüm slaytlar oturum gerektirmeden eksiksiz listeleniyor.
- **Kararlılık ve Platform Uyumluluğu**: Instagram hikaye/profil indirme, YouTube, X (Twitter), Reddit, TikTok ve Pinterest akışları `v2.3.3` kararlı tabanıyla korundu; 6 slaytlı (eksik boyut ve video slayt içeren) birim testi eklendi ve 56 birim test doğrulandı.

---

## [2.3.3] - 2026-12-13

### Yeni Özellikler & Arayüz Yenilemesi
- **Gece Mavisi & Turkuaz Nane Arayüzü**: Tüm ana ekranlar, sekme geçiş animasyonları, açılır pencereler ve ses bitrate/kalite etiketleri yenilendi; Android 17+ edge-to-edge alt gezinme çubuğu çakışmaları giderildi.
- **Tam Ekran Özel Kasa & Çok Adımlı PIN Sistemi**: İndirmelerim üst çubuğu ve Ayarlar üzerinden erişilebilen tam ekran Özel Kasa ekranı eklendi; 2 adımlı PIN oluşturma/onaylama, mevcut PIN veya biyometri doğrulamalı 3 adımlı PIN değiştirme, PIN kaldırma doğrulaması, kasaya toplu medya ekleme/çıkarma ve uygulama arka plana alındığında otomatik kilitleme desteği getirildi.
- **Yenilenen Medya Stüdyosu & Video Oynatıcı**: Medya Stüdyosu içerik önizleme/tam ekran açma ve alt buton yerleşimiyle baştan tasarlandı; Video Oynatıcı üst kontrol paneli kompaktlaştırılıp medya başlığı görünür hale getirildi.

### Düzeltmeler & Güvenlik İyileştirmeleri
- **Play Protect Uyumluluğu**: Açılışta arka planda otomatik `yt-dlp` güncelleme tetiklemesi kaldırılarak Play Protect sezgisel uyarısı giderildi (`yt-dlp` güncellemesi Ayarlar'dan isteğe bağlı manuel olarak yapılabilir).
- **FFmpeg `libc++_shared.so` & Müzik İndirme Düzeltmesi**: `LocalFfmpegProcessor` için `LD_LIBRARY_PATH` ve otomatik `FFmpeg.init()` yapılandırması eklenerek FFmpeg birleştirme/dönüştürme hataları çözüldü.
- **Hesap Güvenli Instagram Çıkarıcı**: Oturum açıkken gizli WebView açılması kaldırılarak tek oturumlu `yt-dlp` + anonim önizleme akışına geçildi.
- **Güvenlik & Sızıntı Sertleştirmesi**: Bellek/coroutine/WebView yaşam döngüsü iyileştirmeleri, Ayarlar sadeleştirmesi ve birim test kapsamı (`SecurityFixesTest`, `YtDlpAutoUpdatePolicyTest`, `WebViewMediaSnifferTest`) genişletildi.

---

## [2.3.2] - 2026-12-06

### Düzeltmeler & İyileştirmeler
- **Platform Bazlı Çerez İzolasyonu**: Kayıtlı tarayıcı/çerez oturumları artık Instagram, Reddit, TikTok, X ve diğer platformlar için yalnızca kendi alan adlarıyla eşleşen çerezleri kullanıyor; başka bir platformdaki oturum diğerini etkilemiyor.
- **Instagram Oturum & Sniffer Doğruluğu**: Yalnızca başka platform çerezleri varken Instagram WebView Sniffer'ın atlanması giderildi; Instagram oturumu `sessionid`/`ds_user_id` ile doğrulanıyor.
- **YouTube Innertube Çerez Sertleştirme**: Ayarlar'dan çerezler kapalıyken veya yalnızca anonim YouTube çerezleri varken Innertube API isteklerine çerez eklenmesi engellendi; süresi dolmuş çerezler filtrelendi.
- **Oynatma Listesi & Yedek İndirme Kararlılığı**: `yt-dlp` oynatma listesi analizine platform bazlı çerez ve YouTube istemci ayarları eklendi; Instagram/TikTok/Reddit doğrudan video indirmelerinde bağlantı hatası olursa otomatik `yt-dlp` yedeğine geçiş sağlandı.

---

## [2.3.1] - 2026-12-06

### Düzeltmeler
- **YouTube `The page needs to be reloaded.` Hatası Düzeltildi**: Varsayılan ayarlarla yapılan YouTube indirmelerinin doğrudan hızlı Innertube + `MediaMuxer` motorunu kullanması sağlandı; yedek motor başarısız olduğunda otomatik taze akış yedeği eklendi.
- **360p Kalite Kısıtı Giderildi**: Instagram veya başka platformlarda açılan tarayıcı oturum çerezlerinin YouTube kalite listesini 360p'ye düşürmesi engellendi; 720p, 1080p ve üzeri tüm çözünürlükler sorunsuz seçilip indirilebiliyor.
- **Akış Yenileme & Kararlılık**: Süresi dolan veya reddedilen YouTube video/ses akışları için otomatik URL tazeleme eklendi.

---

## [2.3.0] - 2026-12-01

### Yeni Özellikler
- **Uygulama İçi Güncelleyici**: Açılışta sessiz ve Ayarlar > Hakkında üzerinden tek tıkla GitHub Releases kontrolü; cihaz mimarisine uygun APK'yı uygulama içinden indirip kurma veya GitHub sayfasını açma seçeneği.
- **Uygulama İmzalandı**: Yayın paketleri kalıcı release imzasıyla imzalandı.

### İyileştirmeler & Düzeltmeler
- **Instagram Çoklu Medya & Oturumlu İndirme**: 20 slayta kadar carousel galerilerdeki tüm fotoğraf ve videoların eksiksiz listelenmesi ve oturumlu gönderi çözümü iyileştirildi.
- **TikTok Çoklu Fotoğraf Slaytları**: Slayt gönderilerindeki tüm fotoğraflar indirilebiliyor.
- **Material 3 Arayüz & Animasyon Yenilemesi**: Ekran geçişleri, listeler, mini oynatıcı ve ilerleme çubukları sade Material 3 tasarımıyla akıcı hale getirildi; dar ekranlarda sığmayan yazılar düzeltildi.

---

## [2.2.1] - 2026-11-29

### Düzeltmeler
- **Reddit `v.redd.it` Sesli Video Düzeltmesi**: API IP engeline takılmadan doğrudan `DASHPlaylist.mpd` ve aralık yoklaması üzerinden ses + görüntü birleştirme eklendi.

---

## [2.2.0] - 2026-11-26

### Yeni Özellikler
- **Çevrimdışı Evrensel Format Dönüştürücü**: Görsel (`JPG ↔ PNG ↔ WEBP ↔ BMP ↔ GIF`), Video (`MP4 ↔ MKV ↔ WEBM ↔ MOV ↔ AVI ↔ TS`) ve Ses (`MP3 ↔ M4A ↔ AAC ↔ FLAC ↔ WAV ↔ OPUS ↔ OGG`) dönüştürme araçları eklendi.
- **Redgifs HD MP4, Kırpma & En-Boy Oranı Düzeltmeleri**: Tarayıcı, paylaşım popup'ı, kilit ekranı ve arka plan kararlılık iyileştirmeleri tamamlandı.

---

## [2.1.0] - 2026-11-22

### Yeni Özellikler
- **YouTube Innertube + Android Native `MediaMuxer` Motoru**: 4K (`2160p`), 2K (`1440p`), `1080p60`, `HDR / 10-bit` (`AV1`, `VP9`, `H.264`) akışları doğrudan Innertube (`IOS 20.10.4` / `ANDROID 20.10.38` + `IOS_PRODUCER`) üzerinden ~0.4 saniyede çözme ve Android 10–15+ (`targetSdk 35`) SELinux kısıtına takılmadan yerel `MediaMuxer` ile kayıpsız birleştirme (25 GB akış desteği, 4K60 dinamik 4–16 MB tampon).
- **YouTube Music Albüm & Hızlı Playlist Motoru**: `music.youtube.com/browse/MPREb_...`, `list=OLAK5uy_...` ve `list=PL...` bağlantıları `WEB_REMIX` üzerinden ~0.4 saniyede çözülür; albüm/playlist şarkıları doğrudan Innertube ile yüksek hızda iner.
- **Altyazı (`.vtt`) & Tek Satır Temizleyici**: İmzalı YouTube altyazı indirme, Android 10+ Scoped Storage (`filesDir/subtitles`) dahili oynatıcı CC uyumu ve kaydırmalı VTT çift satır tekilleştirme.
- **Instagram Hikaye, Oturum & Tam Ekran Hesap Girişi**: `InAppCookieLoginDialog` tam ekran yeniden tasarımı (Instagram, YouTube, X, TikTok, Reddit), `X-CSRFToken` + doğrudan `/api/v1/media/{id}/info/` hikaye çıkarıcı ve oturumlu WebView sniffer yedeği.
- **Reddit 18+ (NSFW) & Redgifs v2 HD MP4**: `over18=1` + oturum çerezleri, Reddit yaş kapısı/logo filtresi ve Redgifs v2 geçici token ile doğrudan HD MP4 indirme.
- **İndirme Yönetimi & Akıllı UX**: Duraklat / Devam Et (tekil ve toplu), uzun basarak Çoklu Seçim (Özel Kasa / Toplu Sil), aynı dosya varsa *"İçeriği Göster / Yine de İndir"* onay penceresi, Akıllı Hızlı İndir Hafızası, kapaktan İndirmeden Önizle (`▶`), Codec/Boyut kıyas rozetleri ve Canlı Depolama Çubuğu.
- **5 Kategorili Sayfalandırılmış Ayarlar & Hata Teşhis Günlüğü**: Ayarlar 5 temiz alt sayfaya ayrıldı; hassas verileri maskeleyen `DiagnosticLogManager` ile hatalı indirme kartından, hata penceresinden ve Ayarlar'dan tek tıkla kopyalama / `.txt` dosya paylaşımı eklendi.
- **Dahili PiP Oynatıcı, Mini Müzik Çalar Pro, Stüdyo Pro & Özel Kasa**: Media3 PiP video oynatıcı, 5 bantlı Ekolayzır + LRC şarkı sözleri, 9 araçlı FFmpeg Stüdyo Pro, kanal takibi (RSS), JSON yedekleme/geri yükleme ve SHA-256 PIN/biyometrik kilitli Özel Kasa (Room v4).

### Düzeltmeler
- 1080p/4K indirmelerinin SELinux FFmpeg hatası nedeniyle 360p'ye düşmesi tamamen giderildi.
- Paralel indirme kapalıyken oluşan 90 KB/s YouTube hız kısıtlaması 4 MB sıralı HTTP Range parçalarıyla çözüldü.
- Özel Kasa gizlilik filtresi, Stüdyo scroll taşması, WebM audio MIME çakışması, WebView ve ViewModel bellek sızıntıları giderildi.

---

## [2.0.0] - 2026-11-19

### Yeni Özellikler
- **Varsayılan Tercihle Tek Tıkla Hızlı İndir**: Ayarlar'daki varsayılan video kalitesi ve ses formatına göre indirme penceresinde anında *"Hızlı Video"* ve *"Hızlı Ses"* butonları.
- **SponsorBlock & Bölüm (Chapters) Gömme**: YouTube videolarındaki sponsor/intro/outro bölümlerini otomatik kesme (`--sponsorblock-remove`) ve bölüm işaretlerini gömme (`--embed-chapters`).
- **Tamamlandı Bildiriminden Doğrudan Aç / Paylaş**: Uygulamaya girmeden doğrudan bildirim üzerinden dosyayı açma veya WhatsApp/Telegram'a paylaşma.
- **Duplicate Tespiti & Kütüphane Arama/Sıralama**: Daha önce indirilen bağlantılarda uyarı + kütüphanede başlık/kanal/platform araması ve `En Yeni / En Eski / En Büyük / A → Z` sıralama.
- **3 Seçenekli Gerçek Dosya Silme Onay Diyaloğu**: Geçmişten silerken *"Cihazdan da Sil (Kalıcı)"*, *"Sadece Geçmişten Sil"* ve *"İptal"* seçimi.
- **Yalnızca Wi-Fi Modu**: Mobil veride büyük indirmeleri bekleten ağ koruması.
- **Zaman Aralığı Kırpma (Clip / Trim İndirme)**: Kick, Twitch VOD veya uzun YouTube videolarında yalnızca seçilen başlangıç–bitiş aralığını indirme.
- **Oynatma Listesi (Playlist) Toplu İndirme**: YouTube/SoundCloud listelerinden checkbox ile seçim yapıp 3 paralel kuyrukta Video/MP3 indirme.
- **Altyazı (Subtitles) Seçme & Videoya Gömme**: Mevcut TR/EN ve diğer altyazı dillerini seçip videoya gömme veya `.srt` olarak kaydetme.
- **Çoklu Link (Batch URL) Ayıklama**: Tek metin/paylaşım içindeki birden fazla bağlantıyı toplu indirme.
- **Kaldığı Yerden Sürdürme (Resume)**: Kopan 4K/VOD indirmelerini `.part` dosyaları üzerinden `--continue` / `aria2c -c` ile devam ettirme.
- **Güvenli Çerez (`cookies.txt`) Desteği**: Özel uygulama dizininde Netscape çerez içe aktarma ve temizleme.
- **Çevrimdışı FFmpeg Medya Stüdyosu**: İndirilen veya galeriden seçilen herhangi bir videoyu internet olmadan **MP3'e Çevir**, **WhatsApp/Discord Sıkıştır**, **GIF Oluştur** veya **Sesini Kaldır (Mute)**.
- **Zero-Friction 2.5 sn Sessiz Paylaşım Kapsülü + Quick Settings Tile**: Paylaşımda otomatik varsayılan indirme kapsülü ve bildirim paneli kısayolu.
- **Dahili Media3 Mini Müzik Çalar**: İndirilen müzikleri doğrudan UlgenTube içinden arka planda çalma.
- **Platform Bazlı Alt Klasörleme & Dosya Adı Şablonları**: `Movies/UlgenTube/YouTube/` alt klasörleme ve `{title}`, `{author} - {title}`, `{date}_{title}` şablonları.

### Güvenlik & Mimari
- **3 Turlu Güvenlik Denetimi (21/21 Bulgu Yamalandı)**: `NetworkSecurityGuard` (`SafePublicDns` SSRF/DNS rebinding & kısaltılmış/octal/hex IPv4 koruması), Coil `ImageLoaderFactory`, `yt-dlp --proto http,https`, format ID/selector/height whitelist, `5 MB` / `500 MB` DoS sınırları, `allowBackup="false"`, `usesCleartextTraffic="false"`, daraltılmış `FileProvider`, `canonicalPath` containment, `ErrorMessageSanitizer`, Android 15 `onTimeout` ve Room `MIGRATION_1_2` + `MIGRATION_2_3`.
- **Çoklu Mimari Release Desteği**: `universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86` APK üretimi ve otomatik GitHub Releases iş akışı.

---

## [1.0.0] - 2026-11-19

### Eklenenler
- Snaptube tarzı şeffaf paylaşım popup'ı (`SharePopupActivity`), çift motorlu medya ayrıştırıcı (`yt-dlp` + Sosyal Medya Görsel/Galeri Extractor), Kick/YouTube/Twitch gerçek FPS/HDR kalite seçimi, FFmpeg küçültme, 7 ses formatı, Neon Play logosu ve Material 3 Expressive arayüz.
