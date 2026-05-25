class WiseValidator {
    /**
     * @param {string} formSelector - id or class of the form (e.g. '#add-worker-form')
     */
    constructor(formSelector) {
        this.form = document.querySelector(formSelector);
        if (!this.form) return;

        // Find all fields that require validation ('pattern' or 'required')
        // To-Do: handle <select> tag
        this.fields = this.form.querySelectorAll(
            'input[pattern], input[required], textarea[required]'
        );
        this.init();
    }

    init() {
        this.fields.forEach(field => {
            // Get error label
            const errorLabel = document.querySelector(`[data-error-for="${field.id}"]`);
            
            if (!errorLabel) return;

            // Listen to input
            // 'Change' event for <select> tag?
            field.addEventListener('input', () => this.validateField(field, errorLabel));
        });

        // Prevents submit if there are errors
        this.form.addEventListener('submit', (e) => {
            let isValid = true;

            this.fields.forEach(field => {
                const errorLabel = this.form.querySelector(`[data-error-for="${field.id}"]`);
                
                if (!errorLabel) return;

                if (!this.validateField(field, errorLabel)) {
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

    validateField(field, errorLabel) {
        const value = field.value.trim();

        // Checks missing required fields
        if (field.required && !value) {
            this.showError(field, errorLabel, 'This field is required.');
            return false;
        }

        // Check if regex pattern of the field was respected
        const pattern = field.getAttribute('pattern');
        if (pattern && value) {
            // Flag 'u' (unicode) because regex uses \p{L}
            const regex = new RegExp(pattern, 'u');
            if (!regex.test(value)) {
                // Title contains the message to show to the user
                const msg = field.getAttribute('title') || 'Invalid format.';
                this.showError(field, errorLabel, msg);
                return false;
            }
        }

        // If all checks are met, clean up errors
        this.clearError(field, errorLabel);
        return true;
    }

    showError(field, errorLabel, message) {
        // Same style of login
        errorLabel.textContent = message;
        errorLabel.classList.remove('hidden');
        field.classList.add('is-invalid');
    }

    clearError(field, errorLabel) {
        errorLabel.classList.add('hidden');
        errorLabel.textContent = '';
        field.classList.remove('is-invalid');
    }
}