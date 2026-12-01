package com.design.shortenurl.repository;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.design.shortenurl.model.Link;

@Repository
public class LinkRepository {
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

    public void incrementClickCount(String code) {
        jdbc.update("UPDATE links SET click_count = click_count + 1 WHERE code = ?", code);
    }
}
