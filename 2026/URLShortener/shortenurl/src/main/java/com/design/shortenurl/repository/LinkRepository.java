package com.design.shortenurl.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.design.shortenurl.model.Link;

@Repository
public class LinkRepository {
    public record PopularDestination(String destination, long clickCount) {}
    public record ClickSummary(long totalRedirects, List<PopularDestination> topDestinations) {}
    private final JdbcTemplate jdbc;

    public LinkRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(Link link) {
        jdbc.update("INSERT INTO links (id, code, destination, redirect_status) VALUES (?, ?, ?, ?)",
                link.id(), link.code(), link.destination(), link.redirectStatus());
    }

    public Optional<Link> findByCode(String code) {
        return jdbc.query(
                "SELECT id, code, destination, redirect_status, click_count FROM links WHERE code = ?",
                (rs, row) -> new Link(rs.getLong("id"), rs.getString("code"),
                        rs.getString("destination"), rs.getInt("redirect_status"),
                        rs.getLong("click_count")),
                code).stream().findFirst();
    }

    public Optional<Link> findByDestinationAndStatus(String destination, int status) {
        return jdbc.query(
                "SELECT id, code, destination, redirect_status, click_count FROM links WHERE destination = ? AND redirect_status = ?",
                (rs, row) -> new Link(rs.getLong("id"), rs.getString("code"),
                        rs.getString("destination"), rs.getInt("redirect_status"),
                        rs.getLong("click_count")),
                destination, status).stream().findFirst();
    }

    public ClickSummary clickSummary() {
        Long total = jdbc.queryForObject("SELECT COALESCE(SUM(click_count), 0) FROM links", Long.class);
        List<PopularDestination> top = jdbc.query(
                "SELECT destination, SUM(click_count) AS clicks FROM links "
                        + "GROUP BY destination ORDER BY clicks DESC, destination ASC LIMIT 5",
                (rs, row) -> new PopularDestination(rs.getString("destination"), rs.getLong("clicks")));
        return new ClickSummary(total == null ? 0 : total, top);
    }

    public void incrementClickCount(String code) {
        jdbc.update("UPDATE links SET click_count = click_count + 1 WHERE code = ?", code);
    }
}
