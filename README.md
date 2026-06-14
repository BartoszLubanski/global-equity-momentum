● ---
  GEM — Global Equity Momentum

  Aplikacja Android do analizy i automatyzacji strategii inwestycyjnej Global Equity Momentum (GEM) na polskim rynku
  kapitałowym (IKE/IKZE, ETF-y notowane na LSE).

  ---
  Screeny

  ┌─────────────────────────────┬────────────────────────────┬───────────────────────────┬───────────────────────────┐
  │          Dashboard          │        Backtesting         │          Presety          │         Historia          │
  ├─────────────────────────────┼────────────────────────────┼───────────────────────────┼───────────────────────────┤
  │         Dashboard           │         Backtest           │         Presety           │         Historia          │
  │ (screenshots/dashboard.png) │ (screenshots/backtest.png) │ (screenshots/presets.png) │ (screenshots/history.png) │
  ├─────────────────────────────┼────────────────────────────┼───────────────────────────┼───────────────────────────┤
  │  Aktualna rekomendacja i    │  Symulacja historyczna z   │       Zarządzanie         │   Archiwum poprzednich    │
  │   momentum każdego aktywa   │    wykresem i metrykami    │ konfiguracjami strategii  │          analiz           │
  └─────────────────────────────┴────────────────────────────┴───────────────────────────┴───────────────────────────┘

  ---
  Czym jest strategia GEM?

  GEM to pasywna strategia momentum, w której raz w miesiącu wybierasz jeden ETF do trzymania — albo uciekasz do
  gotówki. Zasada jest prosta:

  1. Policz momentum każdego aktywa (zwroty za 1, 3, 6 i 12 miesięcy).
  2. Znajdź lidera.
  3. Jeśli lider bije gotówkę (absolute momentum gate) — kup lidera. Jeśli nie — siedź w gotówce.
  4. Powtarzaj co miesiąc.

  Aplikacja robi to za Ciebie automatycznie, pobierając dane z Yahoo Finance.

  ---
  Funkcje

  Dashboard — aktualna rekomendacja

  - Pobiera dane rynkowe w czasie rzeczywistym z Yahoo Finance.
  - Oblicza momentum dla każdego aktywa (M1, M3, M6, M12 + wskaźnik kompozytowy).
  - Pokazuje wyniki w USD i PLN (z kursem USDPLN).
  - Wyświetla jednoznaczną rekomendację: HOLD / ZAMIEŃ NA X / PRZEJDŹ DO GOTÓWKI.
  - Bufor procentowy zapobiega zbyt częstym zmianom pozycji.
  - Ostrzega o wysokim drawdownie (>15%) aktywa-lidera.

  Backtesting

  - Symulacja historyczna dla dowolnego presetu i horyzontu (1–20 lat).
  - Metryki: CAGR, Sharpe Ratio, Max Drawdown, Win Rate, liczba transakcji.
  - Porównanie z benchmarkami (S&P 500, MSCI World, Nasdaq 100 i inne).
  - Tryb DCA — symulacja z miesięcznymi dopłatami.
  - Wykres krzywej kapitału GEM vs benchmarki.

  Presety

  - Wbudowane presety gotowe do użycia:
    - GEM IKE (LSE) — Nasdaq 100 + EM + Obligacje 20Y + gotówka IB01
    - GEM Global (szeroki) — Nasdaq 100 + S&P 500 + EM + Złoto + Obligacje 20Y + gotówka
  - Możliwość tworzenia własnych presetów z dowolnych ETF-ów dostępnych na Yahoo Finance.
  - Dwie metody scoringu: Composite (ważona suma M1–M12) lub Pure 12M.

  Historia analiz

  - Każde uruchomienie analizy jest zapisywane lokalnie (Room DB).
  - Ekran historii pokazuje poprzednie rekomendacje i ich daty.

  Widget na ekran główny

  - Wyświetla ostatnią rekomendację bez otwierania aplikacji.

  Miesięczne przypomnienie

  - Powiadomienie push 1. dnia każdego miesiąca — przypomnienie o sprawdzeniu rekomendacji.

  ---
  Stack technologiczny

  ┌───────────────┬─────────────────────────────────┐
  │    Warstwa    │           Technologia           │
  ├───────────────┼─────────────────────────────────┤
  │ UI            │ Jetpack Compose + Material 3    │
  ├───────────────┼─────────────────────────────────┤
  │ Architektura  │ MVVM + manual DI (AppContainer) │
  ├───────────────┼─────────────────────────────────┤
  │ Baza danych   │ Room 2.7+ (KSP)                 │
  ├───────────────┼─────────────────────────────────┤
  │ Sieć          │ Yahoo Finance API               │
  ├───────────────┼─────────────────────────────────┤
  │ Zadania w tle │ WorkManager 2.10+               │
  ├───────────────┼─────────────────────────────────┤
  │ Widget        │ Glance 1.1+                     │
  ├───────────────┼─────────────────────────────────┤
  │ Serializacja  │ kotlinx-serialization-json      │
  ├───────────────┼─────────────────────────────────┤
  │ Język         │ Kotlin                          │
  └───────────────┴─────────────────────────────────┘

  ---
  Struktura projektu

  com.example.gem/
  ├── data/
  │   ├── model/        # Modele danych (GemPreset, AssetScore, BacktestStats…)
  │   ├── db/           # Room — encje, DAO, konwertery
  │   ├── repository/   # AnalysisRepository, PresetRepository
  │   └── remote/       # YahooFinanceApi
  ├── domain/           # Logika: GemScoring, GemStrategy, GemBacktest
  ├── di/               # AppContainer (fabryki ViewModeli)
  ├── worker/           # GemReminderWorker
  ├── widget/           # GemWidget + GemWidgetReceiver (Glance)
  ├── ui/
  │   ├── theme/        # Kolory, typografia, motyw dark
  │   ├── components/   # Wspólne komponenty UI
  │   ├── dashboard/    # Ekran główny + ViewModel
  │   ├── presets/      # Zarządzanie presetami + ViewModel
  │   ├── backtest/     # Setup i wyniki backtestu + ViewModel
  │   ├── history/      # Historia analiz + ViewModel
  │   └── navigation/   # AppNavigation (bottom nav)
  ├── util/             # Formattery, POPULAR_ETFS, BUILTIN_PRESETS
  ├── GemApplication.kt
  └── MainActivity.kt

  ---
  Jak uruchomić

  1. Sklonuj repozytorium.
  2. Otwórz w Android Studio Hedgehog lub nowszym.
  3. Zbuduj i zainstaluj na urządzeniu/emulatorze z Androidem 8.0+ (API 26+).
  4. Brak kluczy API — dane pobierane publicznie z Yahoo Finance.

  ---
  Uwaga prawna

  Aplikacja służy wyłącznie celom edukacyjnym i informacyjnym. Nie stanowi doradztwa inwestycyjnego. Decyzje
  inwestycyjne podejmujesz na własną odpowiedzialność.
