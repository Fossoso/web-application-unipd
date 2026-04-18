
document.addEventListener('DOMContentLoaded', function() {
  const searchContainer = document.getElementById('search-container');
  if (searchContainer) {
    searchContainer.addEventListener('focusout', handleFocusOut);
    console.log("Event listeners added to Search Container.");
  }

  const searchInput = document.getElementById('search-input');
  if (searchInput) {
    searchInput.addEventListener('keydown', handleKeydown);
    searchInput.addEventListener('focus', handleFocus);
    searchInput.addEventListener('input', handleTyping);
    console.log("Event listeners added to Search Input.");
  }

  const suggestions = document.getElementById('suggestions');
  if (suggestions) {
    suggestions.addEventListener('click', handleSuggestionsClick);
    console.log("Event listener added to Suggestions.");
  }

  const addCreditBtn = document.getElementById('add-credit-btn');
  if (addCreditBtn) {
    addCreditBtn.addEventListener('click', addCredit);
    console.log("Event listener added to Add Credit Button.");
  }

  const creditsTable = document.getElementById('credits-table');
  if (creditsTable) {
    creditsTable.addEventListener('click', handleCreditsTableClick);
    console.log("Event listener added to Credits Table.");
  }
});

const limit = 5;
let toastTimer;

// Variables for the typing timer
let typingTimer;
const doneTypingInterval = 300; // Time to wait after the user stops typing (in milliseconds)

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

// Get headers common to all fetch operations
function getCommonHeaders() {
  // Get the JWT token from the non-HttpOnly cookie
  const token = getCookie('JWT_TOKEN');
  const headers = {
    'Accept': 'application/json'
  };

  if (token) {
    headers['Authorization'] = 'Bearer ' + token;
  }

  return headers;
}

// Handle special keyboard shortcuts inside the search input
function handleKeydown(event) {
  // Esc or Escape
  if (event.key === 'Escape') {
    const suggestions = document.getElementById('suggestions');
    const searchInput = document.getElementById('search-input');

    // Clear the previous timer
    clearTimeout(typingTimer);

    suggestions.style.display = 'none';

    // Remove the focus
    searchInput.blur();
  }
}

// The search input gets focus (carry out a preliminary search)
function handleFocus(event) {
  const query = event.currentTarget.value.trim();

  // Clear the previous timer
  clearTimeout(typingTimer);

  searchWorkers(query);
}

// Handle loss of focus on the search container or any element inside it
function handleFocusOut(event) {
  const searchContainer = document.getElementById('search-container');
  const suggestions = document.getElementById('suggestions');

  // If search container does not contain the element obtaining the focus
  if (!searchContainer.contains(event.relatedTarget)) {
    // Clear the previous timer
    clearTimeout(typingTimer);
    
    suggestions.style.display = 'none';
  }
}

// This function runs every single time the input element changes
function handleTyping(event) {
  const query = event.currentTarget.value.trim();

  // Cleaning process
  const workerInput = document.getElementById('selected-worker-id');
  const addCreditBtn = document.getElementById('add-credit-btn');
  workerInput.value = '';
  addCreditBtn.disabled = true;

  // Clear the previous timer
  clearTimeout(typingTimer);

  // Start a new timer. When the timer finishes, it runs searchWorkers()
  typingTimer = setTimeout(() => {
    searchWorkers(query);
  }, doneTypingInterval);
}

