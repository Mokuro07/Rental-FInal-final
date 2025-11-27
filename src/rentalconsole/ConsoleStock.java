package rentalconsole;

public class ConsoleStock {

    private String nama;
    private int stok;

    public ConsoleStock(String nama, int stok) {
        this.nama = nama;
        this.stok = stok;
    }

    public void sewa() {
        if (stok > 0) stok--;
    }

    public int getUnitTersedia() {
        return stok;
    }

    public String getStatus() {
        return stok > 0 ? "Tersedia" : "Kosong";
    }
}