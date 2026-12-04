/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.prolab_project;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.io.File;

/**
 *
 * @author omerm
 */
public class PROLAB_PROJECT {

    public static void main(String[] args) {

        try {
            if (args.length != 2) {
                System.err.println("Kullanim: PROLAB_PROJECT <harita.txt> <komutlar.txt>");
                return;
            }
            Harita harita = HaritaOkuyucu.oku(args[0]);
            List<Komut> komutlar = KomutOkuyucu.okuyucu(args[1]);

            List<Robot> siraliRobotlar
                    = new ArrayList<>(harita.getRobot());

            siraliRobotlar.sort((r1, r2) -> Integer.compare(r1.getId(), r2.getId()));

            for (Komut komut : komutlar) {
                for (Robot robot : siraliRobotlar) {
                    if ("AKTIF".equals(robot.getDurum())) {
                        komut.calistir(harita, robot);
                    }
                }
            }
            int teslimSay = 0;
            int kalanEnerji = 0;

            for (Robot robot : siraliRobotlar) {
                if (robot.getDurum().equals("TESLIM")) {
                    teslimSay++;
                }
                System.out.println("ROBOT " + robot.getId() + " " + robot.getGovde().getIsim() + " KONUM " + robot.getX() + " " + robot.getY() + " YON " + robot.getYon() + " ENERJI " + robot.getEnergy() + " DURUM " + robot.getDurum());
                kalanEnerji += robot.getEnergy();
            }
            System.out.println("TESLIM " + teslimSay);
            System.out.println("KALAN_ENERJI " + kalanEnerji);
        } catch (DosyaFormatiException e) {
            System.err.println(e.getMessage());
        } catch (IOException er) {
            System.err.println("Dosya okuma hatasi :" + er.getMessage());
        }

    }
}

class DosyaFormatiException extends Exception {

    public DosyaFormatiException(String dosyaAdi, int satirNo, String mesaj) {
        super("Hata (" + dosyaAdi + " Satir " + satirNo + "): " + mesaj);
    }
}

class KomutOkuyucu {

    public static List<Komut> okuyucu(String dosyaYolu) throws IOException, DosyaFormatiException {
        List<Komut> komutlar = new ArrayList<Komut>();
        File dosya = new File(dosyaYolu);
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {

            String satir;
            String[] parcalar;
            int satirNo = 0;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.contains("#")) {
                    satir = satir.substring(0, satir.indexOf("#"));
                }
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                parcalar = satir.split("\\s+");
                switch (parcalar[0]) {
                    case "SAG":
                        if (parcalar.length != 1) {
                            throw new DosyaFormatiException(dosyaYolu, satirNo, "SAG komutu parametre alamaz.");
                        }
                        komutlar.add(new SagaKomutu());
                        break;
                    case "SOL":
                        if (parcalar.length != 1) {
                            throw new DosyaFormatiException(dosyaYolu, satirNo, "SOL komutu parametre alamaz.");
                        }
                        komutlar.add(new SolaKomutu());
                        break;
                    case "ILERI":
                        if (parcalar.length != 2) {
                            throw new DosyaFormatiException(dosyaYolu, satirNo, "Gecersiz Veri Gecisi...");
                        }
                        int adim;
                        try {
                            adim = Integer.parseInt(parcalar[1]);
                        } catch (NumberFormatException e) {
                            throw new DosyaFormatiException(dosyaYolu, satirNo, "Gecersiz sayi formati: " + parcalar[1]);
                        }
                        if (Integer.parseInt(parcalar[1]) > 0 && Integer.parseInt(parcalar[1]) < 100) {
                            komutlar.add(new IleriKomutu(Integer.parseInt(parcalar[1])));
                        } else {
                            throw new DosyaFormatiException(dosyaYolu, satirNo, "Adim sayisi 1-99 arasinda olmalidir: " + adim);
                        }
                        break;
                    default:
                        throw new DosyaFormatiException(dosyaYolu, satirNo, "Bilinmeyen komut: " + parcalar[0]);
                }
            }
        }
        return komutlar;
    }
}

