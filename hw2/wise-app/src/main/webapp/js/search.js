let query = '';
const limit = 20;

// Variables for the typing timer
let typingTimer;
const doneTypingInterval = 300; // Time to wait after the user stops typing (in milliseconds)

// Variables for the loading timer
let loadingTimer;
const doneLoadingInterval = 300; // Time to wait before the loading message appears (in milliseconds)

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
        searchMovies(query, 0);
    }, doneTypingInterval);
}

// Set parameters lo load other movies
function handleLoadMore() {
    const offset = document.querySelectorAll('#movie-list > li').length;
    searchMovies(query, offset);
}

// Start waiting for the loading message to be displayed
function startLoadingTimer() {
    // Clear the previous timer
    clearTimeout(loadingTimer);

    loadingTimer = setTimeout(() => {
        const statusContainer = document.getElementById('status-container');
        const statusMessage = document.getElementById('status-message');
        statusMessage.textContent = 'Loading...';
        statusContainer.classList.remove('hidden');

        if (offset === 0) {
            const movieList = document.getElementById('movie-list');
            movieList.replaceChildren();
            movieList.classList.add('hidden');
        }
    }, doneLoadingInterval);
}

// Stop waiting for the loading message to be displayed
function stopLoadingTimer() {
    // Clear the timer
    clearTimeout(loadingTimer);
}

// Make AJAX call to backend
async function searchMovies(query, offset) {
    console.log("Searching for: " + query);

    // Get the elements needed to manage the search operation
    const movieList = document.getElementById('movie-list');
    const statusContainer = document.getElementById('status-container');
    const statusMessage = document.getElementById('status-message');
    const loadMoreBtn = document.getElementById('load-more-btn');

    // Start "smart loading"
    startLoadingTimer(offset);
    // Always remove the button (safety)
    loadMoreBtn.classList.add('hidden');

    const url = `${CONTEXT_PATH}/rest/search?q=${encodeURIComponent(query)}&limit=${limit}&offset=${offset}`;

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

        // Stop "smart loading"
        stopLoadingTimer();

        // Extract information
        const movies = data.movies;
        const totalCount = data.totalCount;

        // Check if no movies were found
        if (!movies || movies.length === 0) {
            statusMessage.textContent = (offset === 0) ? 'No movies found.' : 'No more movies to load.';
            statusContainer.classList.remove('hidden');
            
            if (offset === 0) {
                movieList.replaceChildren();
                movieList.classList.add('hidden');
            }
            return;
        }

        console.log("Search successful. Rendering data...");
        statusContainer.classList.add('hidden');
        movieList.classList.remove('hidden');
        renderResults(movies, offset);

        // Show button if the are more movies
        if (offset + movies.length < totalCount) {
            loadMoreBtn.classList.remove('hidden');
        }
    } catch (error) {
        // Stop "smart loading"
        stopLoadingTimer();
        console.log("Error during search:", error);
        statusMessage.textContent = 'Network error occurred or no movies found.';
        statusContainer.classList.remove('hidden');
        movieList.replaceChildren();
        movieList.classList.add('hidden');
    }
}

// Create a 'Movie' element ready for rendering
function createMovieCard(movie) {
    // Create the <li> tag
    const item = document.createElement('li');
    item.classList.add('wise-card-item');
    item.dataset.movieId = movie.id;

    // HTML-style
    item.innerHTML = `
        <a href="${CONTEXT_PATH}/auth/movie?id=${movie.id}"
           class="wise-card wise-clean-link">
            <img class="wise-card__poster"
                 src="${CONTEXT_PATH}/uploads/${movie.posterPic}"
                 data-movie-poster
                 alt="">

            <div class="wise-card__overlay">
                <p class="wise-card__title" data-movie-title></p>
                <p class="wise-card__price">${movie.basePriceEur}€/day</p>
                <span class="wise-card__show-btn">Show</span>
            </div>
        </a>
    `;

    // Safe insert of potentially risky values
    item.querySelector('[data-movie-title]').textContent = movie.title;
    item.querySelector('[data-movie-poster]').alt = `Poster of ${movie.title}`;

    return item;
}

// Update the DOM-side movie list
function renderResults(movies, offset) {
    // The real container of the movie list
    const movieList = document.getElementById('movie-list');

    // Create a fragment and attach it to the live DOM when ready (just one reflow and render)
    const fragment = document.createDocumentFragment();

    // Loop through the movie array
    movies.forEach(movie => {
        // Avoid duplicates (safety)
        if (offset === 0 || !movieList.querySelector(`[data-movie-id="${movie.id}"]`)) {
            const item = createMovieCard(movie);

            // Add the item to the fragment
            fragment.appendChild(item);
        }
    });

    // Attach the fragment to the live DOM
    if (offset === 0) {
        movieList.replaceChildren(fragment);
    } else {
        movieList.appendChild(fragment);
    }
}

document.addEventListener('DOMContentLoaded', function() {
    // Add event listeners
    document.getElementById('search-input').addEventListener('input', handleTyping);
    console.log("Event listener added to Search Input.");
    document.getElementById('load-more-btn').addEventListener('click', handleLoadMore);
    console.log("Event listener added to Load More Button.");

    // Run an initial search when the page first loads
    console.log("Running initial catalog load...");
    searchMovies(query, 0);
});
