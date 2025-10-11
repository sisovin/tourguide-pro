<?php

namespace TourGuidePro\Admin\Models;

/**
 * API client for communicating with the backend
 */
class ApiClient
{
    private string $baseUrl;
    private ?string $token = null;

    public function __construct(array $config)
    {
        $this->baseUrl = $config['api_base_url'] ?? 'http://localhost:8080';
    }

    /**
     * Set authentication token
     */
    public function setToken(string $token): void
    {
        $this->token = $token;
    }

    /**
     * Login as admin
     */
    public function adminLogin(string $email, string $password): array
    {
        return $this->post('/auth/admin/login', [
            'email' => $email,
            'password' => $password
        ]);
    }

    /**
     * Verify token validity
     */
    public function verifyToken(string $token): bool
    {
        try {
            $response = $this->get('/auth/verify', [], $token);
            return isset($response['valid']) && $response['valid'] === true;
        } catch (\Exception $e) {
            return false;
        }
    }

    /**
     * Get users with pagination
     */
    public function getUsers(int $page = 1, int $limit = 50): array
    {
        return $this->get("/admin/users?page=$page&limit=$limit");
    }

    /**
     * Get tours for moderation
     */
    public function getToursForModeration(int $page = 1, int $limit = 50, ?string $status = null): array
    {
        $query = "page=$page&limit=$limit";
        if ($status) {
            $query .= "&status=$status";
        }
        return $this->get("/admin/tours?$query");
    }

    /**
     * Moderate a tour
     */
    public function moderateTour(string $tourId, string $action, ?string $reason = null): array
    {
        return $this->put("/admin/tours/$tourId/moderate", [
            'action' => $action,
            'reason' => $reason
        ]);
    }

    /**
     * Get bookings for admin
     */
    public function getBookings(int $page = 1, int $limit = 50, ?string $status = null): array
    {
        $query = "page=$page&limit=$limit";
        if ($status) {
            $query .= "&status=$status";
        }
        return $this->get("/admin/bookings?$query");
    }

    /**
     * Get platform statistics
     */
    public function getPlatformStats(): array
    {
        return $this->get('/admin/stats');
    }

    /**
     * Make GET request
     */
    private function get(string $endpoint, array $params = [], ?string $overrideToken = null): array
    {
        $url = $this->baseUrl . $endpoint;
        if (!empty($params)) {
            $url .= '?' . http_build_query($params);
        }

        return $this->makeRequest('GET', $url, [], $overrideToken);
    }

    /**
     * Make POST request
     */
    private function post(string $endpoint, array $data = []): array
    {
        $url = $this->baseUrl . $endpoint;
        return $this->makeRequest('POST', $url, $data);
    }

    /**
     * Make PUT request
     */
    private function put(string $endpoint, array $data = []): array
    {
        $url = $this->baseUrl . $endpoint;
        return $this->makeRequest('PUT', $url, $data);
    }

    /**
     * Make HTTP request
     */
    private function makeRequest(string $method, string $url, array $data = [], ?string $overrideToken = null): array
    {
        $ch = curl_init();

        $headers = ['Content-Type: application/json'];

        $token = $overrideToken ?? $this->token;
        if ($token) {
            $headers[] = 'Authorization: Bearer ' . $token;
        }

        curl_setopt_array($ch, [
            CURLOPT_URL => $url,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_CUSTOMREQUEST => $method,
            CURLOPT_HTTPHEADER => $headers,
            CURLOPT_TIMEOUT => 30,
        ]);

        if (!empty($data) && ($method === 'POST' || $method === 'PUT')) {
            curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));
        }

        $response = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $error = curl_error($ch);

        curl_close($ch);

        if ($error) {
            throw new \RuntimeException("API request failed: $error");
        }

        $decodedResponse = json_decode($response, true);
        if (json_last_error() !== JSON_ERROR_NONE) {
            throw new \RuntimeException("Invalid JSON response from API");
        }

        if ($httpCode < 200 || $httpCode >= 300) {
            $errorMessage = $decodedResponse['error'] ?? 'API request failed';
            throw new \RuntimeException($errorMessage);
        }

        return $decodedResponse;
    }
}
