package org.example.app.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

    // build-in java thing
    private final HttpServer server;
    private final DataRepository repository;
    //from jackson library
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CustomHttpServer(final int serverPort, final DataRepository repository) throws IOException {
        this.repository = repository;
        // settings for json mapper
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.enable(SerializationFeature.WRITE_DATES_WITH_ZONE_ID);
        // it makes it work with local date time correctly
        objectMapper.registerModule(new JavaTimeModule());
        HttpServer server = HttpServer.create(new InetSocketAddress(serverPort), 0);
        // creates endpoint handler
        server.createContext("/api", (exchange) -> {
            try {
                if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "*");
                    exchange.getResponseHeaders().add("Content-Type", "application/json");

                    exchange.sendResponseHeaders(204, -1);
                    return;
                }

                if (exchange.getRequestMethod().equals("GET")) {
                    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "*");
                    exchange.getResponseHeaders().add("Content-Type", "application/json");


                    Map<String, List<String>> params = splitQuery(exchange.getRequestURI().getQuery());
                    String startDateStr = params.get("startDate").getFirst();
                    String endDateStr = params.get("endDate").getFirst();

                    if (startDateStr == null || endDateStr == null) {
                        exchange.sendResponseHeaders(400, -1);
                    } else {
                        //else block is executed if the query parameters
                        // startDateStr endDateStr are not null
                        // this block of code retrieves data
                        // from the database(if there is something to retrieve), maps it to json,
                        // writes the json to the output stream(a stream between http server and client)
                        // and send json to out client
                        List<DataDto> datas = repository.findBetweenDates(toDate(startDateStr), toDate(endDateStr));
                        byte[] json = objectMapper.writeValueAsBytes(datas);
                        exchange.sendResponseHeaders(200, json.length);
                        OutputStream output = exchange.getResponseBody();
                        output.write(json);
                        output.flush();
                    }
                } else {
                    exchange.sendResponseHeaders(405, -1);
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                exchange.sendResponseHeaders(500, -1);
            } finally {
                exchange.close();
            }
        });
        // one thread per request
        server.setExecutor(Executors.newThreadPerTaskExecutor(
                Thread.ofVirtual().name("http-server-", 0).factory()
        ));
        this.server = server;
    }
    // to turn string(query parameter) to local date time
    LocalDateTime toDate(String iso) {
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
    @Override
    public void run() {
        server.start();
    }

    //used in App.java
    public static CustomHttpServer createAndStart(final int serverPort, final DataRepository repository) throws IOException {
        CustomHttpServer server = new CustomHttpServer(serverPort, repository);
        server.start();
        return server;
    }
}