class HaritaOkuyucu {

    public static Harita oku(String dosyaYolu) throws IOException, DosyaFormatiException {
        File dosya = new File(dosyaYolu);

        List<Robot> robotlar = new ArrayList<Robot>();
        Zemin[][] grid = null;
        int genislik = 0, yukseklik = 0, baslangicEnerjisi = 0;
        boolean haritaBasladiMi = false;
        int y = 0;

        int satirNo = 0;
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {

            String satir;
            String[] parcalar;

            while ((satir = okuyucu.readLine()) != null) {
                Govde govde;
                satirNo++;
                if (satir.contains("#")) {
                    satir = satir.substring(0, satir.indexOf("#"));
                }
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                parcalar = satir.split("\\s+");

                if (!haritaBasladiMi) {
                    switch (parcalar[0]) {
                        case "BOYUT":
                            if (parcalar.length != 3) {
                                throw new DosyaFormatiException(dosyaYolu, satirNo, "Gecersiz Veri Gecisi...");
                            }
                            try {
                                genislik = Integer.parseInt(parcalar[1]);
                                yukseklik = Integer.parseInt(parcalar[2]);

                            } catch (NumberFormatException e) {

                                throw new DosyaFormatiException(
                                        dosyaYolu, satirNo,
                                        "BOYUT degerleri sayi olmalidir."
                                );
                            }

                            if (Integer.parseInt(parcalar[1]) > 0 && Integer.parseInt(parcalar[2]) > 0) {
                                genislik = Integer.parseInt(parcalar[1]);
                                yukseklik = Integer.parseInt(parcalar[2]);
                            } else {
                                throw new DosyaFormatiException(dosyaYolu, satirNo, "Gecersiz sayi formati: " + parcalar[1] + parcalar[2]);
                            }
                            break;

                        case "ENERJI":
                            if (parcalar.length != 2) {
                                throw new DosyaFormatiException(
                                        dosyaYolu, satirNo,
                                        "ENERJI bir parametre almalidir."
                                );
                            }

                            try {
                                baslangicEnerjisi
                                        = Integer.parseInt(parcalar[1]);

                            } catch (NumberFormatException e) {
                                throw new DosyaFormatiException(
                                        dosyaYolu, satirNo,
                                        "ENERJI tam sayi olmalidir."
                                );
                            }

                            if (baslangicEnerjisi <= 0) {
                                throw new DosyaFormatiException(
                                        dosyaYolu, satirNo,
                                        "ENERJI sifirdan buyuk olmalidir."
                                );
                            }
                            break;
                        case "ROBOT":
                            if (parcalar.length != 3) {
                                throw new DosyaFormatiException(dosyaYolu, satirNo, "Gecersiz veri girisi: " + satir);
                            }
                            int id;
                            try {
                                id = Integer.parseInt(parcalar[1]);
                            } catch (NumberFormatException e) {

                                throw new DosyaFormatiException(
                                        dosyaYolu, satirNo,
                                        "ROBOT ID degerleri sayi olmalidir."
                                );
                            }
                            if (id >= 1 && id <= 9) {

                                switch (parcalar[2]) {
                                    case "KIZAKLI":
                                        govde = new KizakliGovde();
                                        break;
                                    case "PALETLI":
                                        govde = new PaletliGovde();
                                        break;
                                    case "HAVALI":
                                        govde = new HavaliGovde();
                                        break;
                                    case "SICRAYAN":
                                        govde = new SicrayanGovde();
                                        break;
                                    case "YUZEN":
                                        govde = new YuzenGovde();
                                        break;
                                    default:
                                        throw new DosyaFormatiException(dosyaYolu, satirNo, "Gecersiz govde: " + parcalar[2]);
                                }
                                robotlar.add(new Robot(id, baslangicEnerjisi, -1, -1, govde));
                            } else {
                                throw new DosyaFormatiException(dosyaYolu, satirNo, "Robot ID 1-9 arasinda olmalidir.");
                            }
                            break;
                        case "HARITA":
                            if (!haritaBasladiMi) {

                                grid = new Zemin[yukseklik][genislik];
                                haritaBasladiMi = true;

                            }
                            break;
                        default:
                            throw new DosyaFormatiException(dosyaYolu, satirNo, "Bilinmeyen baslık: " + parcalar[0]);
                    }
                } else {
                    if (y >= yukseklik) {
                        throw new DosyaFormatiException(dosyaYolu, satirNo, "Gecersiz sayı formatı: " + yukseklik);
                    }
                    if (satir.length() != genislik) {
                        throw new DosyaFormatiException(dosyaYolu, satirNo, "Satir uzunlugu genislik (" + genislik + ") ile uyusmuyor.");
                    }
                    for (int x = 0; x < genislik; x++) {
                        char c = satir.charAt(x);

                        if (c <= '9' && c >= '0') {
                            int id = c - '0';

                            Robot bulunan = null;
                            for (Robot r : robotlar) {
                                if (r.getId() == id) {
                                    bulunan = r;
                                }
                            }
                            if (bulunan == null) {
                                throw new DosyaFormatiException(dosyaYolu, satirNo, "Yukarida tanimlanmamiş robot: " + id);
                            }
                            if (bulunan.getX() != -1) {
                                throw new DosyaFormatiException(dosyaYolu, satirNo, "Haritada aynı robot birden fazla kez var: " + id);
                            }

                            bulunan.konumGuncelle(x, y);
                            grid[y][x] = new DuzZemin();
                        } else {
                            switch (c) {
                                case '.':
                                    grid[y][x] = new DuzZemin();
                                    break;
                                case 'T':
                                    grid[y][x] = new TozFirtinasi();
                                    break;
                                case 'K':
                                    grid[y][x] = new KraterliKaya();
                                    break;
                                case '~':
                                    grid[y][x] = new MetanGolu();
                                    break;
                                case 'I':
                                    grid[y][x] = new BuzKabugu();
                                    break;
                                case 'D':
                                    grid[y][x] = new DerinSu();
                                    break;
                                case 'X':
                                    grid[y][x] = new Engel();
                                    break;
                                case 'H':
                                    grid[y][x] = new TeslimRampa();
                                    break;
                                default:
                                    throw new DosyaFormatiException(dosyaYolu, satirNo, "Bilinmeyen zemin: " + c);
                            }
                        }
                    }
                    y++;
                }
            }
        }
        if (y != yukseklik) {
            throw new DosyaFormatiException(dosyaYolu, satirNo, "Satir sayisi eksik sayildi.." + y);
        }

        for (Robot robot : robotlar) {

            if (robot.getX() == -1 || robot.getY() == -1) {

                throw new DosyaFormatiException(
                        dosyaYolu,
                        satirNo,
                        "Robot " + robot.getId()
                        + " haritada baslangic konumuna yerlestirilmemis."
                );

            }
        }

        Harita harita = new Harita(genislik, yukseklik, grid, robotlar);
        return harita;
    }

}

