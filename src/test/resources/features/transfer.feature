Feature: Hesaplar arası transfer
  Para yalnızca iki farklı ve aktif hesap arasında taşınır (R-4.x)

  Background:
    Given "Ali" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    And "Veli" adına 0.0 TL bakiyeli PREMIUM hesap açılmış

  Scenario Outline: Yeterli bakiyeyle transfer yapılır
    When "Ali" hesabından "Veli" hesabına <tutar> TL göndermek ister
    Then istek kabul edilir
    And "Ali" hesabının bakiyesi <kalan> TL olur
    And "Veli" hesabının bakiyesi <tutar> TL olur
    And "Ali" hesabının son işlemi <tutar> TL tutarında SUCCESS TRANSFER kaydıdır
    And "Veli" hesabının son işlemi <tutar> TL tutarında SUCCESS TRANSFER kaydıdır

    Examples:
      | tutar  | kalan  |
      | 0.01   | 999.99 |
      | 250.0  | 750.0  |
      | 1000.0 | 0.0    |

  Scenario: Yetersiz bakiyeyle transfer yapılamaz
    When "Ali" hesabından "Veli" hesabına 1000.01 TL göndermek ister
    Then istek "yetersiz bakiye" nedeniyle reddedilir
    And "Ali" hesabının bakiyesi 1000.0 TL olur
    And "Veli" hesabının bakiyesi 0.0 TL olur

  Scenario: Olmayan hesaba transfer yapılamaz
    When "Ali" hesabından "Hayali Müşteri" hesabına 100.0 TL göndermek ister
    Then istek "hesap bulunamadı" nedeniyle reddedilir
    And "Ali" hesabının bakiyesi 1000.0 TL olur

  # R-4.3, rapor H-07
  @hata
  Scenario: Kapalı hesaba transfer yapılamaz
    Given "Veli" hesabı kapatılmış
    When "Ali" hesabından "Veli" hesabına 100.0 TL göndermek ister
    Then istek "hesap durumu" nedeniyle reddedilir

  # R-4.4, rapor H-08
  @hata
  Scenario: Müşteri kendi hesabına transfer yapamaz
    When "Ali" hesabından "Ali" hesabına 100.0 TL göndermek ister
    Then istek "geçersiz bilgi" nedeniyle reddedilir
