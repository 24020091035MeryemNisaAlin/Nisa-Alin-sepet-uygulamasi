public class Ekmek extends Ürün {
    private int gramaj;
    private int uretimSaati;

    public Ekmek(String ad, double fiyat, int gramaj, int uretimSaati) {
        super(ad, fiyat);
        this.gramaj = gramaj;
        this.uretimSaati = uretimSaati;
    }

    public double kdvUygulama() {
        if (uretimSaati > 20) {
            return (this.fiyat * 0.60);
        }
        return this.fiyat;
    }

    public int ekoPuanHesapla() { return 90; }
}