# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Baturalp Erişir

**Öğrenci No:** 24010903031

**Tarih:** 18 Aralık 2026

**Kısım 1 Repo URL (BankAccount):** https://github.com/BaturalpErsr/bil002-bankaccount-24010903031

**Kısım 2 Repo URL (Selenium + Cucumber):** https://github.com/BaturalpErsr/bil002-selenium-saucedemo

| Özet | Sonuç |
|---|---|
| Kısım 1 otomatik test | 161 (119 yeşil, 42 hata yakalıyor) |
| Bulunan hata | 15 |
| `service` paketi dal kapsaması | %100 |
| Kısım 2 senaryosu | 16 (tamamı geçti) |

<!--sayfa-->

# KISIM 1: BankAccount API Testleri

## 1. Statik Test Sonuçları

Satır numaraları repodaki son sürüme aittir. Kod incelemesi bulguları sonraki bölümlerde testle doğrulandı.

| # | Araç | Dosya:Satır | Bulgu | Önem | Yorum |
|---|---|---|---|---|---|
| 1 | Checkstyle 10.17 | Tüm `src/main` | 0 ihlal | - | Kod stili temiz. Checkstyle iş kuralı hatalarını göremez |
| 2 | Kod incelemesi | `AccountService.java:80` | `amount < 0` sıfırı dışarıda bırakıyor | Orta | H-02 |
| 3 | Kod incelemesi | `AccountService.java:94` | `withdraw` içinde `requireActive` çağrısı yok | Yüksek | H-03 |
| 4 | Kod incelemesi | `AccountService.java:172` | `longValue()` ve tam sayı bölmesi | Yüksek | H-11 |
| 5 | Kod incelemesi | `AccountService.java:205` | `target` parametresi hiç kullanılmıyor | Yüksek | H-07 ve H-08 |
| 6 | Kod incelemesi | `TransactionService.java:47` | Toplam alınırken tarih filtresi yok | Yüksek | H-06 |
| 7 | Kod incelemesi | `Account.java:24` | `accountNumber` sütununda `unique` yok | Düşük | H-15 |
| 8 | Kod incelemesi | `AccountController.java:50` | Boş sonuçta `ResponseEntity.ok(null)` | Orta | H-13 |

## 2. Kara Kutu Test Vakaları

