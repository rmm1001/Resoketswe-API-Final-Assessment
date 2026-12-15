
package test;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.TestData;

import java.util.List;
import java.util.Map;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;

import static io.restassured.RestAssured.given;

@Feature("User Management API")
public class UserApprovalTest extends BaseTest {

    @Test
    @Story("Administrator User Approval")
    @Description("Retrieves pending approvals, locates the newly registered user, and approves the account using the administrator token.")
    public void approveRegisteredUser() {

        // Verify required data from previous tests
        Assert.assertNotNull(TestData.userEmail,
                "Registered user email is missing");

        Assert.assertNotNull(TestData.userId,
                "Registered user ID is missing");

        Assert.assertNotNull(TestData.adminToken,
                "Administrator token is missing");

        System.out.println("Searching for registered user approval...");

        // STEP 1: Retrieve pending approvals
        Response approvalsResponse =
                given()
                        .header("Authorization",
                                "Bearer " + TestData.adminToken)
                        .queryParam("page", 1)
                        .queryParam("limit", 1000)
                        .when()
                        .get("/admin/approvals")
                        .then()
                        .extract()
                        .response();

        System.out.println("Pending approvals HTTP Status: "
                + approvalsResponse.statusCode());

        Assert.assertEquals(approvalsResponse.statusCode(), 200,
                "Could not retrieve pending approvals");

        Assert.assertEquals(
                approvalsResponse.jsonPath().getBoolean("success"),
                true,
                "Pending approvals request should succeed"
        );

        // STEP 2: Retrieve pending users
        List<Map<String, Object>> pendingUsers =
                approvalsResponse.jsonPath()
                        .getList("data.pending");

        Assert.assertNotNull(pendingUsers,
                "Pending users list should not be null");

        // STEP 3: Find our newly registered user
        String foundUserId = null;

        for (Map<String, Object> user : pendingUsers) {

            String email = String.valueOf(user.get("Email"));

            if (TestData.userEmail.equalsIgnoreCase(email)) {

                foundUserId = String.valueOf(user.get("Id"));
                break;
            }
        }

        Assert.assertNotNull(foundUserId,
                "Newly registered user was not found in pending approvals");

        Assert.assertEquals(foundUserId, TestData.userId,
                "Found user ID must match registration user ID");

        System.out.println("Registered user found.");
        System.out.println("User ID verified.");

        // STEP 4: Approve the registered user
        Response approvalResponse =
                given()
                        .header("Authorization",
                                "Bearer " + TestData.adminToken)
                        .when()
                        .put("/admin/users/" + foundUserId + "/approve")
                        .then()
                        .extract()
                        .response();

        System.out.println("Approval HTTP Status: "
                + approvalResponse.statusCode());

        // Print the error or success response for investigation
        System.out.println("Approval response body:");
        approvalResponse.prettyPrint();

        Assert.assertEquals(approvalResponse.statusCode(), 200,
                "User approval request failed");

        Boolean success =
                approvalResponse.jsonPath().get("success");

        if (success != null) {
            Assert.assertTrue(success,
                    "User approval should be successful");
        }

        System.out.println("User approval test passed!");
    }
}
