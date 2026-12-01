UPDATE links AS link
SET click_count = (
    SELECT SUM(duplicate.click_count)
    FROM links AS duplicate
    WHERE duplicate.destination = link.destination
      AND duplicate.redirect_status = link.redirect_status
)
WHERE link.id = (
    SELECT MIN(original.id)
    FROM links AS original
    WHERE original.destination = link.destination
      AND original.redirect_status = link.redirect_status
);

DELETE FROM links AS link
WHERE link.id <> (
    SELECT MIN(original.id)
    FROM links AS original
    WHERE original.destination = link.destination
      AND original.redirect_status = link.redirect_status
);
