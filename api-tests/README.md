# API tests (Person 3)

Two files that test the same 73 requests. Use whichever you like; the assignment accepts either.

| File | Use it with |
|---|---|
| `Library-API.postman_collection.json` | Postman (every request also has automatic tests) |
| `library-api.http` | IntelliJ (HTTP Client) or VS Code ("REST Client" extension) |

## Before you run anything
1. PostgreSQL is running, the `library` database exists, and the seed SQL script has been run.
2. `application.properties` has your real password.
3. The app is running on port 8080.

## Postman
1. Import `Library-API.postman_collection.json`.
2. Click the collection > **Run** > **Run Library API** (keep the order).
3. Everything should be green. The run creates its own data and deletes it at the end, so you can run it again.

`baseUrl` is a collection variable (`http://localhost:8080`). Change it there if the port changes.

## .http file
Open it and use "Run all requests in file" (IntelliJ), or "Send Request" on each one (VS Code). Go top to bottom.
Each request has a `# expect: <status>` line. If you get a different status, that endpoint has a bug.
If a `{{createAuthor.response.body.$.id}}` reference shows red in your editor, update the editor or tell me; the `.http` file only needs the ids it saves from earlier requests.

## What is covered
| Requirement | Where |
|---|---|
| CRUD for authors, books, members | Folders 1, 2, 3 |
| Loans: GET, POST, DELETE only (PUT is 405) | Folder 4 |
| `PUT /loans/{id}/return`, `GET /authors/{id}/books`, `GET /members/{id}/loans` | Folders 2 and 4 |
| 400 validation (name, title, isbn, year 1450-2100, copies >= 1, email, empty loan body, malformed JSON) | Folders 1-4, body must list the field |
| 404 for unknown id, and for unknown author/book/member id inside a body | Folders 1-4 |
| Rule 1: duplicate isbn (POST and PUT) | Folder 2 |
| Rule 2: no copies left, and a returned copy can be borrowed again | Folder 4 |
| Rule 3: same member, same book, not returned yet (and allowed after returning) | Folder 4 |
| Rule 4: return an already returned loan | Folder 4 |
| Server sets the dates: borrow date = today, due date = +14 days (client dates ignored) | Folder 4, first loan |
| Delete blocked by related rows: author with books, book with loans, member with loans (409) | Folder 5 |
| DELETE returns 204 for all four entities | Folder 6 |

## JSON field names I assumed (please confirm with Person 1 and Person 2)
- Author: `name`, `country`
- Book: `title`, `isbn`, `publishedYear`, `copies`, `authorId`
- Member: `name`, `email`, `joinedOn`
- Loan request: `bookId`, `memberId`
- Loan response: `id`, `returned`, and the two dates as `loanDate`/`dueDate` (or `borrowedOn`/`dueOn`, both are accepted by the date test)
- Error body: `status`, `message`, `fields` (this one matches `ApiError` in the repo)

If a name differs, search and replace it in both files.
