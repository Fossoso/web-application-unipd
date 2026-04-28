document.addEventListener('DOMContentLoaded', function () {
    const entityTable = document.getElementById('entity-table');
    if (entityTable) {
        entityTable.addEventListener('click', handleEntityTableClick);
        console.log("Event listener added to Entity Table.");
    }
});

let toastTimer;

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

// Helper function to show the toast
function showToast(message, isError) {
    // Get the 'toast' element to display the message
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.style.borderColor = isError ? '#721C24' : '#155724';
    toast.style.backgroundColor = isError ? '#F8D7DA' : '#bff3cb';
    toast.style.display = 'block';

    // Clear the previous timer
    clearTimeout(toastTimer);

    // Start a new timer.
    toastTimer = setTimeout(() => {
        toast.style.display = 'none';
    }, 3000);
}

// Handle clicks in the table
function handleEntityTableClick(event) {
    const target = event.target;
    // Check if the add/delete button has been clicked
    if (target.closest('.action-button')) {
        toggleEntity(event);
    }
}

// returns the initialization object for the fetch operation
function getInitObjForToggleEntity(method) {
    // Get the JWT token from the non-HttpOnly cookie
    const token = getCookie('JWT_TOKEN');
    const headers = {
        'Accept': 'application/json'
    };

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    // if the entity is associated or not with the movie
    if (method === 'POST') {
        // POST with body
        headers['Content-Type'] = 'application/json';
        return {
            method: method, headers: headers, body: JSON.stringify({})
        }
    } else {
        // DELETE without body
        return {
            method: method, headers: headers
        }
    }
}

// manages the toggle operation
async function toggleEntity(event) {
    const target = event.target;
    const button = target.closest('.action-button');
    const table = document.getElementById('entity-table');
    const row = button.closest('.entity-row');
    const icon = button.querySelector('[data-type="action-icon"]');

    // Guard Clause: avoid repeated requests without control
    if (button.disabled) return;

    // block further clicks while the request is being processed (with visual feedback)
    button.disabled = true;
    button.style.cursor = 'wait';
    icon.style.opacity = '0.5';

    // get movie ID for request
    const movieId = table.dataset.movieId;
    console.log(`Movie ID: ${movieId}.`);

    const entityType = table.dataset.entityType;

    // get entity ID for request
    const entityId = row.dataset.entityId;
    console.log(`${entityType.charAt(0).toUpperCase() + entityType.slice(1)} ID: ${entityId}.`);

    const url = `${CONTEXT_PATH}/rest/movie/${movieId}/${entityType}/${entityId}`;
    console.log(`Request URL: ${url}.`);

    const isLinked = icon.dataset.value === 'true';

    // POST to add, DELETE to remove
    const method = !isLinked ? 'POST' : 'DELETE';

    try {
        console.log(`Performing the HTTP ${method} request.`);

        // send an HTTP request
        const response = await fetch(url, getInitObjForToggleEntity(method));
        // read the contents of the server response
        const result = await response.json();

        if (!response.ok) {
            console.log(`Request unsuccessfull: HTTP status = ${response.status}.`);
            console.log("Error:", result);
            showToast(result.message, true);
            return;
        }

        console.log("Success:", result);
        showToast(result.message, false);

        // change data-* and class attributes
        button.style.color = !isLinked ? '#665f5f' : '#000';
        icon.dataset.value = !isLinked ? 'true' : 'false';
        icon.classList.toggle('fa-circle-minus');
        icon.classList.toggle('fa-circle-plus');

        console.log(`HTTP ${method} request successfully performed and processed.`);
    } catch (error) {
        console.error("Network error:", error);
    } finally {
        // restore user interface
        button.disabled = false;
        button.style.cursor = 'pointer';
        icon.style.opacity = '1';
    }
}