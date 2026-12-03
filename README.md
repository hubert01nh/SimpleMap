# *Pobieranie lokalizacji*
Lokalizacja jest pobierana ze źródeł:
1. *FUSED - automatyczne łączenie dostępnych źródeł*
2. *GPS - na bazie sygnału z satelit GNSS*
3. *NETWORK - na bazie Wi-Fi lub sieci komórkowej*

| metoda | robi |
|---|---|
| `initLocationRequests()` | **wywołuje wszystkie odświeżenia,<br>żąda ponownych pomiarów lokalizacji**|
| `updateInternet()`       | **odświeża stan połączenia z siecią**|
| `updateGps()`            | **odświeża stan połączenia z gps**|
| `updateCoordinates()`    | **odświeża stan lokalizacji oraz marker na mapie,<br>wywołuje zapisanie lokalizacji do logów**|
| `updateProvider()`       | **odświeża stan obecnego źródła lokalizacji**|
| `@onLocationChanged()`   | **wywołuje zapis nowej lokalizacji do logów i zmienia pozycję markera**|

# *Widok mapy*

Widok na bazie map open-source.
Opcje mapy:
1. *Wyświetlanie markera obecnej pozycji*
2. *Centrowanie mapy na obecnej pozycji*
3. *Robienie screenshota mapy*
4. *Uruchamianie widoku siatki kartograficznej*

# *Widok zapisanych*

Widok zapisanych lokalizacji w bazie danych Room.
Opcje:
1. *Udostępnianie zapisanych lokalizacji*
2. *Usuwanie zapisanych lokalizacji*
3. *Wyświetlanie zapisanych lokalizacji na mapie*

# *Pobieranie pogody*
Pobieranie danych pogodowych z API OpenWeather za pomocą:
- URL.openConnection()
- setRequestMethod()
- getInputStream()

| metoda | robi |
|---|---|
| `loadWeather()`             | **otrzymuje dane i wyświetla odpowiedź**|
| `formatWeather()`           | **formatuje odpowiedź JSON na String**|
| `HttpRequest.executeGet()`  | **wysyła żądanie danych dla serwera**|

---
*Żeby pobieranie pogody działało, trzeba w głównym folderze projektowym stworzyć plik  ```.env```  z zapisem\*:*
```
OPENWEATHER_API_KEY x9x9x9x9x9x9x9x9x9x9x9x9x9x9x9x9
```
*\*ciąg x-ów i 9-tek to 32-znakowy klucz API.*