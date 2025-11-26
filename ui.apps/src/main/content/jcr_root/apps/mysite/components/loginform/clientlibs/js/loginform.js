(function($) {
    'use strict';

    const LOGIN_FORM = {
        SELECTORS: {
            FORM: '#loginForm',
            USERNAME: '#username',
            PASSWORD: '#password',
            SUBMIT_BTN: '#submitBtn',
            RESPONSE_MSG: '#responseMessage',
            BUTTON_TEXT: '.button-text',
            SPINNER: '.spinner'
        },

        ENDPOINTS: {
            LOGIN: '/bin/mysite/login'
        },

        init: function() {
            console.log('Login form initialized');
            this.bindEvents();
        },

        bindEvents: function() {
            const self = this;

            $(document).on('submit', this.SELECTORS.FORM, function(e) {
                e.preventDefault();
                console.log('Form submission prevented, handling via AJAX');
                self.handleFormSubmit();
            });
        },

        handleFormSubmit: function() {
            const username = $(this.SELECTORS.USERNAME).val().trim();
            const password = $(this.SELECTORS.PASSWORD).val();

            console.log('Form submission attempt - Username:', username);

            if (!username || !password) {
                this.showResponseMessage('Please enter both username and password', 'error');
                return;
            }

            this.submitForm();
        },

        submitForm: function() {
            const self = this;
            const formData = this.getFormData();

            console.log('Submitting form to:', this.ENDPOINTS.LOGIN);

            this.setLoadingState(true);
            this.clearResponseMessage();

            $.ajax({
                url: this.ENDPOINTS.LOGIN,
                type: 'POST',
                 formData,
                dataType: 'json',
                timeout: 10000,
                success: function(response) {
                    console.log('AJAX Success:', response);
                    self.handleSuccess(response);
                },
                error: function(xhr, status, error) {
                    console.error('AJAX Error:', status, error);
                    self.handleError(xhr, status, error);
                },
                complete: function() {
                    self.setLoadingState(false);
                }
            });
        },

        getFormData: function() {
            return {
                username: $(this.SELECTORS.USERNAME).val().trim(),
                password: $(this.SELECTORS.PASSWORD).val(),
                timestamp: new Date().toISOString()
            };
        },

        setLoadingState: function(loading) {
            const submitBtn = $(this.SELECTORS.SUBMIT_BTN);
            const buttonText = $(this.SELECTORS.BUTTON_TEXT);
            const spinner = $(this.SELECTORS.SPINNER);

            if (loading) {
                submitBtn.prop('disabled', true);
                buttonText.hide();
                spinner.show();
            } else {
                submitBtn.prop('disabled', false);
                buttonText.show();
                spinner.hide();
            }
        },

        handleSuccess: function(response) {
            if (response.success) {
                this.showResponseMessage(response.message || 'Login successful!', 'success');
                this.resetForm();
            } else {
                this.showResponseMessage(response.message || 'Login failed. Please try again.', 'error');
            }
        },

        handleError: function(xhr, status, error) {
            let errorMessage = 'An error occurred. Please try again.';

            if (xhr.status === 400) {
                errorMessage = 'Invalid request. Please check your input.';
            } else if (xhr.status === 401) {
                errorMessage = 'Invalid credentials. Please try again.';
            } else if (status === 'timeout') {
                errorMessage = 'Request timed out. Please try again.';
            }

            this.showResponseMessage(errorMessage, 'error');
        },

        showResponseMessage: function(message, type) {
            const messageElement = $(this.SELECTORS.RESPONSE_MSG);
            messageElement
                .removeClass('success error')
                .addClass(type)
                .text(message)
                .show();
        },

        clearResponseMessage: function() {
            $(this.SELECTORS.RESPONSE_MSG).hide();
        },

        resetForm: function() {
            $(this.SELECTORS.FORM)[0].reset();
        }
    };

    $(document).ready(function() {
        LOGIN_FORM.init();
    });

})(jQuery);