Beklenen değerlerin tamamı `GEREKSINIMLER.md` belgesinden alındı. ✘ işareti testin bir uygulama hatasını yakaladığını gösterir; bu testler `@Tag("hata")` taşır. Testler `src/test/java/.../blackbox/` altındadır.

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Giriş | Beklenen | Gerçekleşen | Kural | Sonuç | Test metodu |
|---|---|---|---|---|---|---|
| EP-01 | Yatırma: 500 TL, ACTIVE hesap (1.000 TL) | Bakiye 1.500 TL | Beklendiği gibi | R-2.5 | ✔ | `deposit_gecerliMiktar_basarili` |
| EP-02 | Yatırma: 0 TL | Reddedilir | Reddedilmedi | R-2.2 | ✘ | `deposit_sifirMiktar_reddedilmeli` |
| EP-03 | Yatırma: -100 TL | Reddedilir, bakiye aynı | Beklendiği gibi | R-2.2, G-4 | ✔ | `deposit_negatifMiktar_reddedilmeli` |
| EP-04 | Yatırma: FROZEN hesap | Reddedilir, bakiye aynı | Beklendiği gibi | R-2.3 | ✔ | `deposit_dondurulmusHesap_reddedilmeli` |
| EP-05 | Yatırma: CLOSED hesap | Reddedilir | Beklendiği gibi | R-2.3 | ✔ | `deposit_kapaliHesap_reddedilmeli` |
| EP-06 | Yatırma: olmayan hesap | Hesap bulunamadı | Beklendiği gibi | R-2.1 | ✔ | `deposit_olmayanHesap_reddedilmeli` |
| EP-07 | Açılış: STANDARD, 100 TL | ACTIVE hesap, 10 haneli numara | Beklendiği gibi | R-1.5, R-1.6 | ✔ | `createAccount_gecerliStandart_aktifHesapOlusur` |
| EP-08 | Açılış: ad null, boş, yalnızca boşluk | Üçü de reddedilir | Beklendiği gibi | R-1.1 | ✔ | `createAccount_gecersizAd_reddedilmeli` |
| EP-09 | Açılış: tür GOLD, standard, null | Üçü de reddedilir | Beklendiği gibi | R-1.2 | ✔ | `createAccount_gecersizTur_reddedilmeli` |
| EP-10 | Açılış: başlangıç bakiyesi null | Bakiye 0 | Beklendiği gibi | R-1.3 | ✔ | `createAccount_bakiyeNull_sifirKabulEdilir` |
| EP-11 | Açılış: başlangıç bakiyesi -500 TL | Reddedilir | Reddedilmedi | R-1.4 | ✘ | `createAccount_negatifBakiye_reddedilmeli` |
| EP-12 | Çekim: 200 TL, bakiye 1.000 TL | Bakiye 800 TL | Beklendiği gibi | R-3.6 | ✔ | `withdraw_gecerliMiktar_basarili` |
| EP-13 | Çekim: 0 ve -50 TL | İkisi de reddedilir | Beklendiği gibi | R-3.2 | ✔ | `withdraw_sifirVeNegatif_reddedilmeli` |
| EP-14 | Çekim: FROZEN hesap | Reddedilir | Reddedilmedi | R-3.3 | ✘ | `withdraw_dondurulmusHesap_reddedilmeli` |
| EP-15 | Çekim: CLOSED hesap | Hesap durumu hatası | Yetersiz bakiye hatası | R-3.3 | ✘ | `withdraw_kapaliHesap_durumHatasiVermeli` |
| EP-16 | Çekim: olmayan hesap | Hesap bulunamadı | Beklendiği gibi | R-3.1 | ✔ | `withdraw_olmayanHesap_reddedilmeli` |
| EP-17 | Geçmiş: 2 başarılı işlem | En yeni ilk sırada, SUCCESS | Beklendiği gibi | R-2.6, R-3.7, R-9.3 | ✔ | `gecmis_basariliIslemler_azalanSirada` |
| EP-18 | Geçmiş: yeni açılmış hesap | Boş liste | Beklendiği gibi | R-1.7, R-9.4 | ✔ | `gecmis_yeniHesap_bosListe` |
| EP-19 | Geçmiş: reddedilen yatırma | DEPOSIT/FAILED kaydı oluşur | Kayıt oluşmadı | R-2.7 | ✘ | `gecmis_reddedilenYatirma_failedKaydiOlusur` |
| EP-20 | Geçmiş: reddedilen çekim | WITHDRAWAL/FAILED kaydı oluşur | Kayıt oluşmadı | R-3.8 | ✘ | `gecmis_reddedilenCekim_failedKaydiOlusur` |
| EP-21 | Faiz: STANDARD 12.000 TL | Faiz 30,00, bakiye 12.030 TL | Beklendiği gibi | R-8.2, R-8.4 | ✔ | `faiz_standart12000_30TL` |
| EP-22 | Faiz: STANDARD 1.000 TL | Faiz 2,50, bakiye 1.002,50 TL | 1002.0 | R-8.3 | ✘ | `faiz_standart1000_ikiBucukTL` |
| EP-23 | Faiz: PREMIUM 2.500,50 TL | Faiz 10,42, bakiye 2.510,92 TL | 2510.5 | R-8.3 | ✘ | `faiz_premiumKurusluBakiye_kurusaYuvarlanir` |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Değişken | Sınır | Test değeri | Beklenen | Gerçekleşen | Sonuç | Test metodu |
|---|---|---|---|---|---|---|---|
| BVA-01 | Yatırma alt sınırı | 0 | 0,00 TL | Reddedilir, SUCCESS kaydı oluşmaz | Reddedilmedi | ✘ | `deposit_sifirTL_sinirDegeri` |
| BVA-02 | Yatırma alt sınırı | 0 | 0,01 TL | Kabul, bakiye 100,01 TL | Beklendiği gibi | ✔ | `deposit_birKurus_minimumGecerli` |
| BVA-03 | Yatırma alt sınırı | 0 | -0,01 TL | Reddedilir | Beklendiği gibi | ✔ | `deposit_eksiBirKurus_reddedilmeli` |
| BVA-04 | STANDARD yatırma limiti | 10.000 | 10.000,00 TL | Kabul | Beklendiği gibi | ✔ | `deposit_standartMaksimum_10000TL` |
| BVA-05 | STANDARD yatırma limiti | 10.000 | 10.000,01 ve 10.001 TL | Reddedilir | Beklendiği gibi | ✔ | `deposit_standartMaksimumuAsan_10001TL` |
| BVA-06 | PREMIUM yatırma limiti | 50.000 | 50.000,00 TL | Kabul | Beklendiği gibi | ✔ | `deposit_premiumMaksimum_50000TL` |
| BVA-07 | PREMIUM yatırma limiti | 50.000 | 50.000,01 TL | Reddedilir | Beklendiği gibi | ✔ | `deposit_premiumMaksimumuAsan_reddedilmeli` |
| BVA-08 | Bakiye sınırı | 1.000 | 1.000,00 TL çekim | Kabul, bakiye 0 | Yetersiz bakiye hatası | ✘ | `withdraw_tamBakiye_cekilebilmeli` |
| BVA-09 | Bakiye sınırı | 1.000 | 1.000,01 TL çekim | Reddedilir | Beklendiği gibi | ✔ | `withdraw_bakiyedenFazla_reddedilmeli` |
| BVA-10 | Bakiye sınırı | 1.000 | 999,99 TL çekim | Kabul, bakiye 0,01 TL | Beklendiği gibi | ✔ | `withdraw_bakiyeninBirKurusAlti_basarili` |
| BVA-11 | STANDARD günlük limit | 5.000 | 5.000,00 TL | Kabul | Beklendiği gibi | ✔ | `withdraw_standartGunlukLimitTam_basarili` |
| BVA-12 | STANDARD günlük limit | 5.000 | 5.000,01 TL | Reddedilir | Beklendiği gibi | ✔ | `withdraw_standartGunlukLimitUstu_reddedilmeli` |
| BVA-13 | STANDARD günlük limit | 5.000 | 3.000 + 2.000 + 0,01 TL | İlk ikisi kabul, üçüncü ret | Beklendiği gibi | ✔ | `withdraw_standartParcaliCekim_toplamLimiteUyar` |
| BVA-14 | PREMIUM günlük limit | 20.000 | 19.999,99 TL | Kabul | Beklendiği gibi | ✔ | `withdraw_premiumGunlukLimitAlti_basarili` |
| BVA-15 | PREMIUM günlük limit | 20.000 | 20.000,00 TL | Kabul | Limit aşımı hatası | ✘ | `withdraw_premiumGunlukLimitTam_kabulEdilmeli` |
| BVA-16 | PREMIUM günlük limit | 20.000 | 20.000,01 TL | Reddedilir | Beklendiği gibi | ✔ | `withdraw_premiumGunlukLimitUstu_reddedilmeli` |
| BVA-17 | Başlangıç bakiyesi alt sınırı | 0 | 0,00 TL | Kabul | Beklendiği gibi | ✔ | `createAccount_sifirBakiye_kabulEdilir` |
| BVA-18 | Başlangıç bakiyesi alt sınırı | 0 | -0,01 TL | Reddedilir | Reddedilmedi | ✘ | `createAccount_eksiBirKurus_reddedilmeli` |

### 2.3 Karar Tablosu

Transfer kuralları. Durumlar: A = ACTIVE, F = FROZEN, C = CLOSED. Tutar, kaynak bakiyesinden küçük (<), büyük (>) ya da ona eşit (=).

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 | K8 |
|---|---|---|---|---|---|---|---|---|
| **Koşul:** Kaynak durumu | A | F | C | A | A | A | A | A |
| **Koşul:** Hedef durumu | A | A | A | F | C | - | A | A |
| **Koşul:** Farklı hesap mı? | E | E | E | E | E | H | E | E |
| **Koşul:** Tutar ve bakiye | < | < | < | < | < | < | > | = |
| **Eylem:** beklenen | Kabul | Ret | Ret | Ret | Ret | Ret | Ret | Kabul |
| Test ID | KT-01 | KT-02 | KT-03 | KT-04 | KT-05 | KT-06 | KT-07 | KT-08 |
| Sonuç | ✔ | ✔ | ✔ | ✘ | ✘ | ✘ | ✔ | ✔ |