class Harita {

    private int genislik;
    private int yukseklik;
    private List<Robot> robotlar;
    private Zemin[][] grid;

    public int getGenislik() {
        return this.genislik;
    }

    public int getYukseklik() {
        return this.yukseklik;
    }

    public Zemin getZemin(int x, int y) {
        return this.grid[y][x];
    }

    public List<Robot> getRobot() {
        return this.robotlar;
    }

    public boolean haritaIcindeMi(int x, int y) {
        return (x >= 0 && x < this.genislik) && (y >= 0 && y < this.yukseklik);
    }

    public boolean zeminDoluMu(int x, int y) {
        for (Robot r : this.robotlar) {
            if (r.getX() == x && r.getY() == y) {
                if (!(r.getDurum().equals("TESLIM"))) {
                    return true;
                }
            }
        }
        return false;
    }

    public Harita(int genislik, int yukseklik, Zemin[][] grid, List<Robot> robotlar) {
        this.genislik = genislik;
        this.yukseklik = yukseklik;
        this.grid = grid;
        this.robotlar = robotlar;
    }
}

abstract class Komut {

    public abstract void calistir(Harita harita, Robot robot);
}

class IleriKomutu extends Komut {

    private int adimSayisi;

    public IleriKomutu(int adimSayisi) {
        super();
        this.adimSayisi = adimSayisi;
    }

