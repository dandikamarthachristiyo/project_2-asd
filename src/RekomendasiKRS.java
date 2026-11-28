public class RekomendasiKRS {

    public static void tampilkanRekomendasi(SinglyLinkedList daftarMatakuliah,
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

        cetakHasil(mahasiswa.semesterBerikutnya, bisaDiambil, belumBisaDiambil);
    }

    private static void cetakHasil(String semesterBerikutnya,
                                   SinglyLinkedList bisaDiambil,
                                   SinglyLinkedList belumBisaDiambil) {
        System.out.println("Semester berikutnya: " + semesterBerikutnya);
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
}
