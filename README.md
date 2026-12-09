# ServerMonitorBackend

Backend sklepu dla serwera Minecraft: produkty (zestawy przedmiotów i przywilejów), zakupy graczy, pliki do produktów i eksport CSV.
Spring Boot 4.1, Java 25, Gradle (Groovy DSL), PostgreSQL, Thymeleaf, Keycloak.

## Uruchomienie

```bash
docker compose up -d      # PostgreSQL (port 5433) + Keycloak (port 8180)
./gradlew bootRun         # aplikacja na http://localhost:3001
./gradlew test            # testy
```

Keycloak potrzebuje ok. 30 s na start; aplikację uruchamiamy, gdy działa `http://localhost:8180`.

| Co | Adres |
|---|---|
| Panel (Thymeleaf) | http://localhost:3001/panel/products |
| Swagger (OpenAPI) | http://localhost:3001/swagger-ui.html |
| Logowanie | http://localhost:3001/oauth2/authorization/keycloak |
| Konsola Keycloak | http://localhost:8180 (admin / admin) |

Użytkownicy testowi (z `keycloak/realm.json`):

| Login | Hasło | Role |
|---|---|---|
| admin | admin | ADMIN, PLAYER |
| player | player | PLAYER |

## Encje i reguły walidacji

**Product** (encja główna)
- `name` – tekst, wymagany, długość 3–30
- `price` – liczba, zakres 10–10000
- `version` – wersja do blokady optymistycznej (`@Version`), wymagana przy zmianie

**ProductItem** (encja podrzędna, należy do jednego produktu)
- `amount` – liczba dodatnia (`@Positive`)
- klucz: (produkt, przedmiot)

**Purchase** (zakup produktu)
- `status` – pole wyliczeniowe: `OPEN`, `CLAIMED`, `CLOSED` (filtr i stronicowanie – R2.3, uzgodnione z prowadzącym)

Błędne dane dają `400` z listą błędnych pól i nic nie zapisują.

## Reguła biznesowa (409)

Zakupu w stanie `CLOSED` nie można odebrać ponownie – `GET /purchase/get` zwraca `409 PURCHASE_ALREADY_CLAIMED`.
Zmiana produktu z nieaktualną wersją zwraca `409 VERSION_CONFLICT`.

## Transakcja (R3.1) i dziennik (R3.3)

`POST /purchase/create` w jednej transakcji:
1. dodaje wiersz do `purchases`,
2. zwiększa `users.money_spend` o cenę produktu.

Jeśli coś się nie uda po pierwszym zapisie, cała transakcja jest wycofywana – w bazie nie zostaje żadna zmiana.

Na początku operacji `PurchaseLogService.logAttempt()` zapisuje wpis do `purchase_logs` w osobnej transakcji (`REQUIRES_NEW`), więc wpis zostaje także po wycofaniu zakupu.

## Pliki (R4.1)

- dozwolone typy: `image/png`, `image/jpeg`, `application/pdf`
- maksymalny rozmiar: **2 MB**
- za duży plik → `413`, niedozwolony typ → `415`; plik nie jest zapisywany

## Role (R5.4)

| Rola | Uprawnienia |
|---|---|
| PLAYER | tworzy zakupy, widzi swoje zakupy i profil, lista zakupów po statusie |
| ADMIN | wszystko co PLAYER + tworzenie, zmiana i usuwanie produktów, pliki, lista wszystkich zakupów i użytkowników |

Brak logowania → `401`, brak uprawnienia → `403`.

## Najważniejsze endpointy

| Metoda | Ścieżka | Opis |
|---|---|---|
| GET | `/product/all` | lista produktów |
| GET | `/product/{id}` | jeden produkt (404 dla nieznanego id) |
| POST | `/product/create` | dodanie (201 + `Location`) |
| PATCH | `/product/edit` | zmiana (200, wymaga `version`) |
| DELETE | `/product/delete/{id}` | usunięcie (204) |
| GET | `/item/product/{id}` | przedmioty jednego produktu |
| POST | `/product/item/add/{id}` | dodanie przedmiotu do produktu |
| GET | `/item/product/all` | wszystkie przedmioty z nazwą produktu (bez N+1) |
| GET | `/purchase/{status}?page=0&size=10` | zakupy po statusie, stronicowane (domyślnie 10, max 50) |
| POST | `/purchase/create` | nowy zakup |
| POST | `/product/{id}/files` | dodanie pliku (multipart) |
| GET | `/product/{id}/files` | lista plików produktu |
| GET | `/product/files/{fileId}` | pobranie pliku |
| GET | `/product/export` | eksport produktów do CSV |

## Spełnione wymagania

R1.1, R1.2, R1.3, R1.4, R1.5, R1.6,
R2.1, R2.2, R2.3,
R3.1, R3.2, R3.3,
R4.1, R4.2, R4.3,
R5.1, R5.2, R5.3, R5.4