    public int getAdimsay() {
        return this.adimSayisi;
    }

    @Override
    public void calistir(Harita harita, Robot robot) {

        for (int i = 0; i < this.adimSayisi; i++) {
            robot.komutBayraginiSifirla();
            int anlikX = robot.getX();
            int anlikY = robot.getY();

            int hedefX = anlikX;
            int hedefY = anlikY;

            if ("E".equals(robot.getYon())) {
                hedefX++;
            } else if ("W".equals(robot.getYon())) {
                hedefX--;
            } else if ("N".equals(robot.getYon())) {
                hedefY--;
            } else if ("S".equals(robot.getYon())) {
                hedefY++;
            }

            if (!(harita.haritaIcindeMi(hedefX, hedefY))) {
                break;
            }

            if (harita.zeminDoluMu(hedefX, hedefY)) {
                break;
            }

            Zemin hedefZemin = harita.getZemin(hedefX, hedefY);

            if (!(hedefZemin.gecilebilirMi(robot, harita))) {
                break;
            }

            int maliyet = hedefZemin.enerjiMaliyetHesapla(robot) + hedefZemin.ekEnerjiMaliyetiHesapla(robot, harita);
            if (robot.getEnergy() < maliyet) {
                robot.durumGuncelle("ENERJISIZ");
                break;
            }

            robot.enerjiHarca(maliyet);
            robot.konumGuncelle(hedefX, hedefY);
            hedefZemin.uzerineBasildi(robot, harita);
            if (robot.isKomutKesildi()) {
                break;
            }
        }
    }
}

class SagaKomutu extends Komut {

    @Override
    public void calistir(Harita harita, Robot robot) {
        robot.yonGuncelle("SAG");
    }
}

class SolaKomutu extends Komut {

    @Override
    public void calistir(Harita harita, Robot robot) {
        robot.yonGuncelle("SOL");
    }
}

abstract class Govde {

    private String isim;

    public Govde(String isim) {
        this.isim = isim;
    }

    public String getIsim() {
        return this.isim;
    }

    public boolean ucabilirmi() {
        return false;
    }

    public boolean kayabilirmi() {
        return false;
    }

    public boolean atlayabilirmi() {
        return false;
    }

    public boolean yuzebilirmi() {
        return false;
    }
}

class KizakliGovde extends Govde {

    public KizakliGovde() {
        super("KIZAKLI");
    }

    @Override
    public boolean ucabilirmi() {
        return false;
    }

    @Override
    public boolean kayabilirmi() {
        return true;
    }

    @Override
    public boolean atlayabilirmi() {
        return false;
    }

    @Override
    public boolean yuzebilirmi() {
        return false;
    }
}

class SicrayanGovde extends Govde {

    public SicrayanGovde() {
        super("SICRAYAN");
    }

    @Override
    public boolean ucabilirmi() {
        return false;
    }

    @Override
    public boolean kayabilirmi() {
        return false;
    }

    @Override
    public boolean atlayabilirmi() {
        return true;
    }

    @Override
    public boolean yuzebilirmi() {
        return false;
    }
}

class HavaliGovde extends Govde {

