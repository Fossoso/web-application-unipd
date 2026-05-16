class WiseValidator {
    /**
     * @param {string} formSelector - id or class of the form (e.g. '#add-worker-form')
     */
    constructor(formSelector) {
        this.form = document.querySelector(formSelector);
        if (!this.form) return;

        // Find all inputs that require validazione (quelli con 'pattern' o 'required')
        this.inputs = this.form.querySelectorAll('input[pattern], input[required]');
        this.init();
    }

    init() {
        this.inputs.forEach(input => {
            // Create error label
            const errorLabel = document.createElement('span');
            errorLabel.className = 'wise-strength-label';
            errorLabel.style.display = 'none'; // Default hidden
            errorLabel.style.marginTop = '4px';

            // Place label under input form
            if (input.parentNode.classList.contains('wise-input-wrap')) {
                input.parentNode.after(errorLabel);
            } else {
                input.after(errorLabel);
            }

            // Listen to input
            input.addEventListener('input', () => this.validateInput(input, errorLabel));
        });

        // Prevents submit if there are errors
        this.form.addEventListener('submit', (e) => {
            let isValid = true;
            this.inputs.forEach(input => {
                const errorLabel = input.parentNode.classList.contains('wise-input-wrap')
                    ? input.parentNode.nextElementSibling
                    : input.nextElementSibling;

                if (!this.validateInput(input, errorLabel)) {
                    isValid = false;
                }
            });

            if (!isValid) {
                e.preventDefault();
                // Porta il focus sul primo campo invalido
                const firstInvalid = this.form.querySelector('.is-invalid');
                if (firstInvalid) firstInvalid.focus();
            }
        });
    }

    validateInput(input, errorLabel) {
        const value = input.value;

        // Checks missing required fields
        if (input.required && !value) {
            this.showError(input, errorLabel, 'This field is required.');
            return false;
        }

        // Check if regex pattern of the input was respected
        const pattern = input.getAttribute('pattern');
        if (pattern && value) {
            // Flag 'u' (unicode) because regex uses \p{L}
            const regex = new RegExp(pattern, 'u');
            if (!regex.test(value)) {
                // Title contains the message to show to the user
                const msg = input.getAttribute('title') || 'Invalid format.';
                this.showError(input, errorLabel, msg);
                return false;
            }
        }

        // If all checks are met, clean up errors
        this.clearError(input, errorLabel);
        return true;
    }

    showError(input, errorLabel, message) {
        // Same style of login
        errorLabel.textContent = message;
        errorLabel.style.display = 'block';
        errorLabel.style.color = 'var(--danger)';
        input.style.borderColor = 'var(--danger)';
        input.classList.add('is-invalid');
    }

    clearError(input, errorLabel) {
        errorLabel.style.display = 'none';
        errorLabel.textContent = '';
        input.style.borderColor = ''; // Changes back border color
        input.classList.remove('is-invalid');
    }
}