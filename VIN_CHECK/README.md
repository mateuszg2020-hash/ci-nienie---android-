# VIN CHECK – Android

Polskojęzyczna aplikacja Android do wstępnej weryfikacji VIN.

## Co działa
- Walidacja formatu VIN (17 znaków, bez I/O/Q).
- Dekodowanie VIN przez oficjalne API NHTSA vPIC.
- Pobieranie kampanii przywoławczych i zgłoszeń usterek NHTSA.
- Czytelne oznaczenie źródła i ograniczeń danych.
- Skróty do polskiej usługi Historia Pojazdu oraz CEPiK.
- Raport tekstowy do udostępnienia.

## Ważne ograniczenia
NHTSA dotyczy przede wszystkim rynku USA. Wynik „brak danych” nie oznacza braku szkód, kradzieży ani problemów. Polska Historia Pojazdu wymaga również numeru rejestracyjnego i daty pierwszej rejestracji. Aplikacja nie omija zabezpieczeń ani nie scrapuje serwisów państwowych.

## Build
Projekt znajduje się w katalogu `VIN_CHECK`. GitHub Actions buduje APK po pushu do gałęzi `vin-check`. Gotowy plik znajdziesz w Actions → workflow → Artifacts.

Wymagania: JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9.

## Źródła
- NHTSA vPIC: https://vpic.nhtsa.dot.gov/api/
- NHTSA Recalls: https://www.nhtsa.gov/recalls
- Historia Pojazdu: https://historiapojazdu.gov.pl/
- CEPiK: https://www.gov.pl/web/cepik
