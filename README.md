# *lokalizacja*

providerzy, wg dostępności i uprawnień:
- **1. FUSED**
- **2. GPS**
- **3. NETWORK**

| metoda | robi |
|---|---|
| `updateProviderStatus` | odświeża providera i zmienia textView źródło <br/>|
| `startLocationUpdates` | zaczyna nowe odczyty na bazie dostępnego providera <br/>|
| `onLocationChanged`    | przetwarza kolejne odczyty i odświeża textView <br/>|
| `updateGpsStatus`      | zmienia textView gps <br/>|
| `updateInternetStatus` | zmienia textView internet <br/>|
| `updateLocationStatus` | zmienia textView koordynaty i źródło <br/>|