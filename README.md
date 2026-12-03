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

---

## 7. Pertemuan 2 — Bagian 2: Coroutines (`commonMain/data`)

Dilanjutkan pada branch `Pertemuan_2` mengikuti **Video Bagian 2** (`Menunggu server tanpa layar membeku`).

### Berkas yang Diubah & Ditambahkan

- `gradle/libs.versions.toml` & `shared/build.gradle.kts` — mendaftarkan `kotlinx-coroutines-core` (`1.11.0`) dan menambahkannya ke `commonMain.dependencies`.
- `shared/src/commonMain/kotlin/org/example/project/data/LaporanSumber.kt` — `suspend fun ambilLaporan(id: Int)` (`delay(1000)`), `suspend fun ambilRiwayat(id: Int)` (`delay(800)`), dan `suspend fun muatDetail(id: Int)` memakai `withContext(Dispatchers.IO)` (`import kotlinx.coroutines.IO`).
- `shared/src/jvmTest/kotlin/org/example/project/CoroutinesBagian2Test.kt` — unit test JVM untuk urutan eksekusi `launch`/`async`, pengukuran waktu `measureTimeMillis` (800 ms, 1500 ms, dan anti-pola `async { }.await()`), serta `muatDetail()`.

### Hasil Pengukuran & Penjelasan (Tugas Bagian 2)

Pengukuran lewat `./gradlew :shared:jvmTest` (`CoroutinesBagian2Test`) menghasilkan:

```text
Bersamaan (1000 & 800): 1001 ms
Berurutan (1000 & 800): 1800 ms
async{}.await() satu baris: 1802 ms
Bersamaan (1000 & 1500): 1501 ms
Berurutan (1000 & 1500): 2501 ms
```

- **Kenapa `async` lebih cepat:** Saat dua blok `async { ... }` dimulai terlebih dulu sebelum `.await()` dipanggil, kedua proses penantian (`1000 ms` dan `800 ms`, atau `1000 ms` dan `1500 ms`) berjalan bersamaan pada thread coroutine, sehingga total waktu hanya mengikuti proses yang paling lama (`~1001 ms` atau `~1501 ms`).
- **Kenapa `async { ... }.await()` satu baris kembali lambat (`1802 ms`):** Karena `.await()` langsung dipanggil pada baris pertama, eksekusi berhenti menunggu `ambilLaporan(7)` selesai (`1000 ms`) sebelum baris kedua `async { ambilRiwayat(7) }` sempat dimulai (`800 ms`), sehingga perilakunya kembali berurutan.

## 8. Pertemuan 2 — Bagian 3: Flow, Interface Sumber, dan Penanganan Error

- `shared/src/commonMain/kotlin/org/example/project/data/LaporanSumber.kt`: menambahkan `pantauStatus(id: Int): Flow<StatusLaporan>` (tanpa kata kunci `suspend`) memakai builder `flow { ... }` untuk memancarkan `Baru`, `Diproses("Pak Joko")` (`delay(1500)`), dan `Selesai("Lampu proyektor diganti")` (`delay(2000)`).
- `shared/src/commonMain/kotlin/org/example/project/data/Sumber.kt`: mendefinisikan kontrak generik `interface Sumber<T>`, helper `contohLaporan(id: Int)`, serta `class SumberLaporanPalsu : Sumber<Laporan>` yang memancarkan 3 pembaruan status menggunakan `.copy(status = ...)` (Tugas Bagian 3 No. 3).
- `shared/src/commonMain/kotlin/org/example/project/data/MuatAman.kt`: mendeklarasikan `val sumber: Sumber<Laporan> = SumberLaporanPalsu()` dan `suspend fun muatAman(id: Int): String` dengan validasi `require(id > 0)`, melempar ulang `CancellationException` agar pembatalan *structured concurrency* tetap berjalan, serta menangkap `Exception` lain menjadi `"Gagal memuat laporan #$id"`.
- `shared/src/jvmTest/kotlin/org/example/project/FlowBagian3Test.kt`: memverifikasi perilaku *cold flow* (`aliran.collect` 2x berurutan menghasilkan 6 emisi dengan total waktu `7019 ms`), rantai operator `filter` -> `map` -> `onEach` -> `collect` (4 baris selang-seling `Log:` dan `Notifikasi:`), `SumberLaporanPalsu().pantau(7)`, pembatalan `muatAman(7)`, dan penanganan error Flow melalui `.catch { emit("Status tidak bisa dimuat") }`.
- **Eksperimen Penukaran `.map` dan `.filter` (Tugas Bagian 3 No. 2):**
  - Saat menulis `pantauStatus(7).map { it.label() }.filter { it !is StatusLaporan.Baru }`, kompilasi `:shared:compileTestKotlinJvm` gagal dengan error `IMPOSSIBLE_IS_CHECK_ERROR: Check for instance is always 'true'.`
  - **Penyebab:** `.map { it.label() }` mengubah aliran dari `Flow<StatusLaporan>` menjadi `Flow<String>`, sehingga operator `.filter` berikutnya menerima `String` yang tidak pernah bisa bertipe `StatusLaporan.Baru` (pengecekan `!is` selalu bernilai `true`). Solusinya adalah memfilter sebelum `.map` atau memfilter string hasil `.map` (`.filter { it != "Menunggu petugas" }`).

---

## 9. Pertemuan 3 — Dasar Compose Multiplatform (`Pertemuan_3`)

Dilanjutkan pada branch `Pertemuan_3` (bercabang dari `Pertemuan_2`) untuk membangun antarmuka **LaporKampus** di `shared/src/commonMain/kotlin/org/example/project/ui/`.

### Bagian 1 (`Pertemuan3: Bagian 1`) — `@Composable`, Teks, Tombol, dan Ikon
- Menambahkan `org.jetbrains.compose.material:material-icons-core` (`1.7.3`) ke `gradle/libs.versions.toml` dan `shared/build.gradle.kts` agar `Icons.Default.*` tersedia di `commonMain`.
- `ui/Sapaan.kt`: menambahkan `SapaanPelapor(nama)` (`24.sp`) dan `TombolAksi` (`Button`, `OutlinedButton`, `TextButton`, `Text` dengan `maxLines = 1` & `TextOverflow.Ellipsis`, `Icon(Icons.Default.Warning, ...)`, serta `painterResource(Res.drawable.compose_multiplatform)`).
- **Eksperimen panggilan `@Composable` dari fungsi biasa (Tugas Bagian 1 No. 2):** saat memanggil `SapaanPelapor("Budi")` di dalam `fun panggilTanpaComposable()`, `:shared:compileKotlinJvm` gagal dengan error:
  ```text
  Functions which invoke @Composable functions must be marked with the @Composable annotation
  @Composable invocations can only happen from the context of a @Composable function
  ```

### Bagian 2 (`Pertemuan3: Bagian 2`) — `Column`, `Row`, `Box`, dan Urutan `Modifier`
- `data/LaporanContoh.kt`: menambahkan `contohTigaLaporan` dan helper `buatLaporanBanyak(jumlah = 200)`.
- `ui/LayarDaftar.kt`: `LayarDaftar` berbasis `Column` (`Arrangement.spacedBy(12.dp)` default, mendukung pengujian `SpaceBetween` dan `Center`).
- `ui/BarisLokasi.kt`: `BarisLokasi` berbasis `Row` dengan `Alignment.CenterVertically`, ikon pin, dan parameter bobot `weight` (default `1f` pada `lokasi`, mendukung uji rasio `2f` vs `1f`).
- `ui/LabelStatus.kt` & `ui/FotoLaporan.kt`: `FotoAtauKosong`, `LabelStatus(status)` memakai *Pair* (`to`) + `RoundedCornerShape(50)`, `FotoLaporan` (`Box` + `Alignment.TopEnd` beserta opsi `badgeDiAtas` untuk menguji urutan anak `Box`), serta `DemoUrutanModifier` (`.padding(16.dp).background(...).clickable { ... }.padding(8.dp)`).

