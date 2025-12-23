public class Tekstil extends Ürün {
    public String kumasTuru;
    public String beden;

    public Tekstil(String ad, double fiyat, String kumasTuru, String beden) {
        super(ad, fiyat);
        this.kumasTuru = kumasTuru;
        this.beden = beden;
    }

    @Override
    public double kdvUygulama() {
        double temelKdv = this.fiyat * 1.10;

        if (kumasTuru.equalsIgnoreCase("Pamuk")) {
            return temelKdv * 0.98;
        }
        return temelKdv;
    }
}