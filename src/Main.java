import java.io.FileNotFoundException;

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
            SinglyLinkedList daftarMatakuliah = FileLoader.bacaMatakuliah(fileMatakuliah);
            SinglyLinkedList daftarPrasyarat = FileLoader.bacaPrasyarat(filePrasyarat);
            DataMahasiswa mahasiswa = FileLoader.bacaMahasiswa(fileMahasiswa);

            RekomendasiKRS.tampilkanRekomendasi(daftarMatakuliah, daftarPrasyarat, mahasiswa);
        } catch (FileNotFoundException e) {
            System.out.println("File tidak ditemukan: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Format angka pada file matakuliah.csv tidak valid.");
        } catch (IllegalArgumentException e) {
            System.out.println("Data tidak valid: " + e.getMessage());
        }
    }
}
