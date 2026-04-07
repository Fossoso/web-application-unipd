document.getElementById('rent-btn')
  .addEventListener('click', rentMovie);
console.log("Event listener added to Rent Button.");

document.getElementById('like-btn')
  .addEventListener('click', likeMovie);
console.log("Event listener added to Like Button.");

document.getElementById('wishlist-btn')
  .addEventListener('click', wishlistMovie);
console.log("Event listener added to Wishlist Button.");

function toggleFill(empty, full) {
  if (empty.style.display === 'none') {
    empty.style.display = 'block';
    full.style.display = 'none';
  } else {
    empty.style.display = 'none';
    full.style.display = 'block';
  }
}

function rentMovie() {
  // TO-DO
}

function likeMovie() {
  const empty = document.getElementById('empty-hand');
  const full = document.getElementById('full-hand');

  toggleFill(empty, full);
}

function wishlistMovie() {
  const button = document.getElementById('wishlist-btn');
  const icon = document.getElementById('wishlist-icon');

  // Guard Clause: avoid repeated requests without control
  if (button.disabled) return;

  // block further clicks while the request is being processed (with visual feedback)
  button.disabled = true;
  button.style.cursor = 'wait';
  icon.style.opacity = '0.5';

  const movieId = button.dataset.movieId;
  console.log("Movie ID: %d.", movieId);

  const url = `http://localhost:8080/rest/wishlist/movie/${movieId}`;
  console.log("Request URL: %s.", url);

  const xhr = new XMLHttpRequest();

  if (!xhr) {
    console.log("Cannot create an XMLHttpRequest instance.");
    return;
  }

  xhr.onreadystatechange = function () {
    processWishlistResponse(this);
  };

  // if the movie is in the wishlist
  if (icon.dataset.value === 'true') {
    console.log("Performing the HTTP DELETE request.");
    xhr.open("DELETE", url, true);
    xhr.setRequestHeader("Accept", "application/json");
    xhr.send();
    console.log("HTTP DELETE request sent.");
  } else {
    console.log("Performing the HTTP POST request.");
    xhr.open("POST", url, true);
    xhr.setRequestHeader("Accept", "application/json");
    xhr.setRequestHeader("Content-Type", "application/json");
    xhr.send("{}");
    console.log("HTTP POST request sent.");
  }
}

function processWishlistResponse(xhr) {
  // it's not finished yet
  if (xhr.readyState !== XMLHttpRequest.DONE) {
    console.log("Request state: %d. [0 = UNSENT; 1 = OPENED; 2 = HEADERS_RECEIVED; 3 = LOADING]", xhr.readyState);
    return;
  }

  const button = document.getElementById('wishlist-btn');
  const icon = document.getElementById('wishlist-icon');

  // restore user interface
  button.disabled = false;
  button.style.cursor = 'pointer';
  icon.style.opacity = '1';

  if (xhr.status !== 200 && xhr.status !== 201) {
    console.log("Request unsuccessfull: HTTP status = %d.", xhr.status);
    console.log(xhr.response);
    return;
  }

  const responseObj = JSON.parse(xhr.responseText);
  console.log(responseObj.message);

  // change data-* and class attributes
  icon.dataset.value = icon.dataset.value === 'true' ? 'false' : 'true';
  icon.classList.toggle('fa-regular');
  icon.classList.toggle('fa-solid');

  console.log("HTTP request successfully performed and processed.");
}
