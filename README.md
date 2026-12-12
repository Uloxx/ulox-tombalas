# Ulox Tombala's (Fabric, Minecraft 26.2)

Minecraft'ta gerçek kurallı tombala. 3 satır x 9 sütunluk kart (satırda 5 sayı), 1-90 arası sayılar,
1. çinko, 2. çinko ve tombala ödülleri.

## Jar'ı almak (kurulum gerekmez, GitHub derler)
1. github.com'da yeni bir repo aç (public ya da private fark etmez).
2. Bu zip'in içindeki **tüm dosyaları** repoya yükle (Add file > Upload files). `.github` klasörü de yüklenmeli!
3. Repo'da **Actions** sekmesine gir. "build" işi kendiliğinden çalışır (2-3 dk). Çalışmadıysa: Actions > build > Run workflow.
4. Yeşil tik olunca o çalıştırmaya tıkla, en alttaki **Ulox-Tombalas-jar** dosyasını indir, zip'i aç: içinden `ulox-tombalas-1.0.0.jar` çıkar.
5. Kırmızı çarpı olursa: çalıştırmaya tıkla > build > hata satırlarını kopyalayıp Claude'a gönder.

## Oynamak için
- Minecraft **26.2** + **Fabric Loader** + **Fabric API (26.2)** kur.
- `ulox-tombalas-1.0.0.jar` dosyasını `.minecraft/mods` klasörüne at.
- Tek kişilik dünyada ya da LAN'a açarak oyna (arkadaşlarda mod şart değil, sunucu/host'ta olması yeterli).

## Komutlar
- `/tombala start [saniye]` oyunu başlatır (varsayılan 5 sn'de bir sayı)
- `/tombala kart` kartını açar (çıkan sayılar yeşil zümrüte döner)
- `/tombala sayilar` çıkan sayıları listeler
- `/tombala stop` oyunu durdurur

## Ödüller
- 1. çinko: 8 altın külçe
- 2. çinko: 4 elmas
- Tombala: 16 elmas + 1 nether yıldızı