    public HavaliGovde() {
        super("HAVALI");
    }

    @Override
    public boolean ucabilirmi() {
        return true;
    }

    @Override
    public boolean kayabilirmi() {
        return false;
    }

    @Override
    public boolean atlayabilirmi() {
        return false;
    }

    @Override
    public boolean yuzebilirmi() {
        return false;
    }
}

class YuzenGovde extends Govde {

    public YuzenGovde() {
        super("YUZEN");
    }

    @Override
    public boolean ucabilirmi() {
        return false;
    }

    @Override
    public boolean kayabilirmi() {
        return false;
    }

    @Override
    public boolean atlayabilirmi() {
        return false;
    }

    @Override
    public boolean yuzebilirmi() {
        return true;
    }
}

class PaletliGovde extends Govde {

    public PaletliGovde() {
        super("PALETLI");
    }

    @Override
    public boolean ucabilirmi() {
        return false;
    }

    @Override
    public boolean kayabilirmi() {
        return false;
    }

    @Override
    public boolean atlayabilirmi() {
        return false;
    }

    @Override
    public boolean yuzebilirmi() {
        return false;
    }
}

class Robot {

    private int id;
    private int energy;
    private int x;
    private int y;
    private String durum;
    private String yon;
    private Govde govde;
    private boolean komutKesildi;

    public Robot(int id, int energy, int x, int y, Govde govde) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.energy = energy;
        this.govde = govde;
        this.yon = "E";
        this.durum = "AKTIF";
        this.komutKesildi = false;
    }

    public int getId() {
        return this.id;
    }

    public int getEnergy() {
        return this.energy;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public String getDurum() {
        return this.durum;
    }

    public String getYon() {
        return this.yon;
    }

    public Govde getGovde() {
        return this.govde;
    }

    public boolean ucabilirmi() {
        return this.govde.ucabilirmi();
    }

    public boolean kayabilirmi() {
        return this.govde.kayabilirmi();
    }

    public boolean atlayabilirmi() {
        return this.govde.atlayabilirmi();
    }

    public boolean yuzebilirmi() {
        return this.govde.yuzebilirmi();
    }

    public void komutuKes() {
        this.komutKesildi = true;
    }

// 2. Yeni bir komut ("ILERI 6" gibi) başlarken bayrağı temizleyen metot
    public void komutBayraginiSifirla() {
        this.komutKesildi = false;
    }

// 3. Döngünün "Komut kesilmiş mi?" diye robota soracağı okuma (get) metodu
    public boolean isKomutKesildi() {
        return this.komutKesildi;
    }

    public void durumGuncelle(String yeni_durum) {
        this.durum = yeni_durum;
    }

    public void enerjiHarca(int maliyet) {
        this.energy = energy - maliyet;
    }

    public void konumGuncelle(int yeniX, int yeniY) {
        this.x = yeniX;
        this.y = yeniY;
    }

    public void yonGuncelle(String yeniYon) {
        switch (yeniYon) {
            case "SAG":
                if (this.yon.equals("E")) {
                    this.yon = "S";
                } else if (this.yon.equals("S")) {
                    this.yon = "W";
                } else if (this.yon.equals("W")) {
                    this.yon = "N";
                } else if (this.yon.equals("N")) {
                    this.yon = "E";
                }
                break;
            case "SOL":
                if (this.yon.equals("E")) {
                    this.yon = "N";
                } else if (this.yon.equals("N")) {
                    this.yon = "W";
                } else if (this.yon.equals("W")) {
                    this.yon = "S";
                } else if (this.yon.equals("S")) {
                    this.yon = "E";
                }
                break;
        }
    }
}

class Sabitler {
    // Zeminlerin temel ve özel robotlara göre enerji maliyetleri

    // Düz Zemin (.)
    public static final int DUZ_ZEMIN_MALIYET = 1;

