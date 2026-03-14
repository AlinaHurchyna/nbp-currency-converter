# UG Currency App

Aplikacja przygotowana w ramach zadania rekrutacyjnego na stanowisko Młodszego Programisty na Uniwersytecie Gdańskim.

## Funkcjonalności

Aplikacja:
- pobiera kurs USD/PLN z REST API NBP dla wskazanej daty,
- jeżeli dla danej daty kurs nie istnieje (np. weekend), pobiera kurs z poprzedniego dostępnego dnia,
- przelicza koszt zakupu komputerów z USD na PLN,
- zapisuje dane do bazy SQLite,
- zapisuje dane do pliku XML,
- umożliwia wyszukiwanie komputerów po fragmencie nazwy,
- umożliwia wyszukiwanie po dacie księgowania,
- pokazuje sortowanie po nazwie i po dacie księgowania.

## Dane wejściowe

- ACER Aspire – 345 USD – data księgowania 2026-01-05
- DELL Latitude – 543 USD – data księgowania 2026-01-11
- HP Victus – 346 USD – data księgowania 2026-01-19

## Wymagania

- Java 17 lub Java 21
- Maven 3.9+

## Uruchomienie

### 1. Budowanie projektu

```bash
mvn clean package
```

### 2. Uruchomienie aplikacji

```bash
java -jar target/ug-currency-app-1.0.0-jar-with-dependencies.jar
```

## Wynik działania

Po uruchomieniu aplikacja:
- wyświetli przeliczone wartości w konsoli,
- utworzy plik `faktura.xml`,
- utworzy bazę `computers.db`.

## Struktura bazy danych

Tabela: `computer_purchase`

Kolumny:
- `nazwa`
- `data_ksiegowania`
- `koszt_USD`
- `koszt_PLN`

## Uwagi projektowe

Rozwiązanie zostało przygotowane jako aplikacja konsolowa, aby zachować prostotę uruchomienia. Architektura jest rozdzielona na:
- model,
- service,
- repository,
- utility.

Dzięki temu kod można łatwo rozbudować do aplikacji webowej.
