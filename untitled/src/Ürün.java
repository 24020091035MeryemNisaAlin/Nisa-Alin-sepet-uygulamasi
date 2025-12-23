public class Ürün {
    protected String ad;
    protected double fiyat;
    protected int stokAdedi = 10;

    public Ürün(String ad, double fiyat) {
        this.ad = ad;
        this.fiyat = fiyat;
    }

    public double kdvUygulama() {
        return this.fiyat * 1.20; // Standart KDV %20
    }


    public int ekoPuanHesapla() {
        return 50;
    }
}