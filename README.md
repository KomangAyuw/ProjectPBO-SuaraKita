# SuaraKita — Sistem Informasi Pemilihan Ketua Himpunan

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![Java Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/Database-JDBC-orange)
![Status](https://img.shields.io/badge/Status-Perancangan-yellow)

## Deskripsi Proyek

SuaraKita merupakan aplikasi desktop berbasis Java yang dirancang untuk mendukung pelaksanaan pemilihan ketua himpunan secara digital. Aplikasi ini mencakup autentikasi pengguna, pengelolaan data pemilihan, penyajian informasi pasangan calon, pemungutan suara, penghitungan suara, pengumuman hasil, dan pembuatan laporan.

Sistem menggunakan mekanisme kode akses yang diterbitkan oleh admin di TPS. Anggota terlebih dahulu melaporkan NRA kepada admin untuk diverifikasi. Setelah dinyatakan memenuhi syarat, admin akan meng-generate kode akses melalui dashboard berdasarkan NRA anggota tersebut. Kode kemudian diberikan kepada anggota untuk login dan melakukan pemilihan.

Setiap kode akses hanya dapat digunakan satu kali untuk login dan tidak memiliki batas waktu kedaluwarsa. Jika anggota sudah login tetapi keluar sebelum menyelesaikan voting, admin dapat menerbitkan kode baru setelah memastikan bahwa anggota belum menggunakan hak pilihnya.

Proyek ini menerapkan konsep Pemrograman Berorientasi Objek (PBO), Java Swing sebagai antarmuka pengguna, serta JDBC untuk menghubungkan aplikasi dengan database MySQL.

> **Status proyek:** README ini mendokumentasikan rancangan dan kebutuhan sistem. Implementasi fitur belum diverifikasi dari kode sumber.

## Daftar Isi

- [Tujuan](#tujuan)
- [Fitur Utama](#fitur-utama)
- [Hak Akses Pengguna](#hak-akses-pengguna)
- [Alur Pemilihan](#alur-pemilihan)
- [Mekanisme Kode Akses](#mekanisme-kode-akses)
- [Aturan Bisnis](#aturan-bisnis)
- [Teknologi](#teknologi)
- [Penerapan PBO](#penerapan-pbo)
- [Rancangan Database](#rancangan-database)
- [Persiapan Menjalankan Aplikasi](#persiapan-menjalankan-aplikasi)
- [Roadmap](#roadmap)

## Tujuan

- Mempermudah penyelenggaraan pemilihan ketua himpunan secara digital.
- Membantu anggota memperoleh informasi pasangan calon sebelum memilih.
- Memastikan hanya anggota yang memenuhi syarat yang dapat menggunakan hak pilih.
- Mencegah pemberian suara lebih dari satu kali oleh pemilih yang sama.
- Mendukung penghitungan dan penyajian hasil pemilihan secara terstruktur.
- Menerapkan konsep PBO dalam pengembangan aplikasi desktop.

## Fitur Utama

| Fitur | Deskripsi |
| --- | --- |
| Autentikasi Anggota | Login menggunakan NRA dan kode akses yang diterbitkan oleh admin. |
| Dashboard Admin | Pengelolaan data anggota, jadwal pemilihan, pasangan calon, dan penerbitan kode akses. |
| Dashboard Anggota | Tampilan informasi pemilihan dan akses menuju proses voting. |
| Verifikasi Anggota | Pemeriksaan NRA dan kelayakan hak pilih sebelum kode diterbitkan. |
| Generate Kode Akses | Admin menerbitkan kode unik yang terhubung dengan NRA anggota. |
| Profil Pasangan Calon | Informasi visi, misi, dan rekap kerja nyata atau kontribusi calon. |
| E-voting | Pemilihan satu pasangan calon dengan konfirmasi suara. |
| Countdown | Penghitung waktu periode pemilihan dan sesi memilih. |
| Penjadwalan Otomatis | Pembukaan dan penutupan berdasarkan jadwal, dengan pengaturan manual oleh admin. |
| Penerbitan Ulang Kode | Admin dapat menerbitkan kode baru jika kode sebelumnya sudah digunakan untuk login, tetapi anggota belum menyelesaikan voting. |
| Validasi Hak Pilih | Pencegahan suara ganda dan pengecualian hak pilih tertentu. |
| Penghitungan Suara | Rekapitulasi suara yang telah tersimpan. |
| Visualisasi Hasil | Grafik hasil pemilihan setelah dirilis oleh admin. |

## Hak Akses Pengguna

Sistem hanya memiliki dua peran akun: **Admin** dan **Anggota**. Panitia menyelenggarakan pemilihan secara offline dan tidak memiliki akun atau dashboard khusus panitia. Satu panitia kunci memegang akun admin tunggal.

| Hak Akses | Admin | Anggota |
| --- | :---: | :---: |
| Login | Ya | Ya |
| Melihat informasi calon | Ya | Ya |
| Melihat data penyelenggaraan | Ya | — |
| Memverifikasi NRA | Ya | — |
| Generate kode akses | Ya | — |
| Mengelola jadwal dan status | Ya | — |
| Mengelola pasangan calon | Ya | — |
| Memberikan suara | — | Ya* |
| Menerbitkan ulang kode | Ya | — |
| Merilis hasil | Ya | — |
| Melihat hasil setelah dirilis | Ya | Ya |

\* Bergantung pada kelayakan hak pilih dan status pemilihan.

- **Admin:** satu akun khusus yang dipegang oleh satu panitia kunci. Admin bertugas mengelola penyelenggaraan pemilihan, memverifikasi anggota berdasarkan NRA, menerbitkan kode akses, serta mengelola informasi pemilihan.
- **Anggota:** melakukan pelaporan NRA kepada admin di TPS, menerima kode akses, login menggunakan NRA dan kode, kemudian memberikan suara sesuai ketentuan pemilihan.

Panitia yang memenuhi syarat hak pilih tetap menggunakan akun anggota untuk memilih, bukan akun admin.

## Alur Pemilihan

Berikut alur utama proses pemilihan pada SuaraKita:

```mermaid
flowchart TD
    A[Anggota datang ke TPS] --> B[Melapor kepada Admin dengan NRA]
    B --> C{NRA dan hak pilih valid?}
    C -- Tidak --> D[Akses pemilihan ditolak]
    C -- Ya --> E{Sudah ada kode ACTIVE?}
    E -- Ya --> F[Gunakan kode ACTIVE yang tersedia]
    E -- Tidak --> G[Admin generate kode berdasarkan NRA]
    G --> H[Admin memberikan kode kepada anggota]
    F --> I[Anggota login menggunakan NRA dan kode]
    H --> I
    I --> J{NRA dan kode valid?}
    J -- Tidak --> K[Login ditolak]
    J -- Ya --> L[Kode berubah menjadi USED]
    L --> M[Lihat profil pasangan calon]
    M --> N[Mulai sesi memilih]
    N --> O[Countdown sesi memilih]
    O --> P[Pilih pasangan calon dan konfirmasi]
    P --> Q{Konfirmasi berhasil?}
    Q -- Tidak --> R[Suara tidak disimpan]
    R --> S[Anggota melapor kembali kepada Admin]
    S --> T{Hak pilih sudah digunakan?}
    T -- Tidak --> U[Admin menerbitkan kode baru]
    U --> I
    T -- Ya --> V[Selesai]
    Q -- Ya --> W[Simpan suara]
    W --> X[Tandai hak pilih sudah digunakan]
    X --> V
```

## Mekanisme Kode Akses

SuaraKita menggunakan sistem kode akses sekali pakai (*one-time access code*) yang diterbitkan oleh admin melalui dashboard. Setiap kode dibuat berdasarkan NRA anggota yang telah diverifikasi.

### Mekanisme penerbitan kode

1. Anggota datang ke TPS dan melaporkan NRA kepada admin.
2. Admin mencari data anggota berdasarkan NRA.
3. Sistem memeriksa apakah NRA terdaftar dan anggota memenuhi syarat hak pilih.
4. Sistem memeriksa apakah anggota sudah menggunakan hak pilihnya.
5. Jika memenuhi syarat dan belum memiliki kode aktif, admin menekan tombol Generate Kode.
6. Sistem menghasilkan kode akses unik yang terhubung dengan NRA anggota.
7. Admin memberikan kode tersebut kepada anggota.
8. Anggota memasukkan NRA dan kode akses untuk login.

### Ketentuan kode akses

- Setiap kode akses dibuat berdasarkan NRA anggota yang telah diverifikasi.
- Satu NRA hanya boleh memiliki satu kode berstatus ACTIVE pada satu waktu.
- Kode akses tidak memiliki batas waktu kedaluwarsa.
- Setiap kode hanya dapat digunakan satu kali untuk login.
- Setelah berhasil digunakan untuk login, status kode berubah menjadi USED.
- Kode yang berstatus USED tidak dapat digunakan kembali.
- Jika anggota keluar sebelum menyelesaikan voting, admin dapat menerbitkan kode baru setelah sistem memastikan bahwa suara belum tersimpan.
- Kode sebelumnya tetap tercatat sebagai USED meskipun anggota belum menyelesaikan voting.
- Anggota yang sudah berhasil memberikan suara tidak dapat memperoleh kode akses baru untuk melakukan pemilihan kembali.
- Sistem menyimpan riwayat penerbitan kode agar setiap proses generate dan penggunaan kode dapat ditelusuri.

## Aturan Bisnis

1. Setiap anggota yang memenuhi syarat hanya dapat memberikan satu suara yang sah.
2. Anggota harus melapor kepada admin di TPS dengan menyebutkan NRA sebelum memperoleh kode akses.
3. Admin wajib memverifikasi NRA dan kelayakan hak pilih sebelum menerbitkan kode.
4. Login anggota menggunakan kombinasi NRA dan kode akses.
5. Kode akses tidak memiliki batas waktu kedaluwarsa dan hanya dapat digunakan satu kali untuk login.
6. Satu NRA hanya boleh memiliki satu kode berstatus ACTIVE pada satu waktu.
7. Kode yang sudah digunakan tidak dapat digunakan kembali.
8. Anggota dapat membaca informasi pasangan calon sebelum memulai sesi memilih.
9. Countdown periode pemilihan berbeda dari countdown sesi memilih.
10. Suara yang tidak dikonfirmasi sebelum waktu sesi habis tidak disimpan. Anggota dapat melapor kembali kepada admin untuk mendapatkan kode baru selama hak pilih belum digunakan dan periode pemilihan masih dibuka.
11. Jika anggota keluar sebelum menyelesaikan voting, admin dapat menerbitkan kode baru setelah sistem memverifikasi bahwa suara belum tersimpan.
12. Setelah suara berhasil disimpan, hak pilih anggota ditandai sudah digunakan dan tidak dapat diulang.
13. Pemilihan dibuka dan ditutup otomatis berdasarkan jadwal. Admin juga dapat mengatur status secara manual. Jika admin menutup pemilihan sebelum ada suara, status kembali ke persiapan; pemilihan yang sudah tertutup tanpa suara juga dapat dikembalikan ke persiapan. Jika suara sudah masuk, pemilihan ditutup final.
14. Panitia mengurus penyelenggaraan pemilihan secara offline. Satu panitia kunci memegang akun admin tunggal.
15. NRA Pimdang 1 dimasukkan ke temporary blacklist sehingga tidak dapat memilih melalui mekanisme biasa.
16. Hasil tidak ditampilkan kepada anggota sebelum dirilis oleh admin.
17. Pembaruan penghitungan direncanakan memiliki jeda sekitar 10 menit.
18. Quick count dan hasil final perlu dibedakan secara jelas apabila keduanya ditampilkan.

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

| Modul | Konsep | Rencana Penerapan |
| --- | --- | --- |
| Modul 1 | Encapsulation, Inheritance, Polymorphism | Perlindungan atribut pengguna dan pemilihan, pewarisan class pengguna, serta pengaturan hak akses. |
| Modul 2 | Abstract Class dan Interface | Abstraksi pengguna serta interface penghitungan suara dan penjadwalan. |
| Modul 3 | Java Swing | Login, dashboard, verifikasi NRA, generate kode, profil calon, voting, konfirmasi, countdown, dan grafik. |
| Modul 4 | Thread, Timer, JDBC | Penjadwalan otomatis, countdown sesi memilih, pengelolaan kode akses, pembaruan dashboard, dan koneksi MySQL. |

Hierarki class berikut merupakan usulan desain awal, bukan struktur kode yang telah diimplementasikan.

```mermaid
classDiagram
    class Pengguna {
        <<abstract>>
    }
    Pengguna <|-- Admin
    Pengguna <|-- Anggota
    class Kandidat
    class KodeAkses
    class Pemilihan
    class Suara
```

## Rancangan Database

Rancangan awal mencakup kelompok data berikut:

| Kelompok Data | Informasi yang Diperlukan |
| --- | --- |
| Pengguna / Anggota | NRA, nama, data anggota, kelayakan hak pilih, dan status penggunaan hak pilih. |
| Akun dan Peran | Identitas akun admin tunggal serta peran dan hak akses anggota. |
| Kode Akses | Identitas kode, NRA pemilik kode, kode yang diterbitkan, waktu pembuatan, dan status penggunaan. |
| Pasangan Calon | Identitas, visi, misi, dan rekap kerja nyata. |
| Pemilihan | Jadwal mulai dan selesai, status, serta konfigurasi. |
| Suara | Pilihan yang tersimpan dan informasi penggunaan hak pilih. |

### Catatan Rancangan Database

- Setiap kode akses harus memiliki identitas unik dan terhubung dengan NRA anggota yang berhak menerimanya.
- Sistem perlu menyimpan status kode, yaitu ACTIVE dan USED.
- Status hak pilih anggota harus dipisahkan dari status kode akses, yaitu BELUM_MEMILIH dan SUDAH_MEMILIH.
- Satu NRA hanya boleh memiliki satu kode ACTIVE pada satu waktu.
- Jika kode sudah digunakan untuk login tetapi anggota belum memilih, admin dapat menerbitkan kode baru setelah melakukan verifikasi.
- Riwayat kode lama tetap disimpan untuk keperluan pelacakan.
- Database harus mencegah satu anggota menghasilkan lebih dari satu suara yang sah.
- Identitas pemilih dan pilihan kandidat perlu dipisahkan untuk menjaga kerahasiaan suara.

Skema tabel dan relasinya belum final.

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

### Rencana Pengembangan

- [ ] Finalisasi requirement dan rancangan database.
- [ ] Implementasi class pengguna dan autentikasi.
- [ ] Implementasi verifikasi NRA dan generate kode akses.
- [ ] Implementasi validasi kode akses dan penerbitan ulang kode.
- [ ] Implementasi dashboard dan pengelolaan pemilihan.
- [ ] Implementasi profil pasangan calon dan e-voting.
- [ ] Implementasi penjadwalan, countdown, dan validasi suara.
- [ ] Implementasi penghitungan suara dan grafik hasil.
- [ ] Pengujian fungsional dan hak akses pengguna.
- [ ] Dokumentasi instalasi dan penggunaan aplikasi.

Checklist merupakan rencana pengembangan, bukan laporan progres aktual.

### Keputusan yang Masih Diperlukan

- Durasi countdown sesi memilih: 3 atau 5 menit.
- Mekanisme pembaruan hasil dengan jeda sekitar 10 menit.
- Cakupan pengelolaan data oleh admin.
- Masa berlaku dan pengaturan temporary blacklist Pimdang 1.
- Aturan perubahan jadwal setelah pemilihan dibuka.
- Status hasil yang dirilis: quick count, hasil final, atau keduanya.
- Mekanisme pemulihan sesi apabila anggota keluar sebelum menyelesaikan voting.

---

**SuaraKita** — Proyek aplikasi desktop dengan penerapan Pemrograman Berorientasi Objek.