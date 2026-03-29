# USERS

## Tutti gli utenti

### Login

- L’utente si collega alla pagina `/login`, inserisce email e password e preme invio.
- Il sistema:
    - verifica nella tabella `user` se l’utente esiste ed è attivo
    - controlla l’hash della password
    - associa i privilegi corretti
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
    - ❌ errore se fallisce
    - ✅ redirect a `/home` se ha successo

---

## Search Profile

### Note progettuali

- Barra di ricerca unica (film/utente?) oppure separata?
- Pagina default con top 50 utenti? *(probabilmente no)*

### Flusso

- L’utente clicca su `search` / `search user`
- Inserisce username e preme invio
- Il sistema:
    - cerca i profili corrispondenti
    - mostra una lista
    - mostra un avviso se nessun risultato

### Permessi

- **USER** → solo profili pubblici
- **STAFF / ADMIN** → tutti i profili

---

## Get Profile

- L’utente clicca su un username
- Il sistema apre:
  `/user/{username}`

---

## Edit Profile

- L’utente va su `/user`
- Clicca su **edit profile**
- Modifica:
    - nome
    - cognome
    - bio
    - immagine profilo (opzionale)
- Il sistema:
    - aggiorna la tabella `user`
- Output:
    - Errore → avviso
    - Successo → redirect a `/user`

---

## Delete Profile (Optional)

- *(Non specificato)*

---

# STAFF

## List All Profiles

- Già incluso nella search?

---

## Edit Any Profile (Optional)

- Lo staff accede a `/user/{username}`
- Modifica i campi
- Il sistema aggiorna il database

### Nota

- Possibile inviare notifica all’utente modificato?

---

## Ban User

- Lo staff accede a `/user/{username}`
- Clicca su **ban user**
- Il sistema:
    - chiede conferma
    - disabilita il profilo

---

# ADMIN

## Change Profile Role

- L’admin accede a `/user/{username}`
- Clicca su **change role**
- Il sistema:
    - chiede conferma
    - modifica il ruolo dell’utente