Feature: Aylık faiz
  Aktif hesaplara türüne göre aylık faiz eklenir ve kuruşa yuvarlanır (R-8.x)

  Scenario Outline: Tam liraya denk gelen faiz doğru eklenir
    Given "Fatma" adına <bakiye> TL bakiyeli <tür> hesap açılmış
    When "Fatma" hesabı için faiz işlemi istenir
    Then istek kabul edilir
    And "Fatma" hesabının bakiyesi <yeni> TL olur
    And "Fatma" hesabının son işlemi <faiz> TL tutarında SUCCESS INTEREST kaydıdır

    Examples:
      | tür      | bakiye  | faiz | yeni    |
      | STANDARD | 12000.0 | 30.0 | 12030.0 |
      | PREMIUM  | 2400.0  | 10.0 | 2410.0  |
      | STANDARD | 0.0     | 0.0  | 0.0     |

  Scenario: Dondurulmuş hesaba faiz işlemez
    Given "Fatma" adına 12000.0 TL bakiyeli STANDARD hesap açılmış
    And "Fatma" hesabı dondurulmuş
    When "Fatma" hesabı için faiz işlemi istenir
    Then istek "hesap durumu" nedeniyle reddedilir
    And "Fatma" hesabının bakiyesi 12000.0 TL olur

  # R-8.3 örnek tablosu, rapor H-11
  @hata
  Scenario Outline: Kuruşlu faiz yuvarlanarak eklenir
    Given "Fatma" adına <bakiye> TL bakiyeli <tür> hesap açılmış
    When "Fatma" hesabı için faiz işlemi istenir
    Then "Fatma" hesabının bakiyesi <yeni> TL olur

    Examples:
      | tür      | bakiye | yeni    |
      | STANDARD | 1000.0 | 1002.50 |
      | PREMIUM  | 1000.0 | 1004.17 |
      | PREMIUM  | 2500.5 | 2510.92 |
