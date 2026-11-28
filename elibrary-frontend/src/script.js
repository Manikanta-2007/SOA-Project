
const API = "http://localhost:8080";

let token = "";

// ===========================
// AUTHENTICATION
// ===========================

function getToken() {

    if (!token) {
        token = prompt("Enter your JWT Bearer Token:");
    }

    if (!token) {
        alert("JWT Token is required!");
        return false;
    }

    return true;
}

// ===========================
// NAVIGATION
// ===========================

function showSection(sectionId) {

    document.querySelectorAll(".section").forEach(section => {
        section.classList.add("hidden");
    });

    document.getElementById(sectionId).classList.remove("hidden");
}

// ===========================
// API REQUEST
// ===========================

async function apiRequest(endpoint, method = "GET", body = null) {

    if (!getToken()) return null;

    try {

        const options = {
            method: method,
            headers: {
                "Authorization": "Bearer " + token,
                "Content-Type": "application/json"
            }
        };

        if (body !== null) {
            options.body = JSON.stringify(body);
        }

        const response = await fetch(API + endpoint, options);

        if (response.status === 401) {
            token = "";
            alert("Invalid or expired token. Please login again.");
            return null;
        }

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "HTTP Error: " + response.status);
        }

        if (response.status === 204) {
            return true;
        }

        return await response.json();

    } catch (error) {

        alert("API Error: " + error.message);
        return null;
    }
}

// ===========================
// DISPLAY TABLE
// ===========================

function displayTable(data, elementId, columns) {

    const container = document.getElementById(elementId);

    if (!data || data.length === 0) {
        container.innerHTML = "<p>No records found.</p>";
        return;
    }

    let html = "<table><thead><tr>";

    columns.forEach(column => {
        html += "<th>" + column.label + "</th>";
    });

    html += "</tr></thead><tbody>";

    data.forEach(item => {

        html += "<tr>";

        columns.forEach(column => {

            html += "<td>" + (item[column.key] ?? "-") + "</td>";

        });

        html += "</tr>";

    });

    html += "</tbody></table>";

    container.innerHTML = html;
}

// ==================================================
// BOOK MANAGEMENT
// ==================================================

// VIEW BOOKS

async function loadBooks() {

    const data = await apiRequest("/books");

    if (data === null) return;

    displayTable(data, "bookList", [
        { key: "bookId", label: "Book ID" },
        { key: "title", label: "Title" },
        { key: "author", label: "Author" },
        { key: "totalCopies", label: "Total Copies" },
        { key: "availableCopies", label: "Available Copies" }
    ]);

    document.getElementById("bookCount").textContent = data.length;
}

// ADD BOOK

document.getElementById("bookForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const totalCopies = Number(document.getElementById("totalCopies").value);

    const availableCopies = Number(document.getElementById("availableCopies").value);

    if (availableCopies < 0 || availableCopies > totalCopies) {
        alert("Available copies must be between 0 and total copies.");
        return;
    }

    const book = {
        title: document.getElementById("title").value.trim(),
        author: document.getElementById("author").value.trim(),
        totalCopies: totalCopies,
        availableCopies: availableCopies
    };

    const result = await apiRequest("/books", "POST", book);

    if (result === null) return;

    alert("Book added successfully!");

    document.getElementById("bookForm").reset();

    loadBooks();
});

// UPDATE BOOK

document.getElementById("updateBookForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const totalCopies = Number(document.getElementById("updateTotalCopies").value);

    const availableCopies = Number(document.getElementById("updateAvailableCopies").value);

    if (availableCopies < 0 || availableCopies > totalCopies) {
        alert("Available copies must be between 0 and total copies.");
        return;
    }

    const id = document.getElementById("updateBookId").value;

    const book = {
        title: document.getElementById("updateTitle").value.trim(),
        author: document.getElementById("updateAuthor").value.trim(),
        totalCopies: totalCopies,
        availableCopies: availableCopies
    };

    const result = await apiRequest("/books/" + id, "PUT", book);

    if (result === null) return;

    alert("Book updated successfully!");

    document.getElementById("updateBookForm").reset();

    loadBooks();
});

