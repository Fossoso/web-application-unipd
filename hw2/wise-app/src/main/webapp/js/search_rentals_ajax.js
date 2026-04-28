document.getElementById('searchInput').addEventListener('input', handleTyping);
document.getElementById('checkEmail').addEventListener('change', handleTyping);
document.getElementById('checkTitle').addEventListener('change', handleTyping);

/**
 * Utility function to get a cookie value by name.
 *
 * @param {string} name The name of the cookie.
 * @returns {string|null} The cookie value or null if not found.
 */
function getCookie(name) {
    const value = `; ${document.cookie}`;
    const parts = value.split(`; ${name}=`);
    if (parts.length === 2) return parts.pop().split(';').shift();
    return null;
}

let typingTimer;
let doneTypingInterval = 300;

/**
 * Handles the typing event in the search input field.
 * Implements a debounce mechanism to avoid excessive API calls.
 */
function handleTyping() {
    const query = document.getElementById('searchInput').value;
    clearTimeout(typingTimer);
    typingTimer = setTimeout(function () {
        searchRents(query);
    }, doneTypingInterval);
}

/**
 * Searches for rentals by sending an AJAX request to the REST API.
 *
 * @param {string} query The search query.
 */
function searchRents(query) {

    const searchEmail = document.getElementById('checkEmail').checked;
    const searchTitle = document.getElementById('checkTitle').checked;

    // check that at least one of the two checkbox should be checked
    if (!searchEmail && !searchTitle) {
        document.getElementById('resultsContainer').innerHTML = '<p>Check at least one option for searching.</p>';
        return;
    }

    const resultsContainer = document.getElementById('resultsContainer');
    resultsContainer.innerHTML = '<p>Loading...</p>';

    const url = CONTEXT_PATH + '/rest/rentals?q=' + encodeURIComponent(query) +
        '&searchEmail=' + searchEmail +
        '&searchTitle=' + searchTitle;

    // Get the JWT token from the non-HttpOnly cookie
    const token = getCookie('JWT_TOKEN');
    const headers = {
        'Accept': 'application/json'
    };

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    fetch(url, {
        method: 'GET',
        headers: headers
    })
        .then(response => response.json())
        .then(data => {
            renderResults(data['resource-list']);
        })
        .catch(error => {
            resultsContainer.innerHTML = '<p>Error loading rentals.</p>';
        });
}

/**
 * Renders the search results in a table.
 *
 * @param {Array} rents The list of users to render.
 */
function renderResults(rents) {
    const resultsContainer = document.getElementById('resultsContainer');
    resultsContainer.innerHTML = '';

    if (!rents || rents.length === 0) {
        resultsContainer.innerHTML = '<p>No rentals found.</p>';
        return;
    }

    const now = new Date().getTime();

    // Sorting logic
    rents.sort((a, b) => {
        // Fallback to 0 if expiration is missing for some reason
        const timeA = a.expiration ? new Date(a.expiration).getTime() : 0;
        const timeB = b.expiration ? new Date(b.expiration).getTime() : 0;

        const isActiveA = timeA > now;
        const isActiveB = timeB > now;

        // Sort first by Active/Expired rent
        if (isActiveA && !isActiveB) return -1; // Active comes first
        if (!isActiveA && isActiveB) return 1;  // Expired goes last

        // Then sort Alphabetically by Movie Title
        const titleA = (a.movieTitle || "").toLowerCase();
        const titleB = (b.movieTitle || "").toLowerCase();

        if (titleA < titleB) return -1;
        if (titleA > titleB) return 1;

        return 0;
    });

    const table = document.createElement('table');
    table.setAttribute('border', '1');

    // Header for Rent
    const headers = ['ID', 'User Email', 'First Name', 'Last Name', 'Movie Title', 'Checkout', 'Expiration','Status'];
    const thead = document.createElement('thead');
    const headerRow = document.createElement('tr');
    headers.forEach(text => {
        const th = document.createElement('th');
        th.textContent = text;
        headerRow.appendChild(th);
    });
    thead.appendChild(headerRow);
    table.appendChild(thead);

    const tbody = document.createElement('tbody');

    // Loop through the rents array
    rents.forEach(rent => {
        const tr = document.createElement('tr');

        // Determine status text from the expiration date
        const expirationTime = rent.expiration ? new Date(rent.expiration).getTime() : 0;
        const statusText = expirationTime > now ? "Active" : "Expired";

        // Format dates safely
        const formattedCheckout = rent.checkout ? new Date(rent.checkout).toLocaleString() : '';
        const formattedExpiration = rent.expiration ? new Date(rent.expiration).toLocaleString() : 'N/A';

        tr.innerHTML = `
            <td>${rent.id}</td>
            <td>${rent.email}</td>
            <td>${rent.firstName}</td>
            <td>${rent.lastName}</td>
            <td>${rent.movieTitle}</td>
            <td>${formattedCheckout}</td>
            <td>${formattedExpiration}</td>
            <td>${statusText}</td>
        `;
        tbody.appendChild(tr);
    });

    table.appendChild(tbody);
    resultsContainer.appendChild(table);
}

document.addEventListener('DOMContentLoaded', (event) => {
    console.info("DOM fully loaded and parsed. Initializing rentals catalog.");
    searchRents('');
});