package com.design.shortenurl.model;

public record Link(long id, String code, String destination, int redirectStatus, long clickCount) {
}