// DELETE BOOK

async function deleteBook() {

    const id = document.getElementById("deleteBookId").value;

    if (!id || Number(id) < 1) {
        alert("Please enter a valid Book ID.");
        return;
    }

    if (!confirm("Are you sure you want to delete this book?")) return;

    const result = await apiRequest("/books/" + id, "DELETE");

    if (result === null) return;

    alert("Book deleted successfully!");

    document.getElementById("deleteBookId").value = "";

    loadBooks();
}

// ==================================================
// BORROW MANAGEMENT
// ==================================================

// VIEW BORROW RECORDS

async function loadBorrows() {

    const data = await apiRequest("/borrows");

    if (data === null) return;

    displayTable(data, "borrowList", [
        { key: "borrowId", label: "Borrow ID" },
        { key: "userId", label: "User ID" },
        { key: "bookId", label: "Book ID" },
        { key: "issueDate", label: "Issue Date" },
        { key: "returnDate", label: "Return Date" }
    ]);

    document.getElementById("borrowCount").textContent = data.length;
}

// ADD BORROW

document.getElementById("borrowForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const borrow = {
        userId: Number(document.getElementById("userId").value),
        bookId: Number(document.getElementById("bookId").value),
        issueDate: document.getElementById("issueDate").value,
        returnDate: null
    };

    const result = await apiRequest("/borrows", "POST", borrow);

    if (result === null) return;

    alert("Book borrowed successfully!");

    document.getElementById("borrowForm").reset();

    loadBorrows();
    loadBooks();
});

// RETURN BOOK

document.getElementById("returnForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const borrowId = document.getElementById("returnBorrowId").value;

    const returnDate = document.getElementById("returnDate").value;

    const returnData = {
        returnDate: returnDate
    };

    const result = await apiRequest("/borrows/" + borrowId, "PUT", returnData);

    if (result === null) return;

    alert("Book returned successfully! Fine calculation was requested automatically.");

    document.getElementById("returnForm").reset();

    loadBorrows();
    loadBooks();
    loadFines();
});

// DELETE BORROW

async function deleteBorrow() {

    const id = document.getElementById("deleteBorrowId").value;

    if (!id || Number(id) < 1) {
        alert("Please enter a valid Borrow ID.");
        return;
    }

    if (!confirm("Are you sure you want to delete this borrow record?")) return;

    const result = await apiRequest("/borrows/" + id, "DELETE");

    if (result === null) return;

    alert("Borrow record deleted successfully!");

    document.getElementById("deleteBorrowId").value = "";

    loadBorrows();
    loadBooks();
}

// ==================================================
// FINE MANAGEMENT
// ==================================================

// VIEW FINE RECORDS

async function loadFines() {

    const data = await apiRequest("/fines");

    if (data === null) return;

    displayTable(data, "fineList", [
        { key: "fineId", label: "Fine ID" },
        { key: "borrowId", label: "Borrow ID" },
        { key: "amount", label: "Amount" },
        { key: "status", label: "Status" }
    ]);

    document.getElementById("fineCount").textContent = data.length;
}

// UPDATE FINE

document.getElementById("updateFineForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const id = document.getElementById("updateFineId").value;

    const fine = {
        borrowId: Number(document.getElementById("updateFineBorrowId").value),
        amount: Number(document.getElementById("updateFineAmount").value),
        status: document.getElementById("updateFineStatus").value
    };

    const result = await apiRequest("/fines/" + id, "PUT", fine);

    if (result === null) return;

    alert("Fine updated successfully!");

    document.getElementById("updateFineForm").reset();

    loadFines();
});

// DELETE FINE

async function deleteFine() {

    const id = document.getElementById("deleteFineId").value;

    if (!id || Number(id) < 1) {
        alert("Please enter a valid Fine ID.");
        return;
    }

    if (!confirm("Are you sure you want to delete this fine?")) return;

    const result = await apiRequest("/fines/" + id, "DELETE");

    if (result === null) return;

    alert("Fine deleted successfully!");

    document.getElementById("deleteFineId").value = "";

    loadFines();
}
