
document.addEventListener('DOMContentLoaded', function() {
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

  const url = `/rest/workers?q=${encodeURIComponent(query)}&limit=${limit}`;

  try {
    // Send an HTTP request
    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Accept': 'application/json'
      }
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
