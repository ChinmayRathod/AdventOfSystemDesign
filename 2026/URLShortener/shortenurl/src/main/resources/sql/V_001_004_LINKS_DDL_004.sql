CREATE UNIQUE INDEX links_destination_status_unique
ON links (destination, redirect_status);
