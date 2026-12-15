
package test;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.TestData;

import java.util.UUID;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;

import static io.restassured.RestAssured.given;

@Feature("User Management API")
public class UserRegistrationTest extends BaseTest {

    private static final String REGISTER_ENDPOINT = "/register";

    private static final String GROUP_ID =
            "02215ab2-c57b-43e0-89f8-7538977ffda3";

    @Test
    @Story("User Registration")
    @Description("Registers a new user and verifies the pending approval status and assigned group.")
    public void registerNewUser() {

        // Generate a unique email for every test execution
        String uniqueEmail = "resoapi"
                + UUID.randomUUID().toString().substring(0, 8)
                + "@example.com";

        String password = "1234@1234";

        // Registration request body
        String requestBody = """
                {
                    "firstName": "Reso",
                    "lastName": "API",
                    "email": "%s",
                    "password": "%s",
                    "confirmPassword": "%s",
                    "phone": "",
                    "groupId": "%s"
                }
                """.formatted(
                uniqueEmail,
                password,
                password,
                GROUP_ID
        );

        System.out.println("Registering user: " + uniqueEmail);

        // Send POST request
        Response response =
                given()
                        .body(requestBody)
                        .when()
                        .post(REGISTER_ENDPOINT)
                        .then()
                        .extract()
                        .response();

        // Display response
        System.out.println("Registration response:");
        response.prettyPrint();

        // Validate response
        Assert.assertEquals(response.statusCode(), 201,
                "Registration should return HTTP 201 Created");

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                true,
                "Registration should be successful"
        );

        Assert.assertEquals(
                response.jsonPath().getString("data.email"),
                uniqueEmail
        );

        Assert.assertEquals(
                response.jsonPath().getString("data.groupName"),
                "Do Not Use"
        );

        Assert.assertEquals(
                response.jsonPath().getString("data.approvalStatus"),
                "pending"
        );

        // Confirm user ID was returned
        String userId = response.jsonPath().getString("data.id");

        Assert.assertNotNull(userId,
                "Registration should return a user ID");

        // Save details for the next API tests
        TestData.userId = userId;
        TestData.userEmail = uniqueEmail;
        TestData.userPassword = password;

        System.out.println("Registration test passed!");
        System.out.println("User ID: " + userId);
        System.out.println("Email: " + uniqueEmail);
    }
}
