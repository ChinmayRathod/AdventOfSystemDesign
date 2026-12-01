package com.design.shortenurl.service;

import java.net.URI;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;

import com.design.shortenurl.model.Link;
import com.design.shortenurl.repository.LinkRepository;

@Service
public class LinkService {
    public record CreateResult(Link link, boolean created) {}
    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private final LinkRepository repository;
    private final SnowflakeIdGenerator idGenerator;

    public LinkService(LinkRepository repository, SnowflakeIdGenerator idGenerator) {
        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    public CreateResult create(String destination, int redirectStatus) {
        URI uri;
        try {
            uri = URI.create(destination);
        } catch (RuntimeException error) {
            throw new IllegalArgumentException("Invalid destination URL");
        }
        if (destination.length() > 2048 || uri.getHost() == null
                || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || (redirectStatus != 301 && redirectStatus != 302)) {
            throw new IllegalArgumentException("Use an HTTP(S) URL and redirect status 301 or 302");
        }
        Optional<Link> existing = repository.findByDestinationAndStatus(destination, redirectStatus);
        if (existing.isPresent()) {
            return new CreateResult(existing.get(), false);
        }
        long id = idGenerator.nextId();
        Link link = new Link(id, encode(id), destination, redirectStatus, 0);
        try {
            repository.insert(link);
            return new CreateResult(link, true);
        } catch (DuplicateKeyException error) {
            return repository.findByDestinationAndStatus(destination, redirectStatus)
                    .map(saved -> new CreateResult(saved, false))
                    .orElseThrow(() -> error);
        }
    }

    public Optional<Link> find(String code) {
        return repository.findByCode(code);
    }

    public LinkRepository.ClickSummary clickSummary() {
        return repository.clickSummary();
    }

    private String encode(long number) {
        StringBuilder code = new StringBuilder();
        do {
            code.append(ALPHABET.charAt((int) (number % 62)));
            number /= 62;
        } while (number > 0);
        return code.reverse().toString();
    }
}
