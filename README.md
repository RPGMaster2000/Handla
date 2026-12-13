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


## v0.2 – Primat (lokala priser)

1. Skapa en publicerbar webbnyckel (börjar med `primat_pk_`) på https://primat.nu/konto. Tillåt ursprunget `https://rpgmaster2000.github.io` (utan sökväg). Ange aldrig en servernyckel i appen.
2. Öppna Butiker i Handla, spara nyckeln lokalt och hämta butiksregistret (eller ange känt `chain:store_id` direkt).
3. Koppla vald butiksprofil till rätt butik. På listfliken kan du hämta upp till 100 katalograder åt gången eller söka en produktgrupp på Primat.
4. Sök i sparade produkter och koppla inköpsrader till riktiga produkter. Välj antal förpackningar manuellt när mängden inte kan räknas ut.

**Anropsbudget:** ett dataanrop per rullande 24 timmar per webbläsarprofil/ursprung, gemensamt för butiksregister, katalog och sökning. Även misslyckade anrop räknas. En atomisk IndexedDB-transaktion reserverar anropet innan nätverket används; om lokal prislagring saknas görs inget anrop. Lokal sökning gör inga API-anrop. Uppdatering är avsiktligt manuell så att dagens anrop inte förbrukas av misstag. Rensad webbläsardata eller andra enheter kan inte dela samma spärr.

Produktuppgifter och prisdatum sparas lokalt i IndexedDB; nyckel och butiks-/produktkopplingar sparas lokalt i webbläsaren. Ingen prisdatabas eller nyckel lagras i GitHub. Katalogen byggs upp sida för sida; priser kan vara gamla och en ofullständig katalog innebär inte att en vara saknas i butik. Kostnadssumman omfattar endast beräkningsbara kvarvarande varor med ordinarie/offentligt pris, inte medlems- eller mängdrabatter. Vikt/volym utan känd förpackningsstorlek kräver manuell mängdbedömning.

Gratisnivån och publicerbara webbnycklar returnerar inte bildlänkar. Ingen bildhämtning eller bildlagring görs. Primat ger inte rättigheter till butikernas foton. Prisdata från [primat.nu](https://primat.nu). API-kontrakt: https://primat.nu/api/v3/openapi.json.

JavaScript-syntax och prisberäkning har testats med simulerade API-rader. Ett autentiserat liveanrop, IndexedDB i Android Chrome, CORS och eventuell Capacitor WebView-anslutning kräver praktiskt test med en giltig publicerbar nyckel.
