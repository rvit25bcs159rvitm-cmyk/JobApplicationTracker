let applications = [];

function addApplication() {

    let company = document.getElementById("company").value;
    let role = document.getElementById("role").value;
    let status = document.getElementById("status").value;
    let date = document.getElementById("date").value;
    let deadline = document.getElementById("deadline").value;
    let interview = document.getElementById("interview").value;
    let result = document.getElementById("result").value;

    if (!company || !role || !date) {
        alert("Please fill all required details!");
        return;
    }

    let job = {
        company,
        role,
        status,
        date,
        deadline,
        interview,
        result
    };

    fetch("https://jobapplicationtracker-1-5n0g.onrender.com/api/jobs", {
        method: "POST",
       headers: {
    "Content-Type": "application/x-www-form-urlencoded",
    "Authorization": "Bearer " + localStorage.getItem("token")
},
        body: new URLSearchParams(job)
    })
    .then(async response => {
    let message = await response.text();

    if (!response.ok) {
        throw new Error("Server " + response.status + ": " + message);
    }

    return message;
})
    .then(message => {
    loadApplicationsFromDatabase();
    alert("Application added to database successfully!");

        document.getElementById("company").value = "";
        document.getElementById("role").value = "";
        document.getElementById("date").value = "";
        document.getElementById("deadline").value = "";
        document.getElementById("interview").value = "";

    })
    .catch(error => {
    alert(error.message);
    console.error(error);
});
}
function displayApplications() {

    let list = document.getElementById("applicationList");

    list.innerHTML = "";

    applications.forEach((job, index) => {

        let row = `
            <tr>
                <td>${job.company}</td>
                <td>${job.role}</td>
                <td>${job.status}</td>
                <td>${job.date}</td>
                <td>${job.deadline || "Not set"}</td>
                <td>${job.interview ? job.interview.replace("T", " ") : "Not scheduled"}</td>
                <td>${job.result || "Pending"}</td>

                <td>
                    <button onclick="editApplication(${index})">Edit</button>
                    <button onclick="deleteApplication(${index})">Delete</button>
                </td>
            </tr>
        `;

        list.innerHTML += row;
    });
}
function deleteApplication(index) {

    let job = applications[index];

    if (!job.id) {
        alert("Application ID not found!");
        return;
    }

    if (!confirm("Are you sure you want to delete this application?")) {
        return;
    }

    fetch("https://jobapplicationtracker-1-5n0g.onrender.com/api/jobs/" + job.id, {
        method: "DELETE",
headers: {
    "Authorization": "Bearer " + localStorage.getItem("token")
}
    })
    .then(response => {
        if (!response.ok) {
            throw new Error("Delete failed");
        }

        applications.splice(index, 1);

        saveApplications();
        displayApplications();
        updateDashboard();
        updateResultSummary();

        alert("Application Deleted Successfully!");
    })
    .catch(error => {
        alert("Unable to delete application!");
        console.error(error);
    });
}
function editApplication(index) {

    let job = applications[index];

    let company = prompt("Enter Company Name:", job.company);
    let role = prompt("Enter Job Role:", job.role);
    let status = prompt("Enter Status:", job.status);
    let date = prompt("Enter Application Date:", job.date);

    if (company && role && status && date) {

        let updatedJob = {
            company: company,
            role: role,
            status: status,
            date: date
        };

        fetch("https://jobapplicationtracker-1-5n0g.onrender.com/api/jobs/" + job.id, {
            method: "PUT",
            headers: {
    "Content-Type": "application/x-www-form-urlencoded",
    "Authorization": "Bearer " + localStorage.getItem("token")
},
            body: new URLSearchParams(updatedJob)
        })
        .then(response => {
            if (!response.ok) {
                throw new Error("Update failed");
            }

            job.company = company;
            job.role = role;
            job.status = status;
            job.date = date;

            saveApplications();
            displayApplications();
            updateDashboard();
            updateResultSummary();

            alert("Application Updated Successfully!");
        })
        .catch(error => {
            alert("Unable to update application!");
            console.error(error);
        });
    }
}
function updateDashboard() {

    document.getElementById("totalCount").innerText =
        applications.length;

    document.getElementById("appliedCount").innerText =
        applications.filter(job => job.status.toLowerCase() === "applied").length;

    document.getElementById("interviewCount").innerText =
        applications.filter(job => job.status.toLowerCase() === "interview").length;

    document.getElementById("selectedCount").innerText =
        applications.filter(job => job.status.toLowerCase() === "selected").length;
}
function saveApplications() {
    localStorage.setItem("applications", JSON.stringify(applications));
}
function checkDeadlines() {
    const alertBox = document.getElementById("deadlineAlerts");

    if (!alertBox) return;

    alertBox.innerHTML = "";

    const today = new Date();
    today.setHours(0, 0, 0, 0);

    let notificationCount = 0;

    applications.forEach(job => {
        if (!job.deadline) return;

        const deadline = new Date(job.deadline + "T00:00:00");

        if (isNaN(deadline.getTime())) return;

        const difference = Math.round(
            (deadline - today) / 86400000
        );

        let message = "";
        let symbol = "";

        if (difference < 0) {
            message = "Deadline has passed";
            symbol = "🔴";
        } else if (difference === 0) {
            message = "Application deadline is TODAY!";
            symbol = "🟢";
        } else if (difference <= 3) {
            message = "Application deadline is approaching!";
            symbol = "🟠";
        }

        if (message) {
            notificationCount++;

            alertBox.innerHTML += `
                <div style="padding:12px;margin:8px;
                background:#f1f1f1;border-radius:8px;">
                    ${symbol} <b>${job.company}</b>
                    <br>${message}
                    <br>Deadline: ${job.deadline}
                </div>
            `;
        }
    });

    if (notificationCount === 0) {
        alertBox.innerHTML = "No upcoming or passed deadlines.";
    }
}
function checkInterviews() {

    let now = new Date();

    applications.forEach(job => {

        if (job.interview) {

            let interviewDate = new Date(job.interview);

            if (interviewDate > now) {

                let difference = interviewDate - now;

                if (difference <= 24 * 60 * 60 * 1000) {

                    alert(
                        "Upcoming Interview at " + job.company +
                        "\nDate: " + interviewDate.toLocaleString()
                    );
                }
            }
        }
    });
}
function searchApplications() {

    let search = document.getElementById("searchBox")
        .value.toLowerCase();

    let filter = document.getElementById("filterStatus").value;

    let list = document.getElementById("applicationList");

    list.innerHTML = "";

    applications.forEach((job, index) => {

        if (
            job.company.toLowerCase().includes(search) &&
            (filter === "All" || job.status === filter)
        ) {

            list.innerHTML += `
                <tr>
                    <td>${job.company}</td>
                    <td>${job.role}</td>
                    <td>${job.status}</td>
                    <td>${job.date}</td>
                    <td>${job.deadline || "Not set"}</td>
                    <td>${job.interview || "Not scheduled"}</td>
                    <td>${job.result || "Pending"}</td>
                    <td>
                        <button onclick="editApplication(${index})">Edit</button>
                        <button onclick="deleteApplication(${index})">Delete</button>
                    </td>
                </tr>
            `;
        }
    });
}
function updateResultSummary() {

    document.getElementById("pendingCount").innerText =
        applications.filter(job => job.result === "Pending").length;

    document.getElementById("waitingCount").innerText =
        applications.filter(job => job.result === "Waiting").length;

    document.getElementById("rejectedCount").innerText =
        applications.filter(job => job.result === "Rejected").length;
}
function logoutUser() {
    alert("You have logged out successfully!");
    window.location.href = "login.html";
}
function testBackend() {
    fetch("https://jobapplicationtracker-1-5n0g.onrender.com/api/test")
        .then(response => response.text())
        .then(data => {
            alert(data);
        })
        .catch(error => {
            alert("Backend connection failed!");
            console.error(error);
        });
}
function loadApplicationsFromDatabase() {

    fetch("https://jobapplicationtracker-1-5n0g.onrender.com/api/jobs", {
        method: "GET",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("token")
        }
    })
    .then(response => {
        if (!response.ok) {
            throw new Error("Failed to load applications: " + response.status);
        }
        return response.json();
    })
    .then(data => {

        applications = Array.isArray(data) ? data : [];

        saveApplications();
        displayApplications();
        updateDashboard();
        updateResultSummary();
        checkDeadlines();
        console.log("Applications loaded from database!");

    })
    .catch(error => {
        console.error("Unable to load applications:", error);
    });
}
loadApplicationsFromDatabase();

testBackend();
displayApplications();
updateDashboard();
updateResultSummary();
checkDeadlines();
console.log("Applications loaded from database!");

