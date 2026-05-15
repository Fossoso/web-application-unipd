const closeBtn = document.getElementById('toast-close-btn');
if (closeBtn) {
    closeBtn.addEventListener('click', hideToast);
    console.log("Event listener added to Close Toast Button.");
}

let toastTimer;

// Hide the toast
function hideToast() {
    const toast = document.getElementById('toast');
    toast.classList.remove('toast--visible');
    clearTimeout(toastTimer);
}

// Show the toast
function showToast(message, isError) {
    const toast = document.getElementById('toast');
    const statusBox = document.getElementById('toast-status');
    const statusIcon = document.getElementById('toast-status-icon');
    const messageBox = document.getElementById('toast-message-text');

    // Useful for handling toasts that are temporally close together
    const wasVisible = toast.classList.contains('toast--visible');

    // Clear the previous toast
    hideToast();

    // Allow the browser to "reset" the animation
    setTimeout(() => {
        toast.classList.remove('toast--success', 'toast--error');
        toast.classList.add(isError ? 'toast--error' : 'toast--success');
        statusBox.textContent = isError ? 'Error Message' : 'Success Message';
        statusIcon.classList.remove('fa-check', 'fa-circle-exclamation');
        statusIcon.classList.add(isError ? 'fa-circle-exclamation' : 'fa-check');
        messageBox.textContent = message;

        toast.classList.add('toast--visible');

        // Start a new timer.
        toastTimer = setTimeout(hideToast, 3000);
    }, wasVisible ? 150 : 0);
}