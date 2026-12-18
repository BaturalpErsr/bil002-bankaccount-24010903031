Feature: Para çekme
  Müşteri bakiyesi ve günlük limiti elverdiği sürece para çekebilir (R-3.x)

  Scenario: Bakiyenin bir kısmı çekilir
    Given "Mehmet" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    When "Mehmet" hesabından 400.0 TL çekmek ister
    Then istek kabul edilir
    And "Mehmet" hesabının bakiyesi 600.0 TL olur
    And "Mehmet" hesabının son işlemi 400.0 TL tutarında SUCCESS WITHDRAWAL kaydıdır

  Scenario: Bakiyeden fazlası çekilemez
    Given "Mehmet" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    When "Mehmet" hesabından 1000.01 TL çekmek ister
    Then istek "yetersiz bakiye" nedeniyle reddedilir
    And "Mehmet" hesabının bakiyesi 1000.0 TL olur

  Scenario Outline: Günlük çekim limiti hesap türüne göre uygulanır
    Given "Mehmet" adına 40000.0 TL bakiyeli <tür> hesap açılmış
    When "Mehmet" hesabından <tutar> TL çekmek ister
    Then istek "limit aşımı" nedeniyle reddedilir
    And "Mehmet" hesabının bakiyesi 40000.0 TL olur

    Examples:
      | tür      | tutar    |
      | STANDARD | 5000.01  |
      | PREMIUM  | 20000.01 |

  # R-3.4, rapor H-04
  @hata
  Scenario: Bakiyenin tamamı çekilebilir
    Given "Mehmet" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    When "Mehmet" hesabından 1000.0 TL çekmek ister
    Then istek kabul edilir
    And "Mehmet" hesabının bakiyesi 0.0 TL olur

  # R-3.3, rapor H-03
  @hata
  Scenario: Dondurulmuş hesaptan para çekilemez
    Given "Mehmet" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    And "Mehmet" hesabı dondurulmuş
    When "Mehmet" hesabından 100.0 TL çekmek ister
    Then istek "hesap durumu" nedeniyle reddedilir
    And "Mehmet" hesabının bakiyesi 1000.0 TL olur

  # Bölüm 3 ve R-3.5, rapor H-05
  @hata
  Scenario: PREMIUM müşteri günlük limitinin tamamını kullanabilir
    Given "Mehmet" adına 40000.0 TL bakiyeli PREMIUM hesap açılmış
    When "Mehmet" hesabından 20000.0 TL çekmek ister
    Then istek kabul edilir
    And "Mehmet" hesabının bakiyesi 20000.0 TL olur
