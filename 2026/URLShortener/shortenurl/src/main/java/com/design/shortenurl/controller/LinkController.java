package com.design.shortenurl.controller;

import java.net.URI;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.design.shortenurl.model.Link;
import com.design.shortenurl.service.ClickCounter;
import com.design.shortenurl.service.LinkService;

@RestController
public class LinkController {
    public record CreateLinkRequest(String destination, Integer redirectStatus) {}
    public record CreateLinkResponse(String code, String shortUrl) {}
    public record LinkStatsResponse(String code, long clickCount) {}

    private final LinkService links;
    private final ClickCounter clicks;

    public LinkController(LinkService links, ClickCounter clicks) {
        this.links = links;
        this.clicks = clicks;
    }

    @PostMapping("/links")
    public ResponseEntity<CreateLinkResponse> create(@RequestBody CreateLinkRequest request) {
        Link link = links.create(request.destination(), request.redirectStatus() == null ? 302 : request.redirectStatus());
        String shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .pathSegment(link.code()).toUriString();
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateLinkResponse(link.code(), shortUrl));
    }

    @GetMapping("/links/{code}/stats")
    public ResponseEntity<LinkStatsResponse> stats(@PathVariable String code) {
        return links.find(code)
                .map(link -> ResponseEntity.ok(new LinkStatsResponse(code, link.clickCount())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{code:[0-9A-Za-z]+}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        return links.find(code).map(link -> {
            clicks.record(code);
            return ResponseEntity.status(link.redirectStatus())
                    .location(URI.create(link.destination()))
                    .header(HttpHeaders.CACHE_CONTROL, link.redirectStatus() == 302 ? "no-store" : "public")
                    .<Void>build();
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ExceptionHandler({IllegalArgumentException.class, NullPointerException.class})
    public ResponseEntity<Map<String, String>> invalidInput(Exception error) {
        return ResponseEntity.badRequest().body(Map.of("error", error.getMessage() == null ? "Invalid request" : error.getMessage()));
    }
}
