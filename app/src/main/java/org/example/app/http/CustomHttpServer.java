package org.example.app.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import lombok.extern.slf4j.Slf4j;
import org.example.app.dto.DataDto;
import org.example.app.database.DataRepository;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class CustomHttpServer extends Thread {


    //Java HTTPserver
    private final HttpServer server;

    //Initializing our DataRespository
    private final DataRepository repository;

    //Jackson library ObjectMapper
    private final ObjectMapper objectMapper;

    //HTTP status codes
    private static final int HTTP_OK = 200;
    private static final int HTTP_NO_CONTENT = 204;
    private static final int HTTP_BAD_REQUEST = 400;
    private static final int HTTP_METHOD_NOT_ALLOWED = 405;
    private static final int HTTP_INTERNAL_SERVER_ERROR = 500;

    //Special value for no response body
    private static final int RESPONSE_LENGTH_NONE = -1;


    public CustomHttpServer(final int serverPort, final DataRepository repository) throws IOException {
        this.repository = repository;
        this.objectMapper = createConfiguredObjectMapper();

        HttpServer server = HttpServer.create(new InetSocketAddress(serverPort), 0);

        //Setting up api path for endpoint handling
        server.createContext("/api", exchange -> {
            try {
                switch (exchange.getRequestMethod()) {
                    case "OPTIONS" -> handleOptionsRequest(exchange);
                    case "GET" -> handleGetRequest(exchange);
                    default -> exchange.sendResponseHeaders(HTTP_METHOD_NOT_ALLOWED, RESPONSE_LENGTH_NONE);
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                exchange.sendResponseHeaders(HTTP_INTERNAL_SERVER_ERROR, RESPONSE_LENGTH_NONE);
            } finally {
                exchange.close();
            }
        });

        //Assigning one thread per request
        server.setExecutor(Executors.newThreadPerTaskExecutor(
                Thread.ofVirtual().name("http-server-", 0).factory()
        ));
        this.server = server;
    }

    //Switch-case OPTIONS Request
    private void handleOptionsRequest(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);
        exchange.sendResponseHeaders(HTTP_NO_CONTENT, RESPONSE_LENGTH_NONE);
    }

    //Switch-case GET Request
    private void handleGetRequest(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);
        Map<String, List<String>> params = splitQuery(exchange.getRequestURI().getQuery());

        String startDateStr = getFirstOrNull(params, "startDate");
        String endDateStr = getFirstOrNull(params, "endDate");

        if (startDateStr == null || endDateStr == null) {
            exchange.sendResponseHeaders(HTTP_BAD_REQUEST, RESPONSE_LENGTH_NONE);
            return;
        }

        List<DataDto> dataList = repository.findBetweenDates(toDate(startDateStr), toDate(endDateStr));
        byte[] json = objectMapper.writeValueAsBytes(dataList);
        exchange.sendResponseHeaders(HTTP_OK, json.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(json);
        }
    }

    //CORS (Cross-Origin Resource Sharing) setup
    //We know wildcarding is bad practice, however for this it just makes the whole configuring easier
    private void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "*");
        exchange.getResponseHeaders().add("Content-Type", "application/json");
    }

    private String getFirstOrNull(Map<String, List<String>> params, String key) {
        List<String> values = params.get(key);
        //Ternary expression, works like: if value exist then return that, if not then return null. "Compressed if-else statement"
        return (values != null && !values.isEmpty()) ? values.get(0) : null;
    }

    //JSON Mapper setup
    private static ObjectMapper createConfiguredObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.WRITE_DATES_WITH_ZONE_ID);
        //Ensures it works off local time
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    //toString method for date, needs to happen for DB entry
    private LocalDateTime toDate(String iso) {
        return OffsetDateTime.parse(iso).toLocalDateTime();
    }

    // puts query parameters in a map(key -- param name(everything before "="),
    // value -- list of values after "=")
    public static Map<String, List<String>> splitQuery(String query) {
        if (query == null || query.isEmpty()) {
            return Map.of();
        }

        return Pattern.compile("&").splitAsStream(query)
                .map(s -> Arrays.copyOf(s.split("=", 2), 2))
                .collect(Collectors.toMap(
                        s -> s[0],
                        s -> List.of(s[1].split(","))
                ));
    }


    //called inside Thread.start() method
    //runs the library server
    @Override
    public void run() {
        server.start();
    }

    //used in App.java
    public static CustomHttpServer createAndStart(final int serverPort, final DataRepository repository) throws IOException {
        CustomHttpServer server = new CustomHttpServer(serverPort, repository);
        //runs the thread
        //then it call method run() above which starts library http class
        server.start();
        return server;
    }
}