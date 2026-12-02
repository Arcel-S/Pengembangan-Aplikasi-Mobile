# LaporKampus

Proyek Kotlin Multiplatform (KMP) untuk aplikasi LaporKampus dengan target Android, Desktop (JVM), dan iOS.

## Struktur Folder Proyek

- `shared/` : Modul utama tempat kode bersama dan kode khusus platform berada.
  - `shared/src/commonMain/` : Kode Kotlin dan Compose UI (`App.kt`, `Greeting.kt`, `Platform.kt`) serta resource (`composeResources/`) yang dipakai di semua platform.
  - `shared/src/androidMain/` : Implementasi kode khusus Android (`Platform.android.kt`).
  - `shared/src/jvmMain/` : Implementasi kode khusus Desktop JVM (`Platform.jvm.kt`).
  - `shared/src/iosMain/` : Implementasi kode khusus iOS (`Platform.ios.kt` dan `MainViewController.kt`).
  - `shared/src/*Test/` : Unit test untuk masing-masing target (`commonTest`, `androidHostTest`, `jvmTest`, `iosTest`).
- `androidApp/` : Modul aplikasi Android (`MainActivity.kt`, `AndroidManifest.xml`, dan resource launcher) yang menjadi entry point untuk memanggil `App()` dari `:shared`.
- `desktopApp/` : Modul aplikasi Desktop JVM (`main.kt`) yang membuka window desktop `LaporKampus` dan menjalankan `App()` dari `:shared`.
- `iosApp/` : Proyek Xcode (`iOSApp.swift`, `ContentView.swift`) yang membungkus `MainViewController` dari `:shared` agar bisa berjalan di iOS.
- `gradle/` dan file konfigurasi root (`build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`) : Mengatur plugin, daftar modul, serta versi dependensi di `gradle/libs.versions.toml`.

## 1. Pembagian Kode commonMain dan Folder Platform

Kode LaporKampus yang masuk ke `commonMain`:
1. `App.kt` (`App()`): Tampilan antarmuka Compose Multiplatform (tombol dan teks sapaan) yang dirender sama di Android, Desktop, maupun iOS.
2. `Greeting.kt` (`Greeting.greet()`) dan `Platform.kt` (`sapaan()`, `expect fun namaPlatform()`): Logika penyusunan pesan sapaan yang tidak bergantung pada API sistem operasi tertentu.

Kode LaporKampus yang masuk ke folder platform:
1. `Platform.android.kt` di `androidMain`: Mengambil informasi versi SDK perangkat Android menggunakan `android.os.Build.VERSION.SDK_INT`.
2. `Platform.jvm.kt` di `jvmMain` dan `Platform.ios.kt` di `iosMain`: Menyediakan nilai nama platform khusus Desktop (`"Desktop JVM"`) dan iOS (memanggil `UIDevice.currentDevice.systemName()` dari framework UIKit), serta `MainViewController.kt` di `iosMain` sebagai penghubung UI Compose ke iOS.

## 2. Contoh expect dan actual untuk Desktop

Deklarasi di `commonMain`:

```kotlin
expect fun namaPerangkat(): String
```

Implementasi di `jvmMain` (Desktop):

```kotlin
actual fun namaPerangkat(): String =
    System.getProperty("os.name") ?: "Desktop JVM"
```

## 3. Kenapa Compiler Menolak Build Jika actual Hilang?

Kata kunci `expect` di `commonMain` berfungsi sebagai janji bahwa suatu fungsi atau deklarasi pasti disediakan oleh setiap target platform yang ikut dikompilasi. Saat compiler membangun proyek untuk target tertentu (misalnya Android, Desktop, atau iOS), compiler harus mencocokkan deklarasi `expect` tersebut dengan implementasi aslinya (`actual`) yang sesuai nama, parameter, tipe kembalian, dan nama package-nya. Jika `actual` di salah satu target tidak ada, compiler tidak punya implementasi konkret untuk dihubungkan pada platform tersebut, sehingga proses build langsung ditolak agar tidak terjadi kode yang menggantung atau error saat aplikasi dijalankan.

## 4. Bagian 3 — Implementasi `App.kt` dan Catatan Error

### Perubahan di `App.kt` (`commonMain`)

- Mengganti tampilan template awal di `shared/src/commonMain/kotlin/org/example/project/App.kt` menjadi komponen Compose dengan state `tampil` (`remember { mutableStateOf(false) }`), judul nama mahasiswa (`Marcel Kevin Togap Siagian`), tombol `"Cek platform"`, dan `AnimatedVisibility(tampil)` yang menampilkan hasil `sapaan()`.
- Menggunakan `Surface(modifier = Modifier.fillMaxSize())` dan `safeContentPadding()` agar teks memiliki kontras yang tepat di Desktop JVM serta tidak tertutup status bar di Android.
- Karena proyek memakai modul terpisah (`:androidApp`, `:desktopApp`, `:shared`), aplikasi dijalankan melalui:
  - Desktop: `./gradlew :desktopApp:run`
  - Android: `./gradlew :androidApp:installDebug`

### Catatan Error yang Ditemui dan Cara Memperbaikinya

