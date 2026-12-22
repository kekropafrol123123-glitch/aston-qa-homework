import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class PostmanEchoTest {

    private static final String BASE_URL = "https://postman-echo.com";
    private static final String BODY_TEXT = "This is expected to be sent back as part of response body.";

    // 1. GET
    @Test
    public void testGet() {
        given()
                .queryParam("foo1", "bar1")
                .queryParam("foo2", "bar2")
                .when()
                .get(BASE_URL + "/get")
                .then()
                .statusCode(200)
                .body("args.foo1", equalTo("bar1"))
                .body("args.foo2", equalTo("bar2"))
                .body("url", equalTo("https://postman-echo.com/get?foo1=bar1&foo2=bar2"));
    }

    // 2. POST (raw text)
    @Test
    public void testPostRawText() {
        given()
                .contentType(ContentType.TEXT)
                .body(BODY_TEXT)
                .when()
                .post(BASE_URL + "/post")
                .then()
                .statusCode(200)
                .body("data", equalTo(BODY_TEXT));
    }

    // 3. POST (form-data) — обязательно явно указываем contentType, иначе сервер возвращает 500
    @Test
    public void testPostFormData() {
        given()
                .contentType("application/x-www-form-urlencoded;charset=UTF-8")
                .formParam("foo1", "bar1")
                .formParam("foo2", "bar2")
                .when()
                .post(BASE_URL + "/post")
                .then()
                .statusCode(200)
                .body("form.foo1", equalTo("bar1"))
                .body("form.foo2", equalTo("bar2"));
    }

    // 4. PUT
    @Test
    public void testPut() {
        given()
                .contentType(ContentType.TEXT)
                .body(BODY_TEXT)
                .when()
                .put(BASE_URL + "/put")
                .then()
                .statusCode(200)
                .body("data", equalTo(BODY_TEXT));
    }

    // 5. PATCH
    @Test
    public void testPatch() {
        given()
                .contentType(ContentType.TEXT)
                .body(BODY_TEXT)
                .when()
                .patch(BASE_URL + "/patch")
                .then()
                .statusCode(200)
                .body("data", equalTo(BODY_TEXT));
    }

    // 6. DELETE
    @Test
    public void testDelete() {
        given()
                .when()
                .delete(BASE_URL + "/delete")
                .then()
                .statusCode(200)
                .body("url", equalTo("https://postman-echo.com/delete"));
    }
}