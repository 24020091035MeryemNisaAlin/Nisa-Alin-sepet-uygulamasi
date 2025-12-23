public class Telefon extends Ürün {
    private String model;

    public Telefon(String ad, double fiyat, String model) {
        super(ad, fiyat);
        this.model = model;
    }


    public double kdvUygulama() {
        double kdvli = this.fiyat * 1.18;

        if (this.fiyat > 20000) {
            return kdvli * 1.05;
        }
        return kdvli;
    }
}