(() => {
    const { request, escapeHtml, imageSource } = window.ShopGraphQL;
    const state = {
        productPage: 0, productSize: 5, productKeyword: "", productCategoryId: "", products: [],
        categoryPage: 0, categorySize: 5, categoryKeyword: "", categories: [], allCategories: []
    };
    const $ = selector => document.querySelector(selector);
    const message = $("#adminMessage");
    const showMessage = (text, error = false) => {
        message.textContent = text;
        message.className = error ? "notice error" : "notice";
        message.hidden = false;
        message.scrollIntoView({ behavior: "smooth", block: "nearest" });
    };
    const hideMessage = () => { message.hidden = true; };
    const run = async action => {
        hideMessage();
        try { await action(); }
        catch (error) { showMessage(error.message || "Có lỗi xảy ra.", true); }
    };

    async function loadAllCategories() {
        const data = await request("query { allCategories { id name icon description productCount } }");
        state.allCategories = data.allCategories;
        $("#productCategoryFilter").innerHTML = '<option value="">Tất cả danh mục</option>' + state.allCategories.map(category =>
            '<option value="' + escapeHtml(category.id) + '">' + escapeHtml(category.name) + '</option>'
        ).join("");
        $("#productCategory").innerHTML = state.allCategories.map(category =>
            '<option value="' + escapeHtml(category.id) + '">' + escapeHtml(category.name) + '</option>'
        ).join("");
    }

    function pagination(container, page, totalPages, load) {
        const pages = Math.max(1, totalPages || 0);
        const current = Math.min(page, pages - 1);
        const buttons = [];
        const add = (label, target, disabled = false, active = false) => {
            buttons.push('<button type="button" class="' + (active ? 'active' : '') + '" data-page="' + target + '" ' + (disabled ? 'disabled' : '') + '>' + label + '</button>');
        };
        add("‹", current - 1, current <= 0);
        const start = Math.max(0, Math.min(current - 2, pages - 5));
        for (let i = start; i < Math.min(pages, start + 5); i++) add(String(i + 1), i, false, i === current);
        add("›", current + 1, current >= pages - 1);
        container.innerHTML = buttons.join("");
        container.querySelectorAll("button[data-page]").forEach(button => button.addEventListener("click", () => {
            if (!button.disabled) load(Number(button.dataset.page));
        }));
    }

    async function loadCategories(page = state.categoryPage) {
        state.categoryPage = page;
        const data = await request(
            "query Categories($keyword: String, $page: Int!, $size: Int!) { categories(keyword: $keyword, page: $page, size: $size) { content { id name description icon productCount } page totalElements totalPages } }",
            { keyword: state.categoryKeyword || null, page, size: state.categorySize }
        );
        const result = data.categories;
        if (result.totalPages > 0 && page >= result.totalPages) return loadCategories(result.totalPages - 1);
        state.categoryPage = result.page;
        state.categories = result.content;
        $("#categoryRows").innerHTML = result.content.map(category =>
            '<tr><td>' + escapeHtml(category.id) + '</td><td class="category-icon-cell">' + escapeHtml(category.icon || "🐾") + '</td>' +
            '<td class="name-cell">' + escapeHtml(category.name) + '</td><td>' + escapeHtml(category.description || "—") + '</td>' +
            '<td>' + escapeHtml(category.productCount) + '</td><td><div class="row-actions">' +
            '<button class="button button-secondary button-small" data-edit-category="' + escapeHtml(category.id) + '">Sửa</button>' +
            '<button class="button button-danger button-small" data-delete-category="' + escapeHtml(category.id) + '">Xóa</button>' +
            '</div></td></tr>'
        ).join("") || '<tr><td colspan="6" class="empty-cell">Không tìm thấy danh mục.</td></tr>';
        $("#categoryCount").textContent = result.totalElements + " danh mục";
        $("#categoryPage").textContent = "Trang " + (result.page + 1) + " / " + Math.max(1, result.totalPages);
        pagination($("#categoryPagination"), result.page, result.totalPages, loadCategories);
    }

    async function loadProducts(page = state.productPage) {
        state.productPage = page;
        const data = await request(
            "query Products($keyword: String, $categoryId: ID, $page: Int!, $size: Int!, $sortBy: String!, $direction: SortDirection!) { products(keyword: $keyword, categoryId: $categoryId, page: $page, size: $size, sortBy: $sortBy, direction: $direction) { content { id name description price stock categoryId categoryName imageUrl } page totalElements totalPages } }",
            { keyword: state.productKeyword || null, categoryId: state.productCategoryId || null, page, size: state.productSize, sortBy: "name", direction: "ASC" }
        );
        const result = data.products;
        if (result.totalPages > 0 && page >= result.totalPages) return loadProducts(result.totalPages - 1);
        state.productPage = result.page;
        state.products = result.content;
        $("#productRows").innerHTML = result.content.map(product =>
            '<tr><td>' + escapeHtml(product.id) + '</td><td><img class="table-thumb" src="' + escapeHtml(imageSource(product.imageUrl)) + '" alt=""></td>' +
            '<td class="name-cell">' + escapeHtml(product.name) + '</td><td>' + escapeHtml(product.categoryName) + '</td>' +
            '<td class="price-cell">' + new Intl.NumberFormat("vi-VN").format(product.price) + ' ₫</td><td>' + escapeHtml(product.stock) + '</td>' +
            '<td><div class="row-actions"><button class="button button-secondary button-small" data-edit-product="' + escapeHtml(product.id) + '">Sửa</button>' +
            '<button class="button button-danger button-small" data-delete-product="' + escapeHtml(product.id) + '">Xóa</button></div></td></tr>'
        ).join("") || '<tr><td colspan="7" class="empty-cell">Không tìm thấy sản phẩm.</td></tr>';
        $("#productCount").textContent = result.totalElements + " sản phẩm";
        $("#productPage").textContent = "Trang " + (result.page + 1) + " / " + Math.max(1, result.totalPages);
        pagination($("#productPagination"), result.page, result.totalPages, loadProducts);
    }

    function openProduct(product = null) {
        if (!state.allCategories.length) { showMessage("Hãy tạo ít nhất một danh mục trước khi thêm sản phẩm.", true); return; }
        $("#productDialogTitle").textContent = product ? "Sửa sản phẩm" : "Thêm sản phẩm";
        $("#productId").value = product?.id || "";
        $("#productName").value = product?.name || "";
        $("#productPrice").value = product?.price ?? "";
        $("#productStock").value = product?.stock ?? 0;
        $("#productCategory").value = product?.categoryId || state.allCategories[0]?.id || "";
        $("#productDescription").value = product?.description || "";
        $("#productImageUrl").value = product?.imageUrl || "/images/no-image.svg";
        $("#productDialog").showModal();
    }

    function openCategory(category = null) {
        $("#categoryDialogTitle").textContent = category ? "Sửa danh mục" : "Thêm danh mục";
        $("#categoryId").value = category?.id || "";
        $("#categoryName").value = category?.name || "";
        $("#categoryIcon").value = category?.icon || "🐾";
        $("#categoryDescription").value = category?.description || "";
        $("#categoryDialog").showModal();
    }

    $("#productForm").addEventListener("submit", event => run(async () => {
        event.preventDefault();
        const id = $("#productId").value;
        const input = {
            name: $("#productName").value.trim(), description: $("#productDescription").value.trim(),
            price: Number($("#productPrice").value), stock: Number($("#productStock").value),
            categoryId: String($("#productCategory").value), imageUrl: $("#productImageUrl").value.trim() || "/images/no-image.svg"
        };
        const query = id
            ? "mutation UpdateProduct($id: ID!, $input: ProductInput!) { updateProduct(id: $id, input: $input) { id } }"
            : "mutation CreateProduct($input: ProductInput!) { createProduct(input: $input) { id } }";
        const variables = id ? { id: String(id), input } : { input };
        await request(query, variables);
        $("#productDialog").close();
        await Promise.all([loadAllCategories(), loadProducts(0)]);
        showMessage(id ? "Đã cập nhật sản phẩm." : "Đã thêm sản phẩm.");
    }));

    $("#categoryForm").addEventListener("submit", event => run(async () => {
        event.preventDefault();
        const id = $("#categoryId").value;
        const input = { name: $("#categoryName").value.trim(), icon: $("#categoryIcon").value.trim(), description: $("#categoryDescription").value.trim() };
        const query = id
            ? "mutation UpdateCategory($id: ID!, $input: CategoryInput!) { updateCategory(id: $id, input: $input) { id } }"
            : "mutation CreateCategory($input: CategoryInput!) { createCategory(input: $input) { id } }";
        const variables = id ? { id: String(id), input } : { input };
        await request(query, variables);
        $("#categoryDialog").close();
        await Promise.all([loadAllCategories(), loadCategories(0)]);
        showMessage(id ? "Đã cập nhật danh mục." : "Đã thêm danh mục.");
    }));

    $("#productRows").addEventListener("click", event => run(async () => {
        const editId = event.target.closest("[data-edit-product]")?.dataset.editProduct;
        const deleteId = event.target.closest("[data-delete-product]")?.dataset.deleteProduct;
        if (editId) openProduct(state.products.find(row => String(row.id) === editId));
        if (deleteId && confirm("Bạn có chắc muốn xóa sản phẩm này?")) {
            await request("mutation DeleteProduct($id: ID!) { deleteProduct(id: $id) }", { id: String(deleteId) });
            await loadProducts();
            showMessage("Đã xóa sản phẩm.");
        }
    }));

    $("#categoryRows").addEventListener("click", event => run(async () => {
        const editId = event.target.closest("[data-edit-category]")?.dataset.editCategory;
        const deleteId = event.target.closest("[data-delete-category]")?.dataset.deleteCategory;
        if (editId) openCategory(state.categories.find(row => String(row.id) === editId));
        if (deleteId && confirm("Bạn có chắc muốn xóa danh mục này? Danh mục còn sản phẩm sẽ không thể xóa.")) {
            await request("mutation DeleteCategory($id: ID!) { deleteCategory(id: $id) }", { id: String(deleteId) });
            await Promise.all([loadAllCategories(), loadCategories()]);
            showMessage("Đã xóa danh mục.");
        }
    }));

    $("#createProduct").addEventListener("click", () => openProduct());
    $("#createCategory").addEventListener("click", () => openCategory());
    $("#searchProducts").addEventListener("click", () => run(async () => {
        state.productKeyword = $("#productKeyword").value.trim();
        state.productCategoryId = $("#productCategoryFilter").value;
        state.productSize = Number($("#productSize").value);
        await loadProducts(0);
    }));
    $("#clearProductSearch").addEventListener("click", () => run(async () => {
        $("#productKeyword").value = ""; $("#productCategoryFilter").value = ""; $("#productSize").value = "5";
        state.productKeyword = ""; state.productCategoryId = ""; state.productSize = 5;
        await loadProducts(0);
    }));
    $("#searchCategories").addEventListener("click", () => run(async () => {
        state.categoryKeyword = $("#categoryKeyword").value.trim();
        state.categorySize = Number($("#categorySize").value);
        await loadCategories(0);
    }));
    $("#clearCategorySearch").addEventListener("click", () => run(async () => {
        $("#categoryKeyword").value = ""; $("#categorySize").value = "5";
        state.categoryKeyword = ""; state.categorySize = 5;
        await loadCategories(0);
    }));
    $("#productCategoryFilter").addEventListener("change", () => $("#searchProducts").click());
    $("#productSize").addEventListener("change", () => $("#searchProducts").click());
    $("#categorySize").addEventListener("change", () => $("#searchCategories").click());
    ["#productKeyword", "#categoryKeyword"].forEach(selector => $(selector).addEventListener("keydown", event => {
        if (event.key === "Enter") { event.preventDefault(); $(selector === "#productKeyword" ? "#searchProducts" : "#searchCategories").click(); }
    }));
    document.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", () => button.closest("dialog").close()));
    document.querySelectorAll("[data-tab]").forEach(button => button.addEventListener("click", () => {
        document.querySelectorAll("[data-tab]").forEach(tab => {
            const selected = tab === button;
            tab.classList.toggle("active", selected);
            tab.setAttribute("aria-selected", String(selected));
        });
        document.querySelectorAll("[data-panel]").forEach(panel => { panel.hidden = panel.dataset.panel !== button.dataset.tab; });
    }));

    run(async () => {
        await loadAllCategories();
        await Promise.all([loadCategories(0), loadProducts(0)]);
    });
})();