// Make AJAX call to backend
async function searchWorkers(query) {
  const suggestions = document.getElementById('suggestions');
  suggestions.style.display = 'none';
  suggestions.innerHTML = '';

  console.log("Searching for: " + query);

  const url = `${CONTEXT_PATH}/rest/workers?q=${encodeURIComponent(query)}&limit=${limit}`;

  const headers = getCommonHeaders();

  try {
    // Send an HTTP request
    const response = await fetch(url, {
      method: 'GET',
      headers: headers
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

// Update the suggestions
function renderResults(workers) {
  const suggestions = document.getElementById('suggestions');

  if (workers == null || workers.length === 0) {
    return;
  }

  const list = document.createElement('ul');
  list.style.cssText = "list-style-type: none; margin: 0; padding-inline-start: 0;";

  workers.forEach(worker => {
    const item = document.createElement('li');
    item.style.borderBottom = '1px solid #000';

    const button = document.createElement('button');
    button.type = 'button';
    button.classList.add('suggestion-btn');
    button.style.cssText = "background-color: #fff; width: 100%; text-align: left; padding: 5px; cursor: pointer; border: none;";
    button.dataset.workerId = worker.id;
    button.textContent = `${worker.name} ${worker.surname}`;

    item.appendChild(button);
    list.appendChild(item);
  }); 

  const last = list.lastElementChild;
  if (last) last.style.borderBottom = '0'; 
  suggestions.appendChild(list);
  suggestions.style.display = 'block';
}

// Handle clicks in the suggestion container
function handleSuggestionsClick(event) {
  const target = event.target;

  const button = target.closest('.suggestion-btn');
  if (button) {
    const workerId = button.dataset.workerId;
    const searchInput = document.getElementById('search-input');
    const workerInput = document.getElementById('selected-worker-id');
    const suggestions = document.getElementById('suggestions');
    const addCreditBtn = document.getElementById('add-credit-btn');

    searchInput.value = button.textContent.trim();
    workerInput.value = workerId;
    suggestions.style.display = 'none';
    addCreditBtn.disabled = false;
  }
}

// Make AJAX call to backend
async function addCredit(event) {
  const button = event.currentTarget;
  const table = document.getElementById('credits-table');
  const searchInput = document.getElementById('search-input');
  const workerInput = document.getElementById('selected-worker-id');
  const roleInput = document.getElementById('movie-roles');

  // Guard Clause: avoid repeated requests without control
  if (button.disabled) return;

  // Block further clicks
  button.disabled = true;

  // Get movie ID for request
  const movieId = table.dataset.movieId;
  console.log(`Movie ID: ${movieId}.`);

  // Get worker ID for request
  const workerId = workerInput.value;
  console.log(`Worker ID: ${workerId}.`);

  // Get role ID for request
  const roleId = roleInput.value;
  console.log(`Role ID: ${roleId}.`);

  const url = `${CONTEXT_PATH}/rest/movie/${movieId}/worker/${workerId}/role/${roleId}`;
  console.log(`Request URL: ${url}.`);

  const headers = getCommonHeaders();
  headers['Content-Type'] = 'application/json'; 

  try {
    console.log(`Performing the HTTP POST request.`);
    
    // Send an HTTP request
    const response = await fetch(url, {
      method: 'POST',
      headers: headers,
      body: JSON.stringify({})
    });
    // Read the contents of the server response
    const result = await response.json(); 

    if (!response.ok) {
      console.log(`Request unsuccessfull: HTTP status = ${response.status}.`);
      console.log("Error:", result);
      showToast(result.message, true);
      button.disabled = false;
      return;
    }
    
    console.log("Success:", result);
    showToast("Credit added to movie.", false);

    // Prepend credit and clean search
    const tbody = table.querySelector('tbody');
    tbody.prepend(createCreditRow(result));
    workerInput.value = '';
    searchInput.value = '';

    console.log(`HTTP POST request successfully performed and processed.`);
  } catch(error) {
    console.error("Network error:", error);
    button.disabled = false;
  }
}

// Create a 'Credit' element ready for rendering
function createCreditRow(credit) {
  const tr = document.createElement('tr');
  const worker = credit.worker;
  const role = credit.role;
  tr.classList.add('credit-row');
  tr.dataset.workerId = worker.id;
  tr.dataset.roleId = role.id;
  tr.style.backgroundColor = '#ffee9c';

  const tdWorkerName = document.createElement('td');
  tdWorkerName.textContent = worker.name;
  tr.appendChild(tdWorkerName);

  const tdWorkerSurname = document.createElement('td');
  const strongSurname = document.createElement('strong');
  strongSurname.textContent = worker.surname;
  tdWorkerSurname.appendChild(strongSurname);
  tr.appendChild(tdWorkerSurname);
  
  const tdRole = document.createElement('td');
  tdRole.textContent = role.name;
  tr.appendChild(tdRole);

  const tdActions = document.createElement('td');
  const actionsContainer = document.createElement('div');
  actionsContainer.style.cssText = "display: flex; gap: 15px; align-items: center; justify-content: center; padding: 5px;";

  const removeButton = document.createElement('button');
  removeButton.type = 'button';
  removeButton.classList.add('delete-button');
  removeButton.style.cssText = "color: #770e0e; cursor: pointer; display: flex; align-items: center; font-size: 22px; padding: 0; background-color: transparent; border: none;";

  const removeIcon = document.createElement('i');
  removeIcon.classList.add('delete-icon', 'fa-solid', 'fa-trash-can');
  removeIcon.dataset.type = 'action-icon';

  removeButton.appendChild(removeIcon);
  actionsContainer.appendChild(removeButton);
  tdActions.appendChild(actionsContainer);
  tr.appendChild(tdActions);

  return tr;
}

// Handle clicks in the credits table
function handleCreditsTableClick(event) {
  const target = event.target;

  const button = target.closest('.delete-button');
  if (button) {
    removeCredit(event);
  }
}

// Make AJAX call to backend
async function removeCredit(event) {
  const table = event.currentTarget;
  const row = event.target.closest('.credit-row');

  // Get movie ID for request
  const movieId = table.dataset.movieId;
  console.log(`Movie ID: ${movieId}.`);

  // Get worker ID for request
  const workerId = row.dataset.workerId;
  console.log(`Worker ID: ${workerId}.`);

  // Get role ID for request
  const roleId = row.dataset.roleId;
  console.log(`Role ID: ${roleId}.`);

  const url = `${CONTEXT_PATH}/rest/movie/${movieId}/worker/${workerId}/role/${roleId}`;
  console.log(`Request URL: ${url}.`);

  const headers = getCommonHeaders();

  try {
    console.log(`Performing the HTTP DELETE request.`);
    
    // Send an HTTP request
    const response = await fetch(url, {
      method: 'DELETE',
      headers: headers
    });
    // Read the contents of the server response
    const result = await response.json(); 

    if (!response.ok) {
      console.log(`Request unsuccessfull: HTTP status = ${response.status}.`);
      console.log("Error:", result);
      showToast(result.message, true);
      return;
    }
    
    console.log("Success:", result);
    showToast(result.message, false);

    // Remove the credit
    row.remove();

    console.log(`HTTP DELETE request successfully performed and processed.`);
  } catch(error) {
    console.error("Network error:", error);
  }
}