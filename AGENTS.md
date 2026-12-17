# Småhandla

Läs CODEMAP.md först. Projektet har en identisk webb- och Android-kopia av index.html. Bevara synkningen mellan dem och undvik ändringar av orelaterade delar. Förklara avsikt med korta svenska kommentarer, använd tydliga engelska identifierare och dela upp kod efter ansvar när testbarheten tillåter det. Uppdatera kodkartan vid strukturändring.

Använd syntetiska SMS och lokala data i tester. Ändra inte Primats nätverksbudget, nyckelhantering, lagringsformat eller Android-paketering utan avgränsad verifiering. Lägg aldrig in riktiga nycklar eller privata data i Git. Kontrollera både webbläsare och APK vid ändring som berör båda.

## CI
Run `npm test` locally. GitHub Actions checks that both HTML copies match and parses the inline JavaScript on PRs and main. This is a syntax/consistency check only; browser functionality and Android integration still require tests. No Primat calls.

## När en ändring inte går att verifiera

1. Redovisa första konkreta felet eller hindret: kommando eller CI-jobb, vad du observerade och vad som inte verifierades. Säg uttryckligen om testet inte kördes.
2. Jämför uppgiften med relevanta regler i reglerna här, [CODEMAP.md](CODEMAP.md), kontraktet och närmaste test. Skilj på saknad eller inaktuell vägledning, en regel som missades, ett kodfel och ett problem med åtkomst, verktyg eller testmiljö. Markera när orsaken ännu inte är bekräftad.
3. Föreslå minsta bestående åtgärd: exakt avsnitt och föreslagen text, eller ett avgränsat regressionstest om beteendet kan kontrolleras automatiskt. Om ingen dokumentationsändring behövs, säg det. Ändra inte reglerna, förväntade resultat eller dokumentationen för att få grönt; håll förslaget utanför patchen om uppgiften inte omfattar det.
