package com.tripshot.example.embed;

import org.glassfish.jersey.server.ResourceConfig;

import jakarta.ws.rs.ApplicationPath;
import java.util.Properties;

@ApplicationPath("/")
public class App extends ResourceConfig {

  public App(Properties config) {
    register(new EmbedWidgetResource(config.getProperty("baseUrl"), config.getProperty("username"), config.getProperty("password")));
  }
}
