//Function to scroll all the cards in the rows
function scrollRow(button, direction) {
    const container = button.closest('.wise-section-container');
    const row = container.querySelector('.wise-card-row');
    const scrollAmount = row.clientWidth * 0.8;

    row.scrollBy({
        left: scrollAmount * direction,
        behavior: 'smooth'
    });
}