package com.tripshot.example.embed;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.glassfish.jersey.servlet.ServletContainer;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class Main {

  private static void usage() {
    System.err.println("usage : --config <configfile>");
    System.exit(1);
  }

  public static void main(String args[]) throws Exception {

    if ( args.length != 2 || !args[0].equals("--config") )
      usage();

    Path configFile = Paths.get(args[1]);

    Properties config = new Properties();
    try (InputStream is = Files.newInputStream(configFile)) {
      config.load(is);
    }

    ServletContextHandler context = new ServletContextHandler();
    context.setContextPath("/");

    ServletContainer servletContainer = new ServletContainer(new App(config));
    context.addServlet(new ServletHolder(servletContainer), "/*");

    Server jettyServer = new Server();
    jettyServer.setHandler(context);

    ServerConnector httpConnector = new ServerConnector(jettyServer);
    httpConnector.setPort(8080);
    jettyServer.addConnector(httpConnector);

    try {
      jettyServer.start();
      jettyServer.join();
    } finally {
      jettyServer.destroy();
    }
  }

}
