function passwordStrength(p) {
    let score = 0;
    if (p.length >= 8) score++;
    if (/[A-Z]/.test(p) && /[a-z]/.test(p)) score++;
    if (/[0-9]/.test(p)) score++;
    if (/[^A-Za-z0-9]/.test(p)) score++;
    return score;
}

function updateStrength(value) {
    const score = value.length ? passwordStrength(value) : 0;

    for (let i = 1; i <= 4; i++) {
        const bar = document.getElementById('bar-' + i);
        bar.className = 'wise-strength-bar' + (score >= i ? ' is-on-' + score : '');
    }

    checkMatch();
}

function checkMatch() {
    const pw = document.getElementById('password').value;
    const cpw = document.getElementById('confirmPassword').value;
    const lbl = document.getElementById('match-label');
    const inp = document.getElementById('confirmPassword');
    if (!cpw) {
        lbl.style.display = 'none';
        return;
    }
    const ok = pw === cpw;
    lbl.style.display = 'block';
    lbl.textContent = ok ? 'PASSWORDS MATCH' : 'PASSWORDS DO NOT MATCH';
    lbl.style.color = ok ? 'var(--success)' : 'var(--danger)';
    inp.style.borderColor = ok ? '' : 'var(--danger)';
}

const EYE = '<path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>';
const EYE_OFF = '<path d="m3 3 18 18M10.6 10.6a2 2 0 0 0 2.8 2.8M9.4 5.1A10 10 0 0 1 22 12a17 17 0 0 1-2.5 3.5M6.6 6.6A17 17 0 0 0 2 12a16 16 0 0 0 14.5 7.4"/>';

function togglePassword(inputId, iconId) {
    const input = document.getElementById(inputId);
    const icon = document.getElementById(iconId);
    const isText = input.type === 'text';
    input.type = isText ? 'password' : 'text';
    icon.innerHTML = isText ? EYE : EYE_OFF;
}

document.getElementById('register-form').addEventListener('submit', function (e) {
    const pw = document.getElementById('password').value;
    const cpw = document.getElementById('confirmPassword').value;
    if (pw !== cpw) {
        e.preventDefault();
        checkMatch();
        document.getElementById('confirmPassword').focus();
    }
});