Limit kuralları (hesap türü × tutar):

| Koşul / Eylem | L1 | L2 | L3 | L4 |
|---|---|---|---|---|
| **Koşul:** hesap türü | STANDARD | PREMIUM | STANDARD | PREMIUM |
| **Koşul:** işlem | Yatırma 30.000 | Yatırma 30.000 | Çekim 10.000 | Çekim 10.000 |
| **Eylem:** beklenen | Ret | Kabul | Ret | Kabul |
| Test ID | KT-12 | KT-12 | KT-13 | KT-13 |
| Sonuç | ✔ | ✔ | ✔ | ✔ |

Karar tablosu testlerinin tam listesi:

| Test ID | Giriş | Beklenen | Gerçekleşen | Kural | Sonuç | Test metodu |
|---|---|---|---|---|---|---|
| KT-01 | İkisi ACTIVE, farklı hesap, bakiye yeterli | Başarılı, 2 kayıt | Beklendiği gibi | R-4.6, R-4.7 | ✔ | `transfer_ikisiDeAktif_basarili` |
| KT-02 | Kaynak FROZEN, hedef ACTIVE | Reddedilir | Beklendiği gibi | R-4.3 | ✔ | `transfer_kaynakDondurulmus_reddedilmeli` |
| KT-03 | Kaynak CLOSED, hedef ACTIVE | Reddedilir | Beklendiği gibi | R-4.3 | ✔ | `transfer_kaynakKapali_reddedilir` |
| KT-04 | Kaynak ACTIVE, hedef FROZEN | Reddedilir | Reddedilmedi | R-4.3 | ✘ | `transfer_hedefDondurulmus_reddedilmeli` |
| KT-05 | Kaynak ACTIVE, hedef CLOSED | Reddedilir | Reddedilmedi | R-4.3 | ✘ | `transfer_hedefKapali_reddedilir` |
| KT-06 | Kaynak = hedef, ACTIVE, bakiye yeterli | Reddedilir | Reddedilmedi | R-4.4 | ✘ | `transfer_ayniHesap_reddedilmeli` |
| KT-07 | İkisi ACTIVE, bakiye yetersiz (100 < 100,01) | Reddedilir, bakiyeler aynı | Beklendiği gibi | R-4.5, G-5 | ✔ | `transfer_yetersizBakiye_reddedilir` |
| KT-08 | İkisi ACTIVE, tutar = kaynak bakiyesi | Başarılı, kaynak 0 | Beklendiği gibi | R-4.5 | ✔ | `transfer_tamBakiye_basarili` |
| KT-09 | Kaynak veya hedef hesap yok | Hesap bulunamadı | Beklendiği gibi | R-4.2 | ✔ | `transfer_olmayanHesap_reddedilir` |
| KT-10 | Tutar 0 veya negatif | Reddedilir | Beklendiği gibi | R-4.1 | ✔ | `transfer_gecersizTutar_reddedilir` |
| KT-11 | Transfer 6.000 TL, ardından 5.000 TL çekim (STANDARD) | İkisi de başarılı | Beklendiği gibi | R-4.8 | ✔ | `transfer_gunlukCekimLimitineDahilDegil` |
| KT-12 | Yatırma 30.000 TL: STANDARD / PREMIUM | STANDARD ret, PREMIUM kabul | Beklendiği gibi | R-2.4 | ✔ | `yatirmaLimiti_hesapTurune_gore` |
| KT-13 | Çekim 10.000 TL: STANDARD / PREMIUM | STANDARD ret, PREMIUM kabul | Beklendiği gibi | R-3.5 | ✔ | `cekimLimiti_hesapTurune_gore` |

### 2.4 Durum Geçiş Tablosu

ST-01 ile ST-11 arası, gereksinim belgesindeki §4.2 tablosunun 11 satırının tamamıdır. ST-12 ve ST-13, §4.3 için eklendi.

