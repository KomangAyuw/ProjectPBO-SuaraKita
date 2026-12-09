# SuaraKita — Sistem Informasi Pemilihan Ketua Himpunan

## Deskripsi Proyek

SuaraKita merupakan aplikasi desktop berbasis Java yang dirancang untuk mendukung pelaksanaan pemilihan ketua himpunan secara digital. Aplikasi ini mencakup autentikasi pengguna, pengelolaan data pemilihan, penyajian informasi pasangan calon, pemungutan suara, penghitungan suara, pengumuman hasil, dan pembuatan laporan.

Proyek ini menerapkan konsep Pemrograman Berorientasi Objek (PBO), Java Swing sebagai antarmuka pengguna, serta JDBC untuk menghubungkan aplikasi dengan database MySQL.

> **Status proyek:** README ini mendokumentasikan rancangan dan kebutuhan sistem. Implementasi fitur belum diverifikasi dari kode sumber.

## Daftar Isi

- [Tujuan](#tujuan)
- [Fitur Utama](#fitur-utama)
- [Hak Akses Pengguna](#hak-akses-pengguna)
- [Alur Pemilihan](#alur-pemilihan)
- [Aturan Bisnis](#aturan-bisnis)
- [Teknologi](#teknologi)
- [Penerapan PBO](#penerapan-pbo)
- [Rancangan Database](#rancangan-database)
- [Persiapan Menjalankan Aplikasi](#persiapan-menjalankan-aplikasi)
- [Roadmap](#roadmap)

## Tujuan

- Mempermudah penyelenggaraan pemilihan ketua himpunan secara digital.
- Membantu anggota memperoleh informasi pasangan calon sebelum memilih.
- Mencegah pemberian suara lebih dari satu kali oleh pemilih yang sama.
- Mendukung penghitungan dan penyajian hasil pemilihan secara terstruktur.
- Menerapkan konsep PBO dalam pengembangan aplikasi desktop.

## Fitur Utama

| Fitur | Deskripsi |
| --- | --- |
| Autentikasi | Login anggota menggunakan NIM dan NRA serta validasi hak pilih. |
| Dashboard | Tampilan sesuai peran admin dan anggota. |
| Pengelolaan pemilihan | Pengaturan jadwal, status, dan pasangan calon oleh admin. |
| Profil pasangan calon | Informasi visi, misi, dan rekap kerja nyata atau kontribusi calon. |
| E-voting | Pemilihan satu pasangan calon dengan konfirmasi suara. |
| Countdown | Penghitung waktu periode pemilihan dan sesi memilih. |
| Penjadwalan otomatis | Pembukaan dan penutupan berdasarkan jadwal, dengan pengaturan manual oleh admin. |
| Validasi hak pilih | Pencegahan suara ganda dan pengecualian hak pilih tertentu. |
| Penghitungan suara | Rekapitulasi suara yang telah tersimpan. |
| Visualisasi hasil | Grafik hasil pemilihan setelah perilisan. |
| Laporan | Unduhan laporan hasil pemilihan. |

## Hak Akses Pengguna

Sistem hanya memiliki dua peran akun: **Admin** dan **Anggota**. Panitia menyelenggarakan pemilihan secara offline dan tidak memiliki akun atau dashboard khusus panitia. Satu panitia kunci memegang akun admin tunggal.

| Hak akses | Admin | Anggota |
| --- | :---: | :---: |
| Login | Ya | Ya |
| Melihat informasi calon | Ya | Ya |
| Melihat data penyelenggaraan | Ya | — |
| Mengelola jadwal dan status | Ya | — |
| Menentukan pasangan calon | Ya | — |
| Memberikan suara | — | Ya* |
| Merilis hasil | Ya | — |
| Melihat hasil setelah dirilis | Ya | Ya |

\* Bergantung pada kelayakan hak pilih dan status pemilihan.

- **Admin:** satu akun khusus yang dipegang oleh satu panitia kunci untuk mengelola penyelenggaraan pemilihan di aplikasi.
- **Anggota:** melihat informasi calon dan memberikan suara menggunakan akun anggota. Panitia yang memenuhi syarat hak pilih dapat memilih melalui akun anggota, bukan akun khusus panitia.

Cakupan pengelolaan data oleh admin masih perlu dikonfirmasi.

## Alur Pemilihan

```mermaid
flowchart TD
    A[Login anggota dengan NIM dan NRA] --> B{Akun dan hak pilih valid?}
    B -- Tidak --> C[Akses memilih ditolak]
    B -- Ya --> D{Pemilihan dibuka?}
    D -- Tidak --> E[Proses memilih tidak tersedia]
    D -- Ya --> F[Lihat profil pasangan calon]
    F --> G[Klik Mulai Memilih]
    G --> H[Countdown sesi memilih dimulai]
    H --> I[Pilih pasangan calon dan konfirmasi]
    I --> J{Konfirmasi berhasil sebelum batas waktu?}
    J -- Ya --> K[Simpan suara dan tandai hak pilih terpakai]
    J -- Tidak --> L[Suara tidak disimpan]
    L --> D
    K --> M[Selesai]
```

## Aturan Bisnis

1. Setiap pemilih hanya dapat memberikan satu suara yang sah.
2. Pemilih dapat membaca informasi calon sebelum memulai sesi memilih.
3. Countdown periode pemilihan berbeda dari countdown sesi memilih.
4. Suara yang tidak dikonfirmasi sebelum waktu habis tidak disimpan. Pemilih dapat mencoba kembali selama periode pemilihan masih dibuka.
5. Pemilihan dibuka dan ditutup otomatis berdasarkan jadwal; admin dapat mengatur status secara manual.
6. Panitia mengurus penyelenggaraan pemilihan secara offline. Satu panitia kunci memegang akun admin tunggal; panitia yang memenuhi syarat hak pilih menggunakan akun anggota untuk memilih.
7. NRA Pimdang 1 dimasukkan ke temporary blacklist sehingga tidak dapat memilih melalui mekanisme biasa.
8. Hasil tidak ditampilkan kepada anggota sebelum dirilis oleh admin. Pembaruan penghitungan direncanakan memiliki jeda sekitar 10 menit.
9. Quick count dan hasil final perlu dibedakan secara jelas apabila keduanya ditampilkan.

## Teknologi

| Teknologi | Kegunaan |
| --- | --- |
| Java | Bahasa pemrograman utama |
| Java Swing | Graphical User Interface (GUI) |
| MySQL | Penyimpanan data |
| JDBC | Koneksi aplikasi dengan database |
| Java Thread | Proses otomatis dan pembaruan dashboard |
| Swing Timer | Pengelolaan countdown sesi memilih |

## Penerapan PBO

| Modul | Konsep | Rencana penerapan |
| --- | --- | --- |
| Modul 1 | Encapsulation, Inheritance, Polymorphism | Perlindungan atribut pengguna dan pemilihan, pewarisan class pengguna, serta pengaturan hak pilih. |
| Modul 2 | Abstract Class dan Interface | Abstraksi pengguna serta interface penghitungan suara dan penjadwalan. |
| Modul 3 | Java Swing | Login, dashboard, profil calon, voting, konfirmasi, countdown, grafik, dan unduhan laporan. |
| Modul 4 | Thread, Timer, JDBC | Penjadwalan otomatis, countdown sesi memilih, pembaruan dashboard, dan koneksi MySQL. |

Hierarki class berikut merupakan usulan desain awal, bukan struktur kode yang telah diimplementasikan.

```mermaid
classDiagram
    class Pengguna {
        <<abstract>>
    }
    Pengguna <|-- Admin
    Pengguna <|-- Anggota
    class Kandidat
```

## Rancangan Database

Rancangan awal mencakup kelompok data berikut:

| Kelompok data | Informasi yang diperlukan |
| --- | --- |
| Pengguna / Anggota | NIM, NRA, nama, data autentikasi, kelayakan hak pilih |
| Akun dan peran | Identitas akun admin tunggal dan peran anggota serta hak akses |
| Pasangan calon | Identitas, visi, misi, rekap kerja nyata |
| Pemilihan | Jadwal mulai dan selesai, status, konfigurasi |
| Suara | Pilihan yang tersimpan dan informasi penggunaan hak pilih |

Skema tabel dan relasinya belum final. Pemisahan identitas pemilih dari data pilihan perlu dipertimbangkan untuk menjaga kerahasiaan suara sekaligus mencegah pemilihan ganda.

## Persiapan Menjalankan Aplikasi

### Prasyarat

- Java Development Kit (JDK).
- MySQL Server.
- MySQL Connector/J (driver JDBC).
- IDE Java atau lingkungan pengembangan Java yang sesuai.

### Langkah umum

1. Clone repositori melalui menu **Code** di GitHub.
2. Buka proyek menggunakan IDE Java.
3. Siapkan database MySQL berdasarkan skema yang akan disediakan proyek.
4. Tambahkan MySQL Connector/J dan sesuaikan konfigurasi koneksi database.
5. Jalankan class utama aplikasi setelah tersedia.

> Versi JDK, build tool, struktur direktori, nama database, file SQL, dan entry point belum ditentukan dalam requirement. Langkah instalasi spesifik akan dilengkapi setelah implementasi tersedia. Jangan memasukkan kredensial database atau data pemilih asli ke repositori publik.

## Roadmap

### Rencana pengembangan

- [ ] Finalisasi requirement dan rancangan database.
- [ ] Implementasi class pengguna dan autentikasi.
- [ ] Implementasi dashboard dan pengelolaan pemilihan.
- [ ] Implementasi profil pasangan calon dan e-voting.
- [ ] Implementasi penjadwalan, countdown, dan validasi suara.
- [ ] Implementasi penghitungan, grafik, dan unduhan laporan.
- [ ] Pengujian fungsional dan hak akses pengguna.
- [ ] Dokumentasi instalasi dan penggunaan aplikasi.

Checklist merupakan rencana pengembangan, bukan laporan progres aktual.

### Keputusan yang masih diperlukan

- Durasi countdown sesi memilih: 3 atau 5 menit.
- Mekanisme pembaruan hasil dengan jeda sekitar 10 menit.
- Cakupan pengelolaan data oleh admin.
- Masa berlaku dan pengaturan temporary blacklist Pimdang 1.
- Format dan isi laporan (PDF, Excel, atau keduanya).
- Format penyimpanan rekap kerja nyata calon.
- Aturan perubahan jadwal setelah pemilihan dibuka.
- Status hasil yang dirilis: quick count, hasil final, atau keduanya.

---

**SuaraKita** — Proyek aplikasi desktop dengan penerapan Pemrograman Berorientasi Objek.
