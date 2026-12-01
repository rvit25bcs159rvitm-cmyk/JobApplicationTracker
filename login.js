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

        const result = await response.json();

        if (response.ok) {
            localStorage.setItem("token", result.token);

            alert("Login successful!");
            window.location.href = "dashboard.html";
        } else {
            alert(result.message || "Login failed. Please try again.");
        }

    } catch (error) {
        alert("Server connection failed!");
        console.error(error);
    }
}
