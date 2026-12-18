Feature: Hesap durumu yönetimi
  Hesaplar dondurulabilir, çözülebilir ve bakiyesi sıfırsa kapatılabilir (R-5.x, R-6.x, R-7.x)

  Scenario: Dondurulan hesap çözüldüğünde bakiyesi korunur
    Given "Zeynep" adına 750.0 TL bakiyeli STANDARD hesap açılmış
    And "Zeynep" hesabı dondurulmuş
    When "Zeynep" hesabı için çözme işlemi istenir
    Then istek kabul edilir
    And "Zeynep" hesabı ACTIVE durumundadır
    And "Zeynep" hesabının bakiyesi 750.0 TL olur

  Scenario: Bakiyesi sıfır olan hesap kapatılır
    Given "Zeynep" adına 0.0 TL bakiyeli STANDARD hesap açılmış
    When "Zeynep" hesabı için kapatma işlemi istenir
    Then istek kabul edilir
    And "Zeynep" hesabı CLOSED durumundadır

  Scenario Outline: Kapalı hesap başka duruma geçemez
    Given "Zeynep" adına 0.0 TL bakiyeli STANDARD hesap açılmış
    And "Zeynep" hesabı kapatılmış
    When "Zeynep" hesabı için <işlem> işlemi istenir
    Then istek "hesap durumu" nedeniyle reddedilir
    And "Zeynep" hesabı CLOSED durumundadır

    Examples:
      | işlem    |
      | dondurma |
      | çözme    |
      | kapatma  |

  # R-5.1, rapor H-09
  @hata
  Scenario: Dondurulmuş hesap yeniden dondurulamaz
    Given "Zeynep" adına 100.0 TL bakiyeli STANDARD hesap açılmış
    And "Zeynep" hesabı dondurulmuş
    When "Zeynep" hesabı için dondurma işlemi istenir
    Then istek "hesap durumu" nedeniyle reddedilir

  # R-7.2, rapor H-10
  @hata
  Scenario: İçinde para olan hesap kapatılamaz
    Given "Zeynep" adına 500.0 TL bakiyeli STANDARD hesap açılmış
    When "Zeynep" hesabı için kapatma işlemi istenir
    Then istek "hesap durumu" nedeniyle reddedilir
    And "Zeynep" hesabı ACTIVE durumundadır
