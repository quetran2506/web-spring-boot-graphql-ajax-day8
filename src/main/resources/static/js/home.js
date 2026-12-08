(() => {
    const { request, escapeHtml, imageSource } = window.ShopGraphQL;
    const categorySelect = document.querySelector("#homeCategory");
    const productGrid = document.querySelector("#homeProducts");
    const message = document.querySelector("#homeMessage");

    async function loadCategories() {
        const data = await request("query { allCategories { id name } }");
        data.allCategories.forEach(category => {
            const option = document.createElement("option");
            option.value = category.id;
            option.textContent = category.name;
            categorySelect.append(option);
        });
    }

    async function loadProducts() {
        message.hidden = true;
        productGrid.innerHTML = '<p class="empty-state">Đang tải sản phẩm…</p>';
        try {
            const data = await request(
                "query HomeProducts($categoryId: ID) { homeProducts(categoryId: $categoryId) { id name description price stock categoryName imageUrl } }",
                { categoryId: categorySelect.value || null }
            );
            const rows = data.homeProducts;
            if (!rows.length) {
                productGrid.innerHTML = '<p class="empty-state">Chưa có sản phẩm trong danh mục này.</p>';
                return;
            }
            productGrid.innerHTML = rows.map(product =>
                '<article class="product-card">' +
                '<img src="' + escapeHtml(imageSource(product.imageUrl)) + '" alt="' + escapeHtml(product.name) + '">' +
                '<div class="product-card-body"><span class="category-name">' + escapeHtml(product.categoryName) + '</span>' +
                '<h3>' + escapeHtml(product.name) + '</h3>' +
                '<p class="price">' + new Intl.NumberFormat("vi-VN").format(product.price) + ' ₫</p>' +
                '<span class="stock">Còn ' + escapeHtml(product.stock) + ' sản phẩm</span>' +
                '<p class="product-description">' + escapeHtml(product.description || "Sản phẩm dành cho thú cưng.") + '</p></div></article>'
            ).join("");
        } catch (error) {
            productGrid.innerHTML = "";
            message.textContent = error.message;
            message.className = "notice error";
            message.hidden = false;
        }
    }

    categorySelect.addEventListener("change", loadProducts);
    loadCategories().then(loadProducts).catch(error => {
        message.textContent = error.message;
        message.className = "notice error";
        message.hidden = false;
    });
})();