| Test ID | Başlangıç | Olay | Beklenen | Gerçekleşen | Sonuç | Test metodu |
|---|---|---|---|---|---|---|
| ST-01 | ACTIVE | freezeAccount | FROZEN, bakiye korunur | Beklendiği gibi | ✔ | `hesap_aktiftenDonduruldu` |
| ST-02 | ACTIVE | unfreezeAccount | Reddedilir, ACTIVE kalır | Beklendiği gibi | ✔ | `aktif_dondurmaKaldirma_reddedilir` |
| ST-03 | ACTIVE | closeAccount (bakiye = 0) | CLOSED | Beklendiği gibi | ✔ | `hesap_aktiftenKapali` |
| ST-04 | ACTIVE | closeAccount (bakiye = 100) | Reddedilir, ACTIVE kalır | Reddedilmedi | ✘ | `aktif_bakiyeliKapatma_reddedilir` |
| ST-05 | FROZEN | freezeAccount | Reddedilir, FROZEN kalır | Reddedilmedi | ✘ | `dondurulmus_tekrarDondurma_reddedilir` |
| ST-06 | FROZEN | unfreezeAccount | ACTIVE, bakiye korunur | Beklendiği gibi | ✔ | `hesap_donduruldutanAktife` |
| ST-07 | FROZEN | closeAccount (bakiye = 0) | CLOSED | Beklendiği gibi | ✔ | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` |
| ST-08 | FROZEN | closeAccount (bakiye = 100) | Reddedilir, FROZEN kalır | Reddedilmedi | ✘ | `dondurulmus_bakiyeliKapatma_reddedilir` |
| ST-09 | CLOSED | freezeAccount | Reddedilir, CLOSED kalır | Beklendiği gibi | ✔ | `kapali_dondurma_reddedilir` |
| ST-10 | CLOSED | unfreezeAccount | Reddedilir, CLOSED kalır | Beklendiği gibi | ✔ | `hesap_kapaliHesapYenidenAcilamaz` |
| ST-11 | CLOSED | closeAccount | Reddedilir, CLOSED kalır | Beklendiği gibi | ✔ | `kapali_tekrarKapatma_reddedilir` |
| ST-12 | FROZEN ve CLOSED | calculateInterest | Reddedilir, durum aynı | Beklendiği gibi | ✔ | `aktifOlmayan_faiz_reddedilir` |
| ST-13 | FROZEN ve CLOSED | işlem geçmişi sorgulama | İzin verilir | Beklendiği gibi | ✔ | `aktifOlmayan_gecmisSorgulama_izinVerilir` |

## 3. Beyaz Kutu Test Sonuçları

`service` paketi için JaCoCo sonuçları (`docs/kapsama/jacoco.csv`):

- Dal kapsaması (branch): %100 (52/52)
- Satır kapsaması (line): %100 (132/132)
- Komut kapsaması (instruction): %100

![JaCoCo service paketi](img/jacoco-service.png)

| Test ID | Metot | Dal (koşul) | Beklenen | Gerçekleşen | Sonuç | Test metodu |
|---|---|---|---|---|---|---|
| WB-01 | calculateInterest | PREMIUM değil → oran 3 | 12.000 TL için 30,00 | Beklendiği gibi | ✔ | `calculateInterest_standartHesap_dogruFaiz` |
| WB-02 | calculateInterest | PREMIUM → oran 5 | 2.400 TL için 10,00 | Beklendiği gibi | ✔ | `calculateInterest_premiumHesap_dogruFaiz` |
| WB-03 | calculateInterest | longValue() ve tam sayı bölmesi | PREMIUM 1.000 TL için 4,17 | 1004.0 | ✘ | `calculateInterest_tamSayiBolmesi_kurusKaybi` |
| WB-04 | calculateInterest | requireActive: ACTIVE değil | İstisna | Beklendiği gibi | ✔ | `calculateInterest_dondurulmusHesap_reddedilir` |
| WB-05 | checkDailyWithdrawalLimit | STANDARD: total > 5.000 doğru ve yanlış | Kabul, sonra ret | Beklendiği gibi | ✔ | `withdraw_gunlukLimitKontrol_standart` |
| WB-06 | checkDailyWithdrawalLimit | PREMIUM: total >= 20.000 doğru ve yanlış | Kabul, sonra ret | Beklendiği gibi | ✔ | `withdraw_gunlukLimitKontrol_premium` |
| WB-07 | getDailyWithdrawalTotal | Tarih filtresi yok | Dünkü çekim bugünkü limiti etkilemez | 5000.0 | ✘ | `withdraw_dunkuCekim_bugunkuLimitiEtkilememeli` |
| WB-08 | getDailyWithdrawalTotal | Durum filtresi | FAILED kayıt toplama girmez | Beklendiği gibi | ✔ | `gunlukToplam_failedKayit_dahilEdilmez` |
| WB-09 | createAccount | ownerName: null / boşluk / geçerli | Ret, ret, kırpılmış ad | Beklendiği gibi | ✔ | `createAccount_adDallari` |
| WB-10 | createAccount | accountType: STANDARD / PREMIUM / diğer | Kabul, kabul, ret | Beklendiği gibi | ✔ | `createAccount_turDallari` |
| WB-11 | createAccount | initialBalance null / dolu | 0 ve verilen değer | Beklendiği gibi | ✔ | `createAccount_bakiyeDallari` |
| WB-12 | deposit, withdraw, transfer | amount == null | Üçü de ret | Beklendiği gibi | ✔ | `nullTutar_reddedilir` |
| WB-13 | checkDepositLimit | STANDARD ve PREMIUM için limit aşımı | İkisi de ret | Beklendiği gibi | ✔ | `deposit_limitDallari` |
| WB-14 | ensureSufficientBalance | amount > bakiye / amount < bakiye | Ret, kabul | Beklendiği gibi | ✔ | `withdraw_bakiyeDallari` |
| WB-15 | transfer | Kaynak ACTIVE değil / bakiye yetersiz / başarılı | Ret, ret, kabul | Beklendiği gibi | ✔ | `transfer_dallari` |
| WB-16 | freeze, unfreeze, close | CLOSED dalları | Üçü de ret | Beklendiği gibi | ✔ | `kapaliHesap_durumDallari` |
| WB-17 | getAccount, findAccount, getAllAccounts | Var / yok dalları | Hesap, boş Optional, istisna | Beklendiği gibi | ✔ | `hesapSorgulama_dallari` |
| WB-18 | generateAccountNumber | Benzersizlik denetimi yok | Aynı numaralı ikinci kayıt engellenir | Reddedilmedi | ✘ | `hesapNumarasi_veritabaniTekrariEngellemeli` |
| WB-19 | deposit | Kilit / @Version yok | 100 eşzamanlı 10 TL yatırma sonrası 1.000 TL | 130.0 | ✘ | `deposit_eszamanli_bakiyeTutarliOlmali` |

Kapsanmayan dal kalmadı. Buna rağmen %100 kapsama hataların hepsini göstermez: H-06, H-14 ve H-15 eksik kodun sonucudur ve var olmayan dal kapsama raporunda görünmez. WB-07 bu yüzden veritabanına dün tarihli kayıt ekleyerek, WB-19 ise 20 iş parçacığıyla çalışarak yazıldı.

## 4. TDD Uygulaması

- **Özellik:** Hesap türü yükseltme, `POST /api/accounts/{no}/upgrade`. Yalnızca ACTIVE ve STANDARD hesap, en az 1.000 TL bakiyeyle PREMIUM olur.
- **Kırmızı (Red):** Uç nokta yokken 5 test yazıldı, 4'ü başarısız oldu. Olmayan hesap testi (TDD-05), uç nokta bulunmadığı için de 404 döndüğünden bu aşamada geçti; asıl anlamını yeşil aşamada kazandı.
- **Yeşil (Green):** Servise `upgradeToPremium`, denetleyiciye `/upgrade` eklendi. 5 testin 5'i geçti.
- **Yeniden düzenleme (Refactor):** Kurallar `validateUpgrade` metoduna, alt sınır `MIN_UPGRADE_BALANCE` sabitine taşındı; durum denetimi için var olan `requireActive` kullanıldı. Testler yeşil kaldı.
- **İlgili commit'ler:**

```
4c4b97d test(red): hesap türü yükseltme için başarısız testler
6fb472f feat(green): STANDARD hesabı PREMIUM'a yükseltme uç noktası
9fd54a4 refactor: yükseltme kurallarını ayrı metoda ve sabite taşı
```

Kırmızı aşamanın çıktısı:

```
[ERROR]   HesapYukseltmeTddTest.upgrade_dondurulmusHesap_409:61 Status expected:<409> but was:<404>
[ERROR]   HesapYukseltmeTddTest.upgrade_premiumHesap_409:68 Status expected:<409> but was:<404>
[ERROR]   HesapYukseltmeTddTest.upgrade_sinirBakiyeyle_premiumOlur:43 Status expected:<200> but was:<404>
[ERROR]   HesapYukseltmeTddTest.upgrade_yetersizBakiye_422:52 Status expected:<422> but was:<404>
[ERROR] Tests run: 5, Failures: 4, Errors: 0, Skipped: 0
```

## 5. BDD Senaryoları

| Feature dosyası | Senaryo (örneklerle) | Açıklama | Geçen | Hata yakalayan |
|---|---|---|---|---|
| `faiz.feature` | 7 | Aylık faiz | 4 | 3 |
| `hesap_acma.feature` | 6 | Hesap açma | 5 | 1 |
| `hesap_durumu.feature` | 7 | Hesap durumu yönetimi | 5 | 2 |
| `islem_gecmisi.feature` | 4 | İşlem geçmişi | 2 | 2 |
| `ornek_senaryo.feature` (şablondan) | 2 | Para Yatırma İşlemi | 2 | 0 |
| `para_cekme.feature` | 7 | Para çekme | 4 | 3 |
| `transfer.feature` | 7 | Hesaplar arası transfer | 5 | 2 |

Adımlar `HesapAdimlari.java` içindedir. Müşteriler adlarıyla anılır, her senaryo kendi hesabını açar. Ret adımı yalnızca hatanın oluşmasına değil, doğru nedenle oluşmasına da bakar.

## 6. Entegrasyon ve API Testleri

MockMvc testleri:

| Test ID | Metot | Endpoint ve durum | Beklenen kod | Gerçekleşen kod | Sonuç |
|---|---|---|---|---|---|
| API-01 | GET | /api/accounts/{no}, olmayan hesap | 404 | 200 | ✘ |
| API-02 | GET | /api/accounts/{no}, var olan hesap | 200 | 200 | ✔ |
| API-03 | POST | /api/accounts, geçerli istek | 201 | 201 | ✔ |
| API-04 | POST | /api/accounts, geçersiz tür ve bozuk JSON | 400 | 400 | ✔ |
| API-05 | POST | /api/accounts, negatif başlangıç bakiyesi | 400 | 201 | ✘ |
| API-06 | GET | /api/accounts | 200 | 200 | ✔ |
| API-07 | POST | /deposit, aktif hesap | 200 | 200 | ✔ |
| API-08 | POST | /deposit, eksik ve negatif tutar | 400 | 400 | ✔ |
| API-09 | POST | /deposit, olmayan hesap | 404 | 404 | ✔ |
| API-10 | POST | /deposit, dondurulmuş hesap | 409 | 409 | ✔ |
| API-11 | POST | /deposit, limit aşımı | 422 | 422 | ✔ |
| API-12 | POST | /deposit, tutar 0 | 400 | 200 | ✘ |
| API-13 | POST | /withdraw, yeterli bakiye | 200 | 200 | ✔ |
| API-14 | POST | /withdraw, yetersiz bakiye ve günlük limit aşımı | 422 | 422 | ✔ |
| API-15 | POST | /withdraw, tutar 0 / olmayan hesap | 400 / 404 | 400 / 404 | ✔ |
| API-16 | POST | /withdraw, dondurulmuş hesap | 409 | 200 | ✘ |
| API-17 | POST | /freeze ve /unfreeze, geçerli geçiş | 200 | 200 | ✔ |
| API-18 | POST | /unfreeze aktif hesap, /freeze ve /close kapalı hesap | 409 | 409 | ✔ |
| API-19 | POST | /freeze, /unfreeze, /close, /interest, olmayan hesap | 404 | 404 | ✔ |
| API-20 | POST | /close, bakiyesi olan hesap | 409 | 200 | ✘ |
| API-21 | POST | /interest, aktif / dondurulmuş hesap | 200 / 409 | 200 / 409 | ✔ |
| API-22 | GET | /transactions, mevcut / olmayan hesap | 200 / 404 | 200 / 404 | ✔ |
| API-23 | POST | /api/transactions/transfer, geçerli istek | 200 | 200 | ✔ |
| API-24 | POST | /transfer, tutar 0 ve eksik alan | 400 | 400 | ✔ |
| API-25 | POST | /transfer, olmayan hesap | 404 | 404 | ✔ |
| API-26 | POST | /transfer, yetersiz bakiye | 422 | 422 | ✔ |
| API-27 | POST | /transfer, kaynak dondurulmuş | 409 | 409 | ✔ |
| API-28 | POST | /transfer, hedef dondurulmuş | 409 | 200 | ✘ |
| API-29 | POST | /transfer, aynı hesaba | 400 | 200 | ✘ |
| API-30 | GET | /api/transactions/{no}, mevcut / olmayan hesap | 200 / 404 | 200 / 404 | ✔ |

**Postman:** `docs/postman/bankaccount.postman_collection.json` iki klasörden oluşur. Kabul klasöründeki 27 isteğin tamamı geçti. İkinci klasör H-01 ile H-13 arasındaki hatalardan HTTP üzerinden görülebilen 12'sini yakalar. Hesap numaraları ortam değişkeniyle taşınır. İstek bazında sonuç: `docs/postman/yerel-sonuc.md`. Bu sonuç, koleksiyonun istek ve doğrulama betiklerini çalıştıran küçük bir Node.js betiğiyle alındı.

## 7. Performans Testi Sonuçları

Plan `performans/bankaccount-yuk-testi.jmx` dosyasındadır. İki senaryo sırayla 60'ar saniye çalışır: 50 kullanıcı aynı hesaba 10 TL yatırıp bakiye sorgular, ardından 20 kullanıcı iki hesap arasında karşılıklı 1 TL gönderir. İstekler arasında 200 ms bekleme vardır. Plan sonunda bakiyeler beklenen toplamla karşılaştırılır.

### 7.1 Yerel ölçüm

| Senaryo | Kullanıcı | İstek | Ort. (ms) | 90p (ms) | İstek/sn | Hata % |
|---|---|---|---|---|---|---|
| Para yatır (aynı hesap) | 50 | 6988 | 1.9 | 3 | 116.9 | 0.00 |
| Bakiye sorgula | 50 | 6951 | 1.1 | 2 | 116.7 | 0.00 |
| Transfer A-B | 20 | 2795 | 1.6 | 2 | 46.7 | 2.40 |
| Transfer B-A | 20 | 2784 | 1.7 | 2 | 46.7 | 3.70 |

```
Basarili yatirma sayisi : 6988
Beklenen bakiye (n x 10): 69880.0
Gerceklesen bakiye      : 25420.0
Kayip tutar             : 44460.0
Basarili transfer sayisi: 5409
Beklenen A + B          : 200000.0
Gerceklesen A + B       : 200014.0
Fark                    : 14.0
```

![JMeter özeti](img/jmeter-ozet.png)

**Yorum:**

- **Hız:** Yanıt süreleri birkaç milisaniye, bu yükte darboğaz görülmedi. İstemci ve sunucu aynı bilgisayarda olduğu için ağ gecikmesi içermez.
- **Tutarlılık:** Yatırma isteklerinin hepsi başarılı döndüğü halde beklenen bakiyenin büyük bölümü kayboldu (H-14). İki istek aynı eski bakiyeyi okuyor, sonra yazan öncekinin sonucunu siliyor.
- **Transfer:** İki hesabın toplamı da sabit kalmadı. Ayrıca karşılıklı transferlerin bir kısmı 500 döndü; uygulama günlüğünde neden olarak veritabanı kilitlenmesi (deadlock) görünüyor. Bu istekler geri alındığından ayrı bir hata olarak değil, gözlem olarak yazıldı.
- **Hata yüzdesi yanıltıcıdır:** Yatırma senaryosunda hata oranı %0 iken para kaybı vardır. Yalnızca yanıt koduna bakan bir yük testi bu hatayı kaçırırdı.

### 7.2 Canlı servis ölçümü

Aynı plan 18 Aralık 2026'da `lab.mykucukkara.com` üzerindeki kişisel örneğe karşı, kullanıcı sayıları aynı, istekler arası bekleme 500 ms olacak şekilde çalıştırıldı. Servis adresi token içerdiği için sonuç dosyalarına yazılmadı.

| Senaryo | Kullanıcı | İstek | Ort. (ms) | 90p (ms) | İstek/sn | Hata % |
|---|---|---|---|---|---|---|
| Para yatır (aynı hesap) | 50 | 2216 | 146.3 | 170 | 37.2 | 0.00 |
| Bakiye sorgula | 50 | 2188 | 140.0 | 164 | 37.3 | 0.00 |
| Transfer A-B | 20 | 887 | 142.9 | 170 | 14.9 | 0.23 |
| Transfer B-A | 20 | 877 | 142.6 | 161 | 14.9 | 1.25 |

```
Basarili yatirma sayisi : 2216
Beklenen bakiye (n x 10): 22160.0
Gerceklesen bakiye      : 20320.0
Kayip tutar             : 1840.0
Basarili transfer sayisi: 1751
Beklenen A + B          : 200000.0
Gerceklesen A + B       : 199999.0
Fark                    : -1.0
```

- **Yanıt süresi:** Ortalamalar 140-146 ms, yerelde 1-2 ms idi. Farkın içinde ağ gecikmesi ve sunucunun kendi süresi birlikte vardır; bu ölçüm ikisini ayırmaz. En uzun istek 1,8 saniye sürdü.
- **Tutarlılık:** H-14 canlıda da görüldü. 2.216 yatırmanın hepsi 200 döndü, ama 22.160 TL yerine 20.320 TL birikti: 1.840 TL (%8,3) kayıp. Yereldeki kayıp oranı %63,6 idi; orada saniyedeki yatırma sayısı yaklaşık üç kat fazlaydı.
- **Transfer:** 1.764 transferin 13'ü 500 döndü ve iki hesabın toplamı 1 TL eksildi. Yerelde aynı belirtinin nedeni veritabanı kilitlenmesiydi; canlı sunucunun günlüğüne erişim olmadığından burada neden doğrulanmadı.

**Canlı kabul testi:** Postman koleksiyonu da aynı örnekte çalıştırıldı. 27 kabul isteğinin tamamı geçti, hata klasörü yereldeki 12 hatanın aynısını yakaladı. İstek bazında sonuç: `docs/postman/canli-sonuc.md`.

## 8. CI/CD Pipeline

Şablonun `.github/workflows/ci.yml` dosyası değiştirilmeden kullanıldı. `hata` etiketi olmayan 119 test geçmek zorundadır; `hata` etiketli 42 test ayrı adımda çalışır ve pipeline'ı kırmızıya çevirmez.

İlk çalışma yeşil tamamlandı: https://github.com/BaturalpErsr/bil002-bankaccount-24010903031/actions/runs/50343884443 . Sayfadaki tek "exit code 1" notu, kırmızı olması beklenen `hata` adımından gelir.

Summary sayfasındaki `@hata` özeti (çalışma günlüğünden):

```
@hata testleri: toplam=42, kirmizi=42
```

![GitHub Actions çalışması](img/ci-pipeline.png)

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi teknikle bulundu | Etki |
|---|---|---|---|
| H-01 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | EP, BVA | Yüksek |
| H-02 | 0 TL yatırma kabul ediliyor | BVA, EP | Orta |
| H-03 | Çekimde hesap durumu denetlenmiyor | EP, API, BDD | Yüksek |
| H-04 | Bakiyenin tamamı çekilemiyor | BVA | Orta |
| H-05 | PREMIUM günlük limiti kapsayıcı değil | BVA | Orta |
| H-06 | Günlük limit her gün sıfırlanmıyor | Beyaz kutu | Yüksek |
| H-07 | Transferde hedef hesabın durumu denetlenmiyor | Karar tablosu | Yüksek |
| H-08 | Aynı hesaba transfer yapılabiliyor | Karar tablosu | Yüksek |
| H-09 | Dondurulmuş hesap yeniden dondurulabiliyor | Durum geçişi | Orta |
| H-10 | Bakiyesi olan hesap kapatılabiliyor | Durum geçişi | Kritik |
| H-11 | Faizde kuruşlar kayboluyor | EP, beyaz kutu | Kritik |
| H-12 | Reddedilen denemeler için FAILED kaydı oluşmuyor | EP, BDD | Düşük |
| H-13 | Olmayan hesap sorgusu 200 dönüyor | API | Orta |
| H-14 | Eşzamanlı işlemlerde bakiye güncellemesi kayboluyor | Performans, beyaz kutu | Kritik |
| H-15 | Hesap numarasının benzersizliği garanti edilmiyor | Beyaz kutu | Düşük |

**H-01: Negatif başlangıç bakiyesiyle hesap açılabiliyor** (Yüksek)

- İhlal edilen gereksinim: R-1.4
- Yeniden üretme: STANDARD hesabı -500 TL ile aç
- Beklenen: Reddedilir (400)
- Gerçekleşen: Hesap -500 TL bakiyeyle açılıyor (201)
- Yakalayan test: `AccountServiceBlackBoxTest.createAccount_negatifBakiye_reddedilmeli`

**H-02: 0 TL yatırma kabul ediliyor** (Orta)

- İhlal edilen gereksinim: R-2.2
- Yeniden üretme: Aktif hesaba 0 TL yatır
- Beklenen: Reddedilir (400)
- Gerçekleşen: 200 dönüyor, SUCCESS kaydı oluşuyor. Koşul `amount < 0`, olması gereken `<= 0`
- Yakalayan test: `AccountServiceBlackBoxTest.deposit_sifirTL_sinirDegeri`

**H-03: Çekimde hesap durumu denetlenmiyor** (Yüksek)

- İhlal edilen gereksinim: R-3.3
- Yeniden üretme: 1.000 TL bakiyeli hesabı dondur, 100 TL çek
- Beklenen: Reddedilir (409)
- Gerçekleşen: Dondurulmuş hesaptan para çıkıyor (200). Kapalı hesapta 409 yerine 422 dönüyor
- Yakalayan test: `AccountServiceBlackBoxTest.withdraw_dondurulmusHesap_reddedilmeli`

**H-04: Bakiyenin tamamı çekilemiyor** (Orta)

- İhlal edilen gereksinim: R-3.4
- Yeniden üretme: 1.000 TL bakiyeden 1.000 TL çek
- Beklenen: Kabul, bakiye 0
- Gerçekleşen: Yetersiz bakiye hatası (422). Koşul `>=`, olması gereken `>`
- Yakalayan test: `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli`

**H-05: PREMIUM günlük limiti kapsayıcı değil** (Orta)

- İhlal edilen gereksinim: Bölüm 3, R-3.5
- Yeniden üretme: PREMIUM hesaptan tam 20.000 TL çek
- Beklenen: Kabul
- Gerçekleşen: Limit aşımı (422). STANDARD dalı `>`, PREMIUM dalı `>=` kullanıyor
- Yakalayan test: `AccountServiceBlackBoxTest.withdraw_premiumGunlukLimitTam_kabulEdilmeli`

**H-06: Günlük limit her gün sıfırlanmıyor** (Yüksek)

- İhlal edilen gereksinim: Bölüm 3, G-6, R-3.5
- Yeniden üretme: Dün tarihli 5.000 TL çekim kaydı ekle, bugünkü toplamı sorgula
- Beklenen: Bugünkü toplam 0
- Gerçekleşen: 5.000 TL. Sorguda tarih filtresi yok, limit ömür boyu toplamla karşılaştırılıyor
- Yakalayan test: `AccountServiceWhiteBoxTest.withdraw_dunkuCekim_bugunkuLimitiEtkilememeli`

**H-07: Transferde hedef hesabın durumu denetlenmiyor** (Yüksek)

- İhlal edilen gereksinim: R-4.3
- Yeniden üretme: Hedef hesabı dondur ya da kapat, 100 TL gönder
- Beklenen: Reddedilir (409)
- Gerçekleşen: Para dondurulmuş ve kapalı hesaba geçiyor (200)
- Yakalayan test: `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli`, `KararTablosuBlackBoxTest.transfer_hedefKapali_reddedilir`

**H-08: Aynı hesaba transfer yapılabiliyor** (Yüksek)

- İhlal edilen gereksinim: R-4.4
- Yeniden üretme: Kaynak ve hedefi aynı hesap olan 100 TL transfer
- Beklenen: Reddedilir (400)
- Gerçekleşen: Kabul ediliyor (200)
- Yakalayan test: `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli`

**H-09: Dondurulmuş hesap yeniden dondurulabiliyor** (Orta)

- İhlal edilen gereksinim: R-5.1
- Yeniden üretme: Hesabı iki kez dondur
- Beklenen: İkincisi reddedilir (409)
- Gerçekleşen: İkincisi de kabul ediliyor (200)
- Yakalayan test: `DurumGecisBlackBoxTest.dondurulmus_tekrarDondurma_reddedilir`

**H-10: Bakiyesi olan hesap kapatılabiliyor** (Kritik)

- İhlal edilen gereksinim: R-7.2
- Yeniden üretme: 100 TL bakiyeli hesabı kapat
- Beklenen: Reddedilir (409)
- Gerçekleşen: Hesap kapanıyor. Kapalı hesap açılamadığı için para içeride kalıyor
- Yakalayan test: `DurumGecisBlackBoxTest.aktif_bakiyeliKapatma_reddedilir`

**H-11: Faizde kuruşlar kayboluyor** (Kritik)

- İhlal edilen gereksinim: R-8.3
- Yeniden üretme: STANDARD 1.000 TL hesaba faiz uygula
- Beklenen: Faiz 2,50, bakiye 1.002,50 TL
- Gerçekleşen: Faiz 2, bakiye 1.002,00 TL. Bakiye `longValue()` ile kesiliyor ve tam sayı bölmesi yapılıyor
- Yakalayan test: `AccountServiceBlackBoxTest.faiz_standart1000_ikiBucukTL`

**H-12: Reddedilen denemeler için FAILED kaydı oluşmuyor** (Düşük)

- İhlal edilen gereksinim: R-2.7, R-3.8, Bölüm 6
- Yeniden üretme: Limit üstü yatırma ya da bakiyeden fazla çekim dene, geçmişe bak
- Beklenen: Bir FAILED kaydı
- Gerçekleşen: Geçmiş boş
- Yakalayan test: `AccountServiceBlackBoxTest.gecmis_reddedilenYatirma_failedKaydiOlusur`

**H-13: Olmayan hesap sorgusu 200 dönüyor** (Orta)

- İhlal edilen gereksinim: R-10.2
- Yeniden üretme: `GET /api/accounts/0000000000`
- Beklenen: 404
- Gerçekleşen: 200 ve boş gövde
- Yakalayan test: `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli`

**H-14: Eşzamanlı işlemlerde bakiye güncellemesi kayboluyor** (Kritik)

- İhlal edilen gereksinim: R-2.5, R-4.6
- Yeniden üretme: Aynı hesaba 100 eşzamanlı 10 TL yatır
- Beklenen: Bakiye 1.000 TL
- Gerçekleşen: Bütün istekler başarılı, bakiye çok daha düşük. Kayıtta kilit ya da sürüm denetimi yok
- Yakalayan test: `AccountServiceWhiteBoxTest.deposit_eszamanli_bakiyeTutarliOlmali` ve JMeter planı

**H-15: Hesap numarasının benzersizliği garanti edilmiyor** (Düşük)

- İhlal edilen gereksinim: R-1.5
- Yeniden üretme: Var olan numarayla ikinci bir hesap kaydet
- Beklenen: Kayıt engellenir
- Gerçekleşen: Kayıt oluşuyor. Numara rastgele üretiliyor, tekrar denetimi ve veritabanı kısıtı yok
- Yakalayan test: `AccountServiceWhiteBoxTest.hesapNumarasi_veritabaniTekrariEngellemeli`

## 10. Sonuç ve Değerlendirme

15 hata bulundu. Teknikler birbirinin yerine geçmedi, farklı hata türlerini gösterdi:

- **Sınır değer analizi** `<` ile `<=` karışıklıklarını yakaladı: H-02, H-04, H-05. 19.999,99 TL ile yapılan bir test H-05'i göremez.
- **Karar tablosu** koşulların birleşiminden çıkan eksikleri gösterdi: H-07, H-08. Kaynak hesap denetimi çalıştığı için yalnızca onu deneyen bir test eksikliği fark etmez.
- **Durum geçiş testi** tablodaki her satırı zorunlu kıldığı için H-09 ve H-10'u buldu.
- **API testi** H-13'ü tek başına buldu. Servis katmanı doğru çalışıyor, hata denetleyicide.
- **Beyaz kutu** H-06 ve H-15'i buldu. İkisi de dışarıdan denenince bir gün beklemeyi ya da çok düşük olasılıklı bir çakışmayı gerektirir.
- **Eşzamanlı yük** H-14'ü ortaya çıkardı. Tek kullanıcıyla yapılan hiçbir test bu hatayı göstermedi.

En ciddi bulgular H-10, H-11 ve H-14'tür, çünkü doğrudan para kaybına ya da yanlış bakiyeye yol açar. Projeye yeniden başlansa eşzamanlılık testi sona bırakılmaz, en kritik hatalardan birini gösterdiği için erken yazılırdı.

<!--sayfa-->

# KISIM 2: Selenium + Cucumber (Web Otomasyonu)

### K2.1 Seçilen Uygulama

- **Site:** https://www.saucedemo.com
- **Neden seçildi:** Otomasyon alıştırması için yayımlanmış, demo hesaplarını kendisi veriyor ve öğelerinde kararlı `data-test` öznitelikleri var.
- **Test edilen akışlar:** Giriş ve çıkış, ürün sıralama, sepet, ödeme.

### K2.2 Senaryo Tablosu

| Feature dosyası | Senaryo (örneklerle) | Pozitif / Negatif | Scenario Outline? | Açıklama |
|---|---|---|---|---|
| `giris.feature` | 7 | 2 / 5 | Evet | Mağazaya giriş ve çıkış |
| `odeme.feature` | 4 | 1 / 3 | Evet | Ödeme adımı |
| `sepet.feature` | 5 | 5 / 0 | Evet | Ürün listesi ve sepet |

### K2.3 Page Object Model Yapısı

| Page sınıfı | Sorumluluğu |
|---|---|
| `BasePage` | Ortak bekleme, tıklama, yazma ve okuma metotları |
| `LoginPage` | Giriş formu ve hata kutusu |
| `ProductsPage` | Ürün listesi, sıralama, sepete ekleme, sepet rozeti, çıkış menüsü |
| `CartPage` | Sepetteki ürünler, ürün çıkarma, ödemeye geçiş |
| `CheckoutPage` | Teslimat bilgileri, tutarlar, sipariş onayı |

Adım sınıflarında (`GirisSteps`, `AlisverisSteps`) öğe konumu bulunmaz.

### K2.4 Bekleme (Wait) Stratejisi

Bütün etkileşimler `BasePage` içindeki 10 saniyelik `WebDriverWait` üzerinden geçer: okumadan önce `visibilityOfElementLocated`, tıklamadan önce `elementToBeClickable`, sayfa geçişlerinde `urlContains`, sepetten çıkarılan ürün için `invisibilityOfElementLocated`. `Thread.sleep` kullanılmadı.

### K2.5 Olası Sorunlar ve Alınan Önlemler

- **Kırılgan konum:** CSS sınıfları yerine `data-test` öznitelikleri kullanıldı. Ürün düğmesinin konumu ürün adından üretilir.
- **Zamanlama:** Sepete ekledikten sonra düğmenin "Remove" durumuna geçmesi beklenir; sonraki adım sepet güncellenmeden çalışmaz.
- **Chrome parola uyarısı:** Demo parola bilinen sızıntı listelerinde olduğu için Chrome uyarı penceresi açabilir. Bu denetim tarayıcı ayarlarından kapatıldı.
- **Senaryoların birbirini etkilemesi:** Her senaryo yeni bir tarayıcıyla başlar. Bu, koşuyu yavaşlatır ama sepet durumunun taşınmasını önler.

### K2.6 Çalıştırma Sonucu

`mvn test` çıktısı:

```
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

![Cucumber raporu](img/selenium-cucumber.png)
