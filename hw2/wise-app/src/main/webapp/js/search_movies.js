document.addEventListener('DOMContentLoaded', function() {
    // Add event listeners
    document.getElementById('search-input').addEventListener('input', handleTyping);
    console.log("Event listener added to Search Input.");
    document.getElementById('pagination-area').addEventListener('click', handlePaginationAreaClick);
    console.log("Event listener added to Pagination Area.");

    // Run an initial search when the page first loads
    console.log("Running initial catalog load...");
    searchMovies(query, 1);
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
        searchMovies(query, 1);
    }, doneTypingInterval);
}

// Set parameters to change page
function handlePaginationAreaClick(event) {
    const button = event.target.closest('[data-id="change-page-btn"]');
    
    if (button) {
        const currentPage = parseInt(button.dataset.page, 10);
        searchMovies(query, currentPage);
        const table = document.getElementById('movie-table');
        table.scrollIntoView();
    }
}

// Make AJAX call to backend
async function searchMovies(query, currentPage) {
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
    } catch (error) {
        console.log("Error during search:", error);
        tbody.replaceChildren();
        paginationList.replaceChildren();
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
            <button type="button" data-id="change-page-btn" style="font-size: 12px; color: #393737; background-color: transparent; font-weight: 700; border: 1px solid #393737; cursor: pointer; padding: 5px 20px; text-transform: uppercase; border-radius: 100px;" data-page="${currentPage - 1}">Previous</button>
        `;
        // Add the item to the fragment
        fragment.appendChild(item);
    }

    // Show the inner pagination list
    pages.forEach((page, index) => {
        const item = document.createElement('li');
        const isActive = page === currentPage;
        const activeStyle = "color: #fff; background-color: #393737; cursor: default; pointer-events: none;";
        const inactiveStyle = "color: #393737; background-color: transparent; cursor: pointer;";
        item.innerHTML = `
            <button type="button" data-id="change-page-btn" data-active="${isActive}" style="font-size: 12px; font-weight: 700; padding: 5px 10px; border: 1px solid #393737; border-radius: 6px; ${isActive ? activeStyle : inactiveStyle}" data-page="${page}">${page}</button>
        `;
        // Add the item to the fragment
        fragment.appendChild(item);

        // Check if there is a jump from one page number to another (and if so, replace it with '...')
        const nextPage = pages[index + 1] ?? null;
        if (nextPage && nextPage !== page + 1) {
            const item = document.createElement('li');
            item.innerHTML = `
                <span style="font-size: 12px; color: #393737; font-weight: 700;">...</span>
            `;
            // Add the item to the fragment
            fragment.appendChild(item);
        }
    });

    // Show the 'Next page' button
    if (currentPage < totalPages) {
        const item = document.createElement('li');
        item.innerHTML = `
            <button type="button" data-id="change-page-btn" style="font-size: 12px; color: #393737; background-color: transparent; font-weight: 700; border: 1px solid #393737; cursor: pointer; padding: 5px 20px; text-transform: uppercase; border-radius: 100px;" data-page="${currentPage + 1}">Next</button>
        `;
        // Add the item to the fragment
        fragment.appendChild(item);
    }

    // Attach the fragment to the live DOM
    paginationList.replaceChildren(fragment);
}