//
//  GuideDashboardUITests.swift
//  TourGuideProUITests
//
//  Created by TourGuide Pro on 10/11/25.
//

import XCTest

class GuideDashboardUITests: XCTestCase {

    let app = XCUIApplication()

    override func setUpWithError() throws {
        continueAfterFailure = false
        app.launch()
    }

    override func tearDownWithError() throws {
        // Clean up after each test
    }

    func testGuideDashboardDisplaysCorrectElements() throws {
        // Navigate to guide dashboard (assuming user is logged in as guide)
        // This would depend on your app's navigation structure

        // Check that main elements are displayed
        XCTAssertTrue(app.staticTexts["Guide Dashboard"].exists)
        XCTAssertTrue(app.buttons["Create New Tour"].exists)

        // Check stats cards
        XCTAssertTrue(app.staticTexts["Total Tours"].exists)
        XCTAssertTrue(app.staticTexts["Active Tours"].exists)
        XCTAssertTrue(app.staticTexts["Avg Price"].exists)
        XCTAssertTrue(app.staticTexts["Avg Duration"].exists)
    }

    func testCreateTourButtonNavigation() throws {
        // Tap create tour button
        app.buttons["Create New Tour"].tap()

        // Verify navigation to create tour view
        XCTAssertTrue(app.staticTexts["Create Tour"].exists)
        XCTAssertTrue(app.textFields["Tour Title"].exists)
        XCTAssertTrue(app.textFields["Location"].exists)
    }

    func testTourCreationFlow() throws {
        // Navigate to create tour
        app.buttons["Create New Tour"].tap()

        // Fill in tour details
        let titleField = app.textFields["Tour Title"]
        titleField.tap()
        titleField.typeText("Test Beach Tour")

        let locationField = app.textFields["Location"]
        locationField.tap()
        locationField.typeText("Miami Beach, FL")

        let priceField = app.textFields["Price ($)"].tap()
        priceField.typeText("99.99")

        let durationField = app.textFields["Duration (hours)"]
        durationField.tap()
        durationField.typeText("3")

        let maxParticipantsField = app.textFields["Max Participants"]
        maxParticipantsField.tap()
        maxParticipantsField.typeText("10")

        // Add description
        let descriptionField = app.textEditors.element
        descriptionField.tap()
        descriptionField.typeText("A wonderful beach tour experience")

        // Submit the form
        app.buttons["Create"].tap()

        // Verify return to dashboard
        XCTAssertTrue(app.staticTexts["Guide Dashboard"].exists)

        // Verify tour appears in list
        XCTAssertTrue(app.staticTexts["Test Beach Tour"].exists)
    }

    func testTourStatusToggle() throws {
        // Assuming there's at least one active tour
        let activeTourCell = app.cells.containing(.staticText["Active"]).firstMatch

        if activeTourCell.exists {
            // Tap the deactivate button
            activeTourCell.buttons["Deactivate"].tap()

            // Verify status changed
            XCTAssertTrue(app.staticTexts["Inactive"].exists)
        }
    }

    func testTourDeletion() throws {
        // Get initial tour count
        let initialTourCount = app.cells.count

        // Tap delete button on first tour (this would show an alert)
        let firstTourCell = app.cells.firstMatch
        firstTourCell.buttons["Delete"].tap()

        // Handle alert - this depends on your alert implementation
        let deleteAlert = app.alerts["Delete Tour"]
        if deleteAlert.exists {
            deleteAlert.buttons["Delete"].tap()

            // Verify tour was removed
            let finalTourCount = app.cells.count
            XCTAssertEqual(finalTourCount, initialTourCount - 1)
        }
    }

    func testEmptyStateDisplay() throws {
        // This test assumes we can get to an empty state
        // In practice, you'd need to mock or set up test data

        XCTAssertTrue(app.staticTexts["No tours yet"].exists)
        XCTAssertTrue(app.buttons["Create Tour"].exists)
    }

    func testTourSearchAndFilter() throws {
        // Test search functionality
        let searchField = app.searchFields.firstMatch
        if searchField.exists {
            searchField.tap()
            searchField.typeText("Beach")

            // Verify filtered results
            XCTAssertTrue(app.staticTexts.containing("Beach").count > 0)
        }

        // Test status filter (assuming there are filter buttons)
        let activeFilter = app.buttons["Active Only"]
        if activeFilter.exists {
            activeFilter.tap()

            // Verify only active tours are shown
            let inactiveTours = app.cells.containing(.staticText["Inactive"])
            XCTAssertEqual(inactiveTours.count, 0)
        }
    }

    func testMultimediaUpload() throws {
        // Navigate to create tour
        app.buttons["Create New Tour"].tap()

        // Tap multimedia upload button
        app.buttons["Select Images"].tap()

        // This would open the photo picker
        // In UI tests, you might need to handle permissions and photo library simulation

        // For now, just verify the upload UI elements exist
        XCTAssertTrue(app.staticTexts["Photos & Videos"].exists)
    }

    func testTourDetailNavigation() throws {
        // Tap on a tour to view details
        let firstTourCell = app.cells.firstMatch
        firstTourCell.tap()

        // Verify navigation to tour detail view
        // This depends on your navigation structure
        XCTAssertTrue(app.navigationBars.buttons["Back"].exists)
    }

    func testStatsCalculation() throws {
        // Verify that stats are calculated correctly
        // This would require knowing the expected values based on test data

        let totalToursText = app.staticTexts.element(matching: .staticText, identifier: "totalToursValue")
        let activeToursText = app.staticTexts.element(matching: .staticText, identifier: "activeToursValue")

        // Parse and verify the numbers
        if let totalText = totalToursText.value as? String,
           let activeText = activeToursText.value as? String,
           let total = Int(totalText),
           let active = Int(activeText) {

            XCTAssertGreaterThanOrEqual(total, active)
            XCTAssertGreaterThanOrEqual(total, 0)
            XCTAssertGreaterThanOrEqual(active, 0)
        }
    }

    func testPullToRefresh() throws {
        // Test pull-to-refresh functionality
        let firstCell = app.cells.firstMatch
        let startPoint = firstCell.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.1))
        let endPoint = firstCell.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.9))

        startPoint.press(forDuration: 0, thenDragTo: endPoint)

        // Wait for refresh to complete
        sleep(2)

        // Verify data is refreshed (this would depend on your implementation)
        XCTAssertTrue(app.staticTexts["Guide Dashboard"].exists)
    }

    func testErrorHandling() throws {
        // Test error scenarios (network failure, etc.)
        // This would require setting up specific test conditions

        // For example, if there's a retry button shown on error:
        let retryButton = app.buttons["Try Again"]
        if retryButton.exists {
            retryButton.tap()

            // Verify error is cleared and data loads
            XCTAssertFalse(app.staticTexts["Error"].exists)
        }
    }
}
