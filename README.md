# Tugas Besar 2 IF2010 Pemrograman Berorientasi Objek
## O.W.C.A Logistics

![creators](https://github.com/Labpro-21/if2010-tubes-2-2425-klr/blob/feat/gui/doc/contributors.jpg)
### KLR - Kelompok OOPs
| Nama | NIM |
|------|-----|
| Ranashahira Reztaputri | 13523007 |
| Shannon Aurellius Anastasya Lie | 13523019 |
| Najwa Kahani Fatima | 13523043 |
| Mayla Yaffa Ludmilla | 13523050 |
| Naomi Risaka Sitorus | 13523122 |

## Deskripsi Singkat
<p align="justify">
OWCA Logistics adalah Sistem Manajemen Logistik (LMS) komprehensif yang dirancang untuk mengelola seluruh siklus pengiriman barang, mulai dari penciptaan, pengeditan, pencarian, dan penghapusan pengiriman yang mendukung berbagai parsel, dengan detail atribut seperti status, jenis pengiriman (domestik/internasional termasuk data bea cukai), serta informasi pengirim dan penerima. Aplikasi ini dilengkapi dengan fungsi pencarian dan filter yang canggih menggunakan wildcard generics untuk pencarian tipe pengiriman yang aman, serta halaman pelacakan yang menampilkan log status kronologis. Selain itu, OWCA Logistics juga memungkinkan manajemen kurir dan parsel melalui operasi CRUD (dengan soft-delete untuk kurir dan pembatasan pengeditan parsel yang sudah dikirim), di mana kurir dapat memperbarui status pengiriman melalui dashboard mereka. Fitur pengaturan aplikasi memungkinkan kustomisasi format penyimpanan (JSON/XML), lokasi file, dan integrasi plugin melalui plugin loader yang mendukung analitik grafis, dengan semua pengaturan dan data tersimpan antar sesi berkat arsitektur modular berbasis Adapter Pattern, Repository Pattern, Singleton Pattern, dan Generics untuk pemeliharaan jangka panjang.
</p>

## Prerequisites

- Java Development Kit (JDK) 8 or higher
- JavaFX SDK
- Apache Maven

## Installation

1. **Download JavaFX SDK:**

   Pakai curl, download JavaFX SDK. Untuk memudahkan, pastikan lakukan command ini pada folder `app/` bukan pada root directory.

   ```bash
   curl -L "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip" -o javafx-sdk.zip
   ```

2. **Unzip JavaFX SDK**

   Setelah download berhasil, unzip sdk.

   ```bash
   unzip javafx-sdk.zip
   ```

3. **Set Path Variable untuk JavaFX SDK:**

   Set `PATH_TO_FX` env variable

   ```bash
   export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"
   ```

4. **Compile Aplikasi**

   Untuk membuat runnable JAR file, gunakan command berikut.

   ```bash
   mvn package
   ```

   Jar file akan berada di folder `target/`. Jalankan jar file dengan command berikut.

   ```bash
   java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -jar target/courier-app-1.0-SNAPSHOT.jar
   ```

5. **Menjalankan Unit Testing**

   Untuk menjalankan unit testing, gunakan command berikut.

   ```bash
   mvn test -Djava.awt.headless=true -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw
   ```
   atau
   ```
   mvn test
   ```
   atau
   ```
   mvn clean jacoco:report
   ```

## Common Problems

1. Rendering Issue untuk MacOS Apple Silicon (Development)

   Seharusnya ini tidak terjadi karena seharusnya menggunakan lingkungan Linux, tetapi jika kalian ada yang memakai MacOS untuk development (tidak disarankan), ini beberapa fix yang bisa dilakukan, download JavaFX SDK dengan `arch64`.

   **Cek arsitektur sistem:**
   ```bash
   <!-- Cek apakah sistem menggunakan ARM architecture (Apple Silicon) -->
   uname -m
   ```

   ```bash
   <!-- Download JavaFX SDK untuk Apple Silicon (M1/M2/M3) -->
   curl -L "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_osx-aarch64_bin-sdk.zip" -o javafx-sdk.zip

   <!-- Unzip file -->
   unzip javafx-sdk.zip

   <!-- Set path -->
   export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"

   <!-- Jalankan aplikasi dengan tambahan flag berikut -->
   java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -Dprism.order=sw -jar target/courier-app-1.0-SNAPSHOT.jar
   ```

## Screenshots GUI
## Tampilan Aplikasi

| Halaman | Screenshot |
|---|---|
| Login | ![](doc/login.png) |
| Overview - Admin | ![](doc/overview.png) |
| Shipment - Admin | ![](doc/shipment.png) |
| Tracking Shipment - Admin | ![](doc/tracking-shipment.png) |
| Courier - Admin | ![](doc/courier.png) |
| Parcel - Admin | ![](doc/parcel.png) |
| Settings - Admin | ![](doc/settings.png) |
| Dashboard - Courier | ![](doc/dashboard.png) |
| Profile - Courier | ![](doc/profile.png) |

## Fitur Utama
1. **Manajemen Pengiriman**  
   Fitur inti untuk mengelola seluruh siklus pengiriman barang, mencakup pembuatan, pengeditan, pencarian, dan penghapusan pengiriman yang dapat terdiri dari beberapa parsel, lengkap dengan atribut detail dan data khusus untuk pengiriman internasional.

2. **Tracking Pengiriman**  
   Menyediakan informasi mendalam mengenai status pengiriman saat ini dan log perubahan status secara kronologis, memungkinkan pengguna untuk melacak perjalanan barang secara real-time.

3. **Manajemen Kurir**  
   Sistem untuk mengelola data kurir (CRUD termasuk *soft-delete*) dan memungkinkan pembaharuan status pengiriman oleh kurir melalui dashboard mereka.

4. **Manajemen Parsel**  
   Mengelola detail parsel secara individual dengan operasi CRUD, termasuk pembatasan pengeditan hanya untuk parsel yang belum dikirim.

5. **Ganti Akun**  
   Memungkinkan pengguna untuk beralih antara berbagai akun, misalnya antara akun admin dan kurir.

6. **Halaman Kurir**  
   Antarmuka khusus bagi kurir untuk melihat daftar tugas mereka dan memperbarui status pengiriman hingga selesai atau gagal.

7. **Halaman Setting**  
   Menyediakan opsi konfigurasi untuk aplikasi, seperti pengaturan format penyimpanan data (JSON/XML), lokasi file, dan integrasi plugin.

8. **Threading**  
   Merujuk pada implementasi *multithreading* untuk memastikan aplikasi berjalan lancar dan responsif, terutama untuk tugas-tugas yang membutuhkan banyak sumber daya.

9. **Exception**  
   Mekanisme penanganan kesalahan yang dirancang untuk menjaga stabilitas aplikasi saat terjadi error atau situasi tak terduga.

10. **Plugin**  
    Arsitektur modular yang memungkinkan penambahan fitur baru tanpa mengubah sistem utama, termasuk kemampuan untuk menampilkan analitik dalam bentuk grafik.

11. **Analytics**  
    Fungsionalitas dalam plugin yang menyajikan data dan metrik penting dalam bentuk grafik untuk membantu analisis performa dan tren.

12. **Data Store**  
    Merujuk pada sistem penyimpanan data yang menggunakan arsitektur *Adapter Pattern*, *Repository Pattern*, dan *Generics*, memastikan modularitas, konsistensi, dan kemudahan perawatan jangka panjang.

## Fitur Bonus
1. **Unit Testing**  
    Pengujian individual terhadap komponen terkecil dari kode sumber aplikasi untuk memastikan setiap bagian berfungsi dengan benar dan sesuai harapan.

2. **Reports Generation**  
    Fitur untuk menghasilkan laporan dalam format PDF dari data yang tampil pada halaman tertentu. Pembuatan PDF dilakukan dengan *threading* agar aplikasi tetap responsif. File PDF akan disimpan secara otomatis di folder output. Terdapat dua jenis laporan yang dapat dihasilkan:
    - **Laporan Halaman Kurir**: Mencetak tabel berisi nama, jenis kelamin (*gender*), dan tanggal lahir (*date of birth*) dari semua kurir.
    - **Laporan Halaman Pengiriman**: Menampilkan semua field data pengiriman dengan opsi filter untuk memilih data dari kurir tertentu atau semua kurir.

## Struktur Program
```
.
├── README.md                 # Berkas utama proyek, berisi deskripsi, instalasi, dan panduan.
├── app                       # Direktori utama aplikasi Java Maven.
│   ├── Makefile              # Skrip otomasi build dan tugas proyek.
│   ├── data                  # Direktori untuk menyimpan data dan aset aplikasi.
│   │   ├── images            # Berisi gambar aset seperti foto kurir.
│   │   │   └── couriers      # Gambar profil kurir.
│   │   ├── json              # Data aplikasi dalam format JSON (kurir, parsel, pengiriman).
│   │   ├── plugin            # File JAR untuk plugin eksternal (analitik, laporan).
│   │   ├── xml               # Data aplikasi dalam format XML (kurir, parsel, pengiriman).
│   │   └── *.json            # File data utama dan konfigurasi aplikasi (courier.json, parcel.json, shipment.json, setting.json).
│   ├── output                # Hasil output aplikasi, seperti laporan PDF.
│   ├── pom.xml               # Konfigurasi proyek Maven dan daftar dependensi.
│   ├── src                   # Kode sumber aplikasi.
│   │   ├── main              # Kode sumber utama aplikasi.
│   │   │   ├── java          # Kode sumber Java utama.
│   │   │   │   └── com/labpro # Paket root untuk semua kode sumber aplikasi.
│   │   │   │       ├── base       # Kelas dasar dan exception kustom.
│   │   │   │       ├── controller # Pengendali (controller) untuk antarmuka pengguna (GUI).
│   │   │   │       ├── enums      # Definisi enumerasi (enum) untuk status dan peran.
│   │   │   │       ├── model      # Struktur data atau objek (model) aplikasi.
│   │   │   │       ├── plugin     # Antarmuka dan implementasi plugin internal.
│   │   │   │       ├── repository # Lapisan abstraksi untuk interaksi data (CRUD).
│   │   │   │       ├── service    # Logika bisnis dan manajemen aplikasi.
│   │   │   │       └── util       # Kelas utilitas umum dan deserializer kustom.
│   │   │   └── resources     # Aset non-kode seperti file FXML (layout GUI), CSS, dan ikon.
│   │   │       ├── META-INF  # Metadata untuk services loader (digunakan plugin).
│   │   │       ├── css       # File stylesheet CSS untuk GUI.
│   │   │       ├── fxml      # File FXML yang mendefinisikan layout GUI.
│   │   │       └── icon      # Koleksi ikon yang digunakan di aplikasi.
│   │   └── test              # Kode sumber untuk unit dan integrasi testing.
│   │       └── java          # Kode sumber Java untuk testing.
│   │           └── com/labpro # Paket root untuk semua kode test.
│   │               ├── model      # Test untuk kelas model.
│   │               ├── repository # Test untuk kelas repository.
│   │               └── service    # Test untuk kelas service (logika bisnis).
│   └── target                # Direktori output Maven, berisi hasil kompilasi, JAR, dan laporan.
│       ├── classes           # Kelas Java hasil kompilasi.
│       ├── generated-sources # Kode sumber yang dihasilkan secara otomatis.
│       ├── generated-test-sources # Kode sumber test yang dihasilkan.
│       ├── jacoco.exec       # Laporan eksekusi JaCoCo untuk code coverage.
│       ├── maven-status      # Cache status Maven.
│       ├── site              # Laporan proyek yang dihasilkan (termasuk laporan JaCoCo HTML).
│       ├── surefire-reports  # Laporan hasil eksekusi unit test.
│       └── test-classes      # Kelas Java test hasil kompilasi.
└── doc                       # Dokumentasi dan gambar pendukung proyek.
    ├── IF2010_TB2_Laporan_KLR.pdf # Dokumentasi Laporan
    └── *.png / *.jpg              # Gambar-gambar antarmuka aplikasi dan diagram.
```
