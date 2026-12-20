# PassHub

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-3DDC84?logo=android&logoColor=white)
![Security](https://img.shields.io/badge/Encryption-AES--256--GCM-8C1D18)

**PassHub** adalah aplikasi *password manager* berbasis Android yang dibangun menggunakan **Kotlin** dan **Jetpack Compose** dengan arsitektur **MVVM**. Seluruh kredensial disimpan secara lokal dan terenkripsi menggunakan **AES-256-GCM** yang dikelola oleh **Android Keystore**, dilengkapi dukungan *Biometric Unlock*, *Password Checkup*, *Auto-Clear Clipboard*, *Import/Export CSV*, serta layanan sistem **Android Autofill**.

---

## Fitur Utama

### Manajemen Kredensial
* **CRUD Lengkap:** Tambah, lihat detail, edit, dan hapus akun beserta catatan (*note*).
* **Pencarian Real-Time:** Filter daftar situs dan akun secara instan langsung dari beranda.
* **Pemilih Aplikasi Terpasang (*Select App*):** Memilih aplikasi yang terpasang di perangkat lengkap dengan ikon dan *package name* tanpa mengetik manual.
* **Ikon Dinamis (`SiteOrAppIcon`):** Otomatis menampilkan ikon asli aplikasi terpasang via `PackageManager`, mengambil *favicon* untuk domain website, atau menampilkan ikon *Globe* sebagai *fallback*.
* **Berbagi Kredensial Aman:** Bagikan informasi akun melalui *Android Share Sheet* dengan dialog konfirmasi peringatan teks biasa terlebih dahulu.

### Keamanan & Privasi
* **Enkripsi AES-256-GCM (Android Keystore):** Setiap kata sandi dienkripsi dengan *Initialization Vector* (IV) unik sebelum masuk ke Room Database dan didekripsi secara *thread-safe* saat dibutuhkan.
* **Password Generator:** Membuat kata sandi acak 16 karakter berbasis `SecureRandom` yang menjamin kombinasi huruf besar, huruf kecil, angka, dan simbol.
* **Biometric Unlock:** Mengamankan akses aplikasi menggunakan sidik jari, pengenalan wajah, atau kunci layar perangkat (PIN/Pola/Sandi) melalui `BiometricPrompt`.
* **Auto-Clear Clipboard:** Menandai kata sandi yang disalin sebagai konten sensitif dan otomatis menghapus isi *clipboard* setelah **30 detik**.

### Audit & Integrasi Sistem
* **Password Checkup:** Menganalisis seluruh kata sandi tersimpan secara lokal ke dalam 3 kategori interaktif (*expandable*):
  * **Compromised:** Kata sandi terlalu pendek (< 6 karakter) atau termasuk kata sandi umum.
  * **Reused:** Kata sandi yang digunakan ulang pada lebih dari satu akun.
  * **Weak:** Kata sandi < 8 karakter atau kurang variasi jenis karakter.
* **Android Autofill Service:** Mendukung *Auto sign-in* (`onFillRequest`) untuk mengisi form login di aplikasi lain maupun browser, serta *Offer to save passwords* (`onSaveRequest`) untuk menawarkan penyimpanan kredensial baru secara otomatis.
* **Backup & Migrasi CSV:** Ekspor seluruh kredensial ke file `.csv`, impor dari file `.csv` (otomatis mendeteksi pemisah `,` atau `;` serta UTF-8 BOM), dan opsi hapus massal seluruh data dengan dialog konfirmasi.

---

## Tech Stack & Arsitektur

PassHub menerapkan pola arsitektur **MVVM (Model-View-ViewModel)** + **Repository Pattern** dengan aliran data reaktif berbasis `StateFlow` dan *Kotlin Coroutines*.

| Kategori | Teknologi |
| :--- | :--- |
| **Bahasa** | Kotlin |
| **UI Toolkit** | Jetpack Compose, Material 3, Compose Animation |
| **Navigasi** | Navigation Compose (`NavHost` + transisi kustom) |
| **Penyimpanan Lokal** | Room Database, `SharedPreferences` |
| **Kriptografi & Keamanan** | Android Keystore (`AES/GCM/NoPadding`), `SecureRandom`, `androidx.biometric` |
| **Integrasi OS** | `AutofillService` (`AssistStructure`), `PackageManager`, `ClipboardManager`, Storage Access Framework |
| **Asynchronous** | Kotlin Coroutines & Flow |

---

## Struktur Proyek

```text
app/src/main/java/com/atpro/PassHub/
├── autofill/
│   └── PassHubAutofillService.kt        # Layanan Autofill sistem
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt               # Konfigurasi Room Database
│   │   ├── PasswordDao.kt               # Query CRUD & hapus massal
│   │   └── PasswordEntity.kt            # Skema tabel password_table
│   └── repository/
│       └── PasswordRepository.kt        # Abstraksi enkripsi/dekripsi & akses Room
├── presentation/
│   ├── components/
│   │   └── SiteOrAppIcon.kt             # Resolver ikon aplikasi, favicon web, & globe
│   ├── navigation/
│   │   ├── AppNavHost.kt                # Konfigurasi rute & animasi antar layar
│   │   └── Screen.kt                    # Definisi rute navigasi
│   ├── screens/
│   │   ├── WelcomeScreen.kt             # Halaman pembuka
│   │   ├── NavigationScreen.kt          # Scaffold Bottom Navigation + AnimatedContent
│   │   ├── HomeScreen.kt                # Daftar akun, pencarian, & tombol tambah
│   │   ├── AddPasswordScreen.kt         # Form tambah password, App Picker, & Generator
│   │   ├── AccountDetailScreen.kt       # Detail, edit, hapus, salin, & share akun
│   │   ├── CheckupScreen.kt             # Audit keamanan password
│   │   └── SettingsScreen.kt            # Pengaturan keamanan, Autofill, & Import/Export CSV
│   └── viewmodels/
│       ├── HomeViewModel.kt
│       ├── AddPasswordViewModel.kt
│       ├── AccountDetailViewModel.kt
│       ├── CheckupViewModel.kt
│       └── SettingsViewModel.kt
├── security/
│   ├── biometric/
│   │   └── BiometricHelper.kt           # BiometricPrompt + fallback kunci layar
│   ├── crypto/
│   │   ├── CryptoManager.kt             # Enkripsi & dekripsi AES-256-GCM (Keystore)
│   │   └── PasswordGenerator.kt         # Generator password kuat
│   └── ClipboardHelper.kt               # Salin sensitif & auto-clear clipboard 30 detik
├── ui/theme/                            # Palet warna
└── MainActivity.kt                      # FragmentActivity + gerbang BiometricLockScreen
```

---

## Tangkapan Layar

| Accounts | Checkup | Settings |
| :---: | :---: | :---: |
| ![Home](docs/screenshots/home.png) | ![Checkup](docs/screenshots/checkup.png) | ![Settings](docs/screenshots/settings.png) |

---

## Lisensi

Proyek ini dilisensikan di bawah lisensi [MIT](LICENSE).
