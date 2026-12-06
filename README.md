# TernakKU — Aplikasi Mobile Manajemen Peternakan

Aplikasi Android (Kotlin + Jetpack Compose) untuk mengelola katalog hewan ternak milik peternakan **TernakKU**. Aplikasi terhubung ke RESTful API Node.js/Express + MySQL dan seluruh operasi data dilindungi JSON Web Token (JWT).

**UCP 2 — Pemrograman Aplikasi Mobile 2026**
Repositori: `https://github.com/rizkizulfauzi/UCP2PAM_0039`
Branch `main` = source code Android, branch `backend` = source code REST API.

---

## 1. Fitur

| No | Fitur | Keterangan |
|----|-------|-----------|
| 1 | Splash & auto-login | Menampilkan branding ±1,5 detik, lalu masuk dashboard bila token masih tersimpan |
| 2 | Login | Validasi lokal + autentikasi ke `POST /auth/login`, token JWT disimpan di SharedPreferences |
| 3 | Register | Validasi username/email/password, setelah sukses kembali ke login dengan email terisi otomatis |
| 4 | Dashboard | KPI dihitung dari data API: total ternak, siap jual, sudah terjual, nilai ternak siap jual |
| 5 | Daftar ternak | Pencarian nama/jenis, filter status (Semua/Tersedia/Terjual), kartu ternak + badge status |
| 6 | Detail ternak | `GET /hewan/{id}`, informasi umur & tanggal lahir, tombol ubah dan hapus |
| 7 | Tambah ternak | Form dengan DatePicker, validasi harga angka > 0, status tersedia/terjual |
| 8 | Ubah ternak | Form yang sama dalam mode edit (`PUT /hewan/{id}`) |
| 9 | Hapus ternak | `DELETE /hewan/{id}` dengan dialog konfirmasi |
| 10 | Profil & logout | Identitas sesi dari token, informasi aplikasi, logout menghapus token |
| 11 | Penanganan sesi berakhir | Respons 401/403 otomatis mengarahkan pengguna ke halaman login |

## 2. Arsitektur

MVVM + Navigation Compose dengan pemisahan tanggung jawab per paket. `MainActivity` hanya memasang tema dan `NavHost`.

```text
com.example.ternakku
├── MainActivity.kt                 # entry point tipis (tema + NavHost)
├── TernakKuApplication.kt          # inisialisasi ServiceLocator
├── app/navigation
│   ├── Routes.kt                   # konstanta route + helper argumen
│   └── TernakKuNavHost.kt          # seluruh destinasi Navigation Compose
├── core
│   ├── ui/components               # BrandHeader, AppTextField, AppButton, StatusBadge,
│   │                               # StateViews, ConfirmDialog, KpiCard, ErrorBanner, BottomBar
│   └── util/Format.kt              # format Rupiah, tanggal, umur ternak
├── data
│   ├── model                       # DTO request/response (Gson)
│   ├── remote                      # AuthApi, HewanApi, ApiClient, AuthInterceptor
│   ├── local/TokenStorage.kt       # sesi JWT di SharedPreferences
│   └── repository                  # AuthRepository, HewanRepository, ApiResult
├── di/ServiceLocator.kt            # container dependency sederhana
└── ui
    ├── theme                       # Color, Type, Theme (palet hijau TernakKU)
    ├── viewmodel                   # 7 ViewModel dengan StateFlow
    └── screens                     # splash, auth, dashboard, hewan, profile
```

Alur data: `Screen → ViewModel (StateFlow) → Repository → Retrofit → API → MySQL`.
Semua kegagalan HTTP dipetakan menjadi `ApiResult.Error(message, code)` sehingga layar hanya menangani tiga keadaan: loading, sukses, dan error.

## 3. Cara Menjalankan

### 3.1 Backend

```bash
# branch backend
git checkout backend
cd src && cd ..            # pastikan berada di root ternak-be
cp .env.example .env       # sesuaikan DB_NAME/DB_USER/DB_PASSWORD/JWT_SECRET
npm install
npm start                  # http://localhost:3000
```

