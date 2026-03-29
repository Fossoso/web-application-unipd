## UTENTE GENERICO (Esplorazione e Ricerca)

### 1. Sfogliare il catalogo (Panoramica e Categorie)
1. L'utente raggiunge la pagina `/home` (o `/catalog`).
2. Il sistema interroga il DB per costruire i caroselli.
3. **Query 1:** `SELECT * FROM Category` per ottenere le collezioni attive.
4. **Query 2:** Per ogni categoria, una `SELECT` su `Movie` in `JOIN` con `HasCategory` per recuperare le locandine (`poster_pic`) e i titoli.
5. L'utente visualizza la homepage con le varie liste di film (es. "Oscar - Vincitori di sempre", "I più popolari").

### 2. Visualizzazione caratteristiche film
1. L'utente clicca sulla locandina di un film.
2. L'utente raggiunge la pagina `/movie/{movie_ID}`.
3. Il sistema esegue le query per popolare la scheda.
4. **Query 1 (Dati base):** `SELECT * FROM Movie JOIN RatingPG` per recuperare `title`, `poster_pic`, `synopsis`, `base_price_eur`, `release_year`, `running_time`, `trailer` (link YouTube) e la classificazione (es. VM14).
5. **Query 2 (Generi):** `SELECT Genre.name FROM Genre JOIN HasGenre` usando il `movie_ID`.
6. **Query 3 (Lingue):** `SELECT` su `Language` in `JOIN` con `Dub` (per l'audio) e `Subtitle` (per i sottotitoli).
7. **Query 4 (Cast):** `SELECT Worker.name, Worker.surname, MovieRole.name FROM Worker JOIN Credit JOIN MovieRole` filtrando per `movie_ID` per ottenere registi e attori.
8. L'utente visualizza la pagina completa del film.

> **TO-DO:** Forse mostrare anche possibilità di votare, wishlist e vedere media voti. La media voti è visibile per tutti, ma per votare e aggiungere alla wishlist il click deve mandare l'utente a `/login` o `/signup`.

### 3. Visualizzazione profilo Worker (Griglia Filmografia)
1. L'utente (da esplorazione o dalla pagina di un film) clicca sul nome di un attore o regista.
2. L'utente atterra sulla pagina `/worker/{worker_ID}`.
3. Il backend esegue due query principali sul database.
4. **Query 1 (Intestazione pagina):** Esegue una `SELECT name, surname FROM Worker WHERE worker_ID = ?` per mostrare l'intestazione della pagina. *(Nota di design: il documento dei requisiti iniziale ipotizzava di mostrare anche immagine, data di nascita e biografia, ma nello schema ER attuale la tabella Worker contiene solo `worker_ID`, `name` e `surname`. Per mostrare info extra nella pagina, andranno aggiunte le colonne al database).*
5. **Query 2 (Popolamento Griglia):** Il backend recupera i dati necessari a costruire la griglia visiva. La query incrocia i film, i crediti e il ruolo specifico: `SELECT Movie.movie_ID, Movie.title, Movie.poster_pic, MovieRole.name FROM Movie JOIN Credit ON Movie.movie_ID = Credit.movie_ID JOIN MovieRole ON Credit.role_ID = MovieRole.role_ID WHERE Credit.worker_ID = ?`.
6. Il sistema elabora i risultati (es. tramite un JavaBean di tipo `Worker` che contiene una lista di oggetti `Movie`) e li passa alla vista.
7. L'utente visualizza l'intestazione con il nome del Worker e, sotto, la griglia delle locandine (`poster_pic`). Sotto ogni locandina compare il titolo e il ruolo svolto in quel film (es. "Regista" o "Attore").
8. L'utente clicca su una locandina specifica all'interno della griglia.
9. L'utente viene reindirizzato direttamente alla pagina `/movie/{movie_ID}`, ricominciando il flusso di esplorazione del film.

### 4. Ricerca Avanzata (Esplora)
1. L'utente raggiunge la pagina `/explore`, compila la barra di ricerca testuale e/o spunta le caselle dei filtri (Genere, Anno, ecc.) e preme "Cerca".
2. Il sistema riceve i parametri (es. `titolo="Brad Pitt"`, `genere="Azione"`).
3. **Query:** Il sistema esegue una `SELECT` su `Movie` costruendo una clausola `WHERE` dinamica (es. `WHERE title ILIKE '%...%'`) e aggiungendo le necessarie `JOIN` se l'utente ha filtrato per Genere (`HasGenre`) o Cast (`Credit`).
4. L'utente visualizza la griglia con i risultati filtrati.

---

## CLIENTE (Utente loggato)

### 5. Wishlist
1. L'utente si trova sulla pagina `/movie/{movie_ID}` e preme il bottone "Aggiungi alla Wishlist".
2. Il sistema recupera l'`user_id` dalla sessione e il `movie_ID`.
3. **Query:** `INSERT INTO Wishlist (user_id, movie_ID)`.
4. Il sistema aggiorna la pagina: il bottone diventa "Rimuovi dalla Wishlist". Se l'utente lo preme, il sistema lancia una `DELETE FROM Wishlist WHERE user_id=? AND movie_ID=?`.

### 6. Valutazione film (Mi Piace/Stelline)
1. L'utente preme il bottone per valutare il film.
2. Il sistema verifica che l'utente sia loggato.
3. **Query:** Esegue una `INSERT` (o un `UPDATE` se aveva già votato) nella tabella dei voti (che nello schema generale dovrebbe collegare `User` e `Movie`).

---

## STAFF / AMMINISTRATORE

### 7. Caricamento e modifica film
1. Lo staff raggiunge la pagina `/staff/movie-management`.
2. Lo staff preme "Aggiungi nuovo film" e compila il form inserendo: Titolo, Sinossi, Prezzo base, Trailer, Poster, Anno d'uscita, Durata. Seleziona poi da menu a tendina la Classificazione (`RatingPG`), i Generi e le Lingue. Preme "Salva".
3. **Query 1:** `INSERT INTO Movie` restituendo il nuovo `movie_ID` generato (`SERIAL`).
4. **Query 2, 3, 4:** Multiple `INSERT` nelle tabelle `HasGenre`, `Dub`, e `Subtitle` usando il nuovo `movie_ID` e gli ID selezionati.
5. **Alternativa per il Cast:** Lo staff viene reindirizzato a una pagina successiva per compilare i crediti, dove associa i Worker al Movie specificando il `MovieRole` (**Query:** `INSERT INTO Credit`).
6. L'utente staff visualizza un messaggio di successo.

> **TO-DO:** Remove film or flag as unavailable?

### 8. Creazione ed Eliminazione Categorie (Collection)
1. Lo staff raggiunge la pagina `/staff/categories`.
2. Lo staff preme "Crea categoria", inserisce "Nome" e "Descrizione" nel form e preme invio.
3. **Query 1:** `INSERT INTO Category (name, description)`.
4. Dalla lista delle categorie, lo staff seleziona la nuova categoria e preme "Aggiungi film", selezionando i film da includere.
5. **Query 2:** `INSERT INTO HasCategory (category_ID, movie_ID)` per ogni film selezionato.

> **TO-DO:** Remove film or flag as unavailable?
> **TO-DO:** Parte del noleggio.