### Bagian 3 (`Pertemuan3: Bagian 3`) — `KartuLaporan`, Koleksi, `LazyColumn`, dan `Scaffold`
- `ui/KartuLaporan.kt`: `Card` (`elevation = 2.dp`) yang mendukung parameter `ringkas`, `catatan`, dan lambda `onKlik` via `.clickable { onKlik() }`, beserta `ContohTigaCaraKartuLaporan` yang mendemonstrasikan 3 cara pemakaian (default, `ringkas = true`, dan *trailing lambda* `onKlik`).
- `ui/DaftarLaporan.kt`: `DaftarLaporan` berbasis `LazyColumn` (`contentPadding = PaddingValues(16.dp)`, `Arrangement.spacedBy(12.dp)`, `items(..., key = { it.id })`), helper `laporanBelumSelesaiTerbaru()` (`filter` + `sortedByDescending`), dan fungsi `ulangi(kali, aksi: (Int) -> Unit)`.
- `ui/LayarUtama.kt` & `App.kt`: layar utama memakai `Scaffold`, `FloatingActionButton` tambah laporan, filter laporan aktif (`Aktif` / `Semua`), serta ringkasan kartu yang diklik.
- `shared/src/commonTest/kotlin/org/example/project/KoleksiLaporanTest.kt`: unit test untuk `laporanBelumSelesaiTerbaru`, `buatLaporanBanyak(200)`, `groupBy`, `count`, `take`, dan `ulangi`.
- **Perbandingan 200 laporan (`LayarDaftar` `Column + forEach` vs `DaftarLaporan` `LazyColumn`):** pengujian render awal `buatLaporanBanyak(200)` pada viewport `800x560` menghasilkan `285.13 ms`, `178.27 ms`, `138.89 ms` (**rata-rata `200.8 ms`**) untuk `Column + forEach` versus `60.59 ms`, `62.31 ms`, `61.62 ms` (**rata-rata `61.5 ms`**) untuk `LazyColumn`, karena `LazyColumn` hanya me-render item yang tampil di layar dan langsung mendukung scroll.

### Screenshot Aplikasi Pertemuan 3 (Desktop JVM & Android Emulator)

| Desktop (JVM) | Android (`Pixel_API_36` Emulator) |
| :---: | :---: |
| ![Screenshot Desktop Pertemuan 3](./screenshot_desktop_p3.png) | ![Screenshot Android Pertemuan 3](./screenshot_android_p3.png) |

### Eksperimen Layout `Arrangement`, `Box`, `Modifier`, dan 3 Cara `KartuLaporan`

| `Arrangement.spacedBy(12.dp)` | `Arrangement.SpaceBetween` | `Arrangement.Center` |
| :---: | :---: | :---: |
| ![spacedBy](./screenshot_p3_spaced_by.png) | ![SpaceBetween](./screenshot_p3_space_between.png) | ![Center](./screenshot_p3_center.png) |

![Eksperimen Bagian 1-3](./screenshot_p3_eksperimen.png)

---

## 10. Pertemuan 4 — State dan MVVM (`Pertemuan_4`)

Dilanjutkan pada branch `Pertemuan_4` (bercabang dari `Pertemuan_3`) untuk mengimplementasikan form laporan **LaporKampus** dengan State, State Hoisting, dan arsitektur MVVM.

### Bagian 1 (`Pertemuan4: Bagian 1`) — `remember`, `rememberSaveable`, dan Tiga Gaya State
- `ui/FormLaporan.kt`: eksperimen `FormLaporanVariabelBiasa` (`var judul = ""` + `println(it)`), `FormLaporanTanpaRemember` (`var judul by mutableStateOf("")`), `FormLaporan` (uji rotasi `remember` vs `rememberSaveable`), dan `DemoTigaGayaState` (`state.value`, delegate `by`, destructuring pair + `mutableStateListOf`).
- **Hasil eksperimen mengetik `AC` (`logcat` emulator `Pixel_API_36`)**:
  - `var judul = ""`: mencetak `A`, lalu `C` — tidak pernah menjadi `"AC"` karena perubahan variabel biasa tidak memicu *recomposition* sehingga nilai UI tetap `""` (`0 dari 40`).
  - `mutableStateOf("")` tanpa `remember`: mencetak `tanpaRemember: A`, lalu `tanpaRemember: ` (kosong), lalu `C`, lalu kosong — setiap ketikan memicu *recomposition* yang memanggil `mutableStateOf("")` baru.
  - Rotasi layar (`remember` vs `rememberSaveable`): setelah layar diputar ke landscape, kolom `remember` kembali kosong (`0 dari 40`), sedangkan kolom `rememberSaveable` mempertahankan `"Proyektor rusak"` (`15 dari 40`).

### Bagian 2 (`Pertemuan4: Bagian 2`) — `KolomTeks` Stateless dan State Hoisting
- `ui/KolomTeks.kt`: composable stateless `KolomTeks(label, value, onValueChange, pesanGalat, ...)` yang dipakai ulang pada `FormLaporan` untuk **judul**, **lokasi**, dan **deskripsi**, lengkap dengan tombol **Kosongkan** dan kartu `Pratinjau`.
- **Eksperimen kesalahan umum *dua sumber kebenaran*** (`FormLaporanSalahDuaSumber` / `KolomTeksDuaSumberSalah`): ketika `Kosongkan` ditekan, state parent kembali `""`, tetapi teks di kolom anak (`"Proyektor mati"` dan `"GKU 1"`) gagal ikut terhapus karena komponen anak menyimpan `remember { mutableStateOf(value) }` sendiri. Perbaikannya adalah menghapus state lokal tersebut agar parent menjadi sumber kebenaran tunggal.
- **Diagram Aliran Data (`State Turun, Event Naik`)**:

```text
FormLaporan / FormLaporanScreen (pemilik state: judul, lokasi, deskripsi, galatJudul)
  │                                                         ▲
  │ state turun: value, pesanGalat                          │ event naik: onValueChange(teksBaru)
  ▼                                                         │
KolomTeks (stateless: OutlinedTextField) ───────────────────┘
```

