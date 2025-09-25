package com.praktikum.testing.repository;

import com.praktikum.testing.model.Buku;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class untuk MockRepositoryBuku
 *
 * TUJUAN PEMBELAJARAN:
 * - Memahami cara menggunakan mock manual
 * - Melihat bagaimana mock bekerja secara internal
 * - Membandingkan behavior mock manual dengan real implementation
 */
@DisplayName("Test Mock Repository Buku - Manual Mock Implementation")
class MockRepositoryBukuTest {

    private MockRepositoryBuku mockRepository;
    private Buku buku1;
    private Buku buku2;
    private Buku buku3;

    @BeforeEach
    void setUp() {
        // Reset mock repository sebelum setiap test
        mockRepository = new MockRepositoryBuku();

        // Setup sample data
        buku1 = new Buku("1234567890", "Pemrograman Java", "John Doe", 5, 150000.0);
        buku2 = new Buku("0987654321", "Algoritma dan Struktur Data", "Jane Smith", 3, 120000.0);
        buku3 = new Buku("1111111111", "Java Advanced", "John Doe", 4, 180000.0);
    }

    @Test
    @DisplayName("Simpan buku baru - harus berhasil")
    void testSimpanBukuBaru() {
        boolean hasil = mockRepository.simpan(buku1);

        assertTrue(hasil);
        assertEquals(1, mockRepository.ukuran());
        assertTrue(mockRepository.mengandung("1234567890"));
    }

    @Test
    @DisplayName("Simpan buku null - harus gagal")
    void testSimpanBukuNull() {
        boolean hasil = mockRepository.simpan(null);

        assertFalse(hasil);
        assertEquals(0, mockRepository.ukuran());
    }

    @Test
    @DisplayName("Simpan buku dengan ISBN null - harus gagal")
    void testSimpanBukuDenganIsbnNull() {
        Buku bukuInvalid = new Buku();
        boolean hasil = mockRepository.simpan(bukuInvalid);

        assertFalse(hasil);
        assertEquals(0, mockRepository.ukuran());
    }

    @Test
    @DisplayName("Simpan buku duplikat - harus overwrite")
    void testSimpanBukuDuplikat() {
        mockRepository.simpan(buku1);

        Buku bukuUpdated = new Buku("1234567890", "Java Programming Updated", "John Doe Updated", 10, 200000.0);
        boolean hasil = mockRepository.simpan(bukuUpdated);

        assertTrue(hasil);
        assertEquals(1, mockRepository.ukuran());
        Optional<Buku> bukuRepo = mockRepository.cariByIsbn("1234567890");
        assertEquals("Java Programming Updated", bukuRepo.get().getJudul());
    }

