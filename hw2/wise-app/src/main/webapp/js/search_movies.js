document.addEventListener('DOMContentLoaded', function() {
    // Add event listeners
    document.getElementById('search-input').addEventListener('input', handleTyping);
    console.log("Event listener added to Search Input.");
    document.getElementById('pagination-area').addEventListener('click', handlePaginationAreaClick);
    console.log("Event listener added to Pagination Area.");

    // Run an initial search when the page first loads
    console.log("Running initial catalog load...");
    searchMovies(query, 1, false);
});

let query = '';
const limit = 10;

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

// This function runs every single time a key is pressed
function handleTyping(event) {
    query = event.currentTarget.value.trim();

    // Clear the previous timer
    clearTimeout(typingTimer);

    // Start a new timer. When the timer finishes, it runs searchMovies()
    typingTimer = setTimeout(() => {
        searchMovies(query, 1, false);
    }, doneTypingInterval);
}

// Set parameters to change page
function handlePaginationAreaClick(event) {
    const button = event.target.closest('[data-id="change-page-btn"]');
    
    if (button) {
        const currentPage = parseInt(button.dataset.page, 10);
        searchMovies(query, currentPage, true);
    }
}

// Make AJAX call to backend
async function searchMovies(query, currentPage, scrollingNeeded) {
    console.log("Searching for: " + query);

    // Get the elements needed to manage the search operation
    const table = document.getElementById('movie-table');
    const tbody = table.querySelector('tbody');
    const paginationList = document.querySelector('#pagination-area > ol');

    const url = `${CONTEXT_PATH}/rest/movies?q=${encodeURIComponent(query)}&limit=${limit}&offset=${
        (currentPage - 1) * limit
    }`;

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
            paginationList.replaceChildren();
            return;
        }

        console.log("Search successful. Rendering data...");
        renderResults(movies);
        renderPages(currentPage, totalCount);

        if (scrollingNeeded) {
            const anchor = document.getElementById('table-anchor');
            /* To enable smooth behavior, we need to add a delay */
            anchor.scrollIntoView({
                /* behavior: 'smooth', */
                block: 'start'
            });
        }
    } catch (error) {
        console.log("Error during search:", error);
        tbody.replaceChildren();
        paginationList.replaceChildren();
    }
}

