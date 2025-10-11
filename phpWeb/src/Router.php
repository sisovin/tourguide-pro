<?php

namespace TourGuidePro\Admin;

use TourGuidePro\Admin\Controllers\AuthController;
use TourGuidePro\Admin\Controllers\DashboardController;
use TourGuidePro\Admin\Controllers\UsersController;
use TourGuidePro\Admin\Controllers\ToursController;
use TourGuidePro\Admin\Controllers\BookingsController;

/**
 * Simple router for admin dashboard
 */
class Router
{
    private array $routes = [];

    public function __construct()
    {
        $this->defineRoutes();
    }

    private function defineRoutes(): void
    {
        // Authentication routes
        $this->routes['GET']['/admin/login'] = [AuthController::class, 'login'];
        $this->routes['POST']['/admin/login'] = [AuthController::class, 'authenticate'];
        $this->routes['POST']['/admin/logout'] = [AuthController::class, 'logout'];

        // Dashboard routes
        $this->routes['GET']['/admin'] = [DashboardController::class, 'index'];
        $this->routes['GET']['/admin/dashboard'] = [DashboardController::class, 'index'];

        // User management routes
        $this->routes['GET']['/admin/users'] = [UsersController::class, 'index'];

        // Tour moderation routes
        $this->routes['GET']['/admin/tours'] = [ToursController::class, 'index'];
        $this->routes['POST']['/admin/tours/moderate'] = [ToursController::class, 'moderate'];

        // Booking oversight routes
        $this->routes['GET']['/admin/bookings'] = [BookingsController::class, 'index'];
    }

    public function dispatch(string $path, string $method): void
    {
        $routeKey = "$method|$path";

        if (isset($this->routes[$method][$path])) {
            [$controllerClass, $methodName] = $this->routes[$method][$path];

            $controller = new $controllerClass();
            $controller->$methodName();
            return;
        }

        // Handle 404
        http_response_code(404);
        echo "Page not found";
    }
}
