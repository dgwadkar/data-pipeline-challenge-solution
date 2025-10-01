package cloud.celonis.data.pipeline.challenge.orchestrator;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Black Box Test for the Orchestrator REST API hosted locally on port 8080.
 *
 * This test assumes the application is running and accessible at http://localhost:8080.
 * It tests the submission, status check, and listing functionality.
 */
public class OrchestratorApiBlackBoxTest {

    private static final String BASE_URI = "http://localhost";
    private static final int PORT = 8080;
    private static final String API_BASE_PATH = "/api/jobs";
    private static final String TEST_CLIENT_ID = "client-test-001";

    /**
     * Setup method to configure RestAssured base settings once before any tests run.
     */
    @BeforeAll
    static void setup() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = PORT;
        RestAssured.basePath = API_BASE_PATH;
    }

    // A simple container class to hold the jobId for cross-test method usage.
    // In a real scenario, this would likely be managed differently (e.g., test suite flow).
    private static class JobIdHolder {
        public static long jobId;
    }

    // -------------------------------------------------------------------------

    /**
     * Test Case 1: Submit Job (POST /api/jobs)
     * Verifies successful job submission and checks the response contract.
     */
    @Test
    void test1_SubmitJob() {
        // Request body based on the contract
        String requestBody = String.format("{\"clientId\": \"%s\"}", TEST_CLIENT_ID);

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post();

        // 1. Verify HTTP Status Code
        response.then().statusCode(201);

        // 2. Verify Response Contract
        // Extract jobId for later tests
        JsonPath jsonPath = response.jsonPath();
        JobIdHolder.jobId = jsonPath.getLong("jobId");

        assertNotNull(JobIdHolder.jobId, "Job ID must not be null");
        assertTrue(JobIdHolder.jobId > 0, "Job ID must be a positive number");

        response.then()
                .body("status", is("PENDING")) // Initial status should be PENDING
                .body("createdAt", notNullValue()); // Check for the presence of createdAt field

        System.out.printf("Successfully submitted job with ID: %d\n", JobIdHolder.jobId);
    }

    // -------------------------------------------------------------------------

    /**
     * Test Case 2: Get Job Status (GET /api/jobs/{jobId})
     * Verifies the status endpoint for the newly created job and checks its contract.
     * Note: This test is dependent on test1_SubmitJob running successfully.
     */
    @Test
    void test2_GetJobStatus() {
        // Ensure a job ID was captured from the submit test
        if (JobIdHolder.jobId == 0) {
            System.err.println("Cannot run test2: JobId not set. Ensure test1 ran successfully.");
            return;
        }

        Response response = RestAssured.given()
                .pathParam("jobId", JobIdHolder.jobId)
                .when()
                .get("/{jobId}"); // Uses the configured base path /api/jobs/{jobId}

        // 1. Verify HTTP Status Code
        response.then().statusCode(200);

        // 2. Verify Response Contract fields
        response.then()
                .body("jobId", equalTo((int)JobIdHolder.jobId)) // Check if the correct job is returned
                .body("status", anyOf(is("PENDING"), is("RUNNING"), is("COMPLETED"), is("FAILED"))) // Check for a valid status
                .body("clientId", is(TEST_CLIENT_ID)) // Check the clientId is returned
                .body("createdAt", notNullValue()); // Check for essential fields

        // 3. Verify Progress field contract (as per example, it should be a map/object)
        response.then()
                .body("progress", notNullValue())
                .body("progress.totalLogs", isA(Integer.class)) // Type check
                .body("progress.completedLogs", isA(Integer.class))
                .body("progress.percentage", isA(Float.class));

        System.out.printf("Successfully verified status for job ID: %d\n", JobIdHolder.jobId);
    }

    // -------------------------------------------------------------------------

    /**
     * Test Case 3: List Jobs (GET /api/jobs?status=...)
     * Verifies the job listing endpoint and pagination contract.
     */
    @Test
    void test3_ListJobs() {
        Response response = RestAssured.given()
                .queryParam("status", "PENDING")
                .queryParam("clientId", TEST_CLIENT_ID)
                .queryParam("page", 0)
                .queryParam("size", 10)
                .when()
                .get(); // Uses the configured base path /api/jobs

        // 1. Verify HTTP Status Code
        response.then().statusCode(200);

        // 2. Verify Pagination Contract fields
        response.then()
                .body("content", notNullValue()) // Should contain a list of job objects
                .body("content", isA(java.util.List.class))
                .body("totalElements", isA(Integer.class))
                .body("totalPages", isA(Integer.class))
                .body("size", equalTo(10)) // Should match the requested size
                .body("number", equalTo(0)); // Should match the requested page number

        System.out.println("Successfully verified the List Jobs contract.");

        // Optional: Verify the job submitted in test1 appears in the list
        if (JobIdHolder.jobId > 0) {
            response.then()
                    .body("content.jobId", hasItem((int)JobIdHolder.jobId));
            System.out.printf("Verified that job ID %d is present in the list.\n", JobIdHolder.jobId);
        }
    }
}
