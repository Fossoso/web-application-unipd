
document.addEventListener('DOMContentLoaded', function() {
  const genresTable = document.getElementById('genres-table');
  if (genresTable) {
    genresTable.addEventListener('click', handleGenresTableClick);
    console.log("Event listener added to Genres Table.");
  }
});

// Handle clicks in the table
function handleGenresTableClick(event) {
  const target = event.target;
  // Check if the action add/delete button has been clicked
  if (target.closest('.action-button')) {
    toggleGenres(event);
  }
}

// returns the initialization object for the fetch operation
function getInitObjForToggleGenres(method) {
  // if the genre is associated or not with the movie
  if (method === 'POST') {
    // POST with body
    return {
      method: method,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({})
    }
  } else {
    // DELETE without body
    return {
      method: method,
      headers: {
        'Accept': 'application/json'
      }
    }
  }
}

async function toggleGenres(event) {
  const target = event.target;
  const button = target.closest('.action-button');
  const icon = button.querySelector('[data-type="action-icon"]');
  const genresTable = document.getElementById('genres-table');
  const genreRow = button.closest('.genre-row'); 

  // Guard Clause: avoid repeated requests without control
  if (button.disabled) return;

  // block further clicks while the request is being processed (with visual feedback)
  button.disabled = true;
  button.style.cursor = 'wait';
  icon.style.opacity = '0.5';

  // get movie ID for request
  const movieId = genresTable.dataset.movieId;
  console.log(`Movie ID: ${movieId}.`);

  // get genre ID for request
  const genreId = genreRow.dataset.genreId;
  console.log(`Genre ID: ${genreId}.`);

  // dynamically choose the URL to make the request to
  const url = (icon.dataset.value === 'false')
    ? `/rest/movie/${movieId}/genre/${genreId}`
    : `/rest/movie/${movieId}/genre/${genreId}`;
  console.log(`Request URL: ${url}.`);

  // POST to add, DELETE to remove
  const method = (icon.dataset.value === 'false') ? 'POST' : 'DELETE';

  try {
    console.log(`Performing the HTTP ${method} request.`);
    
    // send an HTTP request
    const response = await fetch(url, getInitObjForToggleGenres(method));
    // read the contents of the server response
    const result = await response.json(); 
    // get the 'toast' element to display the message
    const toast = document.getElementById('toast');

    if (!response.ok) {
      console.log(`Request unsuccessfull: HTTP status = ${response.status}.`);
      console.log(result);
      toast.textContent = result.message;
      toast.style.backgroundColor = '#F8D7DA';
      toast.style.borderColor = '#721C24';
      toast.style.display = 'block';
      setTimeout(() => {
        toast.style.display = 'none';
      }, 3000);
      return;
    }
    
    console.log("Success:", result);
    toast.textContent = result.message;
    toast.style.borderColor = '#155724';
    toast.style.backgroundColor = '#bff3cb';
    toast.style.display = 'block';
    setTimeout(() => {
      toast.style.display = 'none';
    }, 3000);

    // change data-* and class attributes
    button.style.color = (method === 'POST') ? '#665f5f' : '#000';
    icon.dataset.value = (method === 'POST') ? 'true' : 'false';
    icon.classList.toggle('fa-circle-minus');
    icon.classList.toggle('fa-circle-plus');

    console.log(`HTTP ${method} request successfully performed and processed.`);
  } catch(error) {
    console.error("Network error:", error);
  } 
  finally {
    // restore user interface
    button.disabled = false;
    button.style.cursor = 'pointer';
    icon.style.opacity = '1';
  }
} 