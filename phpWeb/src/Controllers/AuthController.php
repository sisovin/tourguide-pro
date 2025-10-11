<?php

namespace TourGuidePro\Admin\Controllers;

/**
 * Admin authentication controller
 */
class AuthController extends BaseController
{
    /**
     * Show login form
     */
    public function login(): void
    {
        // If already logged in, redirect to dashboard
        if (isset($_SESSION['admin_token'])) {
            header('Location: /admin/dashboard');
            exit;
        }

        $this->render('auth/login', [
            'title' => 'Admin Login',
            'flashMessage' => $this->getFlashMessage()
        ]);
    }

    /**
     * Process login form
     */
    public function authenticate(): void
    {
        if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
            header('Location: /admin/login');
            exit;
        }

        $email = $_POST['email'] ?? '';
        $password = $_POST['password'] ?? '';

        if (empty($email) || empty($password)) {
            $this->redirectWithMessage('/admin/login', 'Please provide both email and password', 'error');
        }

        try {
            $response = $this->apiClient->adminLogin($email, $password);

            // Store session data
            session_start();
            $_SESSION['admin_token'] = $response['token'];
            $_SESSION['admin_user'] = $response['user'];

            $this->redirectWithMessage('/admin/dashboard', 'Login successful', 'success');
        } catch (\Exception $e) {
            $this->redirectWithMessage('/admin/login', 'Invalid credentials', 'error');
        }
    }

    /**
     * Logout admin
     */
    public function logout(): void
    {
        session_start();
        session_destroy();

        $this->redirectWithMessage('/admin/login', 'Logged out successfully', 'info');
    }
}
