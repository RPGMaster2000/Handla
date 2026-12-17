# Kodkarta – Småhandla

Kartlagd från main (e75ef0b). Webbapp och Android-app delar samma HTML/CSS/JavaScript. Koden är ännu samlad i en stor HTML-fil; sök på funktionsnamnet i stället för att läsa hela filen.

## Börja här

| Fil | Ansvar |
| --- | --- |
| [index.html](index.html) | Webbversionen på GitHub Pages. |
| [www/index.html](www/index.html) | Samma app för Capacitor/Android. Ska vara identisk med index.html. |
| [native/android/PrimatNativePlugin.java](native/android/PrimatNativePlugin.java) | Androids Primat-integration och säker nyckelhantering. |
| [native/android/BackupNativePlugin.java](native/android/BackupNativePlugin.java) | Androids säkerhetskopiering. |
| [scripts/prepare-android.mjs](scripts/prepare-android.mjs) | Kopierar native-kod och förbereder Android-bygget. |
| [.github/workflows/android.yml](.github/workflows/android.yml) | APK-bygge i GitHub Actions. |

## Var hittar jag funktionerna?

Sök i index.html. De svenska avsnittskommentarerna fungerar som navigeringspunkter.

| Jag vill ändra... | Sökord |
| --- | --- |
| Färger, marginaler och layout | CSS i style-blocket |
| Varukategorier | CATS, WORDS, phrases, aliases, classify |
| Mängd och beskrivning | splitAmount, separateDescription, makeItem |
| SMS-tolkning | smsChunks, splitSmsProducts, parseText |
| Avstämning mot SMS | auditWord, auditTokens, auditImport, renderImportAudit |
| Förhandsvisning | renderImport, renderPreview |
| Dubbletter | normalizeUnit, mergeQty, addItem |
| Inköpslistans utseende | renderList, itemHTML |
| Butiksavdelningar | departmentOrder, setDepartment, renderStores |
| Lokal produktsökning | priceSearch, productFold |
| Prisberäkning | pricePacks, priceMatch, priceLine |
| Primat-anrop | priceRequest, autoPrimatUpdate |
| Säkerhetskopiering | makeBackup, readBackup, importBackup |
| Inställningar | openSettings |
| Start | finishStartup, setTheme, render |

## Följ en SMS-import

```text
openImport(text)
  → parseText(text)
  → smsChunks / splitSmsProducts
  → makeItem (namn, mängd, anteckning, kategori)
  → preview (förhandsvisning, val och osäkerhet)
  → auditImport (jämför originaltextens ord och tal med valda poster)
  → användaren granskar
  → addItem
  → lokal lagring och render
```

Avstämningen är en ord-/taljämförelse, inte en garanti att alla varor tolkats korrekt. Bevara skillnaden mellan uppmätt matchning och osäkra tolkningar.

## Testa utan API-anrop

Kör från projektroten:

```sh
python -m http.server 8000 --directory www
```

Öppna localhost:8000. Testa med syntetiska SMS, mängder, negationer, alternativ och dubbletter. Kontrollera konsolen för JavaScript-fel. Testa även avstämning, avbockning och butiksskifte.

Vid ändring av HTML: synka de två identiska kopiorna och granska diffen. I PowerShell kan du köra:

```powershell
Copy-Item index.html www/index.html
(Get-FileHash index.html).Hash -eq (Get-FileHash www/index.html).Hash
```

Undvik live-Primat för test av lokal funktionalitet. Nycklar och privata inköpsdata ska inte hamna i Git. README innehåller historiska versionsbeskrivningar; aktuell funktion kontrolleras mot koden.

## Fortsatt strukturförbättring

Nästa steg är att separera CSS, importer/tolkning, prislogik och rendering på ett sätt som bevarar både GitHub Pages och Android-paketeringen. Det bör göras med webbläsar- och APK-test, inte genom att flytta alla globala funktioner på en gång.

## Instant: om verifieringen brister

Följ felgenomgången i [AGENTS.md](AGENTS.md). Ange `Första fel → vad är verifierat? → eventuell lucka → minsta åtgärd` i PR-svaret.

- **Paritetsfel:** Kontrollera de två HTML-kopiorna och granska skillnaden. `npm test` kontrollerar likhet och JavaScript-syntax, inte att en SMS-import fungerar rätt.
- **Fel i SMS-importen:** Visa ett syntetiskt exempel och förväntad gruppering per vara. Full ordtäckning i Avstämning bevisar inte att mängderna hamnat på rätt varor. Om felet bara syns på Android, skilj det från vad webbläsaren kan verifiera. Rensa inte sparade listor och använd inte privata SMS eller live-Primat för att felsöka.
- **När symtomet bara syns i en riktig SMS-import eller på Android:** Paritet och syntax kan vara gröna även om en mängd hamnar på fel vara eller importflödet skiljer sig på telefonen. Återskapa samma fel före och efter ändringen med ett anonymiserat eller syntetiskt exempel som ger samma symptom. Testa på Android om webbläsaren inte återskapar det. Rensa inte sparade listor för att verifiera.
