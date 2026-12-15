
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
public class NewUserLoginTest extends BaseTest {

    @Test
    @Story("Promoted Administrator Authentication")
    @Description("Logs in using the newly registered and promoted administrator account, then verifies the user ID, email, approval status, and administrator role.")
    public void loginAsPromotedAdmin() {

        Assert.assertNotNull(TestData.userEmail,
                "Registered user email is missing");

        Assert.assertNotNull(TestData.userPassword,
                "Registered user password is missing");

        Assert.assertNotNull(TestData.userId,
                "Registered user ID is missing");

        System.out.println("Logging in as the newly promoted Admin...");

        String requestBody = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(TestData.userEmail, TestData.userPassword);

        Response response =
                given()
                        .body(requestBody)
                        .when()
                        .post("/login")
                        .then()
                        .extract()
                        .response();

        System.out.println("New user login HTTP Status: "
                + response.statusCode());

        Assert.assertEquals(response.statusCode(), 200,
                "New user login should return HTTP 200");

        Assert.assertTrue(response.jsonPath().getBoolean("success"),
                "Login should be successful");

        Assert.assertEquals(
                response.jsonPath().getString("data.user.id"),
                TestData.userId,
                "Logged-in user ID should match registered user");

        Assert.assertEquals(
                response.jsonPath().getString("data.user.email"),
                TestData.userEmail,
                "Logged-in email should match registered email");

        Assert.assertEquals(
                response.jsonPath().getString("data.user.role"),
                "admin",
                "Logged-in user should have Admin role");

        Assert.assertEquals(
                response.jsonPath().getString("data.user.approvalStatus"),
                "approved",
                "User approval status should be approved");

        System.out.println("New user login successful!");
        System.out.println("Email verified.");
        System.out.println("Approval status: approved");
        System.out.println("User role: admin");
        System.out.println("FINAL API WORKFLOW PASSED!");
    }
}