// Create a 'Movie' element ready for rendering
function createMovieRow(movie) {
    const tr = document.createElement('tr');
    tr.classList.add('wise-table__row');

    // HTML-style
    tr.innerHTML = `
        <td class="wise-table__entity-id">${movie.id}</td>
        <td class="wise-table__entity-main"></td>
        <td>${movie.releaseYear}</td>
        <td>${movie.basePriceEur}&euro;</td>
        <td>
            ${movie.active 
                ? '<span class="wise-table__entity-status wise-table__entity-status--active">Active</span>' 
                : '<span class="wise-table__entity-status wise-table__entity-status--inactive">Inactive</span>'
            }
        </td>
        <td>
            <div data-type="dropdown" class="wise-dropdown-container">
                <button type="button" data-type="dropdown-toggle" class="wise-dropdown-toggle">
                    <span>Choose Relation</span><i class="fa-solid fa-caret-down"></i>
                </button>
                <div data-type="dropdown-menu" data-open="false" class="wise-dropdown-menu wise-dropdown-menu--narrow">
                    <a href="${CONTEXT_PATH}/auth/staff/movies/link-credits-to-movie?id=${movie.id}"
                       class="wise-dropdown-link">
                       Credits
                    </a>
                    <a href="${CONTEXT_PATH}/auth/staff/movies/link-genres-to-movie?id=${movie.id}"
                       class="wise-dropdown-link">
                       Genres
                    </a>
                    <a href="${CONTEXT_PATH}/auth/staff/movies/link-audios-to-movie?id=${movie.id}"
                       class="wise-dropdown-link">
                       Audios
                    </a>
                    <a href="${CONTEXT_PATH}/auth/staff/movies/link-subtitles-to-movie?id=${movie.id}"
                       class="wise-dropdown-link">
                       Subtitles
                    </a>
                    <a href="${CONTEXT_PATH}/auth/staff/movies/link-categories-to-movie?id=${movie.id}"
                       class="wise-dropdown-link">
                       Categories
                    </a>
                </div>
            </div> 
        </td>
        <td>
            <div class="wise-table__action-container">
                <a href="${CONTEXT_PATH}/auth/staff/movies/save-movie?id=${movie.id}"
                   class="wise-table__action-btn wise-table__action-btn--normal">
                    <i class="fa-solid fa-pen-to-square"></i>
                </a>
                <button type="button"
                        data-toggle-btn
                        data-entity-id="${movie.id}"
                        data-entity-name=""
                        data-entity-active="${movie.active}"
                        class="wise-table__action-btn ${movie.active ? 'wise-table__action-btn--private' : 'wise-table__action-btn--public'}"
                        title="${movie.active ? 'Disable' : 'Enable'}">
                    <i class="fa-solid ${movie.active ? 'fa-lock' : 'fa-globe'}"></i>
                </button>
            </div>
        </td>
    `;

    // Safe insert of potentially risky values
    tr.querySelector('.wise-table__entity-main').textContent = movie.title;
    tr.querySelector('[data-toggle-btn]').dataset.entityName = `${movie.title} (${movie.releaseYear})`;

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

// Update the DOM-side pagination list
function renderPages(currentPage, totalMovies) {
    const paginationList = document.querySelector('#pagination-area > ol');
    const totalPages = Math.ceil(totalMovies / limit);
    
    // You don't need to handle pagination logic if there is only one page
    if (totalPages <= 1) {
        paginationList.replaceChildren();
        return; 
    }
    
    // Determine which page numbers to show in the pagination list
    const rawPages = Array.from({ length: 5 }, (_, i) => currentPage - 2 + i);
    const pages = [...new Set([1, ...rawPages, totalPages].filter(p => p >= 1 && p <= totalPages))];

    // Create a fragment and attach it to the live DOM when ready (just one reflow and render)
    const fragment = document.createDocumentFragment();

    // Show the 'Previous page' button
    if (currentPage > 1) {
        const item = document.createElement('li');
        item.innerHTML = `
            <button type="button" 
                    data-id="change-page-btn" 
                    data-page="${currentPage - 1}"
                    class="wise-btn wise-btn--ghost wise-pagination__scroll-btn">
                Previous
            </button>
        `;
        // Add the item to the fragment
        fragment.appendChild(item);
    }

    // Show the inner pagination list
    pages.forEach((page, index) => {
        const item = document.createElement('li');
        const isActive = page === currentPage;
        item.innerHTML = `
            <button type="button" 
                    data-id="change-page-btn" 
                    data-active="${isActive}" 
                    data-page="${page}"
                    class="wise-btn ${isActive ? 'wise-btn--primary' : 'wise-btn--ghost'}">
                ${page}
            </button>
        `;
        // Add the item to the fragment
        fragment.appendChild(item);

        // Check if there is a jump from one page number to another (and if so, replace it with '...')
        const nextPage = pages[index + 1] ?? null;
        if (nextPage && nextPage !== page + 1) {
            const item = document.createElement('li');
            item.innerHTML = `
                <span class="wise-pagination__separator">...</span>
            `;
            // Add the item to the fragment
            fragment.appendChild(item);
        }
    });

    // Show the 'Next page' button
    if (currentPage < totalPages) {
        const item = document.createElement('li');
        item.innerHTML = `
            <button type="button" 
                    data-id="change-page-btn"
                    data-page="${currentPage + 1}"
                    class="wise-btn wise-btn--ghost wise-pagination__scroll-btn">
                Next
            </button>
        `;
        // Add the item to the fragment
        fragment.appendChild(item);
    }

    // Attach the fragment to the live DOM
    paginationList.replaceChildren(fragment);
}