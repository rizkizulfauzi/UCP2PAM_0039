# TernakKU — RESTful Backend API

API untuk aplikasi mobile **TernakKU** (manajemen katalog hewan ternak).
Node.js + Express + Sequelize + MySQL, dengan autentikasi **JWT** dan middleware pada seluruh endpoint CRUD.

- Repositori: `https://github.com/rizkizulfauzi/UCP2PAM_0039`
- Branch: `backend` (source code API), `main` (source code Android)
- Base URL lokal: `http://localhost:3000/api/v1`

---

## 1. Menjalankan

```bash
npm install
cp .env.example .env      # lalu sesuaikan DB_PASSWORD dan JWT_SECRET
npm start                 # atau: npm run dev (nodemon)
```

Isi `.env`:

```ini
DB_NAME=ternak
DB_USER=root
DB_PASSWORD=<password_mysql_kamu>
DB_HOST=localhost
DB_PORT=3306
PORT=3000
JWT_SECRET=<secret_acak_minimal_32_karakter>
```

Database `ternak` **tidak perlu di-import manual**: `sequelize.sync()` di `src/models/index.js`
membuat tabel `accounts` dan `hewans` otomatis saat server pertama kali berjalan.

Cek server: `curl http://localhost:3000/health` → `{"status":"UP","database":"Connected"}`.

### Opsi import SQL

Jika ingin membuat tabel langsung tanpa menjalankan server:

```bash
mysql -u root -p ternak < database/ternak.sql
```

File tersebut memakai `CREATE TABLE` (tanpa `DROP`) dan `INSERT IGNORE`, jadi aman dijalankan
pada database yang sudah berisi data.

## 2. Struktur Database (Sequelize)

**accounts** — kredensial pengguna

| Kolom | Tipe | Keterangan |
|-------|------|-----------|
| id | CHAR(36) UUID | primary key, `DataTypes.UUIDV4` |
| username | VARCHAR(255) | unik, wajib |
| email | VARCHAR(255) | unik, wajib |
| password | VARCHAR(255) | hash bcrypt (cost 10) |
| createdAt / updatedAt | DATETIME | timestamp Sequelize |

**hewans** — katalog hewan ternak

| Kolom | Tipe | Keterangan |
|-------|------|-----------|
| id | INTEGER | primary key, auto increment |
| nama | VARCHAR(255) | wajib |
| jenis | VARCHAR(255) | wajib (Sapi, Kambing, Domba, Ayam, ...) |
| tanggal_lahir | DATEONLY | format `YYYY-MM-DD`, boleh kosong |
| harga | INTEGER | rupiah, wajib |
| status | ENUM('tersedia','terjual') | default `tersedia` |
| createdAt / updatedAt | DATETIME | timestamp Sequelize |

## 3. Endpoint

| Method | Endpoint | Auth | Body / Keterangan |
|--------|----------|------|-------------------|
| GET | `/health` | – | Status server + koneksi database |
| POST | `/api/v1/auth/register` | – | `{ username, email, password }` → 201 |
| POST | `/api/v1/auth/login` | – | `{ email, password }` → `{ token, user }` |
| GET | `/api/v1/hewan` | Bearer | Daftar seluruh ternak |
| GET | `/api/v1/hewan/:id` | Bearer | Detail ternak (404 bila tidak ada) |
| POST | `/api/v1/hewan` | Bearer | `{ nama, jenis, tanggal_lahir, harga, status }` → 201 |
| PUT | `/api/v1/hewan/:id` | Bearer | Field yang dikirim saja yang diubah |
| DELETE | `/api/v1/hewan/:id` | Bearer | Hapus ternak |

Aturan keamanan:

- `401` — header `Authorization` tidak ada / bukan `Bearer <token>`.
- `403` — token tidak valid atau kedaluwarsa (masa berlaku 1 hari).
- Password disimpan sebagai hash bcrypt; login membandingkan dengan `bcrypt.compare`.

## 4. Contoh uji cepat

```bash
# register
curl -X POST http://localhost:3000/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","email":"admin@ternakku.local","password":"Admin12345"}'

# login → simpan token
TOKEN=$(curl -s -X POST http://localhost:3000/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@ternakku.local","password":"Admin12345"}' | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')

# CRUD
curl -X POST http://localhost:3000/api/v1/hewan -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nama":"Sapi Limosin 01","jenis":"Sapi","tanggal_lahir":"2023-04-12","harga":18500000}'
curl http://localhost:3000/api/v1/hewan -H "Authorization: Bearer $TOKEN"
```

## 5. Struktur Proyek

```text
src
├── config/database.js        # instance Sequelize dari .env
├── models/                   # Account.model.js, Hewan.model.js, index.js (sync)
├── controllers/              # auth.controller.js, hewan.controller.js
├── services/                 # logika bisnis + transaksi
├── routes/v1/                # auth.routes.js, hewan.routes.js
├── middlewares/              # auth.middleware.js (JWT), validate.middleware.js
└── validations/              # express-validator
```

## 6. Catatan

- `.env` tidak di-commit; gunakan `.env.example` sebagai template.
- `npm start` wajib dijalankan sebelum aplikasi Android dipakai, karena tabel dibuat oleh server.
