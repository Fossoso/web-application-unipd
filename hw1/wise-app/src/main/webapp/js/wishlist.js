document.addEventListener('DOMContentLoaded', function () {

    document.getElementById('wishlist-container')
        .addEventListener('click', handleWishlistClick);
    console.log("Event listener added to Wishlist Container.");
});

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

// Handle clicks in the wishlist container
function handleWishlistClick(event) {
    const target = event.target;
    // Check if the wishlist button has been clicked
    if (target.closest('.wishlist-btn')) {
        const movieCard = target.closest('.movie-card');
        removeFromWishlist(movieCard);
    }
}

// Make AJAX call to backend
async function removeFromWishlist(movieCard) {
    // Get movie ID for request
    const movieId = movieCard.dataset.movieId;
    console.log(`Movie ID: ${movieId}.`);

    const url = `${CONTEXT_PATH}/rest/wishlist/movie/${movieId}`;
    console.log(`Request URL: ${url}.`);

    // Get the JWT token from the non-HttpOnly cookie
    const token = getCookie('JWT_TOKEN');
    const headers = {
        'Accept': 'application/json'
    };

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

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
            console.log(result);
            showToast(result.message, '#F8D7DA', '#721C24');
            return;
        }

        // Remove the 'Movie' element from the DOM
        movieCard.remove();

        showToast(result.message, '#bff3cb', '#155724');
        console.log(`HTTP DELETE request successfully performed and processed.`);
    } catch (error) {
        console.error("Network error:", error);
    }
}

// Helper function to show the toast
function showToast(message, bgColor, borderColor) {
    // Get the 'toast' element to display the message
    const toast = document.getElementById('toast');

    toast.textContent = message;
    toast.style.borderColor = borderColor;
    toast.style.backgroundColor = bgColor;
    toast.style.display = 'block';
    setTimeout(() => {
        toast.style.display = 'none';
    }, 3000);
}