    // Toz Fırtınası (T)
    public static final int TOZ_FIRTINASI_GENEL_MALIYET = 2;
    public static final int TOZ_FIRTINASI_HAVALI_MALIYET = 1;

    // Kraterli Kaya (K)
    public static final int KAYA_GENEL_MALIYET = 3;
    public static final int KAYA_SICRAYAN_MALIYET = 2;
    public static final int KAYA_HAVALI_MALIYET = 1;

    // Metan Gölü (~)
    public static final int METAN_GOLU_HAVALI_MALIYET = 1;
    // (Diğerleri geçemediği için maliyet hesaplanmaz)

    // Buz Kabuğu (I)
    public static final int BUZ_GENEL_MALIYET = 2;
    public static final int BUZ_HAVALI_MALIYET = 1;
    public static final int BUZ_KIZAKLI_MALIYET = 1;

    // Teslim Rampası (H)
    public static final int TESLIM_RAMPASI_MALIYET = 1;

    // Engel (X)
    // (Hiçbir robot giremediği için enerji maliyeti hesaplanmaz)
    // Senin Özel Zeminin (Derin Su - S)
    public static final int DERIN_SU_YUZEN_MALIYET = 1;
    public static final int DERIN_SU_HAVALI_MALIYET = 1;
    public static final int DERIN_SU_GENEL_MALIYET = 3; // (Geçebilen diğer robotlar için örnek bedel)
}

abstract class Zemin {

    private String isim;
    private char sembol;

    public Zemin(String isim, char sembol) {
        this.isim = isim;
        this.sembol = sembol;
    }

    public String getIsim() {
        return this.isim;
    }

    public char getSembol() {
        return this.sembol;
    }

    public abstract boolean gecilebilirMi(Robot robot, Harita harita);

    public abstract int enerjiMaliyetHesapla(Robot robot);
    public int ekEnerjiMaliyetiHesapla(Robot robot, Harita harita) {
    return 0;
}

    public abstract void uzerineBasildi(Robot robot, Harita harita);
}

class DuzZemin extends Zemin {

    public DuzZemin() {
        super("Duz Zemin", '.');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        return true;
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        return Sabitler.DUZ_ZEMIN_MALIYET;
    }

    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {

    }

}

class TozFirtinasi extends Zemin {

    public TozFirtinasi() {
        super("Toz Firtinasi", 'T');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        return true;
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        if (robot.ucabilirmi()) {
            return Sabitler.TOZ_FIRTINASI_HAVALI_MALIYET;
        } else {
            return Sabitler.TOZ_FIRTINASI_GENEL_MALIYET;
        }
    }

    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {
        if (robot.ucabilirmi()) {

            int oncekiX = robot.getX();
            int oncekiY = robot.getY();

            if ("E".equals(robot.getYon())) {
                oncekiX--;
            } else if ("W".equals(robot.getYon())) {
                oncekiX++;
            } else if ("N".equals(robot.getYon())) {
                oncekiY++;
            } else if ("S".equals(robot.getYon())) {
                oncekiY--;
            }

            robot.konumGuncelle(oncekiX, oncekiY);

            robot.komutuKes();
        }
    }
}

class KraterliKaya extends Zemin {

