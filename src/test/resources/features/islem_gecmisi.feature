Feature: İşlem geçmişi
  Müşteri başarılı ve reddedilen tüm denemelerini görebilir (R-9.x, Bölüm 6)

  Scenario: En yeni işlem ilk sırada görünür
    Given "Can" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    When "Can" hesabına 300.0 TL yatırmak ister
    And "Can" hesabından 50.0 TL çekmek ister
    Then "Can" işlem geçmişinde 2 kayıt vardır
    And "Can" hesabının son işlemi 50.0 TL tutarında SUCCESS WITHDRAWAL kaydıdır

  Scenario: Durum değişiklikleri işlem kaydı oluşturmaz
    Given "Can" adına 0.0 TL bakiyeli STANDARD hesap açılmış
    When "Can" hesabı için dondurma işlemi istenir
    And "Can" hesabı için çözme işlemi istenir
    And "Can" hesabı için kapatma işlemi istenir
    Then "Can" işlem geçmişinde 0 kayıt vardır

  # R-2.7, rapor H-12
  @hata
  Scenario: Limit aşan yatırma denemesi geçmişe FAILED olarak yazılır
    Given "Can" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    When "Can" hesabına 10000.01 TL yatırmak ister
    Then istek "limit aşımı" nedeniyle reddedilir
    And "Can" hesabının son işlemi 10000.01 TL tutarında FAILED DEPOSIT kaydıdır

  # R-2.2, rapor H-02
  @hata
  Scenario: Sıfır liralık yatırma kabul edilmez
    Given "Can" adına 1000.0 TL bakiyeli STANDARD hesap açılmış
    When "Can" hesabına 0.0 TL yatırmak ister
    Then istek "geçersiz bilgi" nedeniyle reddedilir
