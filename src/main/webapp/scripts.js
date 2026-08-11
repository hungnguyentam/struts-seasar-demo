$(document).ready(function() {
    function showError($container, message) {
        $container.text(message).show();
    }

    function hideError($container) {
        $container.hide().text('');
    }

    $('#login-form').on('submit', function(event) {
        var usernameOrEmail = $.trim($('#login-usernameOrEmail').val());
        var password = $.trim($('#login-password').val());
        var $error = $('#login-error');
        hideError($error);

        if (!usernameOrEmail) {
            showError($error, 'Vui lòng nhập username hoặc email.');
            event.preventDefault();
            return;
        }
        if (!password) {
            showError($error, 'Vui lòng nhập mật khẩu.');
            event.preventDefault();
        }
    });

    $('#register-form').on('submit', function(event) {
        var username = $.trim($('#register-username').val());
        var email = $.trim($('#register-email').val());
        var password = $('#register-password').val();
        var confirmPassword = $('#register-confirmPassword').val();
        var $error = $('#register-error');
        hideError($error);

        if (!username) {
            showError($error, 'Vui lòng nhập username.');
            event.preventDefault();
            return;
        }
        if (username.length < 3) {
            showError($error, 'Username phải có ít nhất 3 ký tự.');
            event.preventDefault();
            return;
        }
        if (!email) {
            showError($error, 'Vui lòng nhập email.');
            event.preventDefault();
            return;
        }
        var emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailPattern.test(email)) {
            showError($error, 'Email không hợp lệ.');
            event.preventDefault();
            return;
        }
        if (!password) {
            showError($error, 'Vui lòng nhập mật khẩu.');
            event.preventDefault();
            return;
        }
        if (password.length < 8) {
            showError($error, 'Mật khẩu phải có ít nhất 8 ký tự.');
            event.preventDefault();
            return;
        }
        if (!confirmPassword) {
            showError($error, 'Vui lòng nhập lại mật khẩu.');
            event.preventDefault();
            return;
        }
        if (password !== confirmPassword) {
            showError($error, 'Mật khẩu và xác nhận mật khẩu không giống nhau.');
            event.preventDefault();
        }
    });
});