    public KraterliKaya() {
        super("Kraterli Kaya", 'K');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        if (!robot.atlayabilirmi()) {
            return true;
        }

        int inisX = robot.getX();
        int inisY = robot.getY();

        if ("E".equals(robot.getYon())) {
            inisX += 2;
        } else if ("W".equals(robot.getYon())) {
            inisX -= 2;
        } else if ("N".equals(robot.getYon())) {
            inisY -= 2;
        } else if ("S".equals(robot.getYon())) {
            inisY += 2;
        }

        if (!harita.haritaIcindeMi(inisX, inisY)) {
            return false;
        }

        if (harita.zeminDoluMu(inisX, inisY)) {
            return false;
        }

        Zemin inisZemin = harita.getZemin(inisX, inisY);

        // İniş hücresi başka bir kaya olamaz.
        if (inisZemin.getSembol() == 'K') {
            return false;
        }

        return inisZemin.gecilebilirMi(robot, harita);
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        if (robot.atlayabilirmi()) {
            return Sabitler.KAYA_SICRAYAN_MALIYET;
        } else if (robot.ucabilirmi()) {
            return Sabitler.KAYA_HAVALI_MALIYET;
        } else {
            return Sabitler.KAYA_GENEL_MALIYET;
        }
    }
    
    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {
        if (robot.atlayabilirmi()) {

            int inisX = robot.getX();
            int inisY = robot.getY();

            if ("E".equals(robot.getYon())) {
                inisX++;
            } else if ("W".equals(robot.getYon())) {
                inisX--;
            } else if ("N".equals(robot.getYon())) {
                inisY--;
            } else if ("S".equals(robot.getYon())) {
                inisY++;
            }

            robot.konumGuncelle(inisX, inisY);

            harita.getZemin(inisX, inisY)
                    .uzerineBasildi(robot, harita);
        }
    }

}

class MetanGolu extends Zemin {

    public MetanGolu() {
        super("Metan Golu", '~');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        return robot.ucabilirmi();
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        return Sabitler.METAN_GOLU_HAVALI_MALIYET;
    }

    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {

    }
}

class BuzKabugu extends Zemin {

    public BuzKabugu() {
        super("Buz Kabugu", 'I');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        return true;
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        if (robot.ucabilirmi()) {
            return Sabitler.BUZ_HAVALI_MALIYET;
        } else if (robot.kayabilirmi()) {
            return Sabitler.BUZ_KIZAKLI_MALIYET;
        } else {
            return Sabitler.BUZ_GENEL_MALIYET;
        }
    }

    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {
        if (robot.kayabilirmi()) {
            while (true) {
                int sonrakiX = robot.getX();
                int sonrakiY = robot.getY();

                if ("E".equals(robot.getYon())) {
                    sonrakiX++;
                } else if ("W".equals(robot.getYon())) {
                    sonrakiX--;
                } else if ("N".equals(robot.getYon())) {
                    sonrakiY--;
                } else if ("S".equals(robot.getYon())) {
                    sonrakiY++;
                }

                if (!harita.haritaIcindeMi(sonrakiX, sonrakiY)) {
                    break;
                }
                if (harita.zeminDoluMu(sonrakiX, sonrakiY)) {
                    break;
                }
                if (harita.getZemin(sonrakiX, sonrakiY).getSembol() != 'I') {
                    break;
                }

                robot.konumGuncelle(sonrakiX, sonrakiY);
            }
        }
    }
}

class DerinSu extends Zemin {

    public DerinSu() {
        super("Derin Su", 'D');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        return robot.ucabilirmi() || robot.yuzebilirmi();
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        if (robot.yuzebilirmi()) {
            return Sabitler.DERIN_SU_YUZEN_MALIYET;
        } else if (robot.ucabilirmi()) {
            return Sabitler.DERIN_SU_HAVALI_MALIYET;
        } else {
            return Sabitler.DERIN_SU_GENEL_MALIYET;
        }
    }

    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {

    }
}

class Engel extends Zemin {

    public Engel() {
        super("ENGEL", 'X');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        return false;
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        return 0;
    }

    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {

    }
}

class TeslimRampa extends Zemin {

    public TeslimRampa() {
        super("Teslim Rampasi", 'H');
    }

    @Override
    public boolean gecilebilirMi(Robot robot, Harita harita) {
        return true;
    }

    @Override
    public int enerjiMaliyetHesapla(Robot robot) {
        return Sabitler.TESLIM_RAMPASI_MALIYET;
    }

    @Override
    public void uzerineBasildi(Robot robot, Harita harita) {
        robot.durumGuncelle("TESLIM");
        robot.komutuKes();
    }
}