### Bagian 3 (`Pertemuan4: Bagian 3`) — `FormLaporanUiState`, `FormLaporanViewModel`, `FormLaporanScreen`, dan `PenyimpananLaporan`
- `ui/FormLaporanUiState.kt`: state immutable berisi `judul`, `lokasi`, `deskripsi`, `prioritas`, `sedangMengirim`, `pesan`, serta computed property `galatJudul` (`"Judul minimal 3 huruf"`) dan `bisaKirim` (`judul.trim().length >= 3 && lokasi.isNotBlank() && !sedangMengirim`).
- `ui/FormLaporanViewModel.kt`: `MutableStateFlow` private + `StateFlow` publik, `ubahJudul` (`take(40)`), `ubahLokasi`, `ubahDeskripsi`, `kosongkan`, dan `kirim()` dengan `viewModelScope.launch`.
- `data/PenyimpananLaporan.kt` & `App.kt`: menyambungkan form ke `LayarUtama` melalui `PenyimpananLaporan.daftar.collectAsState()` dan toggle sementara `if (diForm)` menggunakan `rememberSaveable`.
- `shared/src/jvmTest/kotlin/org/example/project/StateFlowDanViewModelTest.kt`: memverifikasi `FormLaporanViewModel`, `bisaKirim`, dan eksperimen urutan nilai `StateFlow` (`""` -> `"AC"` -> `"Proyektor"` -> `"AC"` -> `"AC"` menghasilkan emisi `["" , "AC", "Proyektor", "AC"]`).
- **Eksperimen tombol kembali Android saat `if (diForm)` terbuka (Bagian 4 #4)**: menekan `KEYCODE_BACK` saat `FormLaporanScreen` sedang tampil lewat `if (diForm)` langsung menutup `MainActivity` dan keluar ke *Home launcher* (`NexusLauncherActivity`), bukan kembali ke layar daftar, karena belum memakai *back stack* navigasi (dibahas pada Pertemuan 5).

### Screenshot Aplikasi dan Eksperimen Pertemuan 4

| Desktop (JVM) | Form MVVM Setelah Rotasi Landscape | Form Berhasil Kirim | Daftar Setelah Ditambah (`#4`) |
| :---: | :---: | :---: | :---: |
| ![Desktop P4](./screenshot_desktop_p4.png) | ![VM Rotasi](./screenshot_p4_vm_rotasi.png) | ![Form P4](./screenshot_p4_form.png) | ![Android P4](./screenshot_android_p4.png) |

| Rotasi Sebelum (`remember` vs `Saveable`) | Rotasi Sesudah (`remember` Hilang) | State Hoisting 3 Kolom | Bug Dua Sumber Kebenaran |
| :---: | :---: | :---: | :---: |
| ![Rotasi Sebelum](./screenshot_p4_rotasi_sebelum.png) | ![Rotasi Sesudah](./screenshot_p4_rotasi_sesudah.png) | ![Hoisting](./screenshot_p4_hoisting.png) | ![Bug 2 Sumber](./screenshot_p4_dua_sumber.png) |

---

## 11. Pertemuan 5 — Navigasi Antar Layar (`Pertemuan_5`)

Dilanjutkan pada branch `Pertemuan_5` (bercabang dari `Pertemuan_4`) untuk mengganti toggle layar manual `if (diForm)` menjadi navigasi multi-layar Compose Multiplatform berbasis rute bertipe, `NavHost`, `NavigationBar` 3 tab, dan layar detail reaktif.

### Peta Navigasi Lima Layar LaporKampus

```text
[NavigationBar: 3 Tab Utama — pindahTab() + popUpTo(start) + saveState + restoreState]
  ├── RuteBeranda (LayarUtama: Daftar Laporan + FAB)
  │     ├── ketuk kartu (bawa argumen id: Int) ──▶ RuteDetail(id) [LayarDetail + DetailViewModel]
  │     │                                                └── tombol "< Kembali" / System Back ──▶ RuteBeranda
  │     └── tombol FAB "+" ────────────────────────▶ RuteForm [FormLaporanScreen + LaunchedEffect]
  │                                                      ├── Batal / "< Kembali" ──▶ popBackStack()
  │                                                      └── Kirim sukses ──▶ RuteDetail(idBaru) { popUpTo<RuteBeranda>(); launchSingleTop = true }
  ├── RuteAsisten (LayarAsisten: Placeholder tab Asisten AI untuk Pertemuan 9 + draf input)
  └── RuteProfil  (LayarProfil: Identitas pelapor, platform aktif, dan ringkasan laporan)
```

### Ringkasan Implementasi (`Pertemuan5: Bagian 1–3`)

- **Bagian 1 (`Pertemuan5: Bagian 1`) — Rute Bertipe, Dependency, dan `NavHost`:**
  - `gradle/libs.versions.toml`, `build.gradle.kts`, dan `shared/build.gradle.kts`: menambahkan `org.jetbrains.androidx.navigation:navigation-compose` (`2.10.0`) dan plugin `org.jetbrains.kotlin.plugin.serialization` (`2.4.21`).
  - `shared/src/commonMain/kotlin/org/example/project/nav/Rute.kt`: mendefinisikan 5 rute `@Serializable` (`RuteBeranda`, `RuteDetail(val id: Int)`, `RuteForm`, `RuteAsisten`, `RuteProfil`).
  - `shared/src/commonMain/kotlin/org/example/project/ui/LayarUtama.kt` & `DaftarLaporan.kt`: mengubah layar daftar agar bersifat UDF murni menerima lambda event `bukaDetail: (Int) -> Unit` dan `bukaForm: () -> Unit` (tanpa mengenal `NavController`) serta membaca `PenyimpananLaporan.daftar.collectAsState()`.
- **Bagian 2 (`Pertemuan5: Bagian 2`) — Back Stack, Opsi `navigate`, dan Menu Bawah 3 Tab:**
  - `shared/src/commonMain/kotlin/org/example/project/ui/FormLaporanScreen.kt`: menambahkan parameter `selesai`, tombol `kembali`, dan `LaunchedEffect(state.pesan) { if (state.pesan != null) selesai() }` agar otomatis kembali setelah laporan terkirim tanpa menulis efek samping langsung di badan composable.
  - `shared/src/commonMain/kotlin/org/example/project/nav/Tab.kt` & `PindahTab.kt`: mendefinisikan 3 tab (`Beranda`, `Asisten`, `Profil`) serta `pindahTab(nav, rute)` dengan `popUpTo(nav.graph.findStartDestination().id) { saveState = true }`, `launchSingleTop = true`, dan `restoreState = true`.
  - `shared/src/commonMain/kotlin/org/example/project/ui/LayarSekunder.kt` & `App.kt`: membungkus `NavHost` dengan `Scaffold(bottomBar = NavigationBar { ... })` yang mendeteksi tab aktif via `currentBackStackEntryAsState()` + `hasRoute(...)`, serta membuang `RuteForm` dari back stack saat membuka `RuteDetail(idBaru)` setelah submit (`popUpTo<RuteBeranda>(); launchSingleTop = true`).
- **Bagian 3 (`Pertemuan5: Bagian 3`) — `DetailUiState`, `DetailViewModel`, dan Layar Detail Reaktif:**
  - `shared/src/commonMain/kotlin/org/example/project/data/PenyimpananLaporan.kt`: menambahkan `ubahStatus(id, statusBaru)` agar perubahan status laporan memperbarui `StateFlow` terpusat secara reaktif.
  - `shared/src/commonMain/kotlin/org/example/project/ui/DetailViewModel.kt`: mendefinisikan `sealed class DetailUiState` (`Memuat`, `Ada(laporan)`, `TidakDitemukan`) serta `DetailViewModel(id)` yang memetakan `PenyimpananLaporan.daftar` dengan `.map { ... }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)`.
  - `shared/src/commonMain/kotlin/org/example/project/ui/LayarDetail.kt`: menampilkan indikator `CircularProgressIndicator()` untuk `Memuat`, pesan `"Laporan tidak ditemukan"` untuk `TidakDitemukan`, serta detail judul, lokasi, `LabelStatus(laporan.status)`, `laporan.status.label()`, dan tombol ubah status (`Proses` / `Selesai`) untuk `Ada`.

### Catatan Hasil Eksperimen Tugas Bagian 1–3

| Eksperimen | Skenario Uji | Hasil Aktual yang Teramati |
| :--- | :--- | :--- |
| **Tugas Bagian 1 #3** | Buka Beranda -> Detail `#1` -> tekan tombol Back Android | Kembali ke Beranda (`MainActivity` tetap aktif, tidak keluar aplikasi seperti toggle `if`). |
| **Tugas Bagian 1 #4** | Hapus `@Serializable` dari `RuteDetail` | Kompilasi `:shared:compileKotlinJvm` berhasil (`BUILD SUCCESSFUL`), tetapi crash saat `NavHost` dibangun: `kotlinx.serialization.SerializationException: Serializer for class 'RuteDetail' is not found. Please ensure that class is marked as '@Serializable' and that the serialization compiler plugin is applied.` |
| **Tugas Bagian 2 #2–3** | Ketuk tab `Asisten -> Profil -> Asisten -> Profil`, lalu hitung Back hingga keluar ke Launcher | **Tanpa `popUpTo`** (`nav.navigate(rute)` polos): keluar pada **`Back #5`**. **Dengan `pindahTab`**: kembali ke Beranda pada `Back #1` lalu keluar pada **`Back #2`**. |
| **Tugas Bagian 2 #4** | Hapus `restoreState = true` saja saat pindah tab | Draf teks `"Cek AC Bocor"` di tab `Asisten` hilang menjadi `""` ketika pindah ke `Profil` dan kembali ke `Asisten`. Dengan `restoreState = true`, teks `"Cek AC Bocor Lab. IOT"` tetap pulih. |
| **Tugas Bagian 3 #2–3** | Uji `id = 999` dan ubah status di Detail `#1` | `RuteDetail(999)` menampilkan `"Laporan tidak ditemukan"`; menekan **Selesai** pada Detail `#1` langsung memperbarui layar Detail menjadi `"Selesai: Ditangani petugas"` dan sinkron di daftar Beranda (`1 dari 3 laporan aktif`). |
| **Tugas Bagian 3 #4** | Panggil `nav.navigate("detail/abc")` pada rute string `"detail/{itemId}"` bertipe `NavType.IntType` | Gagal saat navigasi: `java.lang.IllegalArgumentException: Navigation destination that matches route detail/abc cannot be found in the navigation graph ComposeNavGraph startDestination={Destination route=home}`. |

### Pengujian Unit (`NavigasiDanDetailViewModelTest.kt`)

- `shared/src/jvmTest/kotlin/org/example/project/NavigasiDanDetailViewModelTest.kt`: memverifikasi state awal `DetailUiState.Memuat`, pemuatan laporan berdasarkan `id`, perubahan status reaktif `Baru` -> `Diproses` -> `Selesai`, `DetailUiState.TidakDitemukan` untuk `id = 999`, serta pembaruan otomatis dari `TidakDitemukan` ke `Ada` ketika laporan baru ditambahkan ke `PenyimpananLaporan`.
- Total hasil unit test: **`22` test JVM (`:shared:jvmTest`) dan `9` test host Android (`:shared:testAndroidHostTest`) lulus (`0` gagal, `0` dilewati)**.

### Screenshot Aplikasi Pertemuan 5 (2 Platform & Kelima Layar)

| Desktop (JVM Compose) | Beranda Android (`Pixel_API_36`) | Form Laporan (`AC Bocor` · `Lab. IOT`) | Detail Otomatis Terbuka (`#4`) |
| :---: | :---: | :---: | :---: |
| ![Desktop P5](./screenshot_desktop_p5.png) | ![Android P5](./screenshot_android_p5.png) | ![Form P5](./screenshot_p5_form.png) | ![Detail Baru P5](./screenshot_p5_detail_baru.png) |

| Beranda Setelah Kembali (Skip Form) | Detail `#1` Awal (`Baru`) | Detail `#1` Setelah Klik `Selesai` | Beranda Ikut Ter-update (`Selesai`) |
| :---: | :---: | :---: | :---: |
| ![Beranda Baru](./screenshot_p5_beranda_baru.png) | ![Detail Awal](./screenshot_p5_detail.png) | ![Detail Selesai](./screenshot_p5_detail_selesai.png) | ![Beranda Ubah Status](./screenshot_p5_beranda_ubah_status.png) |

| Tab `Asisten` (`restoreState` Pulih) | Tab `Profil` (Ringkasan Laporan) | Detail `id = 999` (`TidakDitemukan`) |
| :---: | :---: | :---: |
| ![Asisten](./screenshot_p5_asisten.png) | ![Profil](./screenshot_p5_profil.png) | ![Tidak Ditemukan](./screenshot_p5_tidak_ditemukan.png) |


---

## 12. Pertemuan 6 — Networking REST API dengan Ktor (`Pertemuan_6`)

Dilanjutkan pada branch `Pertemuan_6` (bercabang dari `Pertemuan_5`) agar daftar laporan dan pengiriman laporan terhubung ke REST API melalui Ktor Client + `kotlinx.serialization`, pola repository (`Sumber`), serta empat keadaan layar (`Memuat`, `Berhasil`, `Gagal`, dan tantangan `Kosong`).

### Konfigurasi Platform & Server Mock API

- `gradle/libs.versions.toml`, `shared/build.gradle.kts`, dan `androidApp/src/main/AndroidManifest.xml`:
  - Menambahkan library Ktor Client `3.0.3` (`ktor-client-core`, `ktor-client-content-negotiation`, `ktor-serialization-kotlinx-json`) dan `kotlinx-serialization-json` `1.7.3` pada `commonMain`.
  - Memasang engine spesifik platform: `ktor-client-okhttp` (`androidMain`), `ktor-client-cio` (`jvmMain`), dan `ktor-client-darwin` (`iosMain`).
  - Menambahkan `<uses-permission android:name="android.permission.INTERNET" />` dan `android:usesCleartextTraffic="true"` di `androidApp/src/main/AndroidManifest.xml` untuk pengujian mock server lokal.
- `mock-server/server.py`: mock REST API ringan berbasis stdlib Python (`ThreadingHTTPServer` port `18080`) yang menyediakan `GET /laporan`, `GET /laporan/{id}` (HTTP `404` jika tidak ada), `POST /laporan` (HTTP `201`), `PUT /laporan/{id}`, serta field tambahan `"dibuatPada"` pada JSON respons.
  - Jalankan sebelum membuka aplikasi: `python3 mock-server/server.py` (Android Emulator mengakses `BASE_URL = "http://10.0.2.2:18080"`, sedangkan Desktop JVM meneruskan `"http://127.0.0.1:18080"` lewat `desktopApp`).

### Ringkasan Implementasi

- `shared/src/commonMain/kotlin/org/example/project/data/LaporanDto.kt`: `@Serializable` `LaporanDto`, `LaporanBaruDto`, `LaporanStatusDto`, serta extension mapper `LaporanDto.keLaporan()` (cabang `else` memetakan status tidak dikenal secara aman ke `StatusLaporan.Baru`).
- `shared/src/commonMain/kotlin/org/example/project/data/Jaringan.kt`: `buatClient()` tunggal untuk seluruh aplikasi dengan plugin `ContentNegotiation` (`ignoreUnknownKeys = true`), `HttpTimeout` (`requestTimeoutMillis = 10_000`), dan `expectSuccess = true`.
- `shared/src/commonMain/kotlin/org/example/project/data/LaporanApi.kt`: `const val BASE_URL` dan kelas `LaporanApi` (`semua()`, `ambil(id)`, `kirim(baru)`, `ubahStatus(id, payload)`).
- `shared/src/commonMain/kotlin/org/example/project/data/Pesan.kt`: `artiStatus(kode)` (termasuk cabang `3xx -> "pengalihan"`) dan `pesanUntuk(e)` untuk `HttpRequestTimeoutException`, `ClientRequestException` (`404`), `ServerResponseException`, dan gangguan konektivitas.
- `shared/src/commonMain/kotlin/org/example/project/data/Sumber.kt` & `SumberLaporanJaringan.kt`: menambahkan `semua()` dan `kirim(baru)` ke kontrak `Sumber<T>`, memperbarui `SumberLaporanPalsu`, serta mengimplementasikan `SumberLaporanJaringan`.
- `shared/src/commonMain/kotlin/org/example/project/ui/DaftarUiState.kt`, `DaftarViewModel.kt`, `DaftarScreen.kt`, & `LayarUtama.kt`: mendefinisikan `sealed interface DaftarUiState` (`Memuat`, `Berhasil`, `Gagal`, `Kosong`), `DaftarViewModel(sumber)` dengan rethrow `CancellationException`, serta merender keempat keadaan melalui `when (val s = state)` dan tombol **Coba lagi**.
- `shared/src/commonMain/kotlin/org/example/project/ui/FormLaporanUiState.kt`, `FormLaporanViewModel.kt`, `FormLaporanScreen.kt`, `DetailViewModel.kt`, `LayarSekunder.kt`, & `App.kt`: menyuntikkan satu instance `SumberLaporanJaringan` dari `App.kt`, memanggil `sumber.kirim(s.keLaporan())` dari form, mempertahankan isi form saat gagal, dan hanya kembali/navigasi ke detail ketika `state.pesan == "Laporan terkirim"`.

### Catatan Hasil Eksperimen Tugas Minggu 6

| Eksperimen | Skenario Uji | Hasil Aktual yang Teramati |
| :--- | :--- | :--- |
| **Bagian 2 #4** | Mematikan `ignoreUnknownKeys` (`false`) pada JSON yang memiliki kunci tambahan | `JsonConvertException: Illegal input: Unexpected JSON token at offset 43: Encountered an unknown key 'username' at path: $.name` (pada `RemoteUser` / `jsonplaceholder`), dan `SerializationException` menyebut kunci `'dibuatPada'` pada `LaporanDto`. |
| **Bagian 3 #2** | Mode pesawat aktif di emulator Android -> Muat ulang -> matikan mode pesawat -> klik `Coba lagi` | Menampilkan pesan `"Tidak bisa terhubung. Periksa internet."` + tombol `Coba lagi`; setelah koneksi kembali & `Coba lagi` ditekan, daftar laporan dari server langsung tampil (`3 dari 4 laporan aktif`). |
| **Bagian 3 #3** | Kirim form saat mode pesawat aktif | Form **tidak** menutup/kembali ke daftar; isi `Judul` (`"Lampu Lab"`) & `Lokasi` (`"Lab. IOT"`) tetap utuh dan muncul kartu pesan `"Tidak bisa terhubung. Periksa internet."`. |
| **Bagian 3 #4** | Menambah `data object Kosong : DaftarUiState` sebelum menambah cabang di `when` `DaftarScreen.kt` | Compiler gagal di `:shared:compileKotlinJvm` dengan pesan: `'when' expression must be exhaustive. Add the 'Kosong' branch or an 'else' branch.` (`NO_ELSE_IN_WHEN` di `DaftarScreen.kt` baris 28). |

### Pengujian Unit (`NetworkingDanKtorTest.kt`)

- `shared/src/jvmTest/kotlin/org/example/project/NetworkingDanKtorTest.kt`: menguji `artiStatus` (`2xx/3xx/4xx/5xx`), `LaporanDto.keLaporan()`, eksperimen `ignoreUnknownKeys = false` vs `true`, `SumberLaporanJaringan` + `LaporanApi` terhadap `HttpServer` lokal (status `500` -> `Gagal`, pulih `200` -> `Berhasil`, `404` -> `"Laporan tidak ditemukan."`, `POST /laporan` -> `"Laporan terkirim"` + `idTerkirim`), keadaan `DaftarUiState.Kosong`, dan ketahanan input `FormLaporanViewModel` saat `HttpRequestTimeoutException`.
- Total unit test setelah perubahan akhir: **`26` test JVM (`:shared:jvmTest`) dan `9` test host Android (`:shared:testAndroidHostTest`) lulus (`0` gagal, `0` dilewati)**.

### Screenshot Aplikasi Pertemuan 6 (Android, Desktop, Mode Pesawat, & Form)

| Desktop (JVM Compose + Ktor CIO) | Beranda Android (`Pixel_API_36` + Ktor OkHttp) | Form Sukses `POST /laporan` -> Detail `#4` |
| :---: | :---: | :---: |
| ![Desktop P6](./screenshot_desktop_p6.png) | ![Android P6](./screenshot_android_p6.png) | ![Form Sukses P6](./screenshot_p6_form_sukses_detail.png) |

| Form Gagal Saat Mode Pesawat (Input Utuh) | Daftar Error Mode Pesawat + `Coba lagi` | Pulih Setelah `Coba lagi` (`4` Laporan) |
| :---: | :---: | :---: |
| ![Form Gagal P6](./screenshot_p6_form_gagal.png) | ![Error Mode Pesawat P6](./screenshot_p6_error_mode_pesawat.png) | ![Pulih P6](./screenshot_p6_pulih_coba_lagi.png) |


---

## 13. Pertemuan 7 — Penyimpanan Lokal dan Offline-First (`Pertemuan_7`)

Dilanjutkan pada branch `Pertemuan_7` (bercabang dari `Pertemuan_6`) untuk mengganti penyimpanan daftar sementara di memori menjadi **SQLDelight** lintas platform, arsitektur **offline-first**, serta **draf form otomatis**.

### Konfigurasi SQLDelight & Skema `.sq`

- `gradle/libs.versions.toml`, `build.gradle.kts`, dan `shared/build.gradle.kts`:
  - Memasang plugin `app.cash.sqldelight` versi **`2.4.1`** (kompatibel dengan AGP `9.1.1` DSL `com.android.kotlin.multiplatform.library` dan Kotlin `2.4.21`) serta mendaftarkan database `LaporKampusDb` pada package `org.example.project.db`.
  - Dependensi: `sqldelight-runtime` + `sqldelight-coroutines` (`coroutines-extensions`) di `commonMain`, `sqldelight-android-driver` (`androidMain`), `sqldelight-sqlite-driver` (`jvmMain`), dan `sqldelight-native-driver` (`iosMain`).
  - Task generator `:shared:generateCommonMainLaporKampusDbInterface` menghasilkan `LaporKampusDb.kt`, `LaporanEntity.kt`, `LaporanQueries.kt`, `Draf.kt`, dan `DrafQueries.kt`.
- `shared/src/commonMain/sqldelight/org/example/project/db/Laporan.sq`:
  - Mendefinisikan `LaporanEntity` (`id INTEGER NOT NULL PRIMARY KEY`, `judul TEXT NOT NULL`, `lokasi TEXT NOT NULL`, `status TEXT NOT NULL`, `petugas TEXT`, `catatan TEXT` — tanpa `AUTOINCREMENT` karena `id` berasal dari server) beserta query `semua`, `byId`, `simpan` (`INSERT OR REPLACE`), dan `hapusSemua`.
- `shared/src/commonMain/sqldelight/org/example/project/db/Draf.sq`:
  - Mendefinisikan tabel `Draf` berbaris tunggal (`id = 1`, `judul`, `lokasi`, `deskripsi`) beserta `simpanDraf`, `ambilDraf`, dan `hapusDraf`.

### `DriverFactory`, `SumberLaporanOffline`, dan Draf Otomatis

- `shared/src/commonMain/kotlin/org/example/project/db/DriverFactory.kt` dan implementasi per platform:
  - `androidMain`: `AndroidSqliteDriver(LaporKampusDb.Schema, context, "laporkampus.db")` (`context` dikirim dari `MainActivity`).
  - `jvmMain`: `JdbcSqliteDriver("jdbc:sqlite:laporkampus.db", Properties(), LaporKampusDb.Schema)` (berkas persisten di desktop + idempoten saat dibuka ulang).
  - `iosMain`: `NativeSqliteDriver(LaporKampusDb.Schema, "laporkampus.db")`.
- `shared/src/commonMain/kotlin/org/example/project/data/SumberLaporanOffline.kt`:
  - Mengubah `LaporanEntity` -> `Laporan` (`keLaporan()`, `id = id.toInt()`) dan memantau tabel secara reaktif lewat `semua().asFlow().mapToList(Dispatchers.Default)`.
  - `segarkan()` selalu mengambil data dari `api.semua()` **lebih dulu**; baru setelah berhasil, menulis `hapusSemua()` dan semua `simpan(...)` di dalam `db.transaction { ... }`.
  - Juga menangani detail (`byId` reaktif + fallback offline), `kirim` + cache ke DB, `ubahStatus`, dan pembungkus query `Draf` (`ambilDraf`, `simpanDraf`, `hapusDraf`) agar ViewModel tidak memegang `DrafQueries` langsung.
- `shared/src/commonMain/kotlin/org/example/project/ui/DaftarViewModel.kt` & `DaftarScreen.kt`:
  - Daftar laporan (`StateFlow<List<Laporan>>`) selalu bersumber dari database lokal; kegagalan jaringan turun pangkat menjadi banner krem (`Color(0xFFF6EDCF)`) `"Offline. Menampilkan data terakhir."` + tombol **Coba lagi** di atas daftar (tidak mengganti daftar yang tersimpan).
- `shared/src/commonMain/kotlin/org/example/project/ui/FormLaporanViewModel.kt`, `App.kt`, `androidApp/.../MainActivity.kt`, `desktopApp/.../main.kt`, `iosMain/.../MainViewController.kt`:
  - Memulihkan draf lama di `init`, menyimpan otomatis dengan `debounce(500)` hanya saat ada perubahan pengguna, tetap mempertahankan draf bila kirim gagal saat offline, dan menghapus draf ketika kirim berhasil (`"Laporan terkirim"`).

### Pengujian Unit & Hasil Eksperimen (`PenyimpananLokalTest.kt`)

- `shared/src/jvmTest/kotlin/org/example/project/PenyimpananLokalTest.kt`:
  - Menguji panggilan `simpan` 2 kali -> `executeAsList()` dan mencetak baris `LaporanEntity` (`id=8` dan `id=7`).
  - Menguji persistensi driver JVM berbasis berkas lintas 2 sesi buka-tutup.
  - Menguji skenario offline-first (tutup + buka ulang saat server `503`), autosave draf `debounce(500)`, gagal kirim mempertahankan draf, dan sukses kirim menghapus draf.
  - Menguji eksperimen membalik urutan `segarkan()` (`hapusSemua()` sebelum `api.semua()` tanpa transaksi) saat gagal: baris DB turun menjadi `0`, membuktikan kenapa panggilan jaringan wajib dijalankan sebelum `db.transaction`.
- Total unit test lulus: **`30` test JVM (`:shared:jvmTest`) dan `9` test host Android (`:shared:testAndroidHostTest`) lulus (`0` gagal, `0` dilewati)**.

### Screenshot Aplikasi Pertemuan 7 (Android Offline Restart, Draf Pulih, Kirim Sukses, & Desktop)

| Desktop (JVM SQLite Berkas) | Android Online Awal (`Pixel_API_36`) |
| :---: | :---: |
| ![Desktop P7](./screenshot_desktop_p7.png) | ![Android P7 Online](./screenshot_android_p7.png) |

| Mode Pesawat + Tutup & Buka Ulang (Daftar Tetap Ada) | Draf Form Otomatis Pulih Setelah Force-Stop | Kirim Setelah Koneksi Pulih (`#4`) + Draf Terhapus |
| :---: | :---: | :---: |
| ![Offline Restart P7](./screenshot_p7_offline_restart.png) | ![Draf Pulih P7](./screenshot_p7_draf_pulih.png) | ![Kirim Sukses P7](./screenshot_p7_kirim_sukses.png) |

---

## 14. Pertemuan 8 — Fitur Khusus Platform (`Pertemuan_8`)

Dilanjutkan pada branch `Pertemuan_8` (bercabang dari `Pertemuan_7`) untuk memisahkan kebutuhan fitur perangkat di `commonMain` dari implementasi per platform (`expect`/`actual` dan `interface` + injeksi lewat titik masuk), menangani izin berbahaya secara aman, serta mengaktifkan kamera foto bukti, deteksi gedung terdekat, dan notifikasi status laporan lokal.

### Ringkasan Implementasi (`Pertemuan8: Bagian 1–3`)

- **Bagian 1 & 2 — `Interface`, `expect`/`actual`, Versi Palsu, dan Tiga Titik Masuk Platform:**
  - `shared/src/commonMain/kotlin/org/example/project/platform/Pemberitahu.kt`: kontrak `interface Pemberitahu { fun tampilkan(judul: String, isi: String) }` dan `PemberitahuPalsu` (`val pesanTerkirim: MutableList<String> = mutableListOf()`) untuk unit test.
  - `shared/src/androidMain/.../PemberitahuAndroid.kt`, `jvmMain/.../PemberitahuDesktop.kt` (`println("[Notifikasi] $judul: $isi")`), dan `iosMain/.../PemberitahuIos.kt` (`UNUserNotificationCenter`).
  - `shared/src/commonMain/kotlin/org/example/project/ui/DetailViewModel.kt`: menerima `pemberitahu: Pemberitahu?`, menyediakan `kabari(status)` -> `"Laporan #$id"`, dan memanggilnya saat `ubahStatus(statusBaru)`.
  - `shared/src/commonMain/kotlin/org/example/project/platform/PenyediaLokasi.kt` & `domain/GedungTerdekat.kt`: `data class Koordinat(lat, lon)`, `interface PenyediaLokasi`, `PenyediaLokasiPalsu`, `GEDUNG_KAMPUS`, dan fungsi murni `gedungTerdekat(posisi, gedung)` berbasis selisih kuadrat lintang-bujur, lengkap dengan `PenyediaLokasiAndroid` (`LocationManager`), `PenyediaLokasiDesktop` (`null`), dan `PenyediaLokasiIos` (`CLLocationManager`).
  - Tiga titik masuk (`androidApp/.../MainActivity.kt`, `desktopApp/.../main.kt`, `shared/src/iosMain/.../MainViewController.kt`) membuat kanal notifikasi `"status"` (`Status laporan`) di Android dan menyuntikkan `Pemberitahu` serta `PenyediaLokasi` ke `App(...)`.
- **Bagian 3 — Deklarasi Izin, Kamera Foto Bukti (`ByteArray`), Penolakan Izin, dan `Buka Pengaturan`:**
  - `androidApp/src/main/AndroidManifest.xml`: mendeklarasikan `CAMERA`, `POST_NOTIFICATIONS`, `ACCESS_COARSE_LOCATION`, dan `ACCESS_FINE_LOCATION`.
  - `iosApp/iosApp/Info.plist`: menambahkan `NSCameraUsageDescription` dan `NSLocationWhenInUseUsageDescription`.
  - `shared/src/commonMain/kotlin/org/example/project/platform/AmbilFoto.kt` beserta aktual per platform (`AmbilFoto.android.kt` memakai `TakePicturePreview` + kompresi JPEG `85` -> `ByteArray` dan `RequestPermission`, `AmbilFoto.jvm.kt` memakai `java.awt.FileDialog`, dan `AmbilFoto.ios.kt` memakai `UIImagePickerController`), serta `TombolFoto.kt` + `BukaPengaturan.kt` (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`) di `androidMain`.
  - `shared/src/commonMain/kotlin/org/example/project/ui/FormLaporanUiState.kt`, `FormLaporanViewModel.kt`, & `FormLaporanScreen.kt`: menyimpan `foto: ByteArray?`, tombol `Ambil foto bukti` (menampilkan ukuran KB/B saat terlampir, penjelasan spesifik saat izin ditolak 1x, tombol `Buka Pengaturan` saat ditolak permanen 2x, dan form tetap bisa dikirim tanpa foto), serta tombol `Gedung terdekat` dan chip daftar gedung kampus.
  - `shared/src/commonMain/kotlin/org/example/project/App.kt`: meminta izin `POST_NOTIFICATIONS` pada Android 13+ secara kontekstual **setelah** laporan pertama berhasil dikirim.

### Pola Tiga Fitur Platform LaporKampus

| Tahap / Target | Kamera (`Ambil foto bukti`) | Lokasi (`Gedung terdekat`) | Notifikasi (`Status laporan`) |
| :--- | :--- | :--- | :--- |
| **Diminta saat** | Mengetuk `Ambil foto bukti` | Mengetuk `Gedung terdekat` | Setelah laporan pertama dikirim |
| **Kalau ditolak** | Penjelasan spesifik; form tetap terkirim tanpa foto; ditawarkan `Buka Pengaturan` setelah 2x penolakan | Penjelasan singkat; pilih gedung langsung dari daftar chip | Status tetap dapat dilihat di layar detail |
| **Di desktop (`jvmMain`)** | Membuka `FileDialog` memilih berkas gambar | Kembalikan `null`; pilih gedung dari daftar chip | Mencetak `[Notifikasi] Laporan #...: ...` ke log konsol |
| **Versi palsu untuk test** | `ByteArray` contoh langsung di `lampirkanFoto(...)` | `PenyediaLokasiPalsu` (koordinat tetap) | `PemberitahuPalsu` (`mutableListOf<String>()`) |

### Pengujian Unit & Verifikasi Emulator/Desktop (`PlatformDanLokasiTest.kt` & `PlatformDanViewModelTest.kt`)

- Menguji `gedungTerdekat` (3 gedung -> `GKU 2`, eksperimen gedung ke-4 `"Perpustakaan"` -> `"Perpustakaan"`, peta kosong -> `null`), `PemberitahuPalsu` (`mutableListOf<String>()`), `DetailViewModel.kabari`/`ubahStatus`, serta `FormLaporanViewModel.lampirkanFoto`/`isiGedungTerdekat` tanpa kamera/GPS asli.
- Total unit test lulus setelah perubahan akhir: **`34` test JVM (`:shared:jvmTest`) dan `11` test host Android (`:shared:testAndroidHostTest`) lulus (`0` gagal, `0` dilewati)**.
- Verifikasi langsung pada emulator `Pixel_API_36` (`androidApp`):
  - Penolakan kamera **1x**: tampil `"Izin kamera ditolak. Foto membantu petugas melihat kerusakan, tetapi tanpa foto laporan tetap bisa dikirim."`.
  - Penolakan kamera **2x** (`permission_deny_and_dont_ask_again_button`): tampil `"Izin kamera dimatikan..."` + tombol `Buka Pengaturan` yang membuka `com.android.settings/.spa.SpaActivity`.
  - Izin kamera **diizinkan**: membuka `com.android.camera2`, menekan shutter -> `"Foto terlampir, 3 KB (3819 B)"`, kirim laporan `#4`, dialog `POST_NOTIFICATIONS` muncul lalu disetujui, menekan **Proses** memunculkan notifikasi Android pada channel `status`: `"Laporan #4: Ditangani Pak Joko"`.
- Verifikasi pada Desktop JVM (`:desktopApp:run`): memilih chip gedung di form dan menekan **Proses** pada `#4` mencetak `[Notifikasi] Laporan #4: Ditangani Pak Joko` ke terminal.

### Screenshot Aplikasi Pertemuan 8 (Android 3 Jalur Izin, Kamera, Notifikasi, & Desktop)

| Form + Foto Bukti (`3 KB`) Android | Desktop Form (`Gedung terdekat` & Chip) |
| :---: | :---: |
| ![Android Form Foto P8](./screenshot_android_p8.png) | ![Desktop Form P8](./screenshot_desktop_p8.png) |

| Izin Kamera Ditolak 1x (Penjelasan) | Izin Ditolak 2x (`Buka Pengaturan`) | Notifikasi Lokal Status (`Laporan #4`) |
| :---: | :---: | :---: |
| ![Izin Ditolak 1x P8](./screenshot_p8_izin_ditolak_sekali.png) | ![Izin Permanen P8](./screenshot_p8_izin_permanen.png) | ![Notifikasi P8](./screenshot_p8_notifikasi.png) |

### Rekaman Layar Singkat 3 Jalur Izin Kamera (Android `Pixel_API_36`)

- **Jalur 1 — Diizinkan (`While using the app` -> Kamera -> Foto terlampir `3 KB`):** [`video_p8_jalur1_diizinkan.mp4`](./video_p8_jalur1_diizinkan.mp4)
- **Jalur 2 — Ditolak 1x (Penjelasan spesifik, form tetap bisa dikirim):** [`video_p8_jalur2_ditolak_sekali.mp4`](./video_p8_jalur2_ditolak_sekali.mp4)
- **Jalur 3 — Ditolak 2x (Pesan permanen + ketuk ulang tanpa dialog + `Buka Pengaturan`):** [`video_p8_jalur3_ditolak_duakali.mp4`](./video_p8_jalur3_ditolak_duakali.mp4)

---

## 15. Pertemuan 9 — Integrasi AI dengan Gemini (`Pertemuan_9`)

Dilanjutkan pada branch `Pertemuan_9` (bercabang dari `Pertemuan_8`) untuk menghadirkan fitur **Asisten Laporan AI** berbasis Gemini REST API (`generateContent`) yang menyarankan **kategori**, **gedung**, dan **urgensi** dengan keluaran JSON terstruktur sesuai skema (`responseSchema`), sambil tetap menjaga keputusan akhir sepenuhnya di tangan pelapor.

### Rancangan Prompt (V1 ke V2), Skema Keluaran, dan Model Aktif

- **Model aktif (`AsistenGemini.kt`)**: menggunakan `gemini-3.5-flash-lite` via `https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent` (diverifikasi langsung ke Gemini Live API dengan kunci di `local.properties`/env lokal serta redaksi `[REDACTED]` bila terjadi timeout/error HTTP; model lama `gemini-1.5-flash`, `gemini-2.5-flash`, dan `gemini-3.8-flash` tidak dipakai karena deprecated/tidak tersedia di server).
- **Empat bagian prompt & perlindungan injeksi (`shared/src/commonMain/kotlin/org/example/project/ai/Prompt.kt`)**:
  - **Peran**: `"Kamu membantu admin fasilitas kampus ITERA."`
  - **Konteks**: daftar `GEDUNG`, daftar `KATEGORI` (`Pilihan.kt`), aturan kategori/urgensi.
  - **Format**: `"Jawab hanya dengan JSON sesuai skema."`
  - **Contoh**: contoh deskripsi lampu berkedip (V1) ditambah contoh proyektor kelas (`Elektronik kelas`) pada **V2** beserta penegasan aturan atap/plafon/pintu (`Bangunan`) dan pengabaian perintah injeksi dari masukan pengguna.
  - Masukan `"Deskripsi pelapor: ..."` selalu diletakkan di **baris paling akhir**.
- **Skema keluaran (`Skema.kt`, `SaranLaporan.kt`, `GeminiDto.kt`)**:
  - `SKEMA_SARAN` bertipe `"OBJECT"` dengan properti `kategori` (`enum = KATEGORI`), `gedung` (`enum = GEDUNG` memuat `"Tidak disebut"`), `urgensi` (`enum = URGENSI`), dan `alasan` (`"STRING"` opsional); bidang wajib `kategori`, `gedung`, `urgensi`.
  - Pembacaan dua tahap: respons HTTP di-decode ke `GeminiResponse` -> teks di `candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text` di-decode menjadi `SaranLaporan`.
- **Keamanan Kunci API (`local.properties`, `androidApp/build.gradle.kts`)**:
  - Kunci dibaca di Gradle (`BuildConfig.GEMINI_API_KEY` di Android dari `local.properties` yang masuk `.gitignore`) dan `System.getenv("GEMINI_API_KEY")` di Desktop (`jvmMain`), lalu dikirim via parameter konstruktor ke `AsistenGemini` melalui `buatAsisten(kunci)`. Saat kunci kosong pada mode pengembangan/uji, `buatAsisten` otomatis memilih `AsistenPalsu`. Riwayat commit dipastikan bersih tanpa kunci API tertulis.

### Evaluasi 10 Kasus Uji (V1 vs V2) dan Batasan Privasi

| No | Deskripsi Uji | Benar | AI V1 | AI V2 | Status V1 -> V2 |
| :---: | :--- | :---: | :---: | :---: | :---: |
| 1 | AC netes ke meja, lantai licin | AC | AC | AC | Cocok |
| 2 | Lampu koridor berkedip | Listrik | Listrik | Listrik | Cocok |
| 3 | Stopkontak gosong | Listrik | Listrik | Listrik | Cocok |
| 4 | Air hujan masuk lewat plafon | Bangunan | Air | Air | Salah |
| 5 | Proyektor tidak menyala | Elektronik kelas | Listrik | Elektronik kelas | Diperbaiki |
| 6 | Kursi patah di R201 | Perabot | Perabot | Perabot | Cocok |
| 7 | Keran wastafel bocor | Air | Air | Air | Cocok |
| 8 | Pintu R305 macet | Bangunan | Bangunan | Bangunan | Cocok |
| 9 | AC tidak dingin | AC | AC | AC | Cocok |
| 10 | Meja dosen goyang | Perabot | Perabot | Perabot | Cocok |

- **Akurasi Kategori Offline (`AsistenDanPromptTest`)**: V1 = **`8 dari 10` (`80%`)** -> setelah memperjelas aturan `Elektronik kelas` dan menambah contoh proyektor di `susunPrompt` (V2), meningkat menjadi **`9 dari 10` (`90%`)**.
- **Verifikasi Live Gemini API (`gemini-3.5-flash-lite` + `prompt_v2` + `SKEMA_SARAN`)**: seluruh **`10 dari 10` (`100%`)** deskripsi uji termasuk kasus `#4` (`Air hujan masuk lewat plafon` -> `Bangunan`) diklasifikasikan tepat dalam JSON sesuai skema.
- **Batasan Privasi & Pembatasan AI**: antarmuka `LayarAsisten` menampilkan peringatan agar pelapor **tidak mengirim NIM, nomor HP, nama orang, atau foto wajah**. `AsistenLaporan` hanya menerima string deskripsi, tidak pernah memanggil `kirim()` otomatis, dan pada kondisi gagal (`AsistenUiState.Gagal`) menyediakan tombol **Isi form manual** sambil menjaga pembatalan coroutine (`CancellationException` tetap dilempar ulang).

### Pengujian Unit & Verifikasi Emulator/Desktop (`AsistenDanPromptTest`, `AsistenGeminiHttpTest`, `AsistenViewModelTest`)

- Total unit test lulus setelah perubahan akhir: **`44` test JVM (`:shared:jvmTest`) dan `15` test host Android (`:shared:testAndroidHostTest`) lulus (`0` gagal, `0` dilewati)**.
- Mencakup uji struktur 4-bagian prompt + uji injeksi, serialisasi `SKEMA_SARAN` + `permintaan()`, simulasi `HttpServer` nyata untuk `AsistenGemini` (sukses 2 tahap, HTTP 429, `candidates` kosong / safety filter, kunci kosong, rethrow `CancellationException`, serta redaksi kunci API pada pesan timeout), guard double-tap di `AsistenViewModel`, fallback `AsistenGagal`, serta `FormLaporanViewModel.terapkanSaran` dan koreksi `Urgensi` `Tinggi -> Sedang`.
- Verifikasi langsung pada emulator `Pixel_API_36` dan Desktop JVM (`:desktopApp:run`) dengan `GEMINI_API_KEY` lokal aktif (`gemini-3.5-flash-lite`): simulasi gagal menampilkan pesan aman + **Isi form manual**; saran sukses menampilkan kartu berlabel **Saran AI** dengan alasan asli dari Gemini; menekan **Pakai** menyalin isian ke form, pelapor mengoreksi urgensi ke **Sedang**, mengisi judul `AC netes GKU 1`, dan menekan **Kirim** sendiri hingga laporan `#4` tersimpan dan terbuka di layar detail.

### Screenshot Aplikasi Pertemuan 9 (Android & Desktop JVM)

| Asisten AI — Kartu `Saran AI` | Simulasi Gagal + `Isi form manual` | Form Terisi + Koreksi `Sedang` | Detail Laporan `#4` Terkirim | Desktop Tab Asisten AI |
| :---: | :---: | :---: | :---: | :---: |
| ![Kartu Saran P9](./screenshot_p9_asisten_saran.png) | ![Gagal P9](./screenshot_p9_asisten_gagal.png) | ![Form Koreksi P9](./screenshot_p9_form_koreksi.png) | ![Detail P9](./screenshot_android_p9.png) | ![Desktop P9](./screenshot_desktop_p9.png) |

---

## 16. Pertemuan 10 — Testing, Dependency Injection (Koin), dan Debugging (`Pertemuan_10`)

Dilanjutkan pada branch `Pertemuan_10` (bercabang dari `Pertemuan_9`) untuk menyusun perakitan dependensi aplikasi menggunakan **Koin** serta menambahkan rangkaian **unit test**, **fake repository**, **UI test Compose (`runComposeUiTest`)**, dan pengukuran **code coverage (Kover)** tanpa jaringan maupun kunci API.

### Arsitektur Dependency Injection dengan Koin (`di/ModulAplikasi.kt`)

- **`LaporKampusConfig`**: konfigurasi `baseUrl` dan `geminiApiKey` yang disuplai oleh titik masuk masing-masing platform (`MainActivity.kt`, `desktopApp/main.kt`, `MainViewController.kt`) lewat `modulPlatform`.
- **`dataModule`**: merakit `HttpClient` (`buatClient()`), `LaporanApi`, `LaporKampusDb`, `SumberLaporan` / `Sumber<Laporan>` (`SumberLaporanOffline`), dan `AsistenLaporan` (`buatAsisten`).
- **`uiModule`**: mendaftarkan `DaftarViewModel`, `FormLaporanViewModel`, `AsistenViewModel`, serta `DetailViewModel { (id: Int) -> ... }` menggunakan `viewModel { ... }`.
- **Entry Point & Layar (`App.kt`, `DaftarScreen.kt`, `FormLaporanScreen.kt`, `LayarSekunder.kt`)**: dibungkus `KoinApplication(application = { modules(modulPlatform, dataModule, uiModule) })` dengan ViewModel disuntikkan melalui `koinViewModel()` / `koinViewModel<DetailViewModel>(key = "detail_$id") { parametersOf(id) }`, tetap mempertahankan parameter default `vm` agar layar mudah diuji langsung di UI test.

### Fake Repository & Cakupan Pengujian

- **Fake di memori (`shared/src/commonTest/kotlin/org/example/project/data/SumberUji.kt`)**: mengimplementasikan kontrak `SumberLaporan : Sumber<Laporan>` berbasis `MutableStateFlow`, mendukung `gagal = true` untuk menyimulasikan kegagalan jaringan/kirim dan properti `terkirim` untuk inspeksi di test.
- **Unit test baru Pertemuan 10 (`commonTest`)**:
  - `FormLaporanUiStateTest` (`4` test): menguji `bisaKirim` untuk form kosong, judul hanya spasi (`isNotBlank` / minimal 3 huruf), form valid, dan `sedangMengirim = true`.
  - `FormLaporanViewModelTest` (`3` test): menguji `kirimBerhasilMengosongkanForm`, `kirimGagalTidakMenghapusIsian`, serta pemotongan judul maksimal `40` karakter dengan `StandardTestDispatcher`, `runTest`, dan `advanceUntilIdle()`.
  - `AsistenViewModelCommonTest` (`3` test): menguji state awal `Kosong`, sukses dengan `AsistenPalsu`, dan gagal dengan `AsistenGagal` (waktu virtual `runTest`).
  - `ModulAplikasiTest` (`2` test): memverifikasi resolusi `FormLaporanViewModel`, `DaftarViewModel`, `AsistenViewModel`, dan `DetailViewModel { parametersOf(1) }` melalui `uiModule + modulUji` beserta `stopKoin()` di `@AfterTest`.
- **UI test Compose (`shared/src/jvmTest/kotlin/org/example/project/ui/`)**:
  - `FormLaporanUiTest`: tombol `Kirim` nonaktif -> mengetik judul 2 huruf menampilkan galat `"Judul minimal 3 huruf"` -> melengkapi judul & lokasi mengaktifkan tombol -> klik `Kirim` menampilkan `"Laporan terkirim"`.
  - `DaftarLaporanUiTest`: daftar menampilkan 2 laporan dari `SumberUji` dan tombol filter `"Aktif"` menyembunyikan laporan berstatus `Selesai`.
  - `AsistenUiTest`: menampilkan kartu `"Saran AI"` + `"Pakai"`, menutup saat `"Abaikan"` diklik, dan menampilkan pesan fallback aman saat memakai `AsistenGagal`.
  - `AppKoinUiTest`: menguji injeksi `koinViewModel()` lewat `KoinApplication` pada `DaftarScreen`, tombol `Proses` di `LayarDetail`, serta ringkasan di `LayarProfil`.

### Perintah Menjalankan Test & Coverage

```bash
./gradlew :shared:jvmTest :shared:koverLogJvm :shared:koverVerifyJvm --console=plain
./gradlew :shared:testAndroidHostTest --console=plain
```

- **Hasil terakhir**: **`64` test JVM (`23` suite) lulus (`0` gagal, `0` dilewati)**, **`27` test host Android (`10` suite) lulus**, dan **Kover JVM line coverage = `64.06%`** (`64.0556%`, lulus `koverVerifyJvm` dengan ambang minimal `60%`).
- **Verifikasi runtime (`Pixel_API_36` & Desktop JVM)**: aplikasi berjalan normal dengan Koin DI melintasi tab Beranda, Detail, Asisten AI, dan Profil tanpa galat Logcat maupun crash desktop.

### Screenshot Verifikasi Test, Coverage, & Runtime Pertemuan 10

| Output Terminal `:shared:jvmTest` & Kover | Android Emulator (`DetailViewModel` Koin) | Android Emulator (Tab `Profil`) | Desktop JVM (Koin Runtime) |
| :---: | :---: | :---: | :---: |
| ![DesktopTest P10](./screenshot_p10_desktopTest.png) | ![Android Detail P10](./screenshot_android_p10.png) | ![Android Profil P10](./screenshot_p10_profil.png) | ![Desktop P10](./screenshot_desktop_p10.png) |
