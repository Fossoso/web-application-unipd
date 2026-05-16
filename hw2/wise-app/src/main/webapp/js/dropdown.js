document.addEventListener('click', event => {
    const target = event.target;
 
    const toggleBtn = target.closest('[data-type="dropdown-toggle"]');
    if (!toggleBtn) {
        closeAllDropdowns();
        return;
    }

    const menu = toggleBtn.closest('[data-type="dropdown"]').querySelector('[data-type="dropdown-menu"]');
    const wasOpen = menu.dataset.open === 'true';

    closeAllDropdowns();

    if (!wasOpen) {
        menu.classList.add('is-open');
        menu.dataset.open = 'true';
    }
}); 

function closeAllDropdowns() {
    const menus = document.querySelectorAll('[data-type="dropdown-menu"][data-open="true"]');
    menus.forEach((menu) => {
        menu.classList.remove('is-open');
        menu.dataset.open = 'false';
    });
}