<?php

namespace TourGuidePro\Admin\Controllers;

/**
 * Tour moderation controller
 */
class ToursController extends BaseController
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
     * List tours for moderation
     */
    public function index(): void
    {
        $this->requireAdmin();

        $page = (int)($_GET['page'] ?? 1);
        $limit = (int)($_GET['limit'] ?? 50);
        $status = $_GET['status'] ?? null;

        try {
            $response = $this->apiClient->getToursForModeration($page, $limit, $status);

            $this->render('tours/index', [
                'title' => 'Tour Moderation',
                'tours' => $response['tours'] ?? [],
                'pagination' => $response['pagination'] ?? [],
                'currentStatus' => $status,
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        } catch (\Exception $e) {
            $this->render('tours/index', [
                'title' => 'Tour Moderation',
                'error' => 'Failed to load tours: ' . $e->getMessage(),
                'tours' => [],
                'pagination' => [],
                'currentStatus' => $status,
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        }
    }

    /**
     * Moderate a tour
     */
    public function moderate(): void
    {
        $this->requireAdmin();

        if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
            header('Location: /admin/tours');
            exit;
        }

        $tourId = $_POST['tour_id'] ?? '';
        $action = $_POST['action'] ?? '';
        $reason = $_POST['reason'] ?? null;

        if (empty($tourId) || empty($action)) {
            $this->redirectWithMessage('/admin/tours', 'Invalid request parameters', 'error');
        }

        try {
            $this->apiClient->moderateTour($tourId, $action, $reason);

            $actionMessage = ucfirst($action) . 'd';
            $this->redirectWithMessage('/admin/tours', "Tour $actionMessage successfully", 'success');
        } catch (\Exception $e) {
            $this->redirectWithMessage('/admin/tours', 'Failed to moderate tour: ' . $e->getMessage(), 'error');
        }
    }
}
