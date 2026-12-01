const API_URL = "https://jobapplicationtracker-1-5n0g.onrender.com/api";

async function loginUser(event) {
    event.preventDefault();

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    try {
        const response = await fetch(API_URL + "/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams({ email, password })
        });

        const text = await response.text();

        let result;

        try {
            result = JSON.parse(text);
        } catch {
            result = { message: text };
        }

        console.log("Login response:", result);

        if (response.ok && result.token) {
            localStorage.setItem("token", result.token);
            alert("Login successful!");
            window.location.href = "dashboard.html";
        } else {
            alert(result.message || "Login failed");
        }

    } catch (error) {
        console.error("Login error:", error);
        alert("Server connection failed!");
    }
}
