# Programu-sistemu-projektavimas-BandFlow
Programu sistemu projektavimo kursinis darbas

**Kursinio darbo III užduotis**

Sistema naudoja Android klientą, Spring Boot REST API ir bendrą MySQL duomenų bazę. Autentifikacijai naudojamas JWT, o slaptažodžiai saugomi BCrypt hash formatu.

## Reikalingi įrankiai
1. Android Studio (Meerkat 2024.3.1 Patch 1).
2. Android SDK 35 (minSDK 28).
3. Android emuliatorius su Android 9 (API 28) arba naujesne versija.
4. Docker Desktop su Docker Compose.
5. Java JDK 17 backend testams.
6. Git.
Backend kodo peržiūrai galima naudoti IntelliJ IDEA. Projektas naudoja Gradle Wrapper, todėl atskirai diegti Gradle nereikia.

## Projekto struktūra
- app/ – Android aplikacija.
- backend/ – Spring Boot REST API.
- backend/src/main/ – backend kodas.
- backend/src/test/ – automatiniai testai.
- backend/docs/performance/ – našumo testų rezultatai.
- backend/compose.yaml – Docker konteinerių konfigūracija.
- backend/Dockerfile – backend Docker image kūrimo instrukcijos.

## Backend konfigūracija ir paleidimas
Paleisti Docker Desktop. Pagrindiniame projekto kataloge atidaryti PowerShell terminalą:
cd backend

Pirmą kartą paleidžiant sistemą sukurti .env failą:
Copy-Item .env.example .env

Atidaryti .env failą ir pakeisti CHANGE_ME reikšmes:
MYSQL_ROOT_PASSWORD=CHANGE_ME
MYSQL_DATABASE=bandflow
MYSQL_USER=bandflow
MYSQL_PASSWORD=CHANGE_ME
JWT_SECRET=CHANGE_ME
SPRING_PROFILES_ACTIVE=dev

Nustatyti MySQL administratoriaus ir aplikacijos naudotojo slaptažodžius. JWT slaptajam raktui sugeneruoti naudoti PowerShell komandas:
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()

Gautą reikšmę įrašyti į JWT_SECRET lauką. .env failas nėra keliamas į GitHub. Testavimo instrukcijose naudojamas numatytasis MySQL naudotojas bandflow. Po pradinio paruošimo backend ir MySQL paleidžiami viena komanda:
docker compose up -d --build

Konteinerių būsenos patikrinimas:
docker compose ps

Palaukti, kol MySQL bus Healthy ir backend baigs paleidimą. Backend API pasiekiamas adresu http://localhost:8080. Backend žurnalų peržiūra:
docker compose logs -f backend

Sistemos sustabdymas:
docker compose down

MySQL duomenys saugomi Docker volume, todėl sustabdžius konteinerius duomenys neprarandami. Docker Compose perduoda konfigūraciją konteineriams per aplinkos kintamuosius. Spring Boot juos naudoja prisijungimui prie duomenų bazės ir JWT konfigūracijai. Keičiant jau inicializuotos MySQL duomenų bazės slaptažodžius, vien .env failo pakeitimo nepakanka.


## Android aplikacijos paleidimas
1. Atidaryti pagrindinį BandFlow katalogą Android Studio.
2. Palaukti, kol bus atliktas Gradle Sync.
3. Įsitikinti, kad įdiegtas Android SDK 35.
4. Pasirinkti Android emuliatorių.
5. Įsitikinti, kad backend ir MySQL konteineriai veikia.
6. Paleisti aplikaciją su Run mygtuku.

Android aplikacija su backend komunikuoja naudodama Retrofit biblioteką. Emuliatoriuje naudojamas API adresas http://10.0.2.2:8080/. Naudojant fizinį įrenginį reikėtų pakeisti API adresą į įrenginiui pasiekiamą serverio adresą ir atitinkamai konfigūruoti tinklo prieigą.

## Pavyzdiniai duomenys
Naudojant dev profilį, DataInitializer pirmojo paleidimo metu sugeneruoja demonstracinius naudotojus, grupes, instrumentus ir skelbimus.

