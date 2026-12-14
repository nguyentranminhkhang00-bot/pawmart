/* ============================================================
   PawMart — JavaScript cơ bản dùng chung mọi trang.
   Chỉ làm 2 việc nhỏ, không dùng thư viện:
   1) Nút (x) xoá từ khoá trong ô tìm kiếm.
   2) Nút "Sao chép mã" cho mã giảm giá và thông tin chuyển khoản.
   ============================================================ */

document.addEventListener("DOMContentLoaded", function () {

    /* ---- 1) Nút xoá (x) trong ô tìm kiếm ---- */
    var searchInput = document.querySelector(".search input[name='q']");
    var clearButton = document.getElementById("searchClear");
    if (searchInput && clearButton) {
        var toggleClear = function () {
            // Chỉ hiện nút (x) khi trong ô có chữ
            clearButton.hidden = searchInput.value.trim() === "";
        };
        toggleClear();
        searchInput.addEventListener("input", toggleClear);
        clearButton.addEventListener("click", function () {
            searchInput.value = "";
            toggleClear();
            searchInput.focus();
        });
    }

    /* ---- 2) Nút sao chép: chuông <button class="copy-btn" data-copy="NỘI_DUNG"> ---- */
    document.querySelectorAll(".copy-btn").forEach(function (button) {
        button.addEventListener("click", function () {
            var text = button.getAttribute("data-copy") || "";
            var done = function () {
                var oldText = button.textContent;
                button.textContent = "Đã sao chép ✓";
                button.classList.add("copied");
                setTimeout(function () {
                    button.textContent = oldText;
                    button.classList.remove("copied");
                }, 1500);
            };
            if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(text).then(done, function () {
                    window.prompt("Sao chép nội dung này:", text);
                });
            } else {
                // Trình duyệt cũ: hiện hộp thoại cho người dùng tự chép
                window.prompt("Sao chép nội dung này:", text);
            }
        });
    });
});
