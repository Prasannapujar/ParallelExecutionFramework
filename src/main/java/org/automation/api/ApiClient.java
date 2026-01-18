package org.automation.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class ApiClient {
   // private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);
    private  Logger logger=null ;
    private RequestSpecification requestSpec;

    public ApiClient() {
        RestAssured.baseURI = ApiConstants.BASE_URI;
         logger = LoggerFactory.getLogger(ApiClient.class);
        this.requestSpec = given()
                .contentType("application/json")
                .accept("application/json");
        logger.info("API Client initialized with base URI: {}", RestAssured.baseURI);
    }

    public ApiClient(String baseUri) {
        RestAssured.baseURI = baseUri;
        this.requestSpec = given()
                .contentType("application/json")
                .accept("application/json");
        logger.info("API Client initialized with custom base URI: {}", baseUri);
    }

    public ApiClient setHeader(String key, String value) {
        this.requestSpec = this.requestSpec.header(key, value);
        logger.debug("Header added: {} = {}", key, value);
        return this;
    }

    public ApiClient setHeaders(Map<String, String> headers) {
        this.requestSpec = this.requestSpec.headers(headers);
        logger.debug("Multiple headers added: {}", headers);
        return this;
    }

    public ApiClient setQueryParam(String key, String value) {
        this.requestSpec = this.requestSpec.queryParam(key, value);
        logger.debug("Query parameter added: {} = {}", key, value);
        return this;
    }

    public ApiClient setQueryParams(Map<String, String> params) {
        this.requestSpec = this.requestSpec.queryParams(params);
        logger.debug("Multiple query parameters added: {}", params);
        return this;
    }

    public ApiClient setPathParam(String key, String value) {
        this.requestSpec = this.requestSpec.pathParam(key, value);
        logger.debug("Path parameter added: {} = {}", key, value);
        return this;
    }

    public ApiClient setBody(Object body) {
        this.requestSpec = this.requestSpec.body(body);
        logger.debug("Request body set: {}", body);
        return this;
    }

    public ApiClient setBasicAuth(String username, String password) {
        this.requestSpec = this.requestSpec.auth().basic(username, password);
        logger.debug("Basic authentication set for user: {}", username);
        return this;
    }

    public ApiClient setBearerToken(String token) {
        this.requestSpec = this.requestSpec.auth().oauth2(token);
        logger.debug("Bearer token authentication set");
        return this;
    }

    public ApiClient setCookie(String name, String value) {
        this.requestSpec = this.requestSpec.cookie(name, value);
        logger.debug("Cookie added: {} = {}", name, value);
        return this;
    }

    public ApiClient setCookies(Map<String, String> cookies) {
        this.requestSpec = this.requestSpec.cookies(cookies);
        logger.debug("Multiple cookies added: {}", cookies);
        return this;
    }

    public Response get(String endpoint) {
        logger.info("Sending GET request to: {}", endpoint);
        Response response = this.requestSpec.get(endpoint);
        logResponse(response, "GET", endpoint);
        resetRequestSpec();
        return response;
    }

    public Response post(String endpoint) {
        logger.info("Sending POST request to: {}", endpoint);
        Response response = this.requestSpec.post(endpoint);
        logResponse(response, "POST", endpoint);
        resetRequestSpec();
        return response;
    }

    public Response put(String endpoint) {
        logger.info("Sending PUT request to: {}", endpoint);
        Response response = this.requestSpec.put(endpoint);
        logResponse(response, "PUT", endpoint);
        resetRequestSpec();
        return response;
    }

    public Response patch(String endpoint) {
        logger.info("Sending PATCH request to: {}", endpoint);
        Response response = this.requestSpec.patch(endpoint);
        logResponse(response, "PATCH", endpoint);
        resetRequestSpec();
        return response;
    }

    public Response delete(String endpoint) {
        logger.info("Sending DELETE request to: {}", endpoint);
        Response response = this.requestSpec.delete(endpoint);
        logResponse(response, "DELETE", endpoint);
        resetRequestSpec();
        return response;
    }

    private void logResponse(Response response, String method, String endpoint) {
        logger.info("{} {} - Status Code: {}, Response Time: {}ms",
                method, endpoint, response.getStatusCode(), response.getTime());
        if (response.getStatusCode() >= 400) {
            logger.error("Error response body: {}", response.asString());
        } else {
            logger.debug("Response body: {}", response.asString());
        }
    }

    private void resetRequestSpec() {
        this.requestSpec = given()
                .contentType("application/json")
                .accept("application/json");
    }

    public ApiClient URLEncoding(Boolean flag)
    {
        this.requestSpec.urlEncodingEnabled(flag);
        logger.debug("URL encoding enabled");
        return this;
    }

    // Utility methods for common validations
    public boolean isStatusCodeSuccess(Response response) {
        return response.getStatusCode() >= 200 && response.getStatusCode() < 300;
    }

    public boolean isStatusCodeClientError(Response response) {
        return response.getStatusCode() >= 400 && response.getStatusCode() < 500;
    }

    public boolean isStatusCodeServerError(Response response) {
        return response.getStatusCode() >= 500;
    }

    public boolean isResponseTimeAcceptable(Response response, long maxTimeInMs) {
        return response.getTime() <= maxTimeInMs;
    }
}