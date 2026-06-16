package com.example.microservice1;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class HelloController {

    private final Logger logger = LoggerFactory.getLogger(HelloController.class);

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping("/hello")
    public String hello() {
        logger.info("handling /hello, trace={}", MDC.get("traceId"));
        return "hello from m1";
    }

    @GetMapping("/call")
    public String callRemote() {
        String traceId = MDC.get("traceId");
        logger.info("calling remote /hello, trace={}", traceId);
        HttpHeaders headers = new HttpHeaders();
        if (traceId != null) {
            headers.set("X-Trace-Id", traceId);
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> resp = restTemplate.exchange("http://localhost:8080/hello", HttpMethod.GET, entity,
                String.class);
        return "m1->" + resp.getBody();
    }
}
