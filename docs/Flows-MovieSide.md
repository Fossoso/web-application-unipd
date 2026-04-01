## UTENTE GENERICO (Esplorazione e Ricerca)

### 1. Sfogliare il catalogo (Panoramica e Categorie)
1. L'utente raggiunge la pagina `/home` (o `/catalog`).
2. Il sistema interroga il DB per costruire i caroselli.
3. **Query 1:** `SELECT * FROM Category` per ottenere le collezioni attive. Potremmo ordinare le categorie in base al numero di film associati, in ordine decrescente.
4. **Query 2:** Per ogni categoria, una `SELECT` su `Movie` in `JOIN` con `HasCategory` per recuperare le locandine (`poster_pic`), i titoli, i prezzi base ed eventualmente i nuovi prezzi.
5. L'utente visualizza la homepage con le varie liste di film (es. "Oscar - Vincitori di sempre", "I più popolari").
6. I caroselli hanno lunghezza limitata, mentre le categorie no.

### 1.1 Visualizzare Categoria con Film associati
1. categoria + info

### 2. Visualizzazione caratteristiche film
1. L'utente clicca sulla locandina di un film.
2. L'utente raggiunge la pagina `/movie/{movie_ID}`.
3. Il sistema esegue le query per popolare la scheda.
4. **Query 1 (Dati base):** `SELECT * FROM Movie JOIN AgeRating` per recuperare `title`, `poster_pic`, `synopsis`, `base_price_eur`, `release_year`, `running_time`, `trailer` (link YouTube) e la classificazione (es. VM14).
5. **Query 2 (Generi):** `SELECT Genre.name FROM Genre JOIN HasGenre` usando il `movie_ID`.
6. **Query 3 (Lingue):** `SELECT` su `Language` in `JOIN` con `Dub` (per l'audio) e `Subtitle` (per i sottotitoli).
7. **Query 4 (Cast):** `SELECT Worker.name, Worker.surname, MovieRole.name FROM Worker JOIN Credit JOIN MovieRole` filtrando per `movie_ID` per ottenere registi e attori.
8. **Query 4 (Numero di mi piace):** `SELECT COUNT(*) FROM Likes WHERE movie = ? AND hasLiked = ?`, usando MOVIE_ID e true come parametri.
9. L'utente visualizza la pagina completa del film.

### 3. Visualizzazione profilo Worker (Griglia Filmografia)
1. L'utente (da esplorazione o dalla pagina di un film) clicca sul nome di un attore o regista.
2. L'utente atterra sulla pagina `/worker/{worker_ID}`.
3. Il backend esegue due query principali sul database.
4. **Query 1 (Intestazione pagina):** Esegue una `SELECT name, surname FROM Worker WHERE worker_ID = ?` per mostrare l'intestazione della pagina.
5. **Query 2 (Lista film a cui Worker ha partecipato): Il backend recupera i dati completi dei film a cui il worker ha partecipato. Per evitare duplicati nel caso in cui un worker abbia coperto più ruoli nello stesso film (es. regista e attore), si utilizza DISTINCT: `SELECT DISTINCT Movie.movie_id, Movie.title, Movie.poster_pic, Movie.base_price_eur FROM Movie JOIN Credit ON Movie.movie_id = Credit.movie_id WHERE Credit.worker_id = ?`.
6. Il sistema elabora i risultati e li passa alla vista.
7. L'utente visualizza l'intestazione con il nome e cognome del Worker e, sotto, la lista dei film a cui ha partecipato, con locandine (`poster_pic`), titoli, prezzi base ed eventualmente nuovi prezzi.
8. L'utente clicca su una locandina specifica all'interno della griglia.
9. L'utente viene reindirizzato direttamente alla pagina `/movie/{movie_ID}`, ricominciando il flusso di esplorazione del film.

### 4. Ricerca
1. L'utente compila la barra di ricerca testuale e preme "Cerca".
2. Il sistema riceve il parametro, e fa tre query separate, facendo l'append dei risultati.
3. **Query 1: Ricerca film che hanno il parametro nel titolo**: `SELECT movie_id, title, poster_pic, base_price_eur FROM "Movie" WHERE title ILIKE ?`.
4. **Query 2: Ricerca film che hanno il parametro come genere**: `SELECT DISTINCT Movie.movie_id, Movie.title, Movie.poster_pic, Movie.base_price_eur FROM Movie JOIN HasGenre ON Movie.movie_id = HasGenre.movie_id JOIN Genre ON HasGenre.genre_id = Genre.genre_id WHERE Genre.name ILIKE ?`.
5. **Query 3: Ricerca film che hanno il parametro come worker**: `SELECT DISTINCT Movie.movie_id, Movie.title, Movie.poster_pic, Movie.base_price_eur FROM Movie JOIN Credit ON Movie.movie_id = Credit.movie_id JOIN Worker ON Credit.worker_id = Worker.worker_id WHERE Worker.name ILIKE ? OR Worker.surname ILIKE ?`.
6. L'utente visualizza la griglia con i risultati.

#### 4.1 Filtraggio (opzionale)
1. L'utente raggiunge la pagina `/explore`, vede la lista di tutti i film e applica dei filtri (Genere, Anno, ecc.).

---

## CLIENTE (Utente loggato)

### 5. Wishlist
1. L'utente si trova sulla pagina `/movie/{movie_ID}` e preme il bottone "Aggiungi alla Wishlist".
2. Il sistema recupera l'`user_id` dalla sessione e il `movie_ID`.
3. **Query:** `INSERT INTO Wishlist (user_id, movie_ID)`.
4. Il sistema aggiorna la pagina: il bottone diventa "Rimuovi dalla Wishlist". Se l'utente lo preme, il sistema lancia una `DELETE FROM Wishlist WHERE user_id=? AND movie_ID=?`.

### 6. Valutazione film (Mi Piace)
1. L'utente preme il bottone per mettere mi piace al film.
2. Il sistema recupera l'`user_id` dalla sessione e il `movie_ID`.
3. **Query:** `INSERT INTO Likes (user_id, movie_ID, true)`.
4. Il sistema aggiorna la pagina: il bottone diventa "Togli mi piace". Se l'utente lo preme, il sistema lancia un `UPDATE Wishlist SET hasLiked = false WHERE user_id=? AND movie_ID=?`.

---

## STAFF / AMMINISTRATORE

### 7. Caricamento e modifica film
1. Lo staff raggiunge la pagina `/staff/movie-management`.
2. Lo staff preme "Aggiungi nuovo film" e compila il form inserendo: Titolo, Sinossi, Prezzo base, Trailer (se disponibile), Poster, Anno d'uscita, Durata. Seleziona poi da menu a tendina la Classificazione (`AgeRating`), i Generi e le Lingue (audio e sottotitoli).
3. Un'opzione è quella di dare la possibilità allo staff di aggiungere crediti, ovvero digitare nome e cognome di un worker, e selezionare un ruolo da menu a tendina. Se il worker non è presente nel sistema , viene restituito un errore.

    - Opzione alternativa: lo staff cerca un worker già presente nel sistema e ci aggancia un ruolo.

4. Preme "Salva".
5. **Query 1:** `INSERT INTO Movie` restituendo il nuovo `movie_ID` generato (`SERIAL`).
6. **Query 2, 3, 4:** Multiple `INSERT` nelle tabelle `HasGenre`, `Dub`, `Subtitle`, `Credit` usando il nuovo `movie_ID` e gli ID selezionati.
7. L'utente staff visualizza un messaggio di successo.

### 8. Creazione ed Eliminazione Categorie (Collection)
1. Lo staff raggiunge la pagina `/staff/categories`.
2. Lo staff preme "Crea categoria", inserisce "Nome" e "Descrizione" nel form e preme invio.
3. **Query 1:** `INSERT INTO Category (name, description)`.
4. Dalla lista delle categorie, lo staff seleziona una categoria e preme "Aggiungi film", selezionando un film da includere, o preme "Rimuovi film".
5. **Query 2:** `INSERT INTO HasCategory (category_ID, movie_ID)` per ogni film selezionato.

### 9. Creazione entità generica
1. Lo staff raggiunge la pagina `/staff/{entità}`.
2. Compila i campi e preme "Salva".

### 10. Modifica entità generica
1. Lo staff visualizza la lista di elementi associati a quell'entità.
2. Clicca su un elemento.
3. Compila i campi che vuole modificare e preme "Salva".

### 11. Eliminazione entità generica
1. Lo staff visualizza la lista di elementi associati a quell'entità.
2. Preme "Elimina elemento".

> **TO-DO:** Decidere se rimuovere i film o disattivarli
