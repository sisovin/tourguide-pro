<?php

namespace TourGuidePro\Admin\Controllers;

/**
 * User management controller
 */
class UsersController extends BaseController
{
    public function __construct()
    {
        parent::__construct();

        // Set API token from session
        if (isset($_SESSION['admin_token'])) {
            $this->apiClient->setToken($_SESSION['admin_token']);
        }
    }

    /**
     * List users with pagination
     */
    public function index(): void
    {
        $this->requireAdmin();

        $page = (int)($_GET['page'] ?? 1);
        $limit = (int)($_GET['limit'] ?? 50);

        try {
            $response = $this->apiClient->getUsers($page, $limit);

            $this->render('users/index', [
                'title' => 'User Management',
                'users' => $response['users'] ?? [],
                'pagination' => $response['pagination'] ?? [],
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        } catch (\Exception $e) {
            $this->render('users/index', [
                'title' => 'User Management',
                'error' => 'Failed to load users: ' . $e->getMessage(),
                'users' => [],
                'pagination' => [],
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        }
    }
}
