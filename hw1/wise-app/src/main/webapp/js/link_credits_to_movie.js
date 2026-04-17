document.addEventListener('DOMContentLoaded', function () {
    const searchInput = document.getElementById('search-input');
    if (searchInput) {
        searchInput.addEventListener('input', handleTyping);
        console.log("Event listener added to Search Input.");
    }

    const suggestions = document.getElementById('suggestions');
    if (suggestions) {
        suggestions.addEventListener('click', handleSuggestionsClick);
        console.log("Event listener added to Suggestions.");
    }
});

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

const limit = 5;

// Variables for the typing timer
let typingTimer;
const doneTypingInterval = 300; // Time to wait after the user stops typing (in milliseconds)

// This function runs every single time a key is pressed
function handleTyping(event) {
    const query = event.currentTarget.value;

    // Clear the previous timer
    clearTimeout(typingTimer);

    // Start a new timer. When the timer finishes, it runs searchMovies()
    typingTimer = setTimeout(() => {
        searchWorkers(query);
    }, doneTypingInterval);
}

// Make AJAX call to backend
async function searchWorkers(query) {
    console.log("Searching for: " + query);

    const url = `${CONTEXT_PATH}/rest/workers?q=${encodeURIComponent(query)}&limit=${limit}`;

    const headers = {
        'Accept': 'application/json'
    };

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    try {
        // Send an HTTP request
        const response = await fetch(url, {
            method: 'GET', headers: headers
        });

        // Read the contents of the server response
        const data = await response.json();

        if (!response.ok) {
            console.log(`Request unsuccessfull: HTTP status = ${response.status}.`);
            throw new Error(data);
        }

        console.log("Search successful. Rendering suggestions...");
        renderResults(data['resource-list']);
    } catch (error) {
        console.log("Error during search:", error);
    }
}

function renderResults(workers) {
    const suggestions = document.getElementById('suggestions');

    suggestions.innerHTML = '';

    if (workers == null || workers.length === 0) {
        return;
    }

    const list = document.createElement('ul');
    list.style.cssText = "list-style-type: none; margin: 0; padding-inline-start: 0;";

    workers.forEach(worker => {
        const item = document.createElement('li');
        item.classList.add('suggested-item');
        item.style.cssText = "padding: 5px; border-bottom: 1px solid #000;"
        item.dataset.workerId = worker.id;
        item.textContent = `${worker.name} ${worker.surname}`;

        list.appendChild(item);
    });

    const last = list.lastElementChild;
    if (last) last.style.borderBottom = '0';
    suggestions.appendChild(list);
    suggestions.style.display = 'block';
}

function handleSuggestionsClick(event) {
    const target = event.target;

    const item = target.closest('.suggested-item');
    if (item) {
        const workerId = item.dataset.workerId;
        const input = document.getElementById('selected-worker-id');
        input.value = workerId;
        const searchInput = document.getElementById('search-input');
        searchInput.value = item.textContent;
        const suggestions = document.getElementById('suggestions');
        suggestions.style.display = 'none';
        const addCreditBtn = document.getElementById('add-credit-btn');
        addCreditBtn.disabled = false;
    }
}
