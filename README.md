# Space Strike : Alien Atttack — Game Arcade Luar Angkasa Berbasis Java Swing & MySQL

**Proyek Mandiri Pemrograman Berorientasi Objek II (PLMKB301 / PLMKK308)**  
**Nama:** Muhammad Akmal Aufariandi  
**NIM:** 2505181065  
**Program Studi:** D-4 Teknologi Rekayasa Perangkat Lunak — Politeknik Negeri Medan  
**Dosen Pengampu:** Indri Sulistianingsih, S.Kom., M.Kom.

---

## 1. Deskripsi
**Space Strike : Alien Atttack** adalah aplikasi game *2D arcade space shooter* berbasis desktop Java 17 (Swing dan Java 2D) yang terintegrasi dengan basis data MySQL untuk mencatat profil pilot serta papan peringkat skor tertinggi.

Dalam pengembangan aplikasi game interaktif menggunakan Java Swing, pencampuran logika simulasi permainan, rendering grafis, pemrosesan audio, serta akses basis data ke dalam satu kelas antarmuka dapat membuat kode sulit dirawat dan menyebabkan antarmuka membeku (*freeze*). **Space Strike : Alien Atttack** mengatasi permasalahan tersebut dengan memisahkan logika simulasi ke dalam model domain berorientasi objek (`ShooterGameModel` dan hierarki entitas), menjalankan *game loop* serta penyimpanan data di *thread* latar belakang, dan menyediakan penyimpanan progres sesi ke berkas CSV sekaligus pencatatan skor akhir ke basis data MySQL secara otomatis.

---

## 2. Fitur
* **Menu Utama & Pengaturan (`TitleMenuPanel` & `ShooterMainFrame`):** Layar awal bertema luar angkasa dengan tombol **PLAY GAME** dan **OPTIONS**, pengaturan *callsign* pilot (dengan validasi minimal 2 karakter), pemilihan tingkat kesulitan (**`EASY`**, **`MEDIUM`**, **`HARD`**, **`NIGHTMARE`**), serta *toggle* terpisah untuk lagu latar (BGM) dan efek suara (SFX).
* **Entitas & Serangan Polimorfik (`GameEntity`, `EnemyEntity`, `PowerUpEntity`):** Mengimplementasikan *interface* `Collidable` dan *abstract class* `GameEntity` untuk berbagai jenis musuh, bos, proyektil, serta *power-up* tanpa rantai `instanceof`:
  * **Musuh Reguler & Bos (`EnemyEntity`):** Terdiri atas `AlienScoutDrone` (gerak osilasi), `AlienPhantomStriker` (tembakan mengarah ke pemain), `AlienGunship` (tembakan ganda), serta bos per gelombang `NebulaBoss` (pola kipas) dan `VoidLeviathanBoss` (pola spiral + tembakan terarah).
  * **Item Power-Up (`PowerUpEntity`):** Terdiri atas `TripleShotPowerUp` (senjata tiga arah), `ShieldPowerUp` (perisai energi), dan `RepairPowerUp` (pemulihan HP pesawat).
* **Pembuatan Musuh & Power-Up Terpusat (`EnemyFactory` & `PowerUpFactory`):** Menerapkan *Factory Pattern* untuk menghasilkan variasi musuh reguler, bos per gelombang, serta item *power-up* secara dinamis sesuai gelombang dan tingkat kesulitan.
* **Gameplay, Combo, Gelombang & Nova Bomb (`ShooterGameModel`):** Mendukung kontrol gerak (`WASD` / tombol panah), tembakan (`Spasi` / klik kiri mouse), serangan area *Nova Bomb* (`B` / klik kanan mouse) untuk menghapus seluruh proyektil alien, pengali skor berbasis *combo* dan tingkat kesulitan, serta transisi gelombang setelah bos dikalahkan.
* **Visual Partikel, Sprite & Audio Prosedural (`ShooterArenaPanel`, `CharacterSpriteRenderer`, `SoundEffects`):** Menampilkan *starfield* bergerak, *HUD* status (HP bar, sisa *Nova Bomb*, skor, gelombang, *combo*, *callsign*, dan *difficulty*), percikan ledakan partikel, serta efek suara dan BGM yang disintesis melalui `javax.sound.sampled` tanpa file audio eksternal.
* **Simpan/Muat CSV & Papan Skor MySQL (`ShooterController`, `PilotDAO`, `ScoreDAO`):** Mendukung ekspor/impor progres sesi ke berkas `save_spacestrike.csv` serta penyimpanan profil pilot dan peringkat skor tertinggi ke basis data MySQL (`db_spacestrike`) menggunakan `PreparedStatement` secara asinkron.

