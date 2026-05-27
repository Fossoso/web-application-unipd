document.addEventListener('DOMContentLoaded', function () {
    // Get the current URL
    const url = new URL(window.location.href);

    // Delete parameters
    url.searchParams.delete('success');
    url.searchParams.delete('error');

    // Update the address bar without reloading the page
    window.history.replaceState({}, '', url.toString());   
});