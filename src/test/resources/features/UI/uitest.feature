@UI
Feature: DemoQA UI Tests
  As a user of DemoQA website
  I want to interact with various elements
  So that I can test the functionality

  @Smoke @HomePage
  Scenario: Verify DemoQA home page loads successfully
    Given I navigate to the DemoQA home page
    Then I should see the DemoQA home page
    And the page title should contain "demoqa"

  @Smoke @Navigation
  Scenario: Navigate to Elements section
    Given I navigate to the DemoQA home page
    When I click on the "Elements" card
    Then the page title should contain "ToolsQA"

  @Smoke @BookStore
  Scenario: Navigate to Book Store
    Given I navigate to the DemoQA home page
    When I click on the "Book Store" card
    Then I should see the DemoQA home page

  @Regression @Search @parallel
  Scenario: Search for books in Book Store
    Given I navigate to the book store
    When I search for book "Git"
    Then I should see search results for "Git2"

  @Regression @Search1 @parallel
  Scenario: Search for non-existing book
    Given I navigate to the book store
    When I search for book "NonExistentBook123"
    Then I should see no search results