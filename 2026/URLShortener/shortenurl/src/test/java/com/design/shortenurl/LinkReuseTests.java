package com.design.shortenurl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import com.design.shortenurl.repository.LinkRepository;
import com.design.shortenurl.service.LinkService;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:link_reuse;DB_CLOSE_DELAY=-1")
class LinkReuseTests {
    @Autowired
    private LinkService links;

    @Autowired
    private LinkRepository repository;

    @Test
    void reusesMatchingDestinationAndStatusWithoutResettingClicks() {
        LinkService.CreateResult first = links.create("https://example.com/same", 302);
        repository.incrementClickCount(first.link().code());

        LinkService.CreateResult second = links.create("https://example.com/same", 302);
        LinkService.CreateResult permanent = links.create("https://example.com/same", 301);

        assertThat(first.created()).isTrue();
        assertThat(second.created()).isFalse();
        assertThat(second.link().code()).isEqualTo(first.link().code());
        assertThat(repository.findByCode(first.link().code()).orElseThrow().clickCount()).isEqualTo(1);
        assertThat(permanent.link().code()).isNotEqualTo(first.link().code());
    }
}
