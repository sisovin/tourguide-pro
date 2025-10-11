<?php

namespace TourGuidePro\Admin\Controllers;

use TourGuidePro\Admin\Models\ApiClient;

/**
 * Base controller class for admin dashboard
 */
abstract class BaseController
{
    protected ApiClient $apiClient;
    protected array $config;

    public function __construct()
    {
        $this->config = require __DIR__ . '/../../config.php';
        $this->apiClient = new ApiClient($this->config);
    }

    /**
     * Render a view template
     */
    protected function render(string $view, array $data = []): void
    {
        $viewFile = __DIR__ . '/../Views/' . $view . '.php';

        if (!file_exists($viewFile)) {
            throw new \RuntimeException("View file not found: $viewFile");
        }

        // Extract data to make variables available in template
        extract($data);

        // Include the template
        require $viewFile;
    }

    /**
     * Check if user is authenticated as admin
     */
    protected function requireAdmin(): void
    {
        session_start();

        if (!isset($_SESSION['admin_token']) || !isset($_SESSION['admin_user'])) {
            header('Location: /admin/login');
            exit;
        }

        // Verify token is still valid
        if (!$this->apiClient->verifyToken($_SESSION['admin_token'])) {
            session_destroy();
            header('Location: /admin/login');
            exit;
        }
    }

    /**
     * Get current admin user
     */
    protected function getCurrentAdmin(): array
    {
        return $_SESSION['admin_user'] ?? [];
    }

    /**
     * Redirect with flash message
     */
    protected function redirectWithMessage(string $url, string $message, string $type = 'success'): void
    {
        $_SESSION['flash_message'] = $message;
        $_SESSION['flash_type'] = $type;
        header("Location: $url");
        exit;
    }

    /**
     * Get flash message and clear it
     */
    protected function getFlashMessage(): ?array
    {
        if (isset($_SESSION['flash_message'])) {
            $message = [
                'message' => $_SESSION['flash_message'],
                'type' => $_SESSION['flash_type'] ?? 'info'
            ];

            unset($_SESSION['flash_message'], $_SESSION['flash_type']);
            return $message;
        }

        return null;
    }
}
