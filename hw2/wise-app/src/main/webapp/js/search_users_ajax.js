document.getElementById('searchInput').addEventListener('input', handleTyping);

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
        searchUsers(query);
    }, doneTypingInterval);
}

/**
 * Searches for users by sending an AJAX request to the REST API.
 *
 * @param {string} query The search query.
 */
function searchUsers(query) {
    console.info("Searching users for: " + query);

    const resultsContainer = document.getElementById('resultsContainer');
    resultsContainer.innerHTML = '<p>Loading...</p>';

    const url = CONTEXT_PATH + '/rest/profiles?q=' + encodeURIComponent(query);

    // Get the JWT token from the non-HttpOnly cookie
    const token = getCookie('JWT_TOKEN');
    const headers = {
        'Accept': 'application/json'
    };

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    // Using standard fetch for the AJAX request
    fetch(url, {
        method: 'GET',
        headers: headers
    })
        .then(function (response) {
            if (!response.ok) {
                console.error("Network response was not ok: " + response.status);
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(function (data) {
            console.info("Search successful. Rendering " + (data['resource-list'] ? data['resource-list'].length : 0) + " users.");
            renderResults(data['resource-list']);
        })
        .catch(function (error) {
            console.error("Error during user search: " + error);
            resultsContainer.innerHTML = '<p>Network error occurred or no users found.</p>';
        });
}

/**
 * Appends admin-specific action buttons to the actions table cell.
 * Uses guard clauses to exit early if conditions aren't met.
 */
function appendAdminActions(tdActions, user) {
    // Return if the user is NOT an admin
    if (typeof LOGGED_USER_ROLE_ID === 'undefined' || LOGGED_USER_ROLE_ID !== 2) {
        return;
    }

    // Return if this row belongs to the logged-in admin
    if (typeof LOGGED_USER_ID !== 'undefined' && String(user.id) === String(LOGGED_USER_ID)) {
        return;
    }

    // Set Role button
    const roleLink = document.createElement('a');
    roleLink.href = CONTEXT_PATH + '/auth/profile/change-role/' + user.id;
    const roleButton = document.createElement('button');
    roleButton.type = 'button';
    roleButton.textContent = 'Set Role';
    roleLink.appendChild(roleButton);
    tdActions.appendChild(roleLink);

    // Activate / Deactivate Button
    const isActive = (user.active === true || String(user.active).toLowerCase() === 'true');

    const toggleButton = document.createElement('button');
    toggleButton.type = 'button';
    toggleButton.textContent = isActive ? 'Deactivate' : 'Activate';
    toggleButton.style.marginLeft = '5px';

    toggleButton.onclick = function() {
        // Return if the admin clicks "Cancel" on the confirm dialog
        if (!confirm('Are you sure you want to ' + (isActive ? 'deactivate' : 'activate') + ' this account?')) {
            return;
        }

        // Prepare the form data
        const params = new URLSearchParams();
        params.append('id', user.id);
        params.append('firstName', user.firstName);
        params.append('lastName', user.lastName);
        params.append('active', isActive ? 'false' : 'true');

        const headers = { 'Content-Type': 'application/x-www-form-urlencoded' };
        const token = getCookie('JWT_TOKEN');
        if (token) headers['Authorization'] = 'Bearer ' + token;

        // Send the POST request
        fetch(CONTEXT_PATH + '/auth/profile-update', {
            method: 'POST',
            headers: headers,
            credentials: 'same-origin',
            body: params.toString()
        })
            .then(async function(response) {
                if (response.url.includes('/login')) {
                    alert('You are not logged in. Please refresh.');
                    return;
                }

                if (response.ok) {
                    if (!response.redirected && response.url.endsWith('/profile')) {
                        console.error("Server rejected the update (likely a validation error).");
                        return;
                    }

                    console.log("Update successful! Refreshing table...");
                    searchUsers(document.getElementById('searchInput').value);
                }
            })
            .catch(function(error) {
                console.error('Error toggling user status:', error);
            });
    };

    tdActions.appendChild(toggleButton);
}

/**
 * Renders the search results in a table.
 *
 * @param {Array} users The list of users to render.
 */
function renderResults(users) {
    const resultsContainer = document.getElementById('resultsContainer');

    // Clear the loading text or previous results
    resultsContainer.innerHTML = '';

    // Check if the database returned nothing
    if (users == null || users.length === 0) {
        resultsContainer.innerHTML = '<p>No users found.</p>';
        return;
    }

    // Sort the users array
    users.sort(function(a, b) {
        // Sort by Active Status (Active users first)
        const aActive = (a.active === true || String(a.active).toLowerCase() === 'true');
        const bActive = (b.active === true || String(b.active).toLowerCase() === 'true');

        if (aActive !== bActive) {
            return aActive ? -1 : 1; // True comes before False
        }

        // Sort by Role (Admin [2] -> Staff [1] -> Standard [0])
        const aRoleId = (a.userRole && a.userRole.id !== undefined) ? Number(a.userRole.id) : -1;
        const bRoleId = (b.userRole && b.userRole.id !== undefined) ? Number(b.userRole.id) : -1;

        if (aRoleId !== bRoleId) {
            return bRoleId - aRoleId; // Descending order (highest ID first)
        }

        // Sort by Email (Alphabetically A-Z)
        const aEmail = a.email ? String(a.email).toLowerCase() : '';
        const bEmail = b.email ? String(b.email).toLowerCase() : '';

        return aEmail.localeCompare(bEmail);
    });

    // Create the table
    const table = document.createElement('table');
    table.setAttribute('border', '1');

    const thead = document.createElement('thead');
    const headerRow = document.createElement('tr');
    const headers = ['ID', 'Email', 'First Name', 'Last Name', 'Role', 'Created', 'Last Update', 'Active', 'Actions'];

    headers.forEach(text => {
        const th = document.createElement('th');
        th.textContent = text;
        headerRow.appendChild(th);
    });

    thead.appendChild(headerRow);
    table.appendChild(thead);

    const tbody = document.createElement('tbody');

    // Loop through the users array
    for (let i = 0; i < users.length; i++) {
        const user = users[i];

        const tr = document.createElement('tr');

        // ID
        const tdId = document.createElement('td');
        tdId.textContent = user.id;
        tr.appendChild(tdId);

        // Email
        const tdEmail = document.createElement('td');
        tdEmail.textContent = user.email;
        tr.appendChild(tdEmail);

        // First Name
        const tdFirstName = document.createElement('td');
        tdFirstName.textContent = user.firstName;
        tr.appendChild(tdFirstName);

        // Last Name
        const tdLastName = document.createElement('td');
        tdLastName.textContent = user.lastName;
        tr.appendChild(tdLastName);

        // Role
        const tdRole = document.createElement('td');
        tdRole.textContent = user.userRole ? user.userRole.description : '';
        tr.appendChild(tdRole);

        // Created
        const tdCreated = document.createElement('td');
        tdCreated.textContent = user.created ? new Date(user.created).toLocaleString() : '';
        tr.appendChild(tdCreated);

        // Last Update
        const tdLastUpdate = document.createElement('td');
        tdLastUpdate.textContent = user.lastUpdate ? new Date(user.lastUpdate).toLocaleString() : '';
        tr.appendChild(tdLastUpdate);

        // Active
        const tdActive = document.createElement('td');
        tdActive.textContent = user.active;
        tr.appendChild(tdActive);

        // Actions
        const tdActions = document.createElement('td');

        // View Profile button
        const viewLink = document.createElement('a');
        viewLink.href = CONTEXT_PATH + '/auth/profile/' + user.id;
        const viewButton = document.createElement('button');
        viewButton.type = 'button';
        viewButton.textContent = 'View Profile';
        viewLink.appendChild(viewButton);
        tdActions.appendChild(viewLink);

        // Delegate admin button logic to the helper function
        appendAdminActions(tdActions, user);

        tr.appendChild(tdActions);
        tbody.appendChild(tr);

        tr.appendChild(tdActions);
        tbody.appendChild(tr);
    }

    table.appendChild(tbody);

    // Add the table to the DOM
    resultsContainer.appendChild(table);
}

console.info("Initial load of users catalog.");
searchUsers('');