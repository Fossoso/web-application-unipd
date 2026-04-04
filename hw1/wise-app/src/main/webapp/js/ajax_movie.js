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
  const empty = document.getElementById('empty-heart');
  const full = document.getElementById('full-heart');

  toggleFill(empty, full);
}
