
// =====================================
// CONFIGURATION
// =====================================

const API_BASE = "http://localhost:8080";

let authToken = localStorage.getItem("authToken");
let currentUsername = localStorage.getItem("username");


// =====================================
// API REQUEST FUNCTION
// =====================================

async function apiRequest(endpoint, method = "GET", body = null) {

    const headers = {
        "Content-Type": "application/json"
    };

    if (authToken) {
        headers["Authorization"] = "Bearer " + authToken;
    }

    const options = {
        method: method,
        headers: headers
    };

    if (body !== null) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(API_BASE + endpoint, options);

    const responseText = await response.text();

    let result = responseText;

    try {
        result = responseText ? JSON.parse(responseText) : null;
    } catch (error) {
        result = responseText;
    }

    if (!response.ok) {
        throw new Error(
            typeof result === "string"
                ? result
                : result?.message || "Request failed: " + response.status
        );
    }

    return result;
}


// =====================================
// MESSAGE FUNCTION
// =====================================

function showMessage(message, type = "success") {

    const element = document.getElementById("message");

    element.textContent = message;
    element.className = "message " + type;

    setTimeout(() => {
        element.className = "message";
    }, 4000);
}


// =====================================
// SECTION NAVIGATION
// =====================================

function showSection(sectionId) {

    document.querySelectorAll(".section").forEach(section => {
        section.classList.remove("active");
    });

    const selected = document.getElementById(sectionId);

    if (selected) {
        selected.classList.add("active");
    }

    if (sectionId === "dashboard") {
        loadDashboard();
    }

    if (sectionId === "books") {
        loadBooks();
    }

    if (sectionId === "borrows") {
        loadBorrows();
    }

    if (sectionId === "fines") {
        loadFines();
    }
}


// =====================================
// HEADER LOGIN / LOGOUT DISPLAY
// =====================================

function updateUserInfo() {

    const userInfo = document.getElementById("userInfo");
    const loginBtn = document.getElementById("loginBtn");
    const logoutBtn = document.getElementById("logoutBtn");

    if (authToken) {

        userInfo.textContent =
            "Welcome, " + (currentUsername || "User");

        loginBtn.style.display = "none";
        logoutBtn.style.display = "inline-block";

    } else {

        userInfo.textContent = "Welcome, Guest";

        loginBtn.style.display = "inline-block";
        logoutBtn.style.display = "none";
    }
}


// =====================================
// LOGIN
// =====================================

document.getElementById("loginForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const username = document.getElementById("loginUsername").value;
    const password = document.getElementById("loginPassword").value;

    try {

        const result = await apiRequest(
            "/auth/login",
            "POST",
            {
                username: username,
                password: password
            }
        );

        // AuthController returns the JWT as a plain string.
        const token = typeof result === "string"
            ? result.trim().replace(/^"|"$/g, "")
            : result?.token || result?.jwt || result?.accessToken;

        if (!token) {
            throw new Error("JWT token was not received.");
        }

        authToken = token;
        currentUsername = username;

        localStorage.setItem("authToken", authToken);
        localStorage.setItem("username", currentUsername);

        updateUserInfo();

        showMessage("Login successful!");

        document.getElementById("loginForm").reset();

        showSection("dashboard");

    } catch (error) {

        showMessage(error.message, "error");
    }

});


// =====================================
// REGISTER
// =====================================

document.getElementById("registerForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const username = document.getElementById("registerUsername").value;
    const password = document.getElementById("registerPassword").value;

    try {

        await apiRequest(
            "/auth/register",
            "POST",
            {
                username: username,
                password: password
            }
        );

        showMessage("Registration successful! Please login.");

        document.getElementById("registerForm").reset();

        showSection("login");

    } catch (error) {

        showMessage(error.message, "error");
    }

});


// =====================================
// LOGOUT
// =====================================

function logout() {

    authToken = null;
    currentUsername = null;

    localStorage.removeItem("authToken");
    localStorage.removeItem("username");

    updateUserInfo();

    showMessage("Logged out successfully!");

    showSection("login");
}


// =====================================
// DASHBOARD
// =====================================

async function loadDashboard() {

    try {

        const [books, borrows, fines] = await Promise.all([
            apiRequest("/books"),
            apiRequest("/borrows"),
            apiRequest("/fines")
        ]);

        document.getElementById("bookCount").textContent =
            Array.isArray(books) ? books.length : 0;

        document.getElementById("borrowCount").textContent =
            Array.isArray(borrows) ? borrows.length : 0;

        document.getElementById("fineCount").textContent =
            Array.isArray(fines) ? fines.length : 0;

    } catch (error) {

        showMessage(error.message, "error");
    }
}


// =====================================
// BOOK MANAGEMENT
// =====================================

document.getElementById("bookForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    try {

        const book = {
            title: document.getElementById("title").value,
            author: document.getElementById("author").value,
            totalCopies: Number(document.getElementById("totalCopies").value),
            availableCopies: document.getElementById("availableCopies").value === ""
                ? Number(document.getElementById("totalCopies").value)
                : Number(document.getElementById("availableCopies").value)
        };

        await apiRequest("/books", "POST", book);

        showMessage("Book added successfully!");

        this.reset();

        loadBooks();

    } catch (error) {

        showMessage(error.message, "error");
    }

});


async function loadBooks() {

    try {

        const books = await apiRequest("/books");

        const container = document.getElementById("bookList");

        if (!Array.isArray(books) || books.length === 0) {
            container.innerHTML = "<p>No books found.</p>";
            return;
        }

        container.innerHTML = `
            <table>
                <tr>
                    <th>ID</th>
                    <th>Title</th>
                    <th>Author</th>
                    <th>Total Copies</th>
                    <th>Available Copies</th>
                </tr>

                ${books.map(book => `
                    <tr>
                        <td>${book.bookId}</td>
                        <td>${book.title}</td>
                        <td>${book.author}</td>
                        <td>${book.totalCopies}</td>
                        <td>${book.availableCopies}</td>
                    </tr>
                `).join("")}

            </table>
        `;

    } catch (error) {

        showMessage(error.message, "error");
    }
}


