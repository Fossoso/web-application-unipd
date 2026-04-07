// Add event listener to the search input
document.getElementById('searchInput').addEventListener('input', handleTyping);
console.log("Event listener added to Search Input.");

// Variables for the typing timer
let typingTimer;
let doneTypingInterval = 300; // Time to wait after the user stops typing (in milliseconds)

// This function runs every single time a key is pressed
function handleTyping() {
    const query = document.getElementById('searchInput').value;

    // Clear the previous timer
    clearTimeout(typingTimer);

    // Start a new timer. When the timer finishes, it runs searchMovies()
    typingTimer = setTimeout(function() {
        searchMovies(query);
    }, doneTypingInterval);
}

// Make AJAX call to backend
function searchMovies(query) {
    console.log("Searching database for: " + query);

    const resultsContainer = document.getElementById('resultsContainer');
    resultsContainer.innerHTML = '<p>Loading...</p>';

    const url = '/rest/search?q=' + encodeURIComponent(query);

    // Using standard fetch for the AJAX request
    fetch(url, {
        method: 'GET',
        headers: {
            // AbstractRR requires this header to validate the request!
            'Accept': 'application/json'
        }
    })
        .then(function(response) {
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(function(data) {
            console.log("Search successful. Passing data to render function.");
            // Make sure data.movies matches exactly how ResourceList formats your JSON
            renderResults(data['resource-list']);
        })
        .catch(function(error) {
            console.log("Error during search: " + error);
            resultsContainer.innerHTML = '<p>Network error occurred or no movies found.</p>';
        });
}

// Take the JSON data and update the HTML page

// Take the JSON data and update the HTML page
function renderResults(movies) {
    const resultsContainer = document.getElementById('resultsContainer');

    // Clear the loading text or previous results
    resultsContainer.innerHTML = '';

    // Check if the database returned nothing
    if (movies == null || movies.length === 0) {
        resultsContainer.innerHTML = '<p>No movies found.</p>';
        return;
    }

    // Create a flexible container similar to your JSP page layout
    const listContainer = document.createElement('ul');
    listContainer.style.cssText = 'list-style-type: none; padding-inline-start: 0; display: flex; flex-wrap: wrap; gap: 30px; text-align: center;';

    // Loop through the movies array
    for (let i = 0; i < movies.length; i++) {
        const movie = movies[i];

        // Create the <li> tag for each movie
        const listItem = document.createElement('li');

        // Build the HTML using the exact same structure and classes as your JSP
        let html = '<a href="' + CONTEXT_PATH + '/auth/movie?id=' + movie.id + '" style="display: block; text-decoration: none; color: black;">';

        // Fix the image path by adding CONTEXT_PATH and /uploads/
        html += '<img src="' + CONTEXT_PATH + '/uploads/' + movie['poster-pic'] + '" width="150" height="225" alt="Poster of ' + movie.title + '">';

        // Use <h3> and <span> just like the JSP
        html += '<h3>' + movie.title + '</h3>';
        html += '<span>Price: ' + movie['base-price-eur'] + '&euro;</span>';

        html += '</a>';

        listItem.innerHTML = html;

        // Add the list item to the <ul> container
        listContainer.appendChild(listItem);
    }

    // Add the entire list to the DOM at once
    resultsContainer.appendChild(listContainer);
}

// Run an initial search when the page first loads to show the whole catalog
console.log("Running initial catalog load...");
searchMovies('');