1. **`DeviceException: No connected devices!` saat menjalankan `:androidApp:installDebug`**
   - **Pesan error**:
     ```text
     Execution failed for task ':androidApp:installDebug' (registered by plugin 'com.android.internal.application').
     > com.android.builder.testing.api.DeviceException: No connected devices!
     ```
   - **Penyebab**: Tidak ada perangkat Android fisik maupun emulator (AVD) yang terhubung ke `adb` ketika task `installDebug` dijalankan.
   - **Solusi**: Pastikan perangkat Android aktif dengan USB debugging (`adb devices`) atau siapkan dan jalankan emulator/AVD terlebih dahulu (misalnya membuat AVD `Pixel_API_36` dengan `avdmanager` dan menjalankannya via `emulator -avd Pixel_API_36`), lalu jalankan kembali `./gradlew :androidApp:installDebug`.

2. **Perbedaan nama modul Gradle (`:composeApp` vs `:desktopApp` / `:androidApp`)**
   - **Penyebab**: Pada video materi, proyek memakai modul tunggal `:composeApp`, sedangkan template KMP pada proyek ini memisahkan modul menjadi `:desktopApp`, `:androidApp`, dan `:shared` di `settings.gradle.kts`.
   - **Solusi**: Gunakan `./gradlew :desktopApp:run` untuk Desktop dan `./gradlew :androidApp:installDebug` untuk Android.

## 5. Bagian 4 — Hands-on 1–3 dan Tugas Pertemuan 1

### Implementasi Hands-on 1–3 (`commonMain`)

1. **`Handson1PlatformInfo.kt` (Expect/Actual & Tugas Pertemuan 1)**
   - Menambahkan fungsi `getGreetingMessage()` yang memanggil `namaPlatform()` (deklarasi `expect`/`actual`) untuk mengembalikan `"Halo dari ${namaPlatform()}!"`.
   - `Handson1Screen()` menampilkan sapaan lengkap `Greeting().greet()` (`Halo, Marcel Kevin Togap Siagian!`, `NIM: 123140054`, dan nama platform) serta tombol interaktif `"Cek platform"` dengan `AnimatedVisibility`.
2. **`Handson2Counter.kt` (State & Recomposition)**
   - `Handson2Screen()` menyimpan `var count by remember { mutableStateOf(0) }`, menampilkan `"Nilai: $count"`, dan menyediakan tombol `+` (`count++`) serta `-` (`count--`).
3. **`Handson3ProfileCard.kt` (Layout Dasar `Card`, `Column`, `Row`, `Modifier`)**
   - `Handson3Screen()` menampilkan kartu profil dengan `Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))` berisi `Nama: Marcel Kevin Togap Siagian`, `NIM: 123140054`, dan `Platform: ${namaPlatform()}` dalam `Row`.

## Screenshot Aplikasi

### Desktop (JVM)

![Screenshot Desktop](./screenshot_desktop.png)

### Android

![Screenshot Android](./screenshot_android.png)

---

## 6. Pertemuan 2 — Bagian 1: Model Data (`commonMain/model`)

Dilanjutkan di branch `Pertemuan_2` mengikuti **Video Bagian 1** (`Model Data, Coroutines, dan Flow`).

### Berkas yang Ditambahkan

- `shared/src/commonMain/kotlin/org/example/project/model/StatusLaporan.kt` — `sealed class StatusLaporan` (`Baru`, `Diproses(petugas)`, `Selesai(catatan)`) dan fungsi `warna(s: StatusLaporan)`.
- `shared/src/commonMain/kotlin/org/example/project/model/Laporan.kt` — `data class Laporan(id, judul, lokasi, fotoUrl: String?, status: StatusLaporan = StatusLaporan.Baru)`.
- `shared/src/commonMain/kotlin/org/example/project/model/LaporanExt.kt` — extension function `StatusLaporan.label()`, `Laporan.ringkas()`, dan `Laporan.adaFoto()` (`fotoUrl?.isNotBlank() ?: false`, tanpa `!!`).
- `shared/src/commonTest/kotlin/org/example/project/ModelLaporanTest.kt` — unit test untuk `toString()`, `equals()`, `copy()`, `warna()`, `label()`, `ringkas()`, `adaFoto()`, lambda `filter`/`map`, dan keluaran *Tebak lalu buktikan*.

### Catatan Eksperimen `Ditolak(alasan)` (Tugas Bagian 1)

Saat menambahkan sementara `data class Ditolak(val alasan: String) : StatusLaporan()`, kompilasi `:shared:compileKotlinJvm` langsung gagal dengan pesan:

```text
e: .../model/LaporanExt.kt:4:37 'when' expression must be exhaustive. Add the 'is Ditolak' branch or an 'else' branch.
e: .../model/StatusLaporan.kt:12:39 'when' expression must be exhaustive. Add the 'is Ditolak' branch or an 'else' branch.
```

Setelah cabang `is StatusLaporan.Ditolak` ditambahkan ke `warna()` (`"merah"`) dan `label()` (`"Ditolak: $alasan"`), kompilasi berhasil (`BUILD SUCCESSFUL`). Untuk menjaga model LaporKampus tetap 3 status sesuai materi, status `Ditolak` kemudian dihapus kembali.
