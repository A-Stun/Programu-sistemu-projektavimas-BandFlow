# Programu-sistemu-projektavimas-BandFlow
Programu sistemu projektavimo kursinis darbas

**Kursinio darbo 2 užduotis. Veikiantis prototipas:**
**Reikalingi  įrankiai:**

Norint paleisti ir testuoti BandFLow projektą, reikalinga:
1. Android Studio (Meerkat 2024.3.1 Patch 1).
2. Android SDK 35 (minSDK 28).
3. Android emuliatoriaus arba fizinio Android įrenginio su Android 9 (API 28) arba naujesne versija (turi būti įjungtas USB debugging).
4. Git - projekto atsisiuntimui iš GitHub.
Projektas naudoja Gradle Weapper, todėl atskiro Gradle diegti nereikia. Reikalingos bibliotekos, tokios kaip Room ir Lombok, atsiunčiamos automatiškai Gradle sinchronizacijos metu.

**Konfigūracija**

Papildomos projekto konfigūracijos nereikia. Projektas naudoja lokalią Room / SQLite duomenų bazę, kuri sukuriama automatiškai paleidus aplikaciją.

Atsidarius projektą Android Studio reikia:
1. Palaukti, kol bus atliktas Gradle Sync.
2. Įsitikinti, kad įdiegtas reikalingas Android SDK.
3. Pasirinkti Android emuliatorių arba prijungtą fizinį Android Įrenginį.
4. Paleisti aplikaciją su run mygtuku.
API raktų, išorinio serverio ar atskiros duomenų bazės konfigūracijos nereikia.

**Pavyzdiniai duomenys**

Aplikacijoje yra paruošti du demonstraciniai naudotojai:

Jonas
Username: jonas
Password: 123
Vardas: Jonas
Lokacija: Vilnius
Mėgstami žanrai: ROCK, METAL
Grupė: Rockers
Rolė grupėje: ADMIN

Mantas
Username: mantas
Password: 123
Vardas: Mantas
Lokacija: Vilnius
Mėgstamas žanras: ROCK

Demonstracinė grupė Rockers priklauso Jonui ir turi skelbimą muzikanto paieškai.
Naujus naudotojus taip pat galima sukurti naudojant registracijos funkciją.

**Demonstravimo žingsniai**

1. Prisijungti kaip mantas su slaptažodžiu 123.
2. Atidaryti "Profile" ir patikrinti / nustatyti muzikanto informaciją: lokaciją, mėgstamus žanrus bei instrumentus su patirties lygiu.
3. Atidaryt "Search for bands"
4. Pasirinkti paieškos kriterijus, pvz: (instrumentas - GUITAR, patirties lygis - INTERMEDIATE, žanras - ROCK, lokacija - Vilnius)
5. Sistema parodo tinkamas grupes ir apskaičiuoja jų sutapimo balą.
6. Pasirinkti grupę "Rockers" ir išsiųsti "Request to join".
7. Atsijungti nuo Manto paskyros.
8. Prisijungti kaip Jonas su slaptažodžiu 123.
9. Atidaryti "My bands", pasirinkti grupę "Rockers" ir nueiti į "Join requests".
10. Priimti Manto prisijungimo užklausą.
11. Atidaryti "Members" ir patikrinti, kad Mantas tapo grupės nariu.
12. Vėl prisijungti kaip Mantas, grupė "Rockers" turi būti matoma jo "My bands" sąraše

Klaidos / konflikto demonstravimas
1. siųsti antros aktyvios prisijungimo užklausos tai pačiai grupei;
2. jau esančiam grupės nariui siųsti naujos prisijungimo užklausos;
3. paprastam nariui ištrinti kito naudotojo sukurtos grupės;
4. grupės kūrėjui palikti savo paties grupės.

**Testavimas**

Projektas turi automatinius pagrindinės logikos ir klientų duomenų izoliavimo testus. Testus galima paleisti naudojant Android Studio:
1. Atidaryti testų katalogą.
2. Pasirinkti norimą testų klasę.
3. Paspausti Run prie testų klasės arba atskiro testo.
Projekte yra:
5 pagrindinės grupių paieškos (pagrindinio modulio) logikos testai (SearchServiceTest), 1 klientų duomenų izoliavimo testas (BandMembershipServiceTest). Visi 6 automatiniai testai sėkmingai praeina.
