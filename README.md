# Maven Sakila DB
 
Vienkārša Maven lietotne darbam ar MySQL `sakila` datubāzi

<details>
  <summary><h2>Screenshots</h2></summary>
<div align="center">
  <h3>Galvenā izvēlne</h3>
  <img width="1202" height="632" alt="image" src="https://github.com/user-attachments/assets/a1b52263-8c1d-48e5-a292-895e16088abf" />


  <h3>SELECT piemērs</h3>
<img width="1202" height="632" alt="image" src="https://github.com/user-attachments/assets/97fd301c-f27a-4230-82f6-d644372b0e29" />

  <h3>INSERT piemērs</h3>
<img width="1199" height="627" alt="image" src="https://github.com/user-attachments/assets/576d6ed1-a4a6-4946-ac0e-bbe43e2b2e5a" />
<br>
<img width="1202" height="632" alt="image" src="https://github.com/user-attachments/assets/57f8f9de-3bfd-4ffe-96fd-48a862dd5c2b" />

  <h3>UPDATE piemērs</h3>
<img width="1200" height="628" alt="image" src="https://github.com/user-attachments/assets/f2f5f2be-74be-4c4c-b329-e989d16c89cf" />

  <h3>DELETE piemērs</h3>
 <img width="1199" height="627" alt="image" src="https://github.com/user-attachments/assets/6bb09f1a-6dd5-4c9c-9fda-596abba9bd2e" />
<br>
 <img width="1194" height="75" alt="image" src="https://github.com/user-attachments/assets/0f33228c-88ab-406c-97d8-949fa3b8fab8" />


</h3>
</div>
 </details>
 
## Iespējas
 
- **SELECT** - apskatīt visus tabulas ierakstus, pēc vēlēšanās iestatot limitu, kārtošanu un filtrēšanu
- **INSERT** - pievienot jaunus ierakstus
- **UPDATE** - labot izvēlēto ierakstu
- **DELETE** - dzēst izvēlēto ierakstu
  
> [!NOTE]
> Tabulas: actor, category, film_text, payment 
 
## Palaišana no JAR failā
 
Failu `maven-cariks-0.0.1-SNAPSHOT` var atvērt ar dubultklikšķi.
 
> [!WARNING]
> Nepieciešams Darbojošs MySQL serveris ar sakila datubāzi
 
Ja dubultklikšķis nedarbojas, palaid terminālī~
 
```
java -jar target/maven-cariks-0.0.1-SNAPSHOT
```

 
 
## Struktūra
 
```
src/main/java/
__db/
____DatabaseConnection.java
____TestConnection.java
__main/
____Launcher.java
____SakilaApp.java
__operations/
____SelectOperation.java
____InsertOperation.java
____UpdateOperation.java
____DeleteOperation.java
```

> [!CAUTION]
> :octocat:
