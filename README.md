# *lokalizacja*

Providerzy, wg dostępności i uprawnień:
- **1. FUSED**
- **2. GPS**
- **3. NETWORK**

| metoda | robi |
|---|---|
| `initLocationRequests()` | główna metoda wywołująca odświeżanie lokalizacji, markera oraz textView <br/>|
| `updateInternet()`       | odświeżanie stanu internetu oraz textView <br/>|
| `updateGps()`            | odświeżanie stanu gps oraz textView <br/>|
| `updateCoordinates()`    | odświeżanie lokalizacji, markera oraz koordynatów <br/>|
| `updateProvider()`       | odświeżanie obecnego providera oraz textView <br/>|
| `@onLocationChanged()`   | wywołuje odświeżanie markera oraz ponowne czytanie lokalizacji <br/>|

# *pogoda*

Pobieranie danych pogodowych za pomocą HttpURLConnection:
- URL.openConnection()
- setRequestMethod()
- getInputStream()

| metoda | robi |
|---|---|
| `loadWeather()`             | uruchamia żądanie i zmienia textView na zformatowaną odpowiedź <br/>|
| `formatWeather()`           | formatuje odpowiedź na String użyty w textView <br/>|
| `HttpRequest.executeGet()`  | zwraca odpowiedź z serwera <br/>|