# Proyek 2 ASD: Sistem Rekomendasi Mata Kuliah

Program Java yang merekomendasikan mata kuliah yang bisa diambil mahasiswa pada semester berikutnya, berdasarkan mata kuliah yang sudah lulus, penawaran Ganjil/Genap, dan prasyarat (langsung maupun tidak langsung).

Seluruh data disimpan dengan **Single Linked List buatan sendiri**. Program tidak memakai `ArrayList`, `LinkedList` bawaan Java, `TreeMap`, `TreeSet`, maupun library graph.

## Struktur Folder

```
project_2-asd/
├── src/
│   ├── Node.java               # node Single Linked List (data + pointer)
│   ├── SinglyLinkedList.java   # addLast, get, contains, size, isEmpty
│   ├── MataKuliah.java         # kode, nama, SKS, semester, penawaran
│   ├── Prasyarat.java          # relasi kode prasyarat -> kode mata kuliah
│   ├── DataMahasiswa.java      # semester berikutnya + daftar MK lulus
│   ├── HasilPemeriksaan.java   # MK + daftar prasyarat yang belum lulus
│   ├── FileLoader.java         # membaca matakuliah.csv, prasyarat.csv, mhs_xx.txt
│   ├── RekomendasiKRS.java     # penyaringan, cek prasyarat rekursif, cetak hasil
│   └── Main.java               # entry point
├── matakuliah.csv
├── prasyarat.csv
├── mhs_01.txt, mhs_02.txt, mhs_03.txt
└── docs/
    ├── Laporan_Project2_Revisi.pdf
    └── contoh-output.txt
```

## Format Input

| File | Format |
|------|--------|
| `matakuliah.csv` | `Kode;Nama;sks;semester;ganjil/genap` (baris pertama header). Penawaran: `Ganjil`, `Genap`, atau `Keduanya`. |
| `prasyarat.csv` | `prasyarat;matakuliah` (baris pertama header). Kolom 1 adalah MK prasyarat, kolom 2 MK yang membutuhkannya. |
| `mhs_xx.txt` | `semester_berikutnya=ganjil` atau `genap`, lalu `lulus=KODE1,KODE2,...` |

## Cara Menjalankan

Jalankan dari folder root repo (tempat file `.csv` dan `.txt` berada):

```bash
javac -d bin src/*.java
java -cp bin Main matakuliah.csv prasyarat.csv mhs_01.txt
java -cp bin Main matakuliah.csv prasyarat.csv mhs_02.txt
java -cp bin Main matakuliah.csv prasyarat.csv mhs_03.txt
```

Tanpa argumen, program memakai `matakuliah.csv`, `prasyarat.csv`, dan `mhs_03.txt`.

## Hasil Pengujian

| Berkas | Semester berikutnya | Bisa diambil | Belum bisa diambil |
|--------|---------------------|--------------|--------------------|
| `mhs_01.txt` | Genap | 10 MK | 4 MK (PAW, DAA, KI, KALJ) |
| `mhs_02.txt` | Ganjil | 3 MK | 6 MK (JK, IMK, JN, KG, JST, SI) |
| `mhs_03.txt` | Ganjil | 7 MK | Tidak ada |

Output lengkap ada di [`docs/contoh-output.txt`](docs/contoh-output.txt).

## Batasan dan Asumsi

- Jenis semester berikutnya dibaca langsung dari `mhs_xx.txt`; program tidak menghitung nomor semester.
- MK **CAP**, **PKL**, dan **SKR** dikecualikan dari kedua daftar hasil.
- MK yang sudah lulus tidak direkomendasikan lagi.
- MK dengan penawaran `Keduanya` dianggap tersedia di semester Ganjil dan Genap.
- MK tanpa relasi di `prasyarat.csv` dianggap tidak punya prasyarat.
- Urutan tampilan mengikuti urutan di `matakuliah.csv`.

Penjelasan lengkap ada di [`docs/Laporan_Project2_Revisi.pdf`](docs/Laporan_Project2_Revisi.pdf).
