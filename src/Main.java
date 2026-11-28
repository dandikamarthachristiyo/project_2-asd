import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        String fileMatakuliah = "matakuliah.csv";
        String filePrasyarat = "prasyarat.csv";
        String fileMahasiswa = "mhs_03.txt";

        if (args.length >= 3) {
            fileMatakuliah = args[0];
            filePrasyarat = args[1];
            fileMahasiswa = args[2];
        }

        try {
            SinglyLinkedList daftarMatakuliah = bacaMatakuliah(fileMatakuliah);
            SinglyLinkedList daftarPrasyarat = bacaPrasyarat(filePrasyarat);
            DataMahasiswa mahasiswa = bacaMahasiswa(fileMahasiswa);

            tampilkanRekomendasi(daftarMatakuliah, daftarPrasyarat, mahasiswa);
        } catch (FileNotFoundException e) {
            System.out.println("File tidak ditemukan: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Format angka pada file matakuliah.csv tidak valid.");
        } catch (IllegalArgumentException e) {
            System.out.println("Data tidak valid: " + e.getMessage());
        }
    }

    private static SinglyLinkedList bacaMatakuliah(String namaFile) throws FileNotFoundException {
        SinglyLinkedList daftar = new SinglyLinkedList();
        Scanner input = new Scanner(new File(namaFile));

        if (input.hasNextLine()) {
            input.nextLine(); 
        }

        while (input.hasNextLine()) {
            String baris = input.nextLine().trim();
            if (baris.isEmpty()) {
                continue;
            }

            String[] bagian = baris.split(";", -1);
            if (bagian.length < 5) {
                continue;
            }

            String kode = bagian[0].trim().toUpperCase();
            String nama = bagian[1].trim();
            int sks = Integer.parseInt(bagian[2].trim());
            int semester = Integer.parseInt(bagian[3].trim());
            String ganjilGenap = bagian[4].trim();

            daftar.addLast(new MataKuliah(kode, nama, sks, semester, ganjilGenap));
        }

        input.close();
        return daftar;
    }

    private static SinglyLinkedList bacaPrasyarat(String namaFile) throws FileNotFoundException {
        SinglyLinkedList daftar = new SinglyLinkedList();
        Scanner input = new Scanner(new File(namaFile));

        if (input.hasNextLine()) {
            input.nextLine();
        }

        while (input.hasNextLine()) {
            String baris = input.nextLine().trim();
            if (baris.isEmpty()) {
                continue;
            }

            String[] bagian = baris.split(";", -1);
            if (bagian.length < 2) {
                continue;
            }

            String kodePrasyarat = bagian[0].trim().toUpperCase();
            String kodeMatakuliah = bagian[1].trim().toUpperCase();
            daftar.addLast(new Prasyarat(kodePrasyarat, kodeMatakuliah));
        }

        input.close();
        return daftar;
    }

    private static DataMahasiswa bacaMahasiswa(String namaFile) throws FileNotFoundException {
        DataMahasiswa mahasiswa = new DataMahasiswa();
        Scanner input = new Scanner(new File(namaFile));

        while (input.hasNextLine()) {
            String baris = input.nextLine().trim();
            if (baris.isEmpty() || !baris.contains("=")) {
                continue;
            }

            String[] bagian = baris.split("=", 2);
            String kunci = bagian[0].trim();
            String nilai = bagian[1].trim();

            if (kunci.equalsIgnoreCase("semester_berikutnya")) {
                mahasiswa.semesterBerikutnya = nilai;
            } else if (kunci.equalsIgnoreCase("lulus")) {
                String[] daftarLulus = nilai.split(",");
                for (int i = 0; i < daftarLulus.length; i++) {
                    String kode = daftarLulus[i].trim().toUpperCase();
                    if (!kode.isEmpty() && !mahasiswa.matakuliahLulus.contains(kode)) {
                        mahasiswa.matakuliahLulus.addLast(kode);
                    }
                }
            }
        }

        input.close();

        if (mahasiswa.semesterBerikutnya == null || mahasiswa.semesterBerikutnya.isEmpty()) {
            throw new IllegalArgumentException("semester_berikutnya belum diisi pada " + namaFile);
        }

        if (!mahasiswa.semesterBerikutnya.equalsIgnoreCase("Ganjil") &&
            !mahasiswa.semesterBerikutnya.equalsIgnoreCase("Genap")) {
            throw new IllegalArgumentException("semester_berikutnya harus 'Ganjil' atau 'Genap' pada " + namaFile);
        }

        return mahasiswa;
    }

    private static void tampilkanRekomendasi(SinglyLinkedList daftarMatakuliah,
                                              SinglyLinkedList daftarPrasyarat,
                                              DataMahasiswa mahasiswa) {
        SinglyLinkedList bisaDiambil = new SinglyLinkedList();
        SinglyLinkedList belumBisaDiambil = new SinglyLinkedList();

        for (int i = 0; i < daftarMatakuliah.size(); i++) {
            MataKuliah mk = (MataKuliah) daftarMatakuliah.get(i);

            if (mk.kode.equalsIgnoreCase("CAP") ||
                mk.kode.equalsIgnoreCase("PKL") ||
                mk.kode.equalsIgnoreCase("SKR")) {
                continue;
            }
            
            if (mahasiswa.matakuliahLulus.contains(mk.kode)) {
                continue;
            }

            if (!ditawarkanPadaSemester(mk.ganjilGenap, mahasiswa.semesterBerikutnya)) {
                continue;
            }

            SinglyLinkedList belumLulus = cariPrasyaratBelumLulus(
                mk.kode, daftarPrasyarat, mahasiswa.matakuliahLulus
            );

            if (belumLulus.isEmpty()) {
                bisaDiambil.addLast(mk);
            } else {
                belumBisaDiambil.addLast(new HasilPemeriksaan(mk, belumLulus));
            }
        }

        System.out.println("Semester berikutnya: " + mahasiswa.semesterBerikutnya);
        System.out.println();

        System.out.println("Daftar MK yang bisa diambil:");
        if (bisaDiambil.isEmpty()) {
            System.out.println("Tidak ada mata kuliah yang memenuhi syarat.");
        } else {
            int lebarKode = 1;
            int lebarNama = 1;
            for (int i = 0; i < bisaDiambil.size(); i++) {
                MataKuliah mk = (MataKuliah) bisaDiambil.get(i);
                if (mk.kode.length() > lebarKode) {
                    lebarKode = mk.kode.length();
                }
                if (mk.nama.length() > lebarNama) {
                    lebarNama = mk.nama.length();
                }
            }

            String formatBaris = "%2d. %-" + lebarKode + "s %-" + lebarNama + "s %d SKS%n";
            for (int i = 0; i < bisaDiambil.size(); i++) {
                MataKuliah mk = (MataKuliah) bisaDiambil.get(i);
                System.out.printf(formatBaris, i + 1, mk.kode, mk.nama, mk.sks);
            }
        }

        System.out.println();
        System.out.println("Daftar MK yang belum bisa diambil semester depan:");
        if (belumBisaDiambil.isEmpty()) {
            System.out.println("Tidak ada mata kuliah yang terhalang prasyarat.");
        } else {
            for (int i = 0; i < belumBisaDiambil.size(); i++) {
                HasilPemeriksaan hasil = (HasilPemeriksaan) belumBisaDiambil.get(i);
                System.out.print(hasil.matakuliah.kode + ": belum lulus ");

                for (int j = 0; j < hasil.prasyaratBelumLulus.size(); j++) {
                    if (j > 0) {
                        System.out.print(", ");
                    }
                    System.out.print(hasil.prasyaratBelumLulus.get(j));
                }
                System.out.println();
            }
        }
    }

    private static boolean ditawarkanPadaSemester(String penawaran, String semesterBerikutnya) {
        return penawaran.equalsIgnoreCase(semesterBerikutnya)
            || penawaran.equalsIgnoreCase("Keduanya");
    }

    private static SinglyLinkedList cariPrasyaratBelumLulus(String kodeMatakuliah,
                                                              SinglyLinkedList daftarPrasyarat,
                                                              SinglyLinkedList matakuliahLulus) {
        SinglyLinkedList sudahDiperiksa = new SinglyLinkedList();
        SinglyLinkedList belumLulus = new SinglyLinkedList();

        for (int i = 0; i < daftarPrasyarat.size(); i++) {
            Prasyarat relasi = (Prasyarat) daftarPrasyarat.get(i);
            if (relasi.kodeMatakuliah.equalsIgnoreCase(kodeMatakuliah)) {
                kumpulkanPrasyaratBelumLulus(
                    relasi.kodePrasyarat,
                    daftarPrasyarat,
                    matakuliahLulus,
                    sudahDiperiksa,
                    belumLulus
                );
            }
        }

        return belumLulus;
    }

    private static void kumpulkanPrasyaratBelumLulus(String kodeMatakuliah,
                                                       SinglyLinkedList daftarPrasyarat,
                                                       SinglyLinkedList matakuliahLulus,
                                                       SinglyLinkedList sudahDiperiksa,
                                                       SinglyLinkedList belumLulus) {
       
        if (matakuliahLulus.contains(kodeMatakuliah)) {
            return;
        }

        if (sudahDiperiksa.contains(kodeMatakuliah)) {
            return;
        }
        sudahDiperiksa.addLast(kodeMatakuliah);

        for (int i = 0; i < daftarPrasyarat.size(); i++) {
            Prasyarat relasi = (Prasyarat) daftarPrasyarat.get(i);
            if (relasi.kodeMatakuliah.equalsIgnoreCase(kodeMatakuliah)) {
                kumpulkanPrasyaratBelumLulus(
                    relasi.kodePrasyarat,
                    daftarPrasyarat,
                    matakuliahLulus,
                    sudahDiperiksa,
                    belumLulus
                );
            }
        }

        if (!belumLulus.contains(kodeMatakuliah)) {
            belumLulus.addLast(kodeMatakuliah);
        }
    }

    private static class DataMahasiswa {
        String semesterBerikutnya;
        SinglyLinkedList matakuliahLulus = new SinglyLinkedList();
    }

    private static class HasilPemeriksaan {
        MataKuliah matakuliah;
        SinglyLinkedList prasyaratBelumLulus;

        HasilPemeriksaan(MataKuliah matakuliah, SinglyLinkedList prasyaratBelumLulus) {
            this.matakuliah = matakuliah;
            this.prasyaratBelumLulus = prasyaratBelumLulus;
        }
    }
}

