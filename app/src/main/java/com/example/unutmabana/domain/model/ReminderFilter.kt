package com.example.unutmabana.domain.model

/**
 * Hatırlatıcı filtre seçenekleri
 */
enum class ReminderFilter {
    ALL,        // Tüm hatırlatıcılar
    ACTIVE,     // Aktif hatırlatıcılar
    UPCOMING,   // Yaklaşan hatırlatıcılar
    COMPLETED   // Tamamlanmış hatırlatıcılar
}