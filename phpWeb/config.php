<?php

return [
    'api_base_url' => getenv('API_BASE_URL') ?: 'http://localhost:8080',
    'admin_email' => getenv('ADMIN_EMAIL') ?: 'admin@tourguidepro.com',
    'admin_password' => getenv('ADMIN_PASSWORD') ?: 'admin123',
    'session_lifetime' => 3600, // 1 hour
    'items_per_page' => 50,
];
