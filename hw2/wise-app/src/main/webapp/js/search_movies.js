// Add event listeners
document.getElementById('search-input').addEventListener('input', handleTyping);
console.log("Event listener added to Search Input.");
document.getElementById('pagination-area').addEventListener('click', handlePaginationAreaClick);
console.log("Event listener added to Pagination Area.");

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

let query = '';
const limit = 20;

// Variables for the typing timer
let typingTimer;
const doneTypingInterval = 300; // Time to wait after the user stops typing (in milliseconds)

// This function runs every single time a key is pressed
function handleTyping(event) {
    query = event.currentTarget.value.trim();

    // Clear the previous timer
    clearTimeout(typingTimer);

    // Start a new timer. When the timer finishes, it runs searchMovies()
    typingTimer = setTimeout(() => {
        searchMovies(query, 0);
    }, doneTypingInterval);
}

// Set parameters lo load other movies
function handlePaginationAreaClick() {
    const offset = document.querySelectorAll('#movie-list > li').length;
    searchMovies(query, offset);
}

// Make AJAX call to backend
async function searchMovies(query, offset) {
    console.log("Searching for: " + query);

    // Get the elements needed to manage the search operation
    const table = document.getElementById('movie-table');
    const tbody = table.querySelector('tbody');

    const url = `${CONTEXT_PATH}/rest/movies?q=${encodeURIComponent(query)}&limit=${limit}&offset=${offset}`;

    // Get the JWT token from the non-HttpOnly cookie
    const token = getCookie('JWT_TOKEN');
    const headers = {
        'Accept': 'application/json'
    };

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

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

        // Extract information
        const movies = data.movies;
        const totalCount = data.totalCount;

        // Check if no movies were found
        if (!movies || movies.length === 0) {
            tbody.replaceChildren();
            return;
        }

        console.log("Search successful. Rendering data...");
        renderResults(movies);
        renderPages(movies, offset, totalCount);
    } catch (error) {
        console.log("Error during search:", error);
        tbody.replaceChildren();
    }
}

// Create a 'Movie' element ready for rendering
function createMovieRow(movie) {
    const tr = document.createElement('tr');

    // HTML-style
    tr.innerHTML = `
        <td>${movie.id}</td>
        <td data-id="movie-title"><strong></strong></td>
        <td>${movie.releaseYear}</td>
        <td>${movie.basePriceEur}&euro;</td>
        <td>
            ${movie.active 
                ? '<span style="color: green;">Active</span>' 
                : '<span style="color: red;">Inactive</span>'
            }
        </td>
        <td>
            <div style="display: flex; flex-direction: column; gap: 5px;">
                <a href="${CONTEXT_PATH}/auth/staff/movies/link-credits-to-movie?id=${movie.id}">Credits</a>
                <a href="${CONTEXT_PATH}/auth/staff/movies/link-genres-to-movie?id=${movie.id}">Genres</a>
                <a href="${CONTEXT_PATH}/auth/staff/movies/link-audios-to-movie?id=${movie.id}">Audios</a>
                <a href="${CONTEXT_PATH}/auth/staff/movies/link-subtitles-to-movie?id=${movie.id}">Subtitles</a>
                <a href="${CONTEXT_PATH}/auth/staff/movies/link-categories-to-movie?id=${movie.id}">Categories</a>
            </div>
        </td>
        <td>
            <div style="display: flex; gap: 15px;">
                <a href="${CONTEXT_PATH}/auth/staff/movies/save-movie?id=${movie.id}">Edit</a>

                <a href="${CONTEXT_PATH}/auth/staff/movies/toggle-movie?id=${movie.id}">
                    ${movie.active 
                        ? 'Disable'
                        : 'Enable'
                    }
                </a>
            </div>
        </td>

    `;

    // Safe insert of potentially risky values
    tr.querySelector('[data-id="movie-title"] > strong').textContent = movie.title;

    return tr;
}

// Update the DOM-side movie table
function renderResults(movies) {
    const table = document.getElementById('movie-table');
    const tbody = table.querySelector('tbody');

    // Create a fragment and attach it to the live DOM when ready (just one reflow and render)
    const fragment = document.createDocumentFragment();

    // Loop through the movie array
    movies.forEach(movie => {
        const row = createMovieRow(movie);

        // Add the item to the fragment
        fragment.appendChild(row);
    });

    // Attach the fragment to the live DOM
    tbody.replaceChildren(fragment);
}

function renderPages(currentPage, totalCount) {
    const currentPage = 
    const totalPages = Math.ceil(totalCount / limit);
    
    if (totalPages <= 1) return;
    
    const range = Array.from({ length: limit }, (_, i) => offset - 2 + i);
    const pages = [...new Set([1, ...range, totalCount].filter(p => p >= 1 && p <= totalPages))];

    pages.forEach((page, index) => {
      const item = document.createElement('li');
      const isActive = page === currentPage ? 'keywords__pagination__button--active' : '';
      item.innerHTML = `
        <button type="button" class="keywords__pagination__button ${isActive}" data-page="${page}" aria-label="Go to page ${page}">${page}</button>
      `;
      this._pagination.appendChild(item);

      const nextPage = pages[index + 1] ?? null;
      if (nextPage && nextPage !== page + 1) {
        const item = document.createElement('li');
        item.textContent = '...';
        this._pagination.appendChild(item);
      }
    });

    this._currentPageButton = this._pagination.querySelector('.keywords__pagination__button--active');
    this._paginationButtons = this._pagination.querySelectorAll('.keywords__pagination__button');
    this._currentPage = currentPage;
}

// Run an initial search when the page first loads
console.log("Running initial catalog load...");
searchMovies(query, 0);