---

## 3. Cara Menjalankan

### Prasyarat
* **Java Development Kit (JDK) 17** atau lebih baru.
* **MySQL / MariaDB** (misalnya melalui XAMPP).
* **MySQL Connector/J** (`mysql-connector-j-*.jar`).
* **JUnit 4** (`junit-4.x.jar` dan `hamcrest-core-*.jar`) pada *Test Libraries*.

### Langkah Instalasi & Eksekusi
1. **Siapkan Basis Data:**
   * Jalankan layanan **Apache** dan **MySQL** pada XAMPP Control Panel.
   * Buka `http://localhost/phpmyadmin`, lalu jalankan skrip SQL untuk membuat basis data `db_spacestrike`, tabel `pilots` dan `high_scores`, beserta data contoh.
   * Konfigurasi koneksi default berada di kelas `DatabaseConfig` (`localhost:3306`, database `db_spacestrike`, user `root`, password kosong).
2. **Menjalankan dari Berkas Rilis (`.jar`):**
   * Bangun proyek melalui NetBeans (**Clean and Build**) atau ekstrak paket rilis yang berisi berkas `SpaceStrikeAlienAtttack.jar` beserta folder `lib/`.
   * Jalankan perintah berikut melalui terminal / Command Prompt:
     ```bash
     java -jar SpaceStrikeAlienAtttack.jar
     ```
3. **Menjalankan dari Kode Sumber (Apache NetBeans):**
   * Buka proyek `SpaceStrikeAlienAtttack` di Apache NetBeans.
   * Pastikan `mysql-connector-j-*.jar` terpasang pada **Properties > Libraries** dan `JUnit 4` terpasang pada **Test Libraries**.
   * Jalankan kelas utama `ShooterMainFrame.java` (`Shift + F6`), atau jalankan unit test `ShooterGameModelTest.java` (`Ctrl + F6`).

---

## 4. Struktur Paket
Aplikasi menerapkan arsitektur **Model–View–Controller (MVC)** dengan pola DAO dan *custom exception* sebagai berikut:

```text
src/
├── controller/         # Game loop (Runnable), kontrol input & ekspor/impor CSV
│   └── ShooterController.java
├── dao/                # Akses basis data MySQL via JDBC PreparedStatement
│   ├── DatabaseConfig.java
│   ├── PilotDAO.java
│   └── ScoreDAO.java
├── exception/          # Hirarki kelas eksepsi khusus aplikasi
│   ├── ShooterException.java
│   ├── InvalidPilotNameException.java
│   ├── ShooterDatabaseException.java
│   └── SaveStateCorruptedException.java
├── model/              # Entitas game, interface, abstract class, polimorfisme & factory
│   ├── Collidable.java
│   ├── GameEntity.java
│   ├── EnemyEntity.java
│   ├── AlienScoutDrone.java
│   ├── AlienGunship.java
│   ├── AlienPhantomStriker.java
│   ├── NebulaBoss.java
│   ├── VoidLeviathanBoss.java
│   ├── PlayerProjectile.java
│   ├── EnemyProjectile.java
│   ├── PowerUpEntity.java
│   ├── TripleShotPowerUp.java
│   ├── ShieldPowerUp.java
│   ├── RepairPowerUp.java
│   ├── EnemyFactory.java
│   ├── PowerUpFactory.java
│   ├── PilotProfile.java
│   ├── ScoreEntry.java
│   └── ShooterGameModel.java
└── view/               # Antarmuka pengguna Java Swing (Event-Driven GUI) & audio
    ├── ShooterMainFrame.java
    ├── TitleMenuPanel.java
    ├── ShooterArenaPanel.java
    ├── CharacterSpriteRenderer.java
    └── SoundEffects.java

test/
└── model/              # Pengujian unit JUnit 4 (batas arena, nova bomb, tabrakan, shield & game over)
    └── ShooterGameModelTest.java
```


## 5. Atribusi AI
Pengembangan proyek Space Strike : Alien Atttack memanfaatkan bantuan AI (Gemini) sebagai alat bantu diskusi desain arsitektur (MVC, DAO, dan factory), penyusunan dokumentasi README.md dan skrip SQL, serta debugging kode dan konfigurasi pengujian.
Seluruh kode sumber, integrasi basis data, pengujian, dan verifikasi fungsionalitas telah diperiksa dan disesuaikan oleh pengembang (Muhammad Akmal Aufariandi — 2505181065).





![Class Diagram Space Strike : Alien Atttack](class-diagram.png)