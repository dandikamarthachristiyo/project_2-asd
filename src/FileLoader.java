import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class FileLoader {

    public static SinglyLinkedList bacaMatakuliah(String namaFile) throws FileNotFoundException {
        SinglyLinkedList daftar = new SinglyLinkedList();
        try (Scanner input = new Scanner(new File(namaFile))) {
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
        }
        return daftar;
    }

    public static SinglyLinkedList bacaPrasyarat(String namaFile) throws FileNotFoundException {
        SinglyLinkedList daftar = new SinglyLinkedList();
        try (Scanner input = new Scanner(new File(namaFile))) {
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
        }
        return daftar;
    }

    public static DataMahasiswa bacaMahasiswa(String namaFile) throws FileNotFoundException {
        DataMahasiswa mahasiswa = new DataMahasiswa();
        try (Scanner input = new Scanner(new File(namaFile))) {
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
        }

        if (mahasiswa.semesterBerikutnya == null || mahasiswa.semesterBerikutnya.isEmpty()) {
            throw new IllegalArgumentException("semester_berikutnya belum diisi pada " + namaFile);
        }

        if (!mahasiswa.semesterBerikutnya.equalsIgnoreCase("Ganjil") &&
            !mahasiswa.semesterBerikutnya.equalsIgnoreCase("Genap")) {
            throw new IllegalArgumentException("semester_berikutnya harus 'Ganjil' atau 'Genap' pada " + namaFile);
        }

        return mahasiswa;
    }
}
