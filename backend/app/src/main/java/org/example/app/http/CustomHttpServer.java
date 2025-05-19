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
                //exchange is a variable that server will pass to this implementation when a request is received
                if (exchange.getRequestMethod().equals("GET")) {
                    Map<String, List<String>> params = splitQuery(exchange.getRequestURI().getQuery());
                    String startDateStr = params.get("startDate").getFirst();
                    String endDateStr = params.get("endDate").getFirst();
                    if (startDateStr == null || endDateStr == null) {
                        // in case no request parameters were passed
                        exchange.sendResponseHeaders(404, -1);
                    } else {
                        List<DataDto> datas = repository.findBetweenDates(toDate(startDateStr), toDate(endDateStr));
                        // response is sent in bytes
                        byte[] json = objectMapper.writeValueAsBytes(datas);
                        exchange.sendResponseHeaders(200, json.length);
                        // return output stream to transmit the response to client
                        OutputStream output = exchange.getResponseBody();
                        output.write(json);
                        //sends response
                        output.flush();
                    }
                } else {
                    // if not a GET request, error
                    exchange.sendResponseHeaders(405, -1);
                }
            } catch (Exception e) { // for any kind of error
                log.error(e.getMessage(), e);
                exchange.sendResponseHeaders(500, -1);
            } finally {
                // closes connection after sending response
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
