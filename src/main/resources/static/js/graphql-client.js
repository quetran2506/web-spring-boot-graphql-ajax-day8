(() => {
    const escapeHtml = value => String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[char]));

    async function graphqlRequest(query, variables = {}) {
        const response = await fetch("/graphql", {
            method: "POST",
            headers: { "Content-Type": "application/json", "Accept": "application/json" },
            body: JSON.stringify({ query, variables })
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) throw new Error(payload.errors?.[0]?.message || "Không thể kết nối GraphQL API.");
        if (payload.errors?.length) throw new Error(payload.errors.map(error => error.message).join("; "));
        return payload.data;
    }

    function imageSource(value) {
        const url = String(value ?? "").trim();
        return /^(https?:\/\/|\/)/i.test(url) ? url : "/images/no-image.svg";
    }

    window.ShopGraphQL = { request: graphqlRequest, escapeHtml, imageSource };
})();
