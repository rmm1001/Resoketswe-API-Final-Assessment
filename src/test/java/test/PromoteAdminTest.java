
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
public class PromoteAdminTest extends BaseTest {

    @Test
    @Story("Administrator Role Management")
    @Description("Promotes the approved registered user to the administrator role and verifies the updated role.")
    public void promoteUserToAdmin() {

        // Verify required data is available
        Assert.assertNotNull(TestData.userId,
                "Registered user ID is missing");

        Assert.assertNotNull(TestData.adminToken,
                "Administrator token is missing");

        System.out.println("Promoting registered user to Admin...");

        // Prepare role update request
        String requestBody = """
                {
                    "role": "admin"
                }
                """;

        // Send PUT request
        Response response =
                given()
                        .header("Authorization",
                                "Bearer " + TestData.adminToken)
                        .body(requestBody)
                        .when()
                        .put("/admin/users/" + TestData.userId + "/role")
                        .then()
                        .extract()
                        .response();

        System.out.println("Promotion HTTP Status: "
                + response.statusCode());

        // Validate HTTP status
        Assert.assertEquals(
                response.statusCode(),
                200,
                "Promotion should return HTTP 200"
        );

        // Validate API success response
        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                true,
                "User promotion should be successful"
        );

        // Verify the correct user was promoted
        Assert.assertEquals(
                response.jsonPath().getString("data.id"),
                TestData.userId,
                "Promoted user ID should match registered user"
        );

        // Verify the new role
        Assert.assertEquals(
                response.jsonPath().getString("data.role"),
                "admin",
                "User role should be admin"
        );

        System.out.println("User successfully promoted to Admin!");
    }
}
