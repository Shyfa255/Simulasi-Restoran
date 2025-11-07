// Menggunakan 3 thread: Pelanggan, Pelayan, Kasir

import java.util.LinkedList;
import java.util.Queue;

class Restoran {
    private final Queue<String> pesanan = new LinkedList<>();
    private boolean adaPesanan = false;
    private String pesananSelesai;

    // === Pelanggan membuat pesanan ===
    public synchronized void buatPesanan(String menu) {
        while (adaPesanan) {
            try {
                wait(); // tunggu pelayan memproses
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        pesanan.add(menu);
        adaPesanan = true;
        System.out.println("🧍‍♂️ [Pelanggan] Memesan: " + menu);
        notifyAll();
    }

    // === Pelayan mengambil pesanan ===
    public synchronized String ambilPesanan() {
        while (!adaPesanan || pesanan.isEmpty()) {
            try {
                wait(); // tunggu pesanan dari pelanggan
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        String pesananDiambil = pesanan.poll();
        adaPesanan = false;
        System.out.println("👩‍💼 [Pelayan] Menerima pesanan: " + pesananDiambil);
        notifyAll(); // beri tahu pelanggan bisa pesan lagi
        return pesananDiambil;
    }

    // === Pelayan mengantarkan pesanan ke kasir ===
    public synchronized void antarKeKasir(String menu) {
        while (pesananSelesai != null) {
            try {
                wait(); // tunggu kasir selesai transaksi
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        pesananSelesai = menu;
        System.out.println("👩‍💼 [Pelayan] Mengantarkan pesanan ke kasir: " + menu);
        notifyAll();
    }

    // === Kasir memproses pembayaran ===
    public synchronized String prosesPembayaran() {
        while (pesananSelesai == null) {
            try {
                wait(); // tunggu pesanan dari pelayan
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        String menu = pesananSelesai;
        pesananSelesai = null;
        System.out.println("💳 [Kasir] Memproses pembayaran untuk: " + menu);
        notifyAll();
        return menu;
    }
}

// === Thread: Pelanggan ===
class Pelanggan extends Thread {
    private final Restoran restoran;

    public Pelanggan(Restoran restoran) {
        this.restoran = restoran;
    }

    public void run() {
        String[] daftarMenu = {"Nasi Goreng", "Ayam Geprek", "Es Teh Manis"};
        for (String menu : daftarMenu) {
            restoran.buatPesanan(menu);
            try {
                Thread.sleep(1200); // jeda antar pesanan
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

// === Thread: Pelayan ===
class Pelayan extends Thread {
    private final Restoran restoran;

    public Pelayan(Restoran restoran) {
        this.restoran = restoran;
    }

    public void run() {
        while (true) {
            String pesanan = restoran.ambilPesanan();
            try {
                System.out.println("👩‍💼 [Pelayan] Mencatat dan memproses: " + pesanan);
                Thread.sleep(1500); // waktu memproses pesanan
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            restoran.antarKeKasir(pesanan);
        }
    }
}

// === Thread: Kasir ===
class Kasir extends Thread {
    private final Restoran restoran;

    public Kasir(Restoran restoran) {
        this.restoran = restoran;
    }

    public void run() {
        while (true) {
            String menu = restoran.prosesPembayaran();
            try {
                Thread.sleep(1000); // simulasi proses pembayaran
                System.out.println("✅ [Kasir] Pembayaran selesai untuk: " + menu);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

// === Main Class ===
public class Main {
    public static void main(String[] args) {
        Restoran restoran = new Restoran();

        Pelanggan pelanggan = new Pelanggan(restoran);
        Pelayan pelayan = new Pelayan(restoran);
        Kasir kasir = new Kasir(restoran);

        pelanggan.start();
        pelayan.start();
        kasir.start();
    }
}