Jonas:
- Username: jonas
- Password: 123
- Vardas: Jonas
- Lokacija: Vilnius
- Mėgstami žanrai: ROCK, METAL
- Instrumentas: GUITAR
- Patirties lygis: INTERMEDIATE
- Grupė: Rockers
- Rolė: ADMIN
Mantas:
- Username: mantas
- Password: 123
- Vardas: Mantas
- Lokacija: Vilnius
- Mėgstamas žanras: ROCK
- Instrumentas: GUITAR
- Patirties lygis: INTERMEDIATE

Demonstracinė grupė Rockers priklauso Jonui ir turi gitaristo paieškos skelbimą. Šios paskyros skirtos tik vietiniam demonstravimui. Naujus naudotojus galima sukurti naudojant registracijos funkciją. 

## Pagrindinio scenarijaus demonstravimo žingsniai
1. Prisijungti kaip Mantas su slaptažodžiu 123.
2. Atidaryti Profile ir patikrinti muzikanto informaciją.
3. Atidaryti Search for bands.
4. Pasirinkti paieškos kriterijus: GUITAR, INTERMEDIATE, ROCK, Vilnius.
5. Sistema pateikia tinkamus skelbimus ir apskaičiuoja jų atitikimo balus.
6. Pasirinkti Rockers grupės skelbimą ir išsiųsti prisijungimo prašymą.
7. Pakartotinai bandyti išsiųsti prašymą ir patikrinti konflikto pranešimą.
8. Atsijungti nuo Manto paskyros.
9. Prisijungti kaip Jonas su slaptažodžiu 123.
10. Atidaryti My Bands, pasirinkti Rockers grupę ir atidaryti Join Requests.
11. Priimti Manto prisijungimo prašymą.
12. Atidaryti Members ir patikrinti, kad Mantas tapo grupės nariu.
13. Vėl prisijungti kaip Mantas ir patikrinti, kad Rockers grupė matoma My Bands sąraše.
Scenarijus numatytas pradinei demonstracinių duomenų būsenai. Kartojant scenarijų galima naudoti naują grupę, skelbimą arba naudotoją.

## Muzikantų paieškos ir kvietimų demonstravimas
1. Prisijungti muzikanto paskyra.
2. Profilio lange įjungti Looking for a band nustatymą ir išsaugoti profilį.
3. Prisijungti kito naudotojo, turinčio savo grupę, paskyra.
4. Atidaryti Search for musicians ir pasirinkti paieškos kriterijus.
5. Surasti muzikantą ir išsiųsti kvietimą į grupę, kurioje muzikantas dar nėra narys.
6. Prisijungti pakviesto muzikanto paskyra ir atidaryti pranešimų langą.
7. Priimti arba atmesti kvietimą.
8. Priėmus kvietimą patikrinti, ar grupė atsirado My Bands sąraše.
9. Išjungti Looking for a band nustatymą, išsaugoti profilį ir patikrinti, kad muzikantas neberodomas kitų naudotojų paieškos rezultatuose.


## Autentifikacija ir prieigos kontrolė
Backend autentifikacijai naudoja JWT. Tokenas perduodamas su kiekviena apsaugota HTTP užklausa. API veikia stateless principu – serveriui nereikia saugoti ankstesnės naudotojo HTTP sesijos savo atmintyje.

Grupėse naudojamos ADMIN ir MEMBER rolės. Serverio pusėje tikrinama naudotojo narystė, rolė ir grupės nuosavybė. 
Klaidų ir konfliktų pavyzdžiai:
- Pakartotinis aktyvaus prisijungimo prašymo siuntimas.
- Pakartotinis aktyvaus kvietimo siuntimas.
- Bandymas priimti kitam naudotojui skirtą kvietimą.
- Bandymas pasiekti svetimos grupės vidinius duomenis.
- Paprasto grupės nario bandymas siųsti kvietimus.
- Grupės kūrėjo bandymas palikti savo grupę.

## Automatiniai testai
Backend testams naudojama atskira bandflow_test duomenų bazė. Veikiant MySQL konteineriui, backend kataloge paleisti duomenų bazės paruošimo skriptą:
.\prepare-test-db.ps1

Įvesti MySQL administratoriaus slaptažodį. Nustatyti testams reikalingą aplinkos kintamąjį, įvedant .env faile nurodytą MYSQL_PASSWORD reikšmę:
$env:DB_TEST_PASSWORD = Read-Host "MySQL password"

Naudojant JDK 17, paleisti testus:
.\gradlew.bat clean test

Testų ataskaita generuojama faile backend/build/reports/tests/test/index.html.

Testų klasės:
- SearchServiceTest – grupių paieškos algoritmo taisyklės.
- BandMembershipServiceTest – grupės duomenų izoliacija ir prieigos teisės.
- BandInvitationServiceTest – kvietimų logika ir rolių tikrinimas.
- MusicianSearchServiceTest – muzikantų paieška ir individualių nustatymų veikimas.
- InvitationAuthorizationTest – HTTP autorizacija ir lygiagrečių užklausų konfliktai.
- BandFlowBackendApplicationTests – Spring Boot konteksto paleidimas.
Atlikto testavimo metu visi 25 įprasti backend testai sėkmingai įvykdyti. Našumo testas pagal nutylėjimą nevykdomas ir paleidžiamas atskirai.

## Našumo testavimas
Pasirinktas pagrindinis kokybės atributas – našumas.

Sėkmės kriterijus: ne mažiau kaip 90 % paieškos užklausų turi būti sėkmingai įvykdytos per ne daugiau kaip 1 sekundę.
Testavimo sąlygos:
- 10 000 ieškomų muzikantų profilių ir viena paiešką atliekanti paskyra.
- 10 000 muzikos grupių.
- 10 000 skelbimų.
- 50 grupių paieškos užklausų.
- 50 muzikantų paieškos užklausų.
- Po 10 apšilimo užklausų kiekvienam paieškos endpoint'ui, neįtraukiamų į matavimus.

Našumo testo paleidimas
Našumo testui naudojama atskira bandflow_perf duomenų bazė. Backend kataloge vykdyti:
$sql = @'
CREATE DATABASE IF NOT EXISTS bandflow_perf;
GRANT ALL PRIVILEGES ON `bandflow\_perf`.* TO 'bandflow'@'%';
'@

docker compose exec mysql mysql -u root -p -e $sql
Įvesti MySQL administratoriaus slaptažodį. Nustatyti aplinkos kintamuosius ir paleisti testą:
$env:DB_TEST_PASSWORD = Read-Host "MySQL password"
$env:RUN_PERFORMANCE_TEST = "true"

.\gradlew.bat test --tests "*SearchPerformanceTest" --rerun-tasks
Testas automatiškai sugeneruoja testinius duomenis. Našumo testavimo lentelės kuriamos ir šalinamos naudojant create-drop strategiją, todėl bandflow_perf duomenų bazė neturi būti naudojama realiems aplikacijos duomenims saugoti.

Rezultatų peržiūra:
Get-Content build/reports/performance/summary.txt
Baigus testą:
Remove-Item Env:RUN_PERFORMANCE_TEST
Gauti našumo rezultatai
Grupių paieška:
- 50 iš 50 užklausų įvykdytos per 1 sekundę (100 %).
- Vidutinis atsakymo laikas: 143,46 ms.
- P90: 152,56 ms.
Muzikantų paieška:
- 50 iš 50 užklausų įvykdytos per 1 sekundę (100 %).
- Vidutinis atsakymo laikas: 198,43 ms.
- P90: 216,58 ms.
Bendras rezultatas:
- 100 iš 100 užklausų įvykdytos per 1 sekundę (100 %).
- Vidutinis atsakymo laikas: 170,94 ms.
- P90: 208,32 ms.
- Ilgiausia užklausa: 433,62 ms.
Testas atliktas vietinėje aplinkoje, naudojant Spring Boot testavimo serverį ir Docker konteineryje veikiančią MySQL duomenų bazę. Užklausos vykdytos nuosekliai, o ne lygiagrečiai.

Nustatytas našumo kriterijus pasiektas.