document.getElementById("updateBookForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    try {

        const id = document.getElementById("updateBookId").value;

        const book = {
            title: document.getElementById("updateTitle").value,
            author: document.getElementById("updateAuthor").value,
            totalCopies: Number(document.getElementById("updateTotalCopies").value),
            availableCopies: Number(document.getElementById("updateAvailableCopies").value)
        };

        await apiRequest("/books/" + id, "PUT", book);

        showMessage("Book updated successfully!");

        this.reset();

        loadBooks();

    } catch (error) {

        showMessage(error.message, "error");
    }

});


async function deleteBook() {

    const id = document.getElementById("deleteBookId").value;

    if (!id) {
        showMessage("Enter Book ID.", "error");
        return;
    }

    try {

        await apiRequest("/books/" + id, "DELETE");

        showMessage("Book deleted successfully!");

        document.getElementById("deleteBookId").value = "";

        loadBooks();

    } catch (error) {

        showMessage(error.message, "error");
    }
}


// =====================================
// BORROW MANAGEMENT
// =====================================

document.getElementById("borrowForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    try {

        const borrow = {
            userId: Number(document.getElementById("userId").value),
            bookId: Number(document.getElementById("bookId").value),
            issueDate: document.getElementById("issueDate").value
        };

        await apiRequest("/borrows", "POST", borrow);

        showMessage("Book borrowed successfully!");

        this.reset();

        loadBorrows();

    } catch (error) {

        showMessage(error.message, "error");
    }

});


async function loadBorrows() {

    try {

        const borrows = await apiRequest("/borrows");

        const container = document.getElementById("borrowList");

        if (!Array.isArray(borrows) || borrows.length === 0) {
            container.innerHTML = "<p>No borrow records found.</p>";
            return;
        }

        container.innerHTML = `
            <table>
                <tr>
                    <th>Borrow ID</th>
                    <th>User ID</th>
                    <th>Book ID</th>
                    <th>Issue Date</th>
                    <th>Return Date</th>
                </tr>

                ${borrows.map(borrow => `
                    <tr>
                        <td>${borrow.borrowId}</td>
                        <td>${borrow.userId}</td>
                        <td>${borrow.bookId}</td>
                        <td>${borrow.issueDate}</td>
                        <td>${borrow.returnDate || "Not Returned"}</td>
                    </tr>
                `).join("")}

            </table>
        `;

    } catch (error) {

        showMessage(error.message, "error");
    }
}


document.getElementById("returnForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    try {

        const id = document.getElementById("returnBorrowId").value;

        const returnDate = document.getElementById("returnDate").value;

        const result = await apiRequest(
            "/borrows/" + id,
            "PUT",
            { returnDate: returnDate }
        );

        showMessage("Book returned successfully!");

        if (result?.fine) {
            showMessage("Book returned. Fine: " + JSON.stringify(result.fine));
        }

        this.reset();

        loadBorrows();

    } catch (error) {

        showMessage(error.message, "error");
    }

});


async function deleteBorrow() {

    const id = document.getElementById("deleteBorrowId").value;

    if (!id) {
        showMessage("Enter Borrow ID.", "error");
        return;
    }

    try {

        await apiRequest("/borrows/" + id, "DELETE");

        showMessage("Borrow record deleted successfully!");

        document.getElementById("deleteBorrowId").value = "";

        loadBorrows();

    } catch (error) {

        showMessage(error.message, "error");
    }
}


// =====================================
// FINE MANAGEMENT
// =====================================

async function loadFines() {

    try {

        const fines = await apiRequest("/fines");

        const container = document.getElementById("fineList");

        if (!Array.isArray(fines) || fines.length === 0) {
            container.innerHTML = "<p>No fine records found.</p>";
            return;
        }

        container.innerHTML = `
            <table>
                <tr>
                    <th>Fine ID</th>
                    <th>Borrow ID</th>
                    <th>Amount</th>
                    <th>Status</th>
                </tr>

                ${fines.map(fine => `
                    <tr>
                        <td>${fine.fineId}</td>
                        <td>${fine.borrowId}</td>
                        <td>${fine.amount}</td>
                        <td>${fine.status}</td>
                    </tr>
                `).join("")}

            </table>
        `;

    } catch (error) {

        showMessage(error.message, "error");
    }
}


document.getElementById("updateFineForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    try {

        const id = document.getElementById("updateFineId").value;

        const fine = {
            borrowId: Number(document.getElementById("updateFineBorrowId").value),
            amount: Number(document.getElementById("updateFineAmount").value),
            status: document.getElementById("updateFineStatus").value
        };

        await apiRequest("/fines/" + id, "PUT", fine);

        showMessage("Fine updated successfully!");

        this.reset();

        loadFines();

    } catch (error) {

        showMessage(error.message, "error");
    }

});


async function deleteFine() {

    const id = document.getElementById("deleteFineId").value;

    if (!id) {
        showMessage("Enter Fine ID.", "error");
        return;
    }

    try {

        await apiRequest("/fines/" + id, "DELETE");

        showMessage("Fine deleted successfully!");

        document.getElementById("deleteFineId").value = "";

        loadFines();

    } catch (error) {

        showMessage(error.message, "error");
    }
}


// =====================================
// PAGE INITIALIZATION
// =====================================

updateUserInfo();

if (authToken) {
    showSection("dashboard");
} else {
    showSection("login");
}
