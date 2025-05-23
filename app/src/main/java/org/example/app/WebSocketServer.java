package org.example.app;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.websocket.jakarta.server.config.JakartaWebSocketServletContainerInitializer;

import jakarta.servlet.ServletContext;
import jakarta.websocket.DeploymentException;

public class WebSocketServer {

    public WebSocketServer() throws Exception {
        //Initialize and create a new server
        Server server = new Server(8080);

        //Initialize and create a new Servlet context handler
        //It manages our HTTP requests and sessions, Sessions are handled abit like objects
        ServletContextHandler contextManager = new ServletContextHandler(ServletContextHandler.SESSIONS);
        contextManager.setContextPath("/"); // "/" Means we set path to ROOT
        //We're telling the server object to handle all requests via the contextManager object.
        server.setHandler(contextManager);

        // Register the WebSocket endpoint
        JakartaWebSocketServletContainerInitializer.configure(contextManager, (ServletContext servletContext, jakarta.websocket.server.ServerContainer wsContainer) -> {
            try {
                wsContainer.setDefaultMaxSessionIdleTimeout(600000000); // To prevent websocket from timing out (closing)
                wsContainer.addEndpoint(WebSocketEndpoint.class);
            } catch (DeploymentException e) {
                throw new RuntimeException(e);
            }
        });
        server.start();
        System.out.println("Server started at ws://localhost:8080/ws");
        server.join();
    }
}
