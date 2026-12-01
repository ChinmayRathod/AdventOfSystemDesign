# Redirection

## Current implementation

`LinkController` resolves GET /{code} through `LinkService` and `LinkRepository`.

## Proposed design

`GET /{code}` returns the stored status and exact destination in the Location header. Unknown codes return 404. A 302 response uses Cache-Control: no-store.

## Verification

Three live 302 requests returned the exact `https://example.com/path?x=1` Location header. The saved code still redirected after an app restart. A live 301 request returned the expected Location header. An unknown code returned 404.