    @Test
    @DisplayName("Cari buku by ISBN - buku ditemukan")
    void testCariByIsbnBukuDitemukan() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);

        Optional<Buku> hasil = mockRepository.cariByIsbn("0987654321");

        assertTrue(hasil.isPresent());
        assertEquals("Algoritma dan Struktur Data", hasil.get().getJudul());
        assertEquals("Jane Smith", hasil.get().getPengarang());
    }

    @Test
    @DisplayName("Cari buku by ISBN - buku tidak ditemukan")
    void testCariByIsbnBukuTidakDitemukan() {
        mockRepository.simpan(buku1);
        Optional<Buku> hasil = mockRepository.cariByIsbn("9999999999");

        assertFalse(hasil.isPresent());
    }

    @Test
    @DisplayName("Cari buku by ISBN null - harus empty")
    void testCariByIsbnNull() {
        Optional<Buku> hasil = mockRepository.cariByIsbn(null);
        assertFalse(hasil.isPresent());
    }

    @Test
    @DisplayName("Cari buku by judul - case insensitive")
    void testCariByJudulCaseInsensitive() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);
        mockRepository.simpan(buku3);

        List<Buku> hasil1 = mockRepository.cariByJudul("java");
        List<Buku> hasil2 = mockRepository.cariByJudul("JAVA");

        assertEquals(2, hasil1.size());
        assertEquals(2, hasil2.size());
    }

    @Test
    @DisplayName("Cari buku by judul partial match")
    void testCariByJudulPartialMatch() {
        mockRepository.simpan(buku2);

        List<Buku> hasil = mockRepository.cariByJudul("Algoritma");
        assertEquals(1, hasil.size());
        assertEquals("Algoritma dan Struktur Data", hasil.get(0).getJudul());
    }

    @Test
    @DisplayName("Cari buku by judul kosong - harus empty list")
    void testCariByJudulKosong() {
        mockRepository.simpan(buku1);

        List<Buku> hasil = mockRepository.cariByJudul("");
        assertTrue(hasil.isEmpty());
    }

    @Test
    @DisplayName("Cari buku by pengarang")
    void testCariByPengarang() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);
        mockRepository.simpan(buku3);

        List<Buku> hasil = mockRepository.cariByPengarang("John Doe");
        assertEquals(2, hasil.size());
    }

    @Test
    @DisplayName("Hapus buku yang ada - harus berhasil")
    void testHapusBukuYangAda() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);

        boolean hasil = mockRepository.hapus("1234567890");
        assertTrue(hasil);
        assertEquals(1, mockRepository.ukuran());
    }

    @Test
    @DisplayName("Hapus buku yang tidak ada - harus gagal")
    void testHapusBukuYangTidakAda() {
        mockRepository.simpan(buku1);

        boolean hasil = mockRepository.hapus("9999999999");
        assertFalse(hasil);
        assertEquals(1, mockRepository.ukuran());
    }

    @Test
    @DisplayName("Hapus dengan ISBN null - harus gagal")
    void testHapusDenganIsbnNull() {
        boolean hasil = mockRepository.hapus(null);
        assertFalse(hasil);
    }

    @Test
    @DisplayName("Update jumlah tersedia - valid update")
    void testUpdateJumlahTersediaValid() {
        mockRepository.simpan(buku1);
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", 3);

        assertTrue(hasil);
        Optional<Buku> buku = mockRepository.cariByIsbn("1234567890");
        assertEquals(3, buku.get().getJumlahTersedia());
    }

    @Test
    @DisplayName("Update jumlah tersedia - melebihi total harus gagal")
    void testUpdateJumlahTersediaMelebihiTotal() {
        mockRepository.simpan(buku1);
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", 10);

        assertFalse(hasil);
    }

    @Test
    @DisplayName("Update jumlah tersedia - jumlah negatif harus gagal")
    void testUpdateJumlahTersediaNegatif() {
        mockRepository.simpan(buku1);
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", -1);

        assertFalse(hasil);
    }

    @Test
    @DisplayName("Update jumlah tersedia - buku tidak ditemukan harus gagal")
    void testUpdateJumlahTersediaBukuTidakDitemukan() {
        boolean hasil = mockRepository.updateJumlahTersedia("9999999999", 1);
        assertFalse(hasil);
    }

    @Test
    @DisplayName("Cari semua buku - repository kosong")
    void testCariSemuaRepositoryKosong() {
        List<Buku> hasil = mockRepository.cariSemua();
        assertTrue(hasil.isEmpty());
    }

    @Test
    @DisplayName("Cari semua buku - repository berisi beberapa buku")
    void testCariSemuaRepositoryBerisi() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);
        mockRepository.simpan(buku3);

        List<Buku> hasil = mockRepository.cariSemua();
        assertEquals(3, hasil.size());
        assertTrue(hasil.contains(buku1));
        assertTrue(hasil.contains(buku2));
        assertTrue(hasil.contains(buku3));
    }

    @Test
    @DisplayName("Bersihkan repository - harus kosong")
    void testBersihkanRepository() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);

        mockRepository.bersihkan();
        assertEquals(0, mockRepository.ukuran());
        assertTrue(mockRepository.cariSemua().isEmpty());
    }

    @Test
    @DisplayName("Integration test - simulasi flow peminjaman")
    void testIntegrationFlowPeminjaman() {
        mockRepository.simpan(buku1);

        Optional<Buku> bukuAwal = mockRepository.cariByIsbn("1234567890");
        assertEquals(5, bukuAwal.get().getJumlahTersedia());

        boolean updateBerhasil = mockRepository.updateJumlahTersedia("1234567890", 4);
        assertTrue(updateBerhasil);

        Optional<Buku> bukuSetelahPinjam = mockRepository.cariByIsbn("1234567890");
        assertEquals(4, bukuSetelahPinjam.get().getJumlahTersedia());
    }

    @Test
    @DisplayName("Test utility methods - ukuran & mengandung")
    void testUtilityMethods() {
        assertEquals(0, mockRepository.ukuran());
        assertFalse(mockRepository.mengandung("1234567890"));

        mockRepository.simpan(buku1);
        assertEquals(1, mockRepository.ukuran());
        assertTrue(mockRepository.mengandung("1234567890"));
    }
}
