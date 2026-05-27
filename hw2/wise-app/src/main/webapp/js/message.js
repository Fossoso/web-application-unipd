const closeStatusMsgBtn = document.getElementById('status-msg-close-btn');
if (closeStatusMsgBtn) {
    closeStatusMsgBtn.addEventListener('click', hideStatusMsg);
    console.log("Event listener added to Close Status Message Button.");
}

// Hide the status message
function hideStatusMsg() {
    const statusMsg = document.getElementById('status-msg');
    statusMsg.classList.add('hidden');
}