Database MySQL bernama `ternak`. Tabel `accounts` dan `hewans` dibuat otomatis oleh `sequelize.sync()` saat server pertama kali berjalan.

Verifikasi: `curl http://localhost:3000/health` → `{"status":"UP","database":"Connected"}`.

### 3.2 Android

1. Buka folder ini di Android Studio (JDK 17, Android SDK 37).
2. Base URL API ada di `app/build.gradle.kts` → `API_BASE_URL = "http://10.0.2.2:3000/api/v1/"` (10.0.2.2 = localhost dari emulator).
3. Jalankan backend, lalu `./gradlew :app:assembleDebug` dan install APK ke emulator.

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 3.3 Akun demo

| Email | Password |
|-------|----------|
| `admin@ternakku.local` | `Admin12345` |

Akun dibuat lewat `POST /api/v1/auth/register`; registrasi juga bisa dilakukan langsung dari aplikasi.

## 4. Endpoint API yang Dipakai

| Method | Endpoint | Auth | Fungsi |
|--------|----------|------|--------|
| POST | `/api/v1/auth/register` | – | Membuat akun (`username`, `email`, `password`) |
| POST | `/api/v1/auth/login` | – | Login, mengembalikan `token` + `user` |
| GET | `/api/v1/hewan` | Bearer | Daftar seluruh ternak |
| GET | `/api/v1/hewan/{id}` | Bearer | Detail satu ternak |
| POST | `/api/v1/hewan` | Bearer | Tambah ternak |
| PUT | `/api/v1/hewan/{id}` | Bearer | Ubah ternak |
| DELETE | `/api/v1/hewan/{id}` | Bearer | Hapus ternak |
| GET | `/health` | – | Status server + database |

Field ternak: `id`, `nama`, `jenis`, `tanggal_lahir` (`YYYY-MM-DD`), `harga`, `status` (`tersedia`/`terjual`).

## 5. Riwayat Commit (branch main)

| # | Commit | Isi |
|---|--------|-----|
| 1 | `chore: init TernakKU compose project` | Kerangka Compose dari Android Studio |
| 2 | `chore(deps): add Retrofit, Navigation Compose, ViewModel, icons & API base URL config` | Dependency, BuildConfig, manifest |
| 3 | `feat(theme): TernakKU green design system with custom typography` | Palet warna & tipografi |
| 4 | `feat(core-ui): reusable components, formatters and route constants` | Komponen bersama + formatter + Routes |
| 5 | `feat(data): API models and Retrofit service interfaces` | DTO + AuthApi/HewanApi |
| 6 | `feat(data): token storage, auth interceptor and Retrofit client` | Sesi JWT + header Authorization |
| 7 | `feat(data): repositories with ApiResult error mapping` | Repository + pemetaan error |
| 8 | `feat(di): service locator and application class` | Container dependency |
| 9 | `feat(splash): branded splash screen with session check` | Splash + auto-login |
| 10 | `feat(auth): login screen and viewmodel with API integration` | Login end-to-end |
| 11 | `feat(auth): register screen with email prefill` | Register end-to-end |
| 12 | `feat(dashboard): KPI summary computed from API data` | Dashboard |
| 13 | `feat(hewan): list screen with search and status filter` | Daftar + pencarian |
| 14 | `feat(hewan): detail screen with delete confirmation` | Detail + hapus |
| 15 | `feat(hewan): add and edit form with date picker` | Tambah/ubah |
| 16 | `feat(profile): profile screen, logout and session expiry handling` | Profil + logout |
| 17 | `feat(nav): Navigation Compose host wiring all screens, thin MainActivity` | NavHost + MainActivity tipis |
| 18 | `docs: project README and commit map` | Dokumentasi ini |

## 6. Batasan yang Diketahui

- Base URL masih hardcoded ke emulator (`10.0.2.2`); untuk perangkat fisik perlu diganti ke IP komputer.
- Belum ada refresh token — token berlaku 1 hari, setelah kedaluwarsa pengguna login ulang.
- Daftar ternak belum dipaginasi karena endpoint backend mengembalikan seluruh data sekaligus.
- Tidak ada upload foto ternak karena skema backend belum menyediakan kolomnya.
