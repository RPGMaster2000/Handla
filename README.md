# Handla – webbprototyp v0.1

Mobilanpassad svensk inköpslista med butiksprofiler, textimport, varukategorisering och lokal lagring. Inga externa resurser, bibliotek, API-nycklar eller nätverksanrop behövs för appen.

## Testa i webbläsaren

Öppna `www/index.html` direkt i en vanlig webbläsare. Om webbläsaren begränsar lokala HTML-filer (t.ex. urklipp eller lagring), kör en lokal webbserver från projektmappen:

```sh
python -m http.server 8000 --directory www
```

Öppna `http://localhost:8000`. För test på annan enhet i samma nätverk kan du använda datorns lokala IP-adress och port 8000, förutsatt att brandvägg och nätverk tillåter det. Direktläsning av urklippet kräver ofta en säker kontext (HTTPS eller localhost); vanlig inklistring i textfältet fungerar utan direktläsning.

## Android senare (Capacitor)

Projektets webbresurser ligger i `www/`. Ett exempel på Capacitor-konfiguration finns i `capacitor.config.json`. Med Node.js, Android Studio och en kompatibel Android SDK kan du från projektmappen initiera ett npm-projekt och lägga till Capacitor. Välj kompatibla versioner av alla Capacitor-paket (samma huvudversion):

```sh
npm init -y
npm install @capacitor/core @capacitor/android
npm install -D @capacitor/cli
npx cap add android
npx cap sync android
npx cap open android
```

Bygg APK i Android Studio. Ändra app-ID före eventuell publicering. Native Android-delning från SMS kräver separat implementering av ACTION_SEND (text/plain), som kan skicka texten till `window.handlaImportText(text)` i webbgränssnittet. Den funktionen finns redan i appen, men den nativa mottagaren och APK-bygget har inte implementerats eller testats. Använd säker serialisering av texten vid anrop till JavaScript.

## Begränsningar

- Varukategorisering och SMS-tolkning är regelbaserad, inte generativ AI. Okända varor placeras i Övrigt; användaren kan ändra kategori och spara korrigeringen. Kontrollera alltid importförhandsvisningen, särskilt vid negationer, alternativ och komplicerade meddelanden.
- ICA Maxi och Willys har exempelordningar, inte verkliga verifierade planlösningar. Avdelningar kan ordnas per fysisk butik.
- Lokal lagring använder localStorage och är knuten till webbläsare/ursprung. Data kan försvinna vid rensning av webbdata. Ingen molnsynkronisering eller export i denna prototyp.
- Ingen direkt SMS-avläsning eller bakgrundsbevakning.
- Dra och släpp stöds för mus; på telefon används upp- och nedknappar.

## Teststatus

Chromium med mobil vy (390 × 844), appens HTML laddad som testinnehåll: exempel-SMS, mängder, kategorier, sammanslagning av kompatibla dubbletter, butiksbyte, avbockning, kategorikorrigering, profilskapande och ordningsändring, decimalmängd och enkel negation. Inga JavaScript-fel eller horisontell överströmning i den testade importvyn. Lagringsanrop testades med simulerad localStorage eftersom den interna webbläsaren blockerar lokala fil- och HTTP-adresser. Faktisk persistens över omstart, Androids urklipp och APK är inte verifierade.
