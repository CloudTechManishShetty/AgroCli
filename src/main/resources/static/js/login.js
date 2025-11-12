document.getElementById("loginForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const phone = document.getElementById("phone").value.trim();
    const password = document.getElementById("password").value.trim();

    try {
        const response = await fetch("https://agrotech-y6s1.onrender.com/users/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify({ phone, password }),
            Credentials: "include" // Include cookies in the request
        });

        if (response.ok) {
            // Show success toast
            showToast("✅ Login Successful!","success");

            // Optionally parse token from backend
            const data = await response.json();
            console.log("Login response:", data);

            // Store JWT token if provided
            if (data.token) {
                localStorage.setItem("jwtToken", data.token);
            }
            document.getElementById("phone").value = "";
            document.getElementById("password").value = "";
            // Redirect to dashboard after a short delay to show toast
            setTimeout(() => {
                console.log("✅ Redirecting to /dashboard now...");
                window.location.href = "/dashboard";
            }, 1500);

        } else {
            const error = await response.json();
            showToast(error.message || "❌ Invalid Phone or Password", "error");
            console.error("Login failed:", error);
        }
    } catch (err) {
        console.error("Error during login:", err);
        showToast("Something went wrong. Try again later ⚠️", "warning");
    }
});

function showToast(message, type) {
    const toast = document.getElementById("toast");
    toast.textContent = message;

    // Reset style
    toast.style.display = "block";
    toast.style.background = "";
    
    // Different colors based on type
    if (type === "success") {
        toast.style.background = "#28a745"; // green
    } else if (type === "error") {
        toast.style.background = "#dc3545"; // red
    } else if (type === "warning") {
        toast.style.background = "#ffc107"; // yellow
        toast.style.color = "black";       // better contrast on yellow
    }
    setTimeout(() => {
        toast.style.display = "none";
        toast.style.color = "white"; // reset to default for next toast
    }, 3000);
}
