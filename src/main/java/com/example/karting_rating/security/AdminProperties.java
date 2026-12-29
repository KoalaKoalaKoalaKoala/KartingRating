package com.example.karting_rating.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** First admin account, read from APP_ADMIN_EMAIL and APP_ADMIN_PASSWORD. */
@ConfigurationProperties("app.admin")
record AdminProperties(String email, String password) {
}
