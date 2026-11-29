# DriveReflex – tester sprawności psychomotorycznej

DriveReflex to aplikacja desktopowa napisana w Javie (JavaFX), która mierzy czas reakcji, np. kandydatów na kierowców. Zawiera cztery testy: prosty i złożony czas reakcji na bodźce wzrokowe (zapalająca się lampka) oraz słuchowe (sygnał dźwiękowy). Każdy test poprzedzają opis przebiegu i krótka sesja szkoleniowa bez oceny, po których następuje test właściwy złożony z 10 prób. Na koniec aplikacja pokazuje wyniki: średni, najlepszy i najgorszy czas, liczbę błędów, tabelę wszystkich prób i wykres. Wyniki są zapisywane w pliku `driverreflex-results.properties`, a ich zestawienie dla wszystkich testów można obejrzeć w menu, w zakładce „Podsumowanie wyników”.

## Wymagania

- JDK w wersji 25 lub nowszej,
- Maven nie jest potrzebny osobno, bo projekt zawiera Maven Wrapper (`mvnw`).

## Uruchomienie

W katalogu projektu wykonaj:

```bash
./mvnw clean javafx:run
```

Na Windowsie:

```bash
mvnw.cmd clean javafx:run
```

Przy pierwszym uruchomieniu Maven pobierze potrzebne biblioteki, co może potrwać chwilę.

Aplikację można też uruchomić w IntelliJ IDEA: otwórz projekt jako projekt Maven i uruchom klasę `HelloApplication` (albo `Launcher`).

## Sterowanie

| Test | Reakcja |
|---|---|
| Prosty wzrokowy | spacja, gdy zapali się zielona lampka |
| Prosty słuchowy | spacja, gdy usłyszysz dźwięk |
| Złożony wzrokowy | A – lewa lampka, L – prawa lampka |
| Złożony słuchowy | A – ton wysoki, L – ton niski |

Naciśnięcie klawisza przed pojawieniem się bodźca, brak reakcji w ciągu 1,5 s lub zły klawisz są liczone jako błąd.