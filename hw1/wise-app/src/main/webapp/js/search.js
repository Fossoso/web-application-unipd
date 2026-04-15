// Add event listeners
document.getElementById('search-input').addEventListener('input', handleTyping);
console.log("Event listener added to Search Input.");
document.getElementById('load-more-btn').addEventListener('click', handleLoadMore);
console.log("Event listener added to Load More Button.");

let query = '';
const limit = 20;

// Variables for the typing timer
let typingTimer;
const doneTypingInterval = 300; // Time to wait after the user stops typing (in milliseconds)

// This function runs every single time a key is pressed
function handleTyping(event) {
    query = event.currentTarget.value;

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

// Make AJAX call to backend
async function searchMovies(query, offset) {
    console.log("Searching for: " + query);

    // Get the elements needed to manage the search operation
    const movieList = document.getElementById('movie-list');
    const statusContainer = document.getElementById('status-container');
    const statusMessage = document.getElementById('status-message');
    const loadMoreBtn = document.getElementById('load-more-btn');

    // Clear previous results
    if (offset == 0) movieList.innerHTML = '';

    // Display loading status
    statusMessage.textContent = 'Loading...';
    statusContainer.style.display = 'block';
    // Always remove the button (safety)
    loadMoreBtn.style.display = 'none';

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

        // Extract information
        const movies = data.movies;
        const totalCount = data.totalCount;

        // Check if no movies were found
        if (!movies || movies.length === 0) {
            statusMessage.textContent = (offset === 0) ? 'No movies found.' : 'No more movies to load.';
            return;
        }

        console.log("Search successful. Rendering data...");
        statusContainer.style.display = 'none';
        renderResults(movies);
        
        // Show button if the are more movies
        if (offset + movies.length < totalCount) {
            loadMoreBtn.style.display = 'block';
        }
    } catch (error) {
        console.log("Error during search:", error);
        statusMessage.textContent = 'Network error occurred or no movies found.';
    }
}

// Create a 'Movie' element ready for rendering
function createMovieCard(movie) {
    // Create the <li> tag
    const item = document.createElement('li');
    item.dataset.movieId = movie.id;
    item.style.flex = '0 1 200px';

    // HTML-style
    item.innerHTML = `
        <a href="${CONTEXT_PATH}/auth/movie?id=${movie.id}" style="display: block; text-decoration: none; color: black;">
            <img src="${CONTEXT_PATH}/uploads/${movie.posterPic}" width="150" height="225" alt="">
            <h3></h3>
            <span>Price: ${movie.basePriceEur} &euro;</span>
        </a>
    `;

    // Safe insert of potentially risky values
    item.querySelector('h3').textContent = movie.title;
    item.querySelector('img').alt = `Poster of ${movie.title}`;

    return item;
}

// Update the DOM-side movie list
function renderResults(movies) {
    // The real container of the movie list
    const movieList = document.getElementById('movie-list');

    // Create a fragment and attach it to the live DOM when ready (just one reflow and render)
    const fragment = document.createDocumentFragment();

    // Loop through the movie array
    movies.forEach(movie => {
        // Avoid duplicates (safety)
        if (!movieList.querySelector(`[data-movie-id="${movie.id}"]`)) {
            const item = createMovieCard(movie);

            // Add the item to the fragment
            fragment.appendChild(item);
        }
    });

    // Attach the fragment to the live DOM
    movieList.appendChild(fragment);
}

// Run an initial search when the page first loads
console.log("Running initial catalog load...");
searchMovies(query, 0);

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