<?php

namespace TourGuidePro\Admin\Controllers;

/**
 * Booking oversight controller
 */
class BookingsController extends BaseController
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
     * List bookings for oversight
     */
    public function index(): void
    {
        $this->requireAdmin();

        $page = (int)($_GET['page'] ?? 1);
        $limit = (int)($_GET['limit'] ?? 50);
        $status = $_GET['status'] ?? null;

        try {
            $response = $this->apiClient->getBookings($page, $limit, $status);

            $this->render('bookings/index', [
                'title' => 'Booking Oversight',
                'bookings' => $response['bookings'] ?? [],
                'pagination' => $response['pagination'] ?? [],
                'currentStatus' => $status,
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        } catch (\Exception $e) {
            $this->render('bookings/index', [
                'title' => 'Booking Oversight',
                'error' => 'Failed to load bookings: ' . $e->getMessage(),
                'bookings' => [],
                'pagination' => [],
                'currentStatus' => $status,
                'currentAdmin' => $this->getCurrentAdmin(),
                'flashMessage' => $this->getFlashMessage()
            ]);
        }
    }
}
