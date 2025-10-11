<?php

namespace TourGuidePro\Admin;

require_once __DIR__ . '/../vendor/autoload.php';

// Start session
session_start();

// Load configuration
$config = require __DIR__ . '/../config.php';

// Get the current request URI
$requestUri = $_SERVER['REQUEST_URI'] ?? '/';
$requestMethod = $_SERVER['REQUEST_METHOD'] ?? 'GET';

// Remove query string from URI
$path = parse_url($requestUri, PHP_URL_PATH);

// Route the request
try {
    $router = new Router();
    $router->dispatch($path, $requestMethod);
} catch (\Exception $e) {
    // Handle routing errors
    http_response_code(500);
    echo json_encode(['error' => 'Internal server error']);
}

class Application
{
    public function run(): void
    {
        echo "TourGuide Pro Admin Dashboard";
    }
}
