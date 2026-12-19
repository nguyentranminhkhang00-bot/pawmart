/* ============================================================
   PawMart — JavaScript cơ bản dùng chung mọi trang.
   ============================================================ */

document.addEventListener("DOMContentLoaded", function () {

    /* ---- 1) Nút xoá (x) + dropdown gợi ý trong ô tìm kiếm ---- */
    var searchInput = document.querySelector(".search input[name='q']");
    var clearButton = document.getElementById("searchClear");
    var suggestBox = document.getElementById("searchSuggest");
    if (searchInput) {
        var toggleClear = function () {
            if (clearButton) { clearButton.hidden = searchInput.value.trim() === ""; }
        };
        toggleClear();
        searchInput.addEventListener("input", function () {
            toggleClear();
            renderSuggest();
        });
        if (clearButton) {
            clearButton.addEventListener("click", function () {
                searchInput.value = "";
                toggleClear();
                hideSuggest();
                searchInput.focus();
            });
        }

        /* Gợi ý: đọc JSON từ data-names, lọc theo từ khoá đang gõ. */
        var suggestCache = null;
        try {
            suggestCache = JSON.parse(suggestBox.getAttribute("data-names") || "[]");
        } catch (e) {
            suggestCache = [];
        }

        var MAX_SUGGEST = 8;
        function normalize(s) {
            return s.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/đ/g, "d");
        }
        function renderSuggest() {
            if (!suggestBox) { return; }
            var q = searchInput.value.trim();
            if (q === "" || suggestCache.length === 0) { hideSuggest(); return; }
            var nq = normalize(q);
            var matches = suggestCache.filter(function (name) {
                return normalize(name).indexOf(nq) !== -1;
            }).slice(0, MAX_SUGGEST);
            if (matches.length === 0) { hideSuggest(); return; }
            suggestBox.innerHTML = "";
            matches.forEach(function (name) {
                var item = document.createElement("button");
                item.type = "button";
                item.className = "search-suggest-item";
                item.textContent = name;
                item.addEventListener("click", function () {
                    searchInput.value = name;
                    toggleClear();
                    hideSuggest();
                    searchInput.form.submit();
                });
                suggestBox.appendChild(item);
            });
            suggestBox.classList.add("open");
        }
        function hideSuggest() {
            if (suggestBox) { suggestBox.classList.remove("open"); suggestBox.innerHTML = ""; }
        }
        document.addEventListener("click", function (e) {
            var wrap = document.querySelector(".search-wrap");
            if (wrap && !wrap.contains(e.target)) { hideSuggest(); }
        });
    }

    /* ---- 2) Nút sao chép ---- */
    document.querySelectorAll(".copy-btn").forEach(function (button) {
        button.addEventListener("click", function () {
            var text = button.getAttribute("data-copy") || "";
            var done = function () {
                var oldText = button.textContent;
                button.textContent = "Đã sao chép";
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
                window.prompt("Sao chép nội dung này:", text);
            }
        });
    });

    /* ---- 3) Toast Notification System ---- */
    var toastContainer = document.querySelector(".toast-container");
    if (!toastContainer) {
        toastContainer = document.createElement("div");
        toastContainer.className = "toast-container";
        document.body.appendChild(toastContainer);
    }

    function showToast(message, type) {
        var toast = document.createElement("div");
        toast.className = "toast toast-" + (type || "success");

        var icon = type === "error"
            ? '<svg class="ic" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6"/><path d="m9 9 6 6"/></svg>'
            : '<svg class="ic" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><path d="m9 11 3 3L22 4"/></svg>';
        toast.innerHTML = '<span class="toast-icon">' + icon + '</span>' +
                          '<div class="toast-body">' + message + '</div>';

        toastContainer.appendChild(toast);

        // Trigger reflow for animation
        toast.offsetHeight;
        toast.classList.add("show");

        setTimeout(function () {
            toast.classList.remove("show");
            setTimeout(function () {
                toast.remove();
            }, 300);
        }, 3000);
    }

    /* ---- 4) AJAX Add to Cart ---- */
    document.addEventListener("submit", function (e) {
        var form = e.target;
        // Dùng getAttribute vì input ẩn tên "action" sẽ che thuộc tính form.action
        var formAction = form.getAttribute ? (form.getAttribute("action") || "") : "";
        // Kiểm tra xem có phải form thêm vào giỏ không
        if (formAction.indexOf("/cart") !== -1) {
            var actionInput = form.querySelector("input[name='action']");
            if (actionInput && actionInput.value === "add") {
                e.preventDefault();

                var formData = new FormData(form);
                var params = new URLSearchParams(formData);

                fetch(formAction, {
                    method: "POST",
                    body: params,
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded",
                        "X-Requested-With": "XMLHttpRequest"
                    }
                })
                .then(function(response) { return response.json(); })
                .then(function(data) {
                    if (data.status === "success") {
                        showToast(data.message, "success");
                        // Cập nhật số lượng giỏ hàng trên badge
                        var badges = document.querySelectorAll(".cart-count");
                        badges.forEach(function(badge) {
                            badge.textContent = data.cartCount;
                        });
                    } else {
                        showToast(data.message, "error");
                    }
                })
                .catch(function(error) {
                    console.error("Cart error:", error);
                    showToast("Có lỗi xảy ra khi thêm vào giỏ hàng.", "error");
                });
            }
        }
    });

    /* ---- 5) Nút hiện / ẩn mật khẩu (biểu tượng con mắt) ---- */
    var eyeIcon = '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" ' +
        'stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
        '<path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z"></path>' +
        '<circle cx="12" cy="12" r="3"></circle></svg>';
    var eyeOffIcon = '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" ' +
        'stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
        '<path d="M3 3l18 18"></path>' +
        '<path d="M10.6 5.2A11 11 0 0 1 12 5c6.5 0 10 7 10 7a18.4 18.4 0 0 1-3.35 4.24"></path>' +
        '<path d="M6.6 6.6A18.4 18.4 0 0 0 2 12s3.5 7 10 7a10.7 10.7 0 0 0 5.4-1.44"></path>' +
        '<path d="M9.88 9.88a3 3 0 0 0 4.24 4.24"></path></svg>';

    document.querySelectorAll("input[type='password']").forEach(function (input) {
        if (input.dataset.passwordToggleReady === "1") {
            return;
        }
        input.dataset.passwordToggleReady = "1";

        var wrapper = document.createElement("span");
        wrapper.className = "password-field";
        input.parentNode.insertBefore(wrapper, input);
        wrapper.appendChild(input);

        var toggle = document.createElement("button");
        toggle.type = "button";
        toggle.className = "password-toggle";
        toggle.setAttribute("aria-label", "Hiện mật khẩu");
        toggle.setAttribute("aria-pressed", "false");
        toggle.title = "Hiện mật khẩu";
        toggle.innerHTML = eyeIcon;
        wrapper.appendChild(toggle);

        toggle.addEventListener("click", function () {
            var show = input.type === "password";
            input.type = show ? "text" : "password";
            toggle.innerHTML = show ? eyeOffIcon : eyeIcon;
            toggle.classList.toggle("is-visible", show);
            toggle.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
            toggle.setAttribute("aria-pressed", show ? "true" : "false");
            toggle.title = show ? "Ẩn mật khẩu" : "Hiện mật khẩu";
            input.focus();
        });
    });

    /* ---- 6) Chọn phiên bản & số lượng ở trang chi tiết sản phẩm ---- */
    var detailPrice = document.querySelector(".detail-price .price");
    var variantRadios = document.querySelectorAll("input[name='variantId'][data-price]");

    function syncVariant(radio) {
        document.querySelectorAll(".variant-option").forEach(function (option) {
            var input = option.querySelector("input[name='variantId']");
            option.classList.toggle("is-selected", !!(input && input.checked));
        });
        if (detailPrice && radio) {
            var price = parseInt(radio.getAttribute("data-price"), 10);
            if (!isNaN(price)) {
                detailPrice.textContent = price.toLocaleString("vi-VN") + "đ";
            }
        }
    }

    variantRadios.forEach(function (radio) {
        if (radio.checked) {
            syncVariant(radio);
        }
        radio.addEventListener("change", function () {
            if (radio.checked) {
                syncVariant(radio);
            }
        });
    });

    document.querySelectorAll(".qty-stepper").forEach(function (stepper) {
        var input = stepper.querySelector("input[type='number']");
        if (!input) {
            return;
        }
        var normalize = function () {
            var min = parseInt(input.getAttribute("min"), 10);
            var max = parseInt(input.getAttribute("max"), 10);
            var value = parseInt(input.value, 10);
            if (isNaN(min)) min = 1;
            if (isNaN(value) || value < min) value = min;
            if (!isNaN(max) && value > max) value = max;
            input.value = value;
        };
        stepper.querySelectorAll("[data-qty-step]").forEach(function (button) {
            button.addEventListener("click", function () {
                var step = parseInt(button.getAttribute("data-qty-step"), 10) || 0;
                normalize();
                input.value = parseInt(input.value, 10) + step;
                normalize();
                input.dispatchEvent(new Event("change", { bubbles: true }));
            });
        });
        input.addEventListener("change", normalize);
    });
});
