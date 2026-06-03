document.addEventListener("DOMContentLoaded", () => {
    new WiseValidator('#register-form', {
        customRules: {
            'confirmPassword': (value, field) => {
                const passwordValue = document.getElementById('password').value;
                if (value !== passwordValue) {
                    return 'Passwords do not match.';
                }
                return null;
            }
        }
    });
});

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

    // Trigger validation on the confirm field if the main password changes
    const confirmInput = document.getElementById('confirmPassword');
    if (confirmInput.value) {
        confirmInput.dispatchEvent(new Event('input', { bubbles: true }));
    }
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
