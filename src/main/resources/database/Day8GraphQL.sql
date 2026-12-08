/* SQL Server schema for the Day 8 GraphQL project.
   Hibernate also creates/updates this schema on startup (ddl-auto=update). */
IF OBJECT_ID(N'dbo.products', N'U') IS NOT NULL DROP TABLE dbo.products;
IF OBJECT_ID(N'dbo.categories', N'U') IS NOT NULL DROP TABLE dbo.categories;
GO

CREATE TABLE dbo.categories (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NULL,
    icon NVARCHAR(80) NULL,
    CONSTRAINT uk_graphql_category_name UNIQUE (name)
);
GO

CREATE TABLE dbo.products (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    name NVARCHAR(160) NOT NULL,
    description NVARCHAR(1000) NULL,
    price DECIMAL(12,2) NOT NULL,
    stock INT NOT NULL,
    image_url NVARCHAR(500) NULL,
    category_id BIGINT NOT NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT df_graphql_product_created_at DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_graphql_product_category FOREIGN KEY (category_id) REFERENCES dbo.categories(id)
);
GO
