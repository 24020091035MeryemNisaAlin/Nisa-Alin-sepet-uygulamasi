import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private ArrayList<Ürün> sepet = new ArrayList<>();
    private JTextArea sonucAlani;
    private JLabel toplamEtiketi;
    private GrafikPaneli grafikPaneli;
    private double butceLimit = 5000.0;

    public MainFrame() {
        setTitle("Akıllı Harcama Analiz Sistemi");
        setSize(900, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Tekstil Ürünleri", tekstilPaneliOlustur());
        sekmeler.addTab("Cep Telefonları", telefonPaneliOlustur());
        sekmeler.addTab("Ekmek Çeşitleri", ekmekPaneliOlustur());

        JPanel sagPanel = new JPanel(new BorderLayout(10, 10));
        grafikPaneli = new GrafikPaneli();
        grafikPaneli.setPreferredSize(new Dimension(350, 250));
        grafikPaneli.setBorder(BorderFactory.createTitledBorder("Harcama Dağılımı (TL)"));

        sonucAlani = new JTextArea(15, 30);
        sonucAlani.setEditable(false);
        sonucAlani.setFont(new Font("Monospaced", Font.PLAIN, 12));

        toplamEtiketi = new JLabel("Toplam: 0.00 TL | Durum: Normal", SwingConstants.CENTER);
        toplamEtiketi.setFont(new Font("Arial", Font.BOLD, 14));

        sagPanel.add(grafikPaneli, BorderLayout.NORTH);
        sagPanel.add(new JScrollPane(sonucAlani), BorderLayout.CENTER);
        sagPanel.add(toplamEtiketi, BorderLayout.SOUTH);

        add(sekmeler, BorderLayout.WEST);
        add(sagPanel, BorderLayout.CENTER);
    }

    private void urunEkle(Ürün u) {
        sepet.add(u);
        double fiyat = u.kdvUygulama();
        sonucAlani.append(String.format("> %-15s | Fiyat: %8.2f TL | Eko: %d\n", u.ad, fiyat, u.ekoPuanHesapla()));
        guncelleEkran();
    }

    private void guncelleEkran() {
        double toplam = 0;
        for (Ürün u : sepet) toplam += u.kdvUygulama();

        toplamEtiketi.setText(String.format("Toplam: %.2f TL | Ürün Sayısı: %d", toplam, sepet.size()));

        if (toplam > butceLimit) {
            toplamEtiketi.setForeground(Color.RED);
            toplamEtiketi.setText(toplamEtiketi.getText() + " (BÜTÇE AŞILDI!)");
        } else {
            toplamEtiketi.setForeground(Color.BLACK);
        }

        grafikPaneli.repaint();
    }

    private JPanel tekstilPaneliOlustur() {
        JPanel p = new JPanel(new GridLayout(5, 2, 5, 5));
        JTextField adF = new JTextField();
        JTextField fiyatF = new JTextField();
        JComboBox<String> kumasC = new JComboBox<>(new String[]{"Pamuk", "Polyester", "Keten"});
        JTextField bedenF = new JTextField();
        JButton ekle = new JButton("Tekstil Ekle (%10 KDV)");

        p.add(new JLabel("Ürün Adı:")); p.add(adF);
        p.add(new JLabel("Fiyat:")); p.add(fiyatF);
        p.add(new JLabel("Kumaş:")); p.add(kumasC);
        p.add(new JLabel("Beden:")); p.add(bedenF);
        p.add(new JLabel("")); p.add(ekle);

        ekle.addActionListener(e -> {
            try {
                urunEkle(new Tekstil(adF.getText(), Double.parseDouble(fiyatF.getText()), (String)kumasC.getSelectedItem(), bedenF.getText()));
            } catch (Exception ex) { hataGoster(); }
        });
        return p;
    }

    private JPanel telefonPaneliOlustur() {
        JPanel p = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField adF = new JTextField();
        JTextField fiyatF = new JTextField();
        JTextField modelF = new JTextField();
        JButton ekle = new JButton("Telefon Ekle (%18 KDV)");

        p.add(new JLabel("Marka:")); p.add(adF);
        p.add(new JLabel("Model:")); p.add(modelF);
        p.add(new JLabel("Fiyat:")); p.add(fiyatF);
        p.add(new JLabel("")); p.add(ekle);

        ekle.addActionListener(e -> {
            try {
                urunEkle(new Telefon(adF.getText(), Double.parseDouble(fiyatF.getText()), modelF.getText()));
            } catch (Exception ex) { hataGoster(); }
        });
        return p;
    }

    private JPanel ekmekPaneliOlustur() {
        JPanel p = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField adF = new JTextField();
        JTextField fiyatF = new JTextField();
        JComboBox<Integer> saatC = new JComboBox<>(new Integer[]{10, 16, 22});
        JButton ekle = new JButton("Ekmek Ekle (%0 KDV)");

        p.add(new JLabel("Tür:")); p.add(adF);
        p.add(new JLabel("Fiyat:")); p.add(fiyatF);
        p.add(new JLabel("Alım Saati (20+ indirim):")); p.add(saatC);
        p.add(new JLabel("")); p.add(ekle);

        ekle.addActionListener(e -> {
            try {
                urunEkle(new Ekmek(adF.getText(), Double.parseDouble(fiyatF.getText()), 250, (int)saatC.getSelectedItem()));
            } catch (Exception ex) { hataGoster(); }
        });
        return p;
    }

    private void hataGoster() {
        JOptionPane.showMessageDialog(this, "Lütfen verileri kontrol edin!", "Giriş Hatası", JOptionPane.ERROR_MESSAGE);
    }

    class GrafikPaneli extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double ekm = 0, tek = 0, tel = 0;
            for (Ürün u : sepet) {
                if (u instanceof Ekmek) ekm += u.kdvUygulama();
                else if (u instanceof Tekstil) tek += u.kdvUygulama();
                else if (u instanceof Telefon) tel += u.kdvUygulama();
            }

            double max = Math.max(ekm, Math.max(tek, tel)) + 500;
            int h = getHeight() - 60;

            drawBar(g2, 50, h, ekm, max, "Ekmek", new Color(39, 174, 96));
            drawBar(g2, 140, h, tek, max, "Tekstil", new Color(41, 128, 185));
            drawBar(g2, 230, h, tel, max, "Telefon", new Color(211, 84, 0));
        }

        private void drawBar(Graphics2D g, int x, int baseH, double val, double max, String label, Color c) {
            int barH = (int) ((val / max) * (baseH - 40));
            g.setColor(c);
            g.fillRoundRect(x, baseH - barH, 50, barH, 8, 8);
            g.setColor(Color.BLACK);
            g.drawString(label, x, baseH + 20);
            g.drawString(String.format("%.0f", val), x + 5, baseH - barH - 5);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}