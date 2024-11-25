# CyberOutliers

## Produkcija

* Backend

Da bismo uspešno pokrenuli backend aplikaciju na serveru, potrebno je uraditi sledeće korake:

Kada aplikacija radi lokalno, ona koristi lokalnu adresu i port za pristup backend-u. Međutim, kada se aplikacija deploy-uje na server, ta adresa i port moraju biti promenjeni. Stoga je neophodno ažurirati putanju do backend-a kako bi se osiguralo da aplikacija pravilno komunicira sa backend-om, bez obzira na to gde se nalazi. Da bismo to omogućili u appsettings.json fajlu potrebno je navesti url adresu na koju će pristizati zahtevi sa frontend-a i to na sledeći način:

```bash
  "Urls": "http://*:10001";
```

Nakon uspešne izmene, sledeći korak je kreiranje foldera deploy u okviru radnog direktorijuma. Konačna putanja novokreiranog foldera je: cyberoutliers\backend\ParkFinder\ParkFinder\deploy.

Potom, u okviru console koja je otvorena na putanji cyberoutliers\backend\ParkFinder\ParkFinder\, treba pokrenuti komandu koja će izvršiti build-ovanje aplikacije. 

```bash
  dotnet publish -c Release -o deploy 
```

Nakon uspešno završenog build-ovanja, potrebno je folder deploy prebaciti na server. Na serveru možemo da kreiramo folder backend i u okviru njega da sačuvamo prethodno kreirani folder deploy.

Sada, treba serveru da dostavimo i fajl baze, kako bi mogao da pročita podatke iz njega. Prebacivanje baze učinićemo tako što lokalni fajl, prebacimo na server u folder deploy, jednostavnim "drag and drop" mehanizmom.

Postupak deploy-a je skoro završen i ostalo je samo još da pokrenemo backend aplikaciju na serveru.
Pokretanje se vrši putem sledeće komande na putanji backend/deploy.

Komande koje treba da se iskoriste su:

```bash
  cd backend/deploy
  dotnet ParkFinder.dll & disown
```

Fleg disown omogućava da se putem zatvranja console ne izvrši gašenje procesa, već da se nastavi dalji rad backend aplikacije u pozadini.

* Frontend

Da bi se frontend aplikacija pokrenula na serveru, potrebno je kreirati apk key na lokalnom računaru. Nakon uspešno kreiranog ključa, potrebno je izvršiti bildovanje modula ParkFinder. Rezultat bildovanja je apk fajl koji je potrebno prebaciti na server.

Da bismo omogućili download apk fajla, potrebno je da instaliramo pm2 server u okviru projekta na serveru. Pm2 server se instalira putem sledeće komande:

```bash
  npm install pm2
```
Kreirali smo jednostavan Node.js server koji ima jednu pristupnu rutu za dostavljanje apk fajla. 

Nakon toga, neophodno je dostaviti pm2 serveru statički node.js fajl kako bi mogao da ga pokrene. Da bismo to učinili, prvo je potrebno ući u frontend folder koji se nalazi na putanji cyberoutliers\frontend. Putem sledeće komande se izvršava pokretanje servera u datom folderu, čime postižemo dostavljanje node.js fajla serveru:

```bash
  ../node_modules/.bin/pm2 start server.js
```

* Zaključak

Putem ovih koraka, aplikacija tima CyberOutliers je dostupna na serveru koji se nalazi u vlasništvu Instituta za matematiku i informatiku, Prirodno-matematičkog fakulteta, Univerziteta u Kragujevcu.

## Testiranje

Nalozi putem kojih možete da se prijavite na našu aplikaciju su:

| Email  | Password |
| ------------- | ------------- |
| djuricicmilos6@gmail.com  | password  |
| jana.b.2002@gmail.com  | password  |
| vuk@gmail.com | password |

## Instalacioni link

Instalacioni link aplikacije: http://softeng.pmf.kg.ac.rs:10002/cyberoutliers

## Autori

- Vuk Trajanović
- Jana Brzaković
- Miloš Đuričić
