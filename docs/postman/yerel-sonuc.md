# Postman koleksiyonu sonucu

Tarih: 18.12.2026 18:38:04. Doğrulama: 58 geçti, 14 kaldı.

## 1 Kabul testleri

| İstek | Metot | Kod | Doğrulamalar |
|---|---|---|---|
| Hesap aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| Hedef hesap aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| Tüm hesapları listele | GET | 200 | ✔ Durum kodu 200 |
| Hesap sorgula | GET | 200 | ✔ Durum kodu 200; ✔ Bakiye 1000 |
| Geçersiz hesap türü | POST | 400 | ✔ Durum kodu 400 |
| Para yatır | POST | 200 | ✔ Durum kodu 200; ✔ Bakiye 1500 |
| Negatif tutar yatır | POST | 400 | ✔ Durum kodu 400 |
| Limit üstü yatır | POST | 422 | ✔ Durum kodu 422 |
| Olmayan hesaba yatır | POST | 404 | ✔ Durum kodu 404 |
| Para çek | POST | 200 | ✔ Durum kodu 200; ✔ Bakiye 1300 |
| Bakiyeden fazla çek | POST | 422 | ✔ Durum kodu 422 |
| Transfer yap | POST | 200 | ✔ Durum kodu 200 |
| Hedef bakiyesini doğrula | GET | 200 | ✔ Durum kodu 200; ✔ Bakiye 300 |
| Olmayan hesaba transfer | POST | 404 | ✔ Durum kodu 404 |
| İşlem geçmişi | GET | 200 | ✔ Durum kodu 200; ✔ Son işlem TRANSFER |
| İşlem geçmişi (alternatif yol) | GET | 200 | ✔ Durum kodu 200 |
| Olmayan hesabın geçmişi | GET | 404 | ✔ Durum kodu 404 |
| Hesabı dondur | POST | 200 | ✔ Durum kodu 200; ✔ Durum FROZEN |
| Dondurulmuş hesaba yatır | POST | 409 | ✔ Durum kodu 409 |
| Dondurulmuş hesaba faiz | POST | 409 | ✔ Durum kodu 409 |
| Dondurmayı kaldır | POST | 200 | ✔ Durum kodu 200; ✔ Durum ACTIVE |
| Aktif hesabı çöz | POST | 409 | ✔ Durum kodu 409 |
| Faiz hesabı aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| Faiz uygula | POST | 200 | ✔ Durum kodu 200; ✔ Bakiye 12030 |
| Boş hesap aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| Boş hesabı kapat | POST | 200 | ✔ Durum kodu 200; ✔ Durum CLOSED |
| Kapalı hesabı kapat | POST | 409 | ✔ Durum kodu 409 |

## 2 Hata yakalayan testler (başarısız olması beklenir)

| İstek | Metot | Kod | Doğrulamalar |
|---|---|---|---|
| H-01 Negatif başlangıç bakiyesi | POST | 201 | ✘ Durum kodu 400 (gerçekleşen 201) |
| Hazırlık: hesap aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| H-02 Sıfır tutar yatırma | POST | 200 | ✘ Durum kodu 400 (gerçekleşen 200) |
| Hazırlık: donacak hesap aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| Hazırlık: dondur | POST | 200 | ✔ Durum kodu 200 |
| H-03 Dondurulmuş hesaptan çekim | POST | 200 | ✘ Durum kodu 409 (gerçekleşen 200) |
| H-07 Dondurulmuş hesaba transfer | POST | 200 | ✘ Durum kodu 409 (gerçekleşen 200) |
| H-09 Dondurulmuş hesabı tekrar dondurma | POST | 200 | ✘ Durum kodu 409 (gerçekleşen 200) |
| H-08 Aynı hesaba transfer | POST | 200 | ✘ Durum kodu 400 (gerçekleşen 200) |
| Hazırlık: çekim hesabı aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| H-04 Tam bakiye çekimi | POST | 422 | ✘ Durum kodu 200 (gerçekleşen 422); ✘ Bakiye 0 (gerçekleşen undefined) |
| Hazırlık: PREMIUM hesap aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| H-05 PREMIUM tam günlük limit | POST | 422 | ✘ Durum kodu 200 (gerçekleşen 422); ✘ Bakiye 10000 (gerçekleşen undefined) |
| Hazırlık: kapatılacak hesap aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| H-10 Bakiyeli hesabı kapatma | POST | 200 | ✘ Durum kodu 409 (gerçekleşen 200) |
| Hazırlık: faiz hesabı aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| H-11 Kuruşlu faiz | POST | 200 | ✔ Durum kodu 200; ✘ Bakiye 1002.5 (gerçekleşen 1002) |
| Hazırlık: geçmiş hesabı aç | POST | 201 | ✔ Durum kodu 201; ✔ Durum ACTIVE |
| Hazırlık: limit üstü yatırma | POST | 422 | ✔ Durum kodu 422 |
| H-12 FAILED kaydı | GET | 200 | ✔ Durum kodu 200; ✘ Bir FAILED kaydı var (gerçekleşen 0) |
| H-13 Olmayan hesabı sorgulama | GET | 200 | ✘ Durum kodu 404 (gerçekleşen 200) |
