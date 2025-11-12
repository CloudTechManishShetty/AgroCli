// Password toggle
    document.querySelectorAll('.password-toggle').forEach(toggle => {
        toggle.addEventListener('click', function() {
            const passwordField = this.previousElementSibling;
            const type = passwordField.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordField.setAttribute('type', type);
            this.classList.toggle('fa-eye');
            this.classList.toggle('fa-eye-slash');
        });
    });

    // Register API integration
    document.getElementById('signupForm').addEventListener('submit', async function(e) {
        e.preventDefault();
        const fullName = document.getElementById('fullName').value.trim();
        const email = document.getElementById('email').value.trim();
        const phone = document.getElementById('phone').value.trim();
        const role = document.getElementById('role').value;
        const password = document.getElementById('password').value;
        const confirmPassword = document.getElementById('confirmPassword').value;
        const termsChecked = document.getElementById('terms').checked;
        const messageDiv = document.getElementById('signupMessage');    

        // Basic validation
        if (!termsChecked) {
            messageDiv.textContent = 'Please agree to the Terms and Privacy Policy.';
            messageDiv.style.color = 'red';
            return;
        }
        if (password !== confirmPassword) {
            messageDiv.textContent = 'Passwords do not match.';
            messageDiv.style.color = 'red';
            console.error("Passwords do not match");
            return;
        }

        // Prepare user object for API
        const user = {
            name: fullName,
            email: email,
            phone: phone,
            role: role,
            password: password
        };

        try {
            const response = await fetch('https://agrotech-y6s1.onrender.com/users/register', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(user)
            });
            const result = await response.text();
            if (response.ok) {
                messageDiv.textContent = 'Registration successful!';
                messageDiv.style.color = 'green';
                // Optionally redirect to login page after a delay
                setTimeout(() => { window.location.href = 'login1.html'; }, 1500);
                fullName.value = '';
                email.value = '';
                phone.value = '';
                role.value = 'FARMER';
                password.value = '';
                confirmPassword.value = '';
                terms.checked = false;
            } else {
                messageDiv.textContent = result || 'Registration failed.';
                messageDiv.style.color = 'red';
            }
        } catch (error) {
            messageDiv.textContent = 'Error connecting to server.';
            messageDiv.style.color = 'red';
        }
        if (!termsChecked) {
            messageDiv.textContent = 'Please agree to the Terms and Privacy Policy.';
            messageDiv.style.color = 'red';
            return;
        }
        if (password !== confirmPassword) {
            messageDiv.textContent = 'Passwords do not match.';
            messageDiv.style.color = 'red';
            console.error("Passwords do not match");
            document.getElementById("signupForm").scrollTo({ top: 0, behavior: "smooth" });
            document.getElementsByClassName("form-scroll")[0].scrollTop = 0;
            document.getElementById("signupForm").scrollTop = 0;
            return;
        }
    });
