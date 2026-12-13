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


## Småhandla v0.6 – APK via GitHub Actions

Webbversionen finns kvar på GitHub Pages. Android-bygget använder Capacitor 8 och Java 21.

1. Öppna https://github.com/RPGMaster2000/Handla/actions/workflows/android.yml i en inloggad webbläsare.
2. Välj senaste lyckade körning (eller **Run workflow** för ett nytt bygge).
3. Under Artifacts laddar du ner **Smahandla-Android**, packar upp ZIP-filen och installerar Smahandla.apk.
4. I appen: Inställningar → Primat → aktivera → Ange privat nyckel. Klistra in en giltig `primat_live_`-nyckel i Android-dialogen.
5. Hämta butiksregistret via Butiks- och produktdata, och koppla profilen till din butik. Vid nästa öppning när 24-timmarsspärren löpt ut hämtas nästa katalogsida automatiskt i Android (upp till 1 000 rader, beroende på API-plan och svar). En manuell hämtning använder samma anropsbudget.

Privat nyckel krypteras med AES-GCM och en nyckel i Android Keystore. Webbläsaren kan endast använda publik nyckel. Android skickar den privata nyckeln enbart till Primats tillåtna HTTPS-endpoints, utan omdirigeringar. Ingen nyckel ska anges som byggvariabel eller GitHub-secret. Ingen realtidslagerstatus.

Det finns en separat beständig native 24-timmarsspärr och den befintliga IndexedDB-spärren. Även misslyckade anrop räknas. Katalogen uppdateras successivt, inte hela sortimentet på en gång. APK och webbapp har separata lokala lagringsutrymmen. Test-APK:n använder runnerns debug-signatur: uppdateringar mellan byggen kan kräva ominstallation och därmed innebära att lokala data försvinner; fast release-signering återstår för kontinuerliga uppdateringar. APK-bygge, native dialog och live-API måste verifieras praktiskt före regelbunden användning.

## v0.6.2 – Manuella API-anrop

Den tidigare lokala 24-timmarsspärren är borttagen för manuella hämtningar i både webb och Android. Primats egna anrops- och radbudgetar gäller. Automatisk Android-uppdatering är fortfarande högst en gång per dygn. Hämta produktdata direkt från den kopplade butiksprofilen; varje tryck hämtar en katalogsida för just den profilen. Ett fel från Primat visas med felkod och förklaring. Äldre beskrivningar av en manuell dygnsspärr ovan gäller tidigare versioner.

## v0.6.6 – Beständiga uppdateringar och säkerhetskopiering

Avbockade varor stannar i respektive avdelning. Manuella kategorival sparas automatiskt. Under Inställningar → Säkerhetskopiering kan butiker, avdelningar, inköpslista inklusive avbockning, historik, kategorival och appinställningar exporteras till JSON och återställas. Primats API-nyckel och prisdatabas ingår inte. Säkerhetskopian är privat och bör sparas utanför appen.

Android-bygget kräver nu repository Actions secret `SMAHANDLA_SIGNING` med ägarens privata JSON-signering (keystore och password). Lägg aldrig signeringsfilen i Git-repot. Byggflödet verifierar den fasta certifikatidentiteten före publicering. App-ID och lokal lagringsnyckel är oförändrade. Första installationen med den nya signaturen är en engångsövergång från tidigare temporärt signerade APK-filer. Android kan neka uppdatering av en äldre APK signerad med en annan nyckel; avinstallera inte den gamla appen innan dess data har säkrats. Gamla APK-filer har inte den nya exportfunktionen. Därefter bevarar vanliga uppdateringar appens lokala data när paketnamn och signatur matchar. APK-signering och native filväljare behöver verifieras i ett riktigt bygge.
