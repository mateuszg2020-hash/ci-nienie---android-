# VIN CHECK – Android

Bezpłatna aplikacja Android do wstępnej weryfikacji VIN, z naciskiem na polskie źródła państwowe i jawne ograniczenia danych.

## Funkcje obecnej wersji
- Walidacja formatu VIN (17 znaków, bez I/O/Q).
- Dekodowanie VIN przez oficjalne API NHTSA vPIC.
- Próba pobrania akcji przywoławczych NHTSA na podstawie marki, modelu i roku zwróconych przez dekoder.
- Pola numeru rejestracyjnego i daty pierwszej rejestracji.
- Bezpośrednie przejście do bezpłatnej usługi Historia Pojazdu.
- Linki do oficjalnych źródeł NHTSA i dokumentacji CEPiK.
- Jawne rozróżnienie między brakiem danych a potwierdzonym brakiem zdarzeń.

## Ważne ograniczenia
- Polska usługa Historia Pojazdu wymaga numeru rejestracyjnego, VIN i daty pierwszej rejestracji. Dla części danych zagranicznych wymagany jest Profil Zaufany.
- Usługa Historia Pojazdu może pokazywać polską historię badań, stany licznika, status kradzieży i dostępne zagraniczne ryzyka, w tym informacje o wypadkach. Aplikacja otwiera oficjalną usługę; nie automatyzuje logowania ani nie pobiera jej danych.
- Publiczne API CEPiK udostępnia wybrane dane pojazdów, ale nie jest publicznym API pełnej historii szkód konkretnego VIN.
- NHTSA dotyczy przede wszystkim rynku USA. Wyniki dekodowania i akcji przywoławczych dla europejskich pojazdów mogą być ograniczone.
- Aplikacja nie ma dostępu do zamkniętych baz ubezpieczycieli ani komercyjnych baz carVertical, autoDNA czy CARFAX.
- Brak rekordu nie oznacza bezwypadkowości, braku kradzieży ani oryginalnego przebiegu.

## Darmowe źródła
- Historia Pojazdu: https://historiapojazdu.gov.pl/
- Gov.pl – zakres usługi i wymagane dane: https://www.gov.pl/web/gov/sprawdz-historie-pojazdu/
- CEPiK API: https://api.cepik.gov.pl/doc
- NHTSA vPIC: https://vpic.nhtsa.dot.gov/api/
- NHTSA Recalls: https://www.nhtsa.gov/recalls
- NHTSA Complaints: https://www.nhtsa.gov/vehicle/complaints

## Build
Projekt znajduje się w katalogu `VIN_CHECK`. GitHub Actions buduje APK po pushu do gałęzi `vin-check`. Gotowy plik znajdziesz w Actions → workflow → Artifacts.

Wymagania: JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9.
