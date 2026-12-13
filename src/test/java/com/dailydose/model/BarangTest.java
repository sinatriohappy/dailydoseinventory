package com.dailydose.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BarangTest {

    @Test
    void barangKonsumsiSetsCategoryAndTracksExpiration() {
        LocalDate futureDate = LocalDate.now().plusDays(30);
        BarangKonsumsi kopi = new BarangKonsumsi("K001", "Kopi Arabika", 45000, 30000, 10, futureDate);

        assertEquals("Konsumsi", kopi.getKategori());
        assertFalse(kopi.isSudahKadaluarsa());
        assertTrue(kopi.getInfoKategori().contains(futureDate.toString()));

        LocalDate pastDate = LocalDate.now().minusDays(1);
        BarangKonsumsi susu = new BarangKonsumsi("K002", "Susu UHT", 18000, 12000, 5, pastDate);
        assertTrue(susu.isSudahKadaluarsa());
    }

    @Test
    void barangPecahBelahSetsCategoryAndMaterial() {
        BarangPecahBelah mug = new BarangPecahBelah("P001", "Mug Keramik", 35000, 20000, 12, "Keramik");

        assertEquals("PecahBelah", mug.getKategori());
        assertEquals("Keramik", mug.getMaterial());
        assertTrue(mug.getInfoKategori().contains("Keramik"));
    }

    @Test
    void tambahStokIncreasesStockAndRejectsNonPositiveAmounts() {
        BarangPecahBelah gelas = new BarangPecahBelah("P002", "Gelas Kaca", 25000, 15000, 5, "Kaca");

        gelas.tambahStok(10);
        assertEquals(15, gelas.getStok());

        assertThrows(IllegalArgumentException.class, () -> gelas.tambahStok(0));
        assertThrows(IllegalArgumentException.class, () -> gelas.tambahStok(-3));
    }

    @Test
    void kurangiStokDeductsStockAndGuardsAgainstOverdraw() {
        BarangKonsumsi teh = new BarangKonsumsi("K003", "Teh Hijau", 20000, 12000, 8, LocalDate.now().plusMonths(6));

        teh.kurangiStok(3);
        assertEquals(5, teh.getStok());

        teh.kurangiStok(5);
        assertEquals(0, teh.getStok());

        assertThrows(IllegalArgumentException.class, () -> teh.kurangiStok(1));
        assertThrows(IllegalArgumentException.class, () -> teh.kurangiStok(0));
        assertThrows(IllegalArgumentException.class, () -> teh.kurangiStok(-2));
    }
}
