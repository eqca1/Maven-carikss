# Maven Sakila DB
 
Vienkārša Maven lietotne darbam ar MySQL `sakila` datubāzi

<details>
  <summary><h2>Screenshots</h2></summary>
<div align="center">
  <h3>Galvenā izvēlne</h3>
  <img width="902" height="632" alt="image" src="https://github.com/user-attachments/assets/6bce9a42-b789-471d-9a3e-684f297994f2" />

  <h3>SELECT piemērs</h3>
<img width="902" height="632" alt="image" src="https://github.com/user-attachments/assets/9966e90e-c820-4109-b1e6-d18c8a846ed7" />
  <h3>INSERT piemērs</h3>
<img width="322" height="400" alt="image" src="https://github.com/user-attachments/assets/8b9a3ccb-f7fd-41a5-a16d-d2c3752ff97c" />
<br>
<img width="349" height="906" alt="image" src="https://github.com/user-attachments/assets/9bc1cf84-a303-49d6-b677-f52d424ec7b7" />
<br>
<img width="322" height="400" alt="image" src="https://github.com/user-attachments/assets/6d3fbc92-4059-4874-a3e1-d61a64949168" />
  <h3>UPDATE piemērs</h3>
<img width="322" height="446" alt="image" src="https://github.com/user-attachments/assets/90ed2d88-71e4-4f1d-8eb4-e2225ccf23ed" />
<br>
<img width="349" height="906" alt="image" src="https://github.com/user-attachments/assets/a077bcd9-250f-4453-91e3-1d458b69bb8e" />
<br>
<img width="322" height="400" alt="image" src="https://github.com/user-attachments/assets/2eb133aa-5153-4ab7-915c-fefe26957a49" />

  <h3>DELETE piemērs</h3>
  <img width="335" height="262" alt="image" src="https://github.com/user-attachments/assets/2a35c626-745c-4283-9797-022a4c31fdcd" />
<br>
  <img width="335" height="262" alt="image" src="https://github.com/user-attachments/assets/cf05892d-e529-4a4a-854f-a9b164ab7ade" />
<br>
  <img width="335" height="308" alt="image" src="https://github.com/user-attachments/assets/e68f7154-876a-485f-a9da-ca594dfa73fb" />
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
 
Failu ` ` var atvērt ar dubultklikšķi.
 
> [!WARNING]
> Nepieciešams Darbojošs MySQL serveris ar sakila datubāzi
 
Ja dubultklikšķis nedarbojas, palaid terminālī~
 
```
java -jar target/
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
