package base;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    protected static final String BASE_URL =
            "https://www.ndosiautomation.co.za/APIDEV";

    @BeforeClass
    public void setup() {

        RestAssured.baseURI = BASE_URL;

        RestAssured.requestSpecification =
                RestAssured.given()
                        .contentType(ContentType.JSON)
                        .accept(ContentType.JSON);

        System.out.println("==================================");
        System.out.println("NDOSI API AUTOMATION");
        System.out.println("Base URL: " + BASE_URL);
        System.out.println("API setup completed successfully");
        System.out.println("==================================");
    }
}
