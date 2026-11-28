const API_URL = "https://jobapplicationtracker-1-5n0g.onrender.com/api";

async function registerUser(event) {
    event.preventDefault();

    const name = document.getElementById("name").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (password !== confirmPassword) {
        alert("Passwords do not match!");
        return;
    }

    try {
        const response = await fetch(API_URL + "/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams({ name, email, password })
        });

        const result = await response.text();

        if (response.ok) {
            alert(result);
            window.location.href = "login.html";
        } else {
            alert(result);
        }
    } catch (error) {
        alert("Server connection failed!");
    }
}
