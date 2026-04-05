# USERS

## Tutti gli utenti

### Login

- L’utente si collega alla pagina `/login`, inserisce email e password e preme invio.
- Il sistema:
    - verifica nella tabella `user` se l’utente esiste ed è attivo
    - controlla l’hash della password
    - associa i privilegi corretti
    - instaura una sessione
- Output:
    - Errore se il login fallisce
    - Redirect a `/home` se ha successo

---

### Logout

- L’utente clicca su **logout** nella navbar
- Il sistema:
    - distrugge la sessione
- Output:
    - redirect a `/login`

---

### Sign Up

- L’utente accede a `/sign-up`
- Inserisce:
    - username
    - password
    - conferma password
    - email
- Il sistema:
    - verifica che l’utente non esista già
    - registra l’utente con ruolo `User`
- Output:
    - errore se fallisce
    - redirect a `/home` se ha successo

---

### View Personal Profile

- L’utente va su `/user` (tramite apposito tasto in navbar)
- Il sistema:
    - ritorna i dati dalla tabella `user`
- Output:
    - i dati del profilo dell'utente

---

### Edit Personal Profile

- L’utente va su `/user` (tramite apposito tasto in navbar) -> Clicca su **edit profile** -> raggiunge `/edit-user`
- Modifica:
    - nome
    - cognome
- Il sistema:
    - aggiorna la tabella `user`
- Output:
    - Errore → avviso
    - Successo → redirect a `/user`

---

### Delete Profile (Optional)

- L’utente va su `/user` (tramite apposito tasto in navbar) -> Clicca su **delete profile** -> raggiunge `/delete-user`
- Da conferma
- Il sistema:
    - aggiorna la tabella `user`
- Output:
    - Errore → avviso
    - Successo → redirect a `/login`

Nota: in caso di implementaziona va modificata la procedura di signIn

---

## STAFF

### List All Profiles

- L’utente va su `/users` (tramite apposito tasto in navbar)
- Il sistema:
    - fornisce i dati dalla tabella `user`
- Output:
    - Errore → avviso
    - Successo → visualizza una tabella (paginata?) con i dati degli utenti. In questa tabella c'è un link per ogni profilo che porta a `/user/{username}` (solo per gli utenti con ruolo `User`).

---


### View Any Profile

- Lo staff accede a `/user/{username}`
- Il sistema:
    - ritorna i dati dalla tabella `user`
- Output:
    - Errore → avviso (anche se utente selezionato non ha ruolo `User`)
    - Successo → redirect a `/users`


### Edit Any Profile (Optional)

- Lo staff accede a `/user/{username}` -> Clicca su **edit profile** -> raggiunge `/edit-user/{username}`
- Modifica:
    - nome
    - cognome
    - email
    - password (only if administrator)
- Il sistema:
    - aggiorna la tabella `user`
- Output:
    - Errore → avviso (in base ai ruoli)
    - Successo → redirect a `/user/{username}`

---

### Delete Any Profile (Optional)

- Lo staff accede a `/user/{username}` -> Clicca su **delete profile** -> raggiunge `/delete-user/{username}`
- Da conferma
- Il sistema:
    - aggiorna la tabella `user`
- Output:
    - Errore → avviso (in base ai ruoli)
    - Successo → redirect a `/user/{username}`
---

## ADMIN

### Change Profile Role

- Lo staff accede a `/user/{username}` -> Clicca su **change profile role** -> raggiunge `/edit-user/{username}/role`
- Modifica il ruolo dell'utente
- Il sistema:
    - aggiorna la tabella `user`
- Output:
    - Errore → avviso (in base ai ruoli)
    - Successo → redirect a `/user/{username}`

---

# TRANSACTIONS

## ALL USERS

### Rent a film

- L'utente accede alla pagina di dettaglio di un film per cui non ha ancora un noleggio attivo -> Clicca su **noleggia** -> raggiunge la pagina apposita per effettuare la transazione
- Inserisce il numero di giorni previsti di noleggio e preme "Noleggia"
- Il sistema:
    - controlla che il noleggio sia valido
    - crea un record della tabella Rent
    - crea un record della tabella RentExpiration
    - crea un record della tabella Transaction
- Output:
    - Errore → avviso in caso di errore o di film già noleggiato
    - Successo → redirect alla visione del film

---

### Rent extension

- L'utente accede alla pagina di dettaglio di un film per cui ha già un noleggio attivo -> Clicca su **Estendi Noleggio** -> raggiunge la pagina apposita per effettuare la transazione
- Inserisce il numero di giorni di estensione di noleggio e preme "estendi"
- Il sistema:
    - controlla che il noleggio sia valido
    - crea un record della tabella RentExpiration
    - crea un record della tabella Transaction
- Output:
    - Errore → avviso in caso di errore o di film non noleggiato
    - Successo → redirect alla visione del film

---

## STAFF

### ...

- ...





