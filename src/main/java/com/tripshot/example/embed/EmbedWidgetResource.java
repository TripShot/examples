package com.tripshot.example.embed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Path("v1")
public class EmbedWidgetResource {

  private static final ObjectMapper MAPPER = new ObjectMapper();

  private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

  private final String baseUrl;

  private final String username;

  private final String password;

  public EmbedWidgetResource(String baseUrl, String username, String password) {
    this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    this.username = Objects.requireNonNull(username, "username");
    this.password = Objects.requireNonNull(password, "password");
  }

  @GET
  @Path("token")
  @Produces("text/plain")
  public Response getTripshotToken() throws IOException, InterruptedException {

    Map<String, Object> loginRequest = new LinkedHashMap<>();
    loginRequest.put("username", username);
    loginRequest.put("password", password);
    loginRequest.put("transient", true);

    HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/v1/login"))
      .timeout(Duration.ofSeconds(30))
      .header("Content-Type", "application/json")
      .header("Accept", "application/json")
      .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(loginRequest)))
      .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200)
      return Response.status(Response.Status.BAD_GATEWAY).entity("TripShot login failed").build();

    JsonNode token = MAPPER.readTree(response.body()).get("token");
    if (token == null || !token.isTextual())
      return Response.status(Response.Status.BAD_GATEWAY).entity("TripShot login returned no token").build();

    return Response.ok(token.asText()).build();
  }

  @GET
  @Path("top.html")
  @Produces("text/html")
  public Response getTop() {
    InputStream resource = EmbedWidgetResource.class.getClassLoader().getResourceAsStream("top.html");
    return Response.ok(resource).build();
  }
}
