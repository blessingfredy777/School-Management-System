const rows = Array.from(document.querySelectorAll("tbody tr"));
document.querySelector("#search").addEventListener("input", event => {
    const query = event.target.value.trim().toLowerCase();
    let matches = 0;
    for (const row of rows) {
        row.hidden = !Array.from(row.cells).slice(0, 3)
            .some(cell => cell.textContent.toLowerCase().includes(query));
        if (!row.hidden) matches++;
    }
    document.querySelector(".count").textContent = matches;
    document.querySelector("#no-results").hidden = !rows.length || matches > 0;
});
for (const row of rows) {
    row.querySelector("form").addEventListener("submit", event => {
        const name = row.querySelector("strong").textContent.trim();
        if (!confirm("Permanently delete " + name + " from the directory?")) event.preventDefault();
    });
}
