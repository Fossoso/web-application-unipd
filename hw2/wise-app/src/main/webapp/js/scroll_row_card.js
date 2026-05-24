//Function to scroll all the cards in the rows
function scrollRow(button, direction) {
    const container = button.closest('.wise-card-row-container');
    const row = container.querySelector('.wise-card-row');
    const scrollAmount = row.clientWidth * 0.8;

    row.scrollBy({
        left: scrollAmount * direction,
        behavior: 'smooth'
    });
}

// hide the arrows when they are not necessary in the row
function updateNavButtons(container) {
    const row = container.querySelector('.wise-card-row');
    const hasOverflow = row.scrollWidth > row.clientWidth;
    container.querySelectorAll('.nav-btn').forEach(btn => {
        btn.style.display = hasOverflow ? '' : 'none';
    });
}

document.querySelectorAll('.wise-card-row-container').forEach(container => {
    updateNavButtons(container);
});

window.addEventListener('resize', () => {
    document.querySelectorAll('.wise-card-row-container').forEach(container => {
        updateNavButtons(container);
    });
});