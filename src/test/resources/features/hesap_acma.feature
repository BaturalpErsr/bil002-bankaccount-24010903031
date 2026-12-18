Feature: Hesap açma
  Banka yalnızca geçerli bilgilerle yeni hesap açar (R-1.x)

  Scenario Outline: Geçerli bilgilerle hesap açılır
    When "Ayşe" adına <bakiye> TL ile <tür> hesap açılmak istenir
    Then istek kabul edilir
    And "Ayşe" hesabı ACTIVE durumundadır
    And "Ayşe" hesabının bakiyesi <bakiye> TL olur
    And "Ayşe" işlem geçmişinde 0 kayıt vardır

    Examples:
      | tür      | bakiye  |
      | STANDARD | 0.0     |
      | STANDARD | 1500.75 |
      | PREMIUM  | 20000.0 |

  Scenario: Tanımsız hesap türü kabul edilmez
    When "Ayşe" adına 100.0 TL ile GOLD hesap açılmak istenir
    Then istek "geçersiz bilgi" nedeniyle reddedilir

  Scenario: İsimsiz hesap açılamaz
    When "" adına 100.0 TL ile STANDARD hesap açılmak istenir
    Then istek "geçersiz bilgi" nedeniyle reddedilir

  # R-1.4, rapor H-01
  @hata
  Scenario: Eksi bakiyeyle hesap açılamaz
    When "Ayşe" adına -250.0 TL ile STANDARD hesap açılmak istenir
    Then istek "geçersiz bilgi" nedeniyle reddedilir
