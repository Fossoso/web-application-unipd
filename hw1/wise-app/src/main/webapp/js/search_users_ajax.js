document.getElementById('searchInput').addEventListener('input', handleTyping);

let typingTimer;
let doneTypingInterval = 300;

function handleTyping() {
    const query = document.getElementById('searchInput').value;
    clearTimeout(typingTimer);
    typingTimer = setTimeout(function () {
        searchUsers(query);
    }, doneTypingInterval);
}

function searchUsers(query) {
    console.log("Searching database for: " + query);

    const resultsContainer = document.getElementById('resultsContainer');
    resultsContainer.innerHTML = '<p>Loading...</p>';

    const url = '/rest/profiles?q=' + encodeURIComponent(query);

    // Using standard fetch for the AJAX request
    fetch(url, {
        method: 'GET', headers: {
            // AbstractRR requires this header to validate the request!
            'Accept': 'application/json'
        }
    })
        .then(function (response) {
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(function (data) {
            console.log("Search successful. Passing data to render function.");
            // Make sure data.movies matches exactly how ResourceList formats your JSON
            renderResults(data['resource-list']);
            console.log(data['resource-list']);
            // resultsContainer.innerHTML = JSON.stringify(data['resource-list'], null, 2);


        })
        .catch(function (error) {
            console.log("Error during search: " + error);
            resultsContainer.innerHTML = '<p>Network error occurred or no users found.</p>';
        });
}

// Take the JSON data and update the HTML page
function renderResults(users) {
    const resultsContainer = document.getElementById('resultsContainer');

    // Clear the loading text or previous results
    resultsContainer.innerHTML = '';

    // Check if the database returned nothing
    if (users == null || users.length === 0) {
        resultsContainer.innerHTML = '<p>No users found.</p>';
        return;
    }

    // Create a table similar to profiles.jsp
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

        // We don't have easy access to sessionScope.AppUser.userRole.id here
        // But we can check if it's defined in a global variable if needed.
        if (typeof LOGGED_USER_ROLE_ID !== 'undefined' && LOGGED_USER_ROLE_ID === 2) {
            const roleLink = document.createElement('a');
            roleLink.href = CONTEXT_PATH + '/auth/profile/change-role/' + user.id;
            const roleButton = document.createElement('button');
            roleButton.type = 'button';
            roleButton.textContent = 'Set Role';
            roleLink.appendChild(roleButton);
            tdActions.appendChild(roleLink);
        }

        tr.appendChild(tdActions);

        tbody.appendChild(tr);
    }

    table.appendChild(tbody);

    // Add the table to the DOM
    resultsContainer.appendChild(table);
}

console.log("Running initial catalog load...");
searchUsers('');