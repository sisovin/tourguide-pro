<?php

namespace TourGuidePro\Admin\Controllers;

/**
 * Admin dashboard controller
 */
class DashboardController extends BaseController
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
     * Show admin dashboard
     */
    public function index(): void
    {
        $this->requireAdmin();

        try {
            $stats = $this->apiClient->getPlatformStats();

            $this->render('dashboard/index', [
                'title' => 'Admin Dashboard',
                'stats' => $stats,
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        } catch (\Exception $e) {
            $this->render('dashboard/index', [
                'title' => 'Admin Dashboard',
                'error' => 'Failed to load dashboard data: ' . $e->getMessage(),
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        }
    }
}
