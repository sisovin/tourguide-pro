<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><?php echo htmlspecialchars($title); ?> - TourGuide Pro Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
</head>

<body class="bg-gray-100">
    <nav class="bg-white shadow-sm">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex justify-between h-16">
                <div class="flex items-center">
                    <a href="/admin/dashboard" class="text-xl font-semibold text-gray-900">TourGuide Pro Admin</a>
                </div>
                <div class="flex items-center space-x-4">
                    <span class="text-sm text-gray-700">Welcome, <?php echo htmlspecialchars($currentAdmin['email'] ?? 'Admin'); ?></span>
                    <form method="POST" action="/admin/logout" class="inline">
                        <button type="submit" class="text-sm text-red-600 hover:text-red-800">Logout</button>
                    </form>
                </div>
            </div>
        </div>
    </nav>

    <div class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <?php if (isset($flashMessage)): ?>
            <div class="mb-4 p-4 rounded <?php echo $flashMessage['type'] === 'error' ? 'bg-red-100 text-red-700' : 'bg-green-100 text-green-700'; ?>">
                <?php echo htmlspecialchars($flashMessage['message']); ?>
            </div>
        <?php endif; ?>

        <?php if (isset($error)): ?>
            <div class="mb-4 p-4 rounded bg-red-100 text-red-700">
                <?php echo htmlspecialchars($error); ?>
            </div>
        <?php endif; ?>

        <div class="px-4 py-6 sm:px-0">
            <div class="flex justify-between items-center mb-8">
                <h1 class="text-3xl font-bold text-gray-900">Tour Moderation</h1>
                <div class="flex space-x-4">
                    <a href="/admin/dashboard" class="bg-gray-600 text-white px-4 py-2 rounded-md hover:bg-gray-700">
                        Back to Dashboard
                    </a>
                </div>
            </div>

            <!-- Status Filter -->
            <div class="mb-6">
                <div class="flex space-x-2">
                    <a href="?status=" class="px-4 py-2 rounded-md <?php echo !$currentStatus ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700 hover:bg-gray-300'; ?>">
                        All Tours
                    </a>
                    <a href="?status=pending" class="px-4 py-2 rounded-md <?php echo $currentStatus === 'pending' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700 hover:bg-gray-300'; ?>">
                        Pending Review
                    </a>
                    <a href="?status=approved" class="px-4 py-2 rounded-md <?php echo $currentStatus === 'approved' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700 hover:bg-gray-300'; ?>">
                        Approved
                    </a>
                    <a href="?status=rejected" class="px-4 py-2 rounded-md <?php echo $currentStatus === 'rejected' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700 hover:bg-gray-300'; ?>">
                        Rejected
                    </a>
                </div>
            </div>

            <!-- Tours List -->
            <div class="space-y-6">
                <?php if (empty($tours)): ?>
                    <div class="bg-white shadow rounded-lg p-12 text-center">
                        <p class="text-gray-500">No tours found for the selected filter.</p>
                    </div>
                <?php else: ?>
                    <?php foreach ($tours as $tour): ?>
                        <div class="bg-white shadow rounded-lg overflow-hidden">
                            <div class="p-6">
                                <div class="flex justify-between items-start mb-4">
                                    <div class="flex-1">
                                        <h3 class="text-xl font-semibold text-gray-900 mb-2">
                                            <?php echo htmlspecialchars($tour['title'] ?? 'Untitled Tour'); ?>
                                        </h3>
                                        <p class="text-gray-600 mb-2">
                                            <?php echo htmlspecialchars($tour['description'] ?? 'No description'); ?>
                                        </p>
                                        <div class="flex items-center space-x-4 text-sm text-gray-500">
                                            <span>📍 <?php echo htmlspecialchars($tour['location'] ?? 'Unknown location'); ?></span>
                                            <span>⏰ <?php echo htmlspecialchars($tour['duration'] ?? 0); ?> hours</span>
                                            <span>👥 Max <?php echo htmlspecialchars($tour['maxParticipants'] ?? 0); ?> people</span>
                                            <span class="font-semibold text-green-600">$<?php echo number_format($tour['price'] ?? 0, 2); ?></span>
                                        </div>
                                    </div>
                                    <div class="ml-4">
                                        <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full
                                            <?php echo ($tour['isActive'] ?? false) ? 'bg-green-100 text-green-800' : 'bg-yellow-100 text-yellow-800'; ?>">
                                            <?php echo ($tour['isActive'] ?? false) ? 'Approved' : 'Pending Review'; ?>
                                        </span>
                                    </div>
                                </div>

                                <!-- Multimedia Preview -->
                                <?php if (!empty($tour['multimedia'])): ?>
                                    <div class="mb-4">
                                        <div class="flex space-x-2 overflow-x-auto">
                                            <?php foreach (array_slice($tour['multimedia'], 0, 3) as $media): ?>
                                                <div class="flex-shrink-0 w-20 h-20 bg-gray-200 rounded-lg overflow-hidden">
                                                    <?php if (strpos($media, '.mp4') !== false || strpos($media, '.mov') !== false): ?>
                                                        <video class="w-full h-full object-cover">
                                                            <source src="<?php echo htmlspecialchars($media); ?>" type="video/mp4">
                                                        </video>
                                                    <?php else: ?>
                                                        <img src="<?php echo htmlspecialchars($media); ?>" alt="Tour media" class="w-full h-full object-cover">
                                                    <?php endif; ?>
                                                </div>
                                            <?php endforeach; ?>
                                            <?php if (count($tour['multimedia']) > 3): ?>
                                                <div class="flex-shrink-0 w-20 h-20 bg-gray-300 rounded-lg flex items-center justify-center">
                                                    <span class="text-xs text-gray-600">+<?php echo count($tour['multimedia']) - 3; ?> more</span>
                                                </div>
                                            <?php endif; ?>
                                        </div>
                                    </div>
                                <?php endif; ?>

                                <!-- Moderation Actions -->
                                <div class="flex justify-between items-center pt-4 border-t border-gray-200">
                                    <div class="text-sm text-gray-500">
                                        Guide: <?php echo htmlspecialchars($tour['guideId'] ?? 'Unknown'); ?> |
                                        Created: <?php echo htmlspecialchars(date('M j, Y', strtotime($tour['createdAt'] ?? 'now'))); ?>
                                    </div>
                                    <div class="flex space-x-2">
                                        <?php if (!($tour['isActive'] ?? false)): ?>
                                            <form method="POST" action="/admin/tours/moderate" class="inline">
                                                <input type="hidden" name="tour_id" value="<?php echo htmlspecialchars($tour['id']); ?>">
                                                <input type="hidden" name="action" value="approve">
                                                <button type="submit" class="bg-green-600 text-white px-4 py-2 rounded-md hover:bg-green-700 text-sm">
                                                    Approve
                                                </button>
                                            </form>
                                            <form method="POST" action="/admin/tours/moderate" class="inline">
                                                <input type="hidden" name="tour_id" value="<?php echo htmlspecialchars($tour['id']); ?>">
                                                <input type="hidden" name="action" value="reject">
                                                <input type="hidden" name="reason" value="Content does not meet platform standards">
                                                <button type="submit" class="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 text-sm">
                                                    Reject
                                                </button>
                                            </form>
                                        <?php else: ?>
                                            <form method="POST" action="/admin/tours/moderate" class="inline">
                                                <input type="hidden" name="tour_id" value="<?php echo htmlspecialchars($tour['id']); ?>">
                                                <input type="hidden" name="action" value="reject">
                                                <input type="hidden" name="reason" value="Content flagged for review">
                                                <button type="submit" class="bg-yellow-600 text-white px-4 py-2 rounded-md hover:bg-yellow-700 text-sm">
                                                    Flag for Review
                                                </button>
                                            </form>
                                        <?php endif; ?>
                                    </div>
                                </div>
                            </div>
                        </div>
                    <?php endforeach; ?>

                    <!-- Pagination -->
                    <?php if (isset($pagination) && $pagination['totalPages'] > 1): ?>
                        <div class="flex justify-center mt-8">
                            <nav class="relative z-0 inline-flex rounded-md shadow-sm -space-x-px">
                                <?php if ($pagination['page'] > 1): ?>
                                    <a href="?page=<?php echo $pagination['page'] - 1; ?><?php echo $currentStatus ? '&status=' . urlencode($currentStatus) : ''; ?>" class="relative inline-flex items-center px-2 py-2 rounded-l-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                        Previous
                                    </a>
                                <?php endif; ?>

                                <?php for ($i = max(1, $pagination['page'] - 2); $i <= min($pagination['totalPages'], $pagination['page'] + 2); $i++): ?>
                                    <a href="?page=<?php echo $i; ?><?php echo $currentStatus ? '&status=' . urlencode($currentStatus) : ''; ?>" class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium <?php echo $i === $pagination['page'] ? 'text-indigo-600 bg-indigo-50' : 'text-gray-700 hover:bg-gray-50'; ?>">
                                        <?php echo $i; ?>
                                    </a>
                                <?php endfor; ?>

                                <?php if ($pagination['page'] < $pagination['totalPages']): ?>
                                    <a href="?page=<?php echo $pagination['page'] + 1; ?><?php echo $currentStatus ? '&status=' . urlencode($currentStatus) : ''; ?>" class="relative inline-flex items-center px-2 py-2 rounded-r-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                        Next
                                    </a>
                                <?php endif; ?>
                            </nav>
                        </div>
                    <?php endif; ?>
                <?php endif; ?>
            </div>
        </div>
    </div>
</body>

</html>