
package test;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import static io.restassured.RestAssured.given;

@Feature("User Management API")

public class AdminLoginTest extends BaseTest {

    @Test
    @Story("Administrator Authentication")
    @Description("Authenticates the administrator and retrieves the authentication token required for protected API endpoints.")

    public void adminLogin() {

        // Read credentials from environment variables
        String adminEmail = System.getenv("ADMIN_EMAIL");
        String adminPassword = System.getenv("ADMIN_PASSWORD");

        Assert.assertNotNull(adminEmail,
                "ADMIN_EMAIL environment variable is missing");

        Assert.assertNotNull(adminPassword,
                "ADMIN_PASSWORD environment variable is missing");

        // Login request body
        String requestBody = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(adminEmail, adminPassword);

        System.out.println("Logging in as administrator...");

        // Send POST login request
        Response response =
                given()
                        .body(requestBody)
                        .when()
                        .post("/login")
                        .then()
                        .extract()
                        .response();

        System.out.println("Admin login response received.");
        System.out.println("HTTP Status: " + response.statusCode());

        // Validate HTTP response
        Assert.assertTrue(
                response.statusCode() >= 200
                        && response.statusCode() < 300,
                "Admin login should return a successful HTTP status"
        );

        // Validate login success
        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                true,
                "Administrator login should be successful"
        );

        // Extract authentication token
        String token = response.jsonPath().getString("data.token");

        Assert.assertNotNull(token,
                "Login response should contain an authentication token");

        Assert.assertFalse(token.isBlank(),
                "Authentication token should not be empty");

        // Save token for subsequent API requests
        TestData.adminToken = token;

        System.out.println("Administrator login successful!");
        System.out.println("Authentication token retrieved successfully.");
    }
}
