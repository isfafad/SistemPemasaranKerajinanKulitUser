# Toko Kerajinan Kulit — CV Prima Semesta Alam

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-Min%20SDK%2024%20%7C%20Target%20SDK%2034-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Gradle](https://img.shields.io/badge/Gradle-8.9-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![AGP](https://img.shields.io/badge/AGP-8.7.1-3DDC84?logo=androidstudio&logoColor=white)](https://developer.android.com/build)
[![Firebase](https://img.shields.io/badge/Firebase-FCM%20%26%20Analytics-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Backend](https://img.shields.io/badge/Backend-Go--API--KerajinanKulit-00ADD8?logo=go&logoColor=white)](https://github.com/isfafad/Go-API-KerajinanKulit)

Aplikasi Android **Pelanggan (User)** untuk **Sistem Pemasaran Kerajinan Kulit (CV Prima Semesta Alam)**. Aplikasi ini digunakan oleh pembeli untuk menjelajahi katalog produk kerajinan kulit, melihat detail dan rekomendasi produk, mengelola keranjang belanja, melakukan pemesanan dengan metode **COD (Cash On Delivery)** maupun **Kirim Paket** (terintegrasi kalkulasi ongkir **RajaOngkir**), mengunggah bukti transfer, memantau status pesanan beserta resi pengiriman, berkomunikasi secara *real-time* dengan admin melalui **Pusher**, serta menerima notifikasi produk baru melalui **Firebase Cloud Messaging (FCM)**.

Aplikasi ini terhubung langsung ke layanan backend REST API:
- **Backend Repository:** [isfafad/Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)

---

## Daftar Isi

- [Fitur Utama](#fitur-utama)
- [Arsitektur & Alur Sistem](#arsitektur--alur-sistem)
- [Tech Stack & Library](#tech-stack--library)
- [Struktur Direktori](#struktur-direktori)
- [Integrasi Backend & Daftar Endpoint API](#integrasi-backend--daftar-endpoint-api)
- [Integrasi RajaOngkir (Kalkulasi Ongkos Kirim)](#integrasi-rajaongkir-kalkulasi-ongkos-kirim)
- [Integrasi Real-Time (Pusher)](#integrasi-real-time-pusher)
- [Notifikasi Push (Firebase Cloud Messaging)](#notifikasi-push-firebase-cloud-messaging)
- [Prasyarat & Instalasi](#prasyarat--instalasi)
- [Konfigurasi Environment](#konfigurasi-environment)
- [Izin Aplikasi (Permissions)](#izin-aplikasi-permissions)
- [Repository Terkait](#repository-terkait)

---

## Fitur Utama

### 1. Autentikasi & Manajemen Akun Pengguna
- **Registrasi (`RegisterActivity`)**: Pendaftaran akun pelanggan baru dengan input *username*, *email*, dan *password* beserta validasi form.
- **Login (`LoginActivity`)**: Autentikasi menggunakan *email* dan *password* untuk memperoleh token JWT (`Bearer Token`) dan `user_id` yang disimpan secara lokal menggunakan `SharedPreferences`.
- **Profil, Edit Profil & Ganti Password (`ProfileFragment`, `EditProfileFragment`, `ChangePasswordFragment`)**: Menampilkan informasi akun (*username*, nama lengkap, *email*, dan nomor HP), memperbarui profil melalui dialog khusus, mengganti kata sandi (yang secara otomatis mengarahkan pengguna untuk login ulang demi keamanan sesi), serta logout yang membersihkan sesi token lokal.

### 2. Beranda & Profil Perusahaan (`HomeFragment`)
- Menampilkan informasi profil **CV Prima Semesta Alam**, nilai keunggulan produk (*Kualitas Terbaik*, *Keberlanjutan*, *Pemberdayaan Masyarakat*, *Inovasi*), testimoni pelanggan, serta informasi kontak dan jam operasional toko.
- **Pintasan Kategori Produk**: Pilihan kategori unggulan (*Sabuk*, *Dompet*, *Bahan*, *Case*) yang terhubung dengan `SharedCatalogViewModel` untuk langsung memfilter daftar produk di halaman **Katalog**, dilengkapi tombol pintasan *Explore Produk* dan *Lihat Semua Produk*.
- **Akses Cepat Live Chat**: Membuka ruang percakapan konsultasi atau permintaan kerajinan kulit kustom bersama admin secara *real-time*.

### 3. Katalog & Detail Produk
- **Katalog Produk (`CatalogFragment`)**: Menampilkan seluruh produk kerajinan kulit dalam tata letak grid 2 kolom (`GridLayoutManager`) dengan filter kategori melalui menu toolbar (*Tampilkan Semua*, *Bahan*, *Case*, *Dompet*, *Sabuk*, *Sandal*, *Sepatu*, *Strap Jam Tangan*, *Tas*, *Topi Kulit*).
- **Detail & Rekomendasi Produk (`DetailProductActivity`)**: Menampilkan gambar produk, harga (format Rupiah), jumlah stok tersisa, deskripsi lengkap, kontrol jumlah pembelian (`+` / `-`) dengan validasi ketersediaan stok, tombol **Tambah Keranjang** & **Lihat Keranjang**, serta daftar **Rekomendasi Produk** (`ListRecommendationAdapter`) dalam grid 2 kolom.

### 4. Keranjang Belanja & Checkout (COD / Kirim Paket)
- **Keranjang Belanja (`CartFragment`)**: Menampilkan daftar item di keranjang beserta kontrol tambah/kurang kuantitas (tervalidasi terhadap stok), hapus item, kalkulasi total berat barang (gram), subtotal, total harga, serta *empty state* ketika keranjang kosong.
- **Pesan COD (Cash On Delivery)**: Membuat pesanan langsung dari keranjang untuk transaksi tatap muka dengan admin. Jika profil pelanggan belum lengkap, aplikasi menampilkan notifikasi `Snackbar` dan otomatis mengarahkan ke halaman **Profil**.
- **Pesan Kirim Paket & Cek Ongkir (`ShippingActivity`)**: Terintegrasi dengan **RajaOngkir (Komerce) API** untuk memilih alamat tujuan secara bertingkat (**Provinsi -> Kota/Kabupaten -> Kecamatan**), memilih ekspedisi (*JNE*, *SiCepat*, *J&T*, *AnterAja*, *TIKI*, *Ninja*), menghitung tarif ongkos kirim termurah secara otomatis berdasarkan berat total keranjang, mengisi alamat lengkap, dan membuat pesanan pengiriman paket.

### 5. Status Pesanan, Upload Bukti Transfer & Resi (`OrderStatusFragment`)
Menggunakan `TabLayout` + `ViewPager2` untuk mengelompokkan pesanan pelanggan berdasarkan tahapan proses untuk metode **COD** maupun **Kirim Paket**:
- **Tab Status**: *Menunggu Pembayaran / Menunggu Pertemuan Janji*, *Verifikasi*, *Pengemasan*, *Pengiriman*, dan *Selesai*.
- **Detail Pesanan Dinamis**: Menampilkan ID pesanan, tanggal, nama & nomor HP pembeli, metode pembayaran, ongkos kirim, alamat pengiriman, daftar rincian produk (*nested RecyclerView*), total bayar, serta petunjuk **Tindakan yang Dilakukan** sesuai status pesanan saat ini.
- **Upload Bukti Transfer (`ProofUploadActivity`)**: Khusus pesanan *Kirim Paket*, pembeli dapat melihat detail tagihan serta mengunggah (atau mengganti) foto bukti transfer berformat `JPG`, `JPEG`, `PNG`, atau `GIF` menggunakan Android Photo Picker (`PickVisualMedia`) melalui unggahan `Multipart`.
- **Cek Resi Pengiriman (`ReceiptActivity`)**: Menampilkan nomor resi dan foto resi pengiriman yang telah diunggah oleh admin ketika pesanan masuk tahap pengiriman.

### 6. Chat Pesanan & Live Chat Real-Time
- **Chat per Pesanan (`ChatActivity`)**: Komunikasi langsung antara pembeli dan admin berdasarkan `id_order` (misalnya untuk menyepakati jadwal pertemuan COD atau menanyakan progres paket), didukung pembaruan pesan *real-time* menggunakan Pusher.
- **Live Chat (`LivechatActivity`)**: Ruang percakapan berbasis `room_id` untuk konsultasi produk umum maupun permintaan desain kerajinan kulit kustom.

### 7. Push Notification Produk Baru (FCM)
- **Notifikasi Real-Time (`MyFirebaseMessagingService`)**: Mendaftarkan *device token* FCM secara otomatis ke backend saat aplikasi dibuka. Ketika admin menambahkan produk baru, pengguna menerima notifikasi push yang saat diketuk langsung membuka halaman `DetailProductActivity` dari produk terkait.

---

## Arsitektur & Alur Sistem

Aplikasi ini menerapkan pola arsitektur **MVVM (Model-View-ViewModel)** dengan **Repository Pattern** (`DataRepository` dan `RajaOngkirRepository` sebagai *singleton*, serta `ViewModelFactory` & `RajaOngkirViewModelFactory` untuk injeksi dependensi ke seluruh ViewModel).

```mermaid
flowchart LR
    subgraph Android["Android User App (MVVM)"]
        UI["UI Layer\n(Activities, Fragments, Adapters, ViewBinding)"]
        VM["ViewModel Layer\n(LiveData, Coroutines, ViewModelFactory)"]
        REPO["DataRepository &\nRajaOngkirRepository"]
        API["Retrofit ApiService\n& OkHttp Client"]
        PUSHER["Pusher Client\n(Real-Time Chat)"]
        FCM["MyFirebaseMessagingService\n(Push Notifications)"]
    end

    subgraph External["Backend & Layanan Eksternal"]
        GO["Go-API-KerajinanKulit\n(REST API + Images)"]
        RO["RajaOngkir Komerce API\n(Wilayah & Ongkir)"]
        PCLOUD["Pusher Channels\n(Cluster ap1)"]
        FCLOUD["Firebase Cloud Messaging"]
    end

    UI <--> VM
    VM <--> REPO
    REPO <--> API
    API <-->|"HTTP/JSON & Multipart"| GO
    API <-->|"HTTP/JSON (Header Key)"| RO
    GO -->|"Trigger Event"| PCLOUD
    PCLOUD -->|"new_message"| PUSHER
    PUSHER --> UI
    GO -->|"Kirim Notifikasi Produk"| FCLOUD
    FCLOUD -->|"RemoteMessage"| FCM
    FCM -->|"Deep Link ke DetailProduct"| UI
```

---

## Tech Stack & Library

| Kategori | Teknologi / Library | Versi / Keterangan |
| :--- | :--- | :--- |
| **Bahasa Pemrograman** | Kotlin | `1.9.24` (JVM Target `11`) |
| **Android SDK** | Compile & Target SDK / Min SDK | `34` (Android 14) / `24` (Android 7.0) |
| **Build System** | Gradle / Android Gradle Plugin | `8.9` / `8.7.1` (Kotlin DSL + Version Catalog) |
| **UI & Navigasi** | ViewBinding, Material Components, ConstraintLayout, Navigation Component (`2.7.7`), ViewPager2 (`1.0.0`), Kotlin Parcelize | Always Light Mode (`AppCompatDelegate.MODE_NIGHT_NO`) |
| **Lifecycle & Async** | ViewModel, LiveData, Kotlin Coroutines (`kotlinx-coroutines-android`) | `1.7.3` |
| **Networking** | Retrofit 2, Converter Gson, OkHttp Logging Interceptor | `2.9.0` / `4.11.0` |
| **Image Loading** | Coil (`io.coil-kt:coil`) | `2.5.0` |
| **Real-Time Messaging** | Pusher Java Client (`com.pusher:pusher-java-client`) | `2.4.2` |
| **Push Notification & Analytics** | Firebase BoM (`firebase-messaging-ktx`, `firebase-analytics`) | BoM `33.7.0` / Google Services `4.4.4` |
| **Shipping Cost API** | RajaOngkir (Komerce API v1) | Provinsi, Kota, Kecamatan & Kalkulasi Ongkir Domestik |

---

## Struktur Direktori

```text
app/src/main/java/com/isfa/sistempemasarankerajinankulituser/
├── MainActivity.kt                         # Host BottomNavigationView (5 tab utama) + sinkronisasi token FCM
├── service/
│   └── MyFirebaseMessagingService.kt       # Handler push notification FCM produk baru
├── data/
│   ├── category/
│   │   └── Category.kt                     # Model kategori pintasan di Home
│   ├── repository/
│   │   ├── DataRepository.kt               # Single source of truth untuk API Backend Go
│   │   └── RajaOngkirRepository.kt         # Repository khusus integrasi RajaOngkir API
│   ├── response/                           # Data class POJO/Gson response dari Go-API & RajaOngkir
│   │   ├── RegisterResponse.kt
│   │   ├── LoginResponse.kt
│   │   ├── GetProfileResponse.kt
│   │   ├── EditProfileResponse.kt
│   │   ├── ChangePasswordResponse.kt
│   │   ├── SaveDeviceToken.kt
│   │   ├── CatalogResponse.kt
│   │   ├── GetCategoryFilterProductResponse.kt
│   │   ├── DetailProductResponse.kt
│   │   ├── GetCartResponse.kt
│   │   ├── AddCartItemResponse.kt
│   │   ├── AddOrUpdateCartItemResponse.kt
│   │   ├── DeleteCartItemResponse.kt
│   │   ├── CreateOrderWithCodResponse.kt
│   │   ├── GetShippingResponse.kt
│   │   ├── CreateOrderWithShippingResponse.kt
│   │   ├── GetAllOrderResponse.kt
│   │   ├── GetProofOfPaymentResponse.kt
│   │   ├── UploadProofOfPaymentResponse.kt
│   │   ├── GetReceiptShippingResponse.kt
│   │   ├── ChatResponse.kt
│   │   ├── LivechatResponse.kt
│   │   ├── RajaOngkirProvinceResponse.kt
│   │   ├── RajaOngkirCityResponse.kt
│   │   ├── RajaOngkirDistrictResponse.kt
│   │   └── RajaOngkirCalculatCostResponse.kt
│   └── retrofit/
│       ├── ApiConfig.kt                    # Konfigurasi Retrofit & OkHttp (Backend Go & RajaOngkir)
│       └── ApiService.kt                   # Definisi endpoint REST API Backend Go & RajaOngkir
└── ui/
    ├── MyApplication.kt                    # Inisialisasi aplikasi (force Light Mode)
    ├── ViewModelFactory.kt                 # Factory untuk seluruh ViewModel utama
    ├── RajaOngkirViewModelFactory.kt       # Factory khusus RajaOngkirViewModel
    ├── login/                              # LoginActivity & LoginViewModel
    ├── register/                           # RegisterActivity & RegisterViewModel
    ├── bottomnav/
    │   ├── home/                           # HomeFragment, HomeViewModel, ListCategoryAdapter
    │   ├── catalog/                        # CatalogFragment, CatalogViewModel, SharedCatalogViewModel, Adapter
    │   ├── cart/                           # CartFragment, CartViewModel, ListCartAdapter
    │   ├── orderstatus/                    # OrderStatusFragment, ViewPager2 (5 tab) & OrderListFragment
    │   └── profile/                        # ProfileFragment, EditProfileFragment, ChangePasswordFragment
    ├── detailproduct/                      # DetailProductActivity, ViewModel & ListRecommendationAdapter
    ├── shipping/                           # ShippingActivity, ShippingViewModel & RajaOngkirViewModel
    ├── proofupload/                        # Upload/ganti bukti transfer (ProofUploadActivity)
    ├── resi/                               # Pratinjau nomor & foto resi pengiriman (ReceiptActivity)
    ├── chat/                               # Chat per pesanan (REST + Pusher)
    └── livechat/                           # Live chat berbasis room (REST + Pusher)
```

---

## Integrasi Backend & Daftar Endpoint API

Aplikasi ini berkomunikasi dengan backend **[Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)**. Seluruh endpoint (kecuali registrasi dan login) menggunakan header autentikasi `Authorization: Bearer <token>`. Aset gambar produk, bukti transfer, dan resi dari server diakses melalui URL `${BASE_URL}images/<nama_file>`.

### Autentikasi, Profil & Perangkat
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `POST` | `user/register` | `FormUrlEncoded` (`username`, `email`, `password`) | Tidak | Mendaftarkan akun pelanggan baru |
| `POST` | `user/login` | `FormUrlEncoded` (`email`, `password`) | Tidak | Login pelanggan & mendapatkan token JWT |
| `GET` | `user/getprofile` | - | Ya | Mengambil data profil pelanggan |
| `POST` | `user/getprofile/edit` | `FormUrlEncoded` (`username`, `fullname`, `email`, `no_hp`) | Ya | Memperbarui data profil pelanggan |
| `POST` | `user/getprofile/changepassword` | `FormUrlEncoded` (`old_password`, `new_password`, `confirm_password`) | Ya | Mengubah kata sandi akun pelanggan |
| `POST` | `user/device-token` | `FormUrlEncoded` (`device_token`) | Ya | Menyimpan token FCM perangkat untuk push notification |

### Katalog & Detail Produk
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `GET` | `user/getallproduct` | - | Ya | Mengambil daftar seluruh produk di katalog |
| `GET` | `user/getallproduct/filter/{id_category}` | Path: `id_category` | Ya | Memfilter katalog produk berdasarkan ID kategori |
| `GET` | `user/getdetailproduct/{id_product}` | Path: `id_product` | Ya | Mengambil detail produk beserta daftar rekomendasi |

### Keranjang Belanja
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `GET` | `user/getcart/items` | - | Ya | Mengambil isi keranjang, total berat, dan subtotal |
| `POST` | `user/postaddcart/items` | `FormUrlEncoded` (`product_id`, `quantity`) | Ya | Menambahkan produk atau memperbarui jumlah item keranjang |
| `DELETE` | `user/deletecart/items/{product_id}` | Path: `product_id` | Ya | Menghapus produk tertentu dari keranjang |

### Pemesanan, Pembayaran & Resi Pengiriman
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `POST` | `user/postcod/order/{id_keranjang}` | Path: `id_keranjang` | Ya | Membuat pesanan baru dengan metode COD |
| `GET` | `user/getshipping/order/{id_keranjang}` | Path: `id_keranjang` | Ya | Mengambil ringkasan berat & subtotal keranjang untuk kirim paket |
| `POST` | `user/postshipping/order/{id_keranjang}` | `FormUrlEncoded` (`biaya_ongkir`, `provinsi`, `kota`, `kurir`, `alamat_lengkap`) | Ya | Membuat pesanan baru dengan metode Kirim Paket |
| `GET` | `user/getallorder` | - | Ya | Mengambil seluruh daftar pesanan pelanggan |
| `GET` | `user/getallorder/order/proofoftransfer/{id_order}` | Path: `id_order` | Ya | Mengambil detail tagihan & bukti transfer pesanan |
| `POST` | `user/post/order/proofoftransfer/{id_order}` | `Multipart` (`gambar`) | Ya | Mengunggah atau mengganti foto bukti transfer |
| `GET` | `user/getallorder/order/receiptshipping/{id_order}` | Path: `id_order` | Ya | Mengambil nomor dan foto resi pengiriman pesanan |

### Chat & Live Chat
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `GET` | `user/chat/history/{id_order}` | Path: `id_order` | Ya | Mengambil riwayat chat berdasarkan ID pesanan |
| `POST` | `user/send/message/{id_order}` | `FormUrlEncoded` (`message`) | Ya | Mengirim pesan chat ke admin pada pesanan terkait |
| `GET` | `user/livechat/history/{room_id}` | Path: `room_id` | Ya | Mengambil riwayat live chat berdasarkan room |
| `POST` | `user/send/messagelivechat/{room_id}` | `FormUrlEncoded` (`message`) | Ya | Mengirim pesan ke ruang live chat |

---

## Integrasi RajaOngkir (Kalkulasi Ongkos Kirim)

Pada halaman `ShippingActivity`, aplikasi memanggil layanan **RajaOngkir (Komerce API)** dengan base URL `https://rajaongkir.komerce.id/` untuk menentukan wilayah tujuan dan menghitung ongkos kirim termurah secara otomatis:

| Method | Endpoint | Header / Parameter | Deskripsi |
| :--- | :--- | :--- | :--- |
| `GET` | `api/v1/destination/province` | Header: `Key` | Mengambil daftar provinsi tujuan |
| `GET` | `api/v1/destination/city/{province_id}` | Header: `Key`, Path: `province_id` | Mengambil daftar kota/kabupaten berdasarkan provinsi |
| `GET` | `api/v1/destination/district/{city_id}` | Header: `Key`, Path: `city_id` | Mengambil daftar kecamatan berdasarkan kota/kabupaten |
| `POST` | `api/v1/calculate/district/domestic-cost` | Header: `key`, `FormUrlEncoded` (`origin`, `destination`, `weight`, `courier`, `price`) | Menghitung ongkos kirim domestik berdasarkan kecamatan asal, tujuan, berat (gram), dan kurir |

- **Kurir yang Didukung:** `jne`, `sicepat`, `jnt`, `anteraja`, `tiki`, `ninja`.
- **Pemilihan Tarif:** `RajaOngkirViewModel` secara otomatis mengambil layanan pengiriman dengan biaya terendah (`minByOrNull { it.cost }`) dan langsung menjumlahkannya dengan subtotal keranjang.

---

## Integrasi Real-Time (Pusher)

Fitur komunikasi *real-time* memanfaatkan **Pusher Channels** (cluster `ap1`) yang dipicu oleh backend Go setiap kali pesan baru masuk:

| Fitur | Activity | Format Channel | Event |
| :--- | :--- | :--- | :--- |
| **Chat Pesanan** | `ChatActivity.kt` | `chat_channel_<userId>` | `new_message` |
| **Live Chat** | `LivechatActivity.kt` | `chat-room-<roomId>` | `new_message` |

Ketika event `new_message` diterima dan cocok dengan `orderId` atau `roomId` yang sedang aktif, aplikasi otomatis memuat ulang daftar percakapan dan menggulirkan `RecyclerView` ke pesan terbaru.

---

## Notifikasi Push (Firebase Cloud Messaging)

Aplikasi mengintegrasikan **Firebase Cloud Messaging (FCM)** untuk menerima notifikasi penambahan produk baru dari server:
- **Registrasi Token Otomatis:** Saat `MainActivity` dijalankan, aplikasi mengambil token FCM perangkat via `FirebaseMessaging.getInstance().token` dan mengirimkannya ke endpoint `POST user/device-token`.
- **Channel Notifikasi:** `MyFirebaseMessagingService` membuat channel `product_channel` (*"Produk Baru"*) dengan tingkat prioritas tinggi (`IMPORTANCE_HIGH`).
- **Navigasi Notifikasi:** Payload `data["product_id"]` digunakan untuk membuka `DetailProductActivity` secara langsung apabila pengguna sudah login (atau diteruskan melalui `MainActivity` dengan flag `from_notification`).

---

## Prasyarat & Instalasi

### Prasyarat
- **Android Studio** (disarankan versi Ladybug atau lebih baru yang mendukung AGP `8.7.1` & Gradle `8.9`)
- **JDK 11**
- **Android SDK API 34**
- Server backend **[Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)** sudah berjalan dan dapat diakses oleh perangkat/emulator
- API Key aktif dari **RajaOngkir (Komerce)**
- Project **Firebase** (untuk file `google-services.json` jika menggunakan akun Firebase sendiri)
- Perangkat Android fisik (minimal Android 7.0 / API 24) atau Android Emulator *(disarankan menggunakan Google Play Services image untuk menguji FCM)*

### Langkah Instalasi
1. **Clone repository ini:**
   ```bash
   git clone https://github.com/isfafad/SistemPemasaranKerajinanKulitUser.git
   cd SistemPemasaranKerajinanKulitUser
   ```

2. **Jalankan Backend terlebih dahulu:**
   Ikuti petunjuk instalasi pada repository backend [isfafad/Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit) hingga server REST API aktif (misalnya pada port `8080`).

3. **Buka project di Android Studio:**
   - Pilih **File -> Open** dan arahkan ke folder `SistemPemasaranKerajinanKulitUser`.
   - Tunggu proses **Gradle Sync** selesai (pastikan koneksi internet aktif karena dependensi diambil dari `google()` dan `mavenCentral()`).

4. **Sesuaikan `BASE_URL`, API Key, dan konfigurasi lainnya** (lihat bagian [Konfigurasi Environment](#konfigurasi-environment)).

5. **Build & Run:**
   Jalankan langsung melalui tombol **Run** di Android Studio, atau build APK debug melalui terminal:
   ```bash
   # Windows (PowerShell / CMD)
   .\gradlew.bat assembleDebug

   # macOS / Linux
   ./gradlew assembleDebug
   ```

---

## Konfigurasi Environment

Sebelum menjalankan aplikasi di environment Anda sendiri, pastikan beberapa konfigurasi berikut sudah disesuaikan:

1. **Base URL Backend & RajaOngkir API Key** — di `app/build.gradle.kts`:
   ```kotlin
   buildTypes {
       release {
           ...
           buildConfigField("String", "BASE_URL", "\"http://<IP_ATAU_DOMAIN_BACKEND>:8080/\"")
           buildConfigField("String", "RAJA_ONGKIR_API_KEY", "\"<API_KEY_RAJAONGKIR_ANDA>\"")
       }
       getByName("debug") {
           buildConfigField("String", "BASE_URL", "\"http://<IP_ATAU_DOMAIN_BACKEND>:8080/\"")
           buildConfigField("String", "RAJA_ONGKIR_API_KEY", "\"<API_KEY_RAJAONGKIR_ANDA>\"")
       }
   }
   ```
   > **Tips Emulator:** Jika backend berjalan di `localhost:8080` pada mesin yang sama dengan Android Emulator, gunakan `http://10.0.2.2:8080/`. Untuk perangkat fisik dalam satu jaringan Wi-Fi, gunakan IP lokal komputer Anda (mis. `http://192.168.1.x:8080/`).

2. **Konfigurasi Firebase (`google-services.json`):**
   Pastikan file `app/google-services.json` sesuai dengan project Firebase yang terhubung dengan kredensial FCM pada backend `Go-API-KerajinanKulit`.

3. **Konfigurasi Pusher** — di `ChatActivity.kt` dan `LivechatActivity.kt`:
   Sesuaikan `App Key` dan `Cluster` (`ap1`) pada fungsi `setupPusher()` agar cocok dengan kredensial Pusher yang digunakan pada backend `Go-API-KerajinanKulit`.

4. **ID Kecamatan Asal Pengiriman** — di `ShippingActivity.kt`:
   Pada fungsi `calculateCheapestCost()`, parameter `originDistrictId` saat ini disetel ke `5881` (lokasi toko pengirim di Surabaya). Ubah nilai tersebut apabila lokasi asal pengiriman berbeda.

---

## Izin Aplikasi (Permissions)

Izin yang dideklarasikan di `app/src/main/AndroidManifest.xml`:

| Permission | Kegunaan |
| :--- | :--- |
| `INTERNET` | Komunikasi dengan REST API backend, RajaOngkir API, Pusher real-time, dan Firebase |
| `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` (max SDK 32) | Memilih gambar bukti transfer dari galeri perangkat |
| `POST_NOTIFICATIONS` | Menampilkan push notification produk baru pada Android 13+ (API 33+) |

---

## Repository Terkait

- **Backend REST API (Go):** [https://github.com/isfafad/Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)
- **Aplikasi Android Admin:** [https://github.com/isfafad/SistemPemasaranKerajinanKulitAdmin](https://github.com/isfafad/SistemPemasaranKerajinanKulitAdmin)
