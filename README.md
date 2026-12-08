# MewShop — GraphQL + AJAX (Day 8, mục 5)

Ứng dụng Spring Boot 3.1.5 minh họa GraphQL API cho Category và Product, sau đó gọi API bằng Fetch AJAX từ các trang Thymeleaf. Trang quản trị có CRUD, tìm kiếm và phân trang cho cả hai bảng. Trang chủ tải tất cả sản phẩm, có lọc theo danh mục và sắp xếp giá tăng dần.

## Công nghệ

- Java 17, Spring Boot 3.1.5, Spring GraphQL, Spring Data JPA, Thymeleaf.
- H2 dùng mặc định để có thể chạy thử ngay; SQL Server có cấu hình riêng.
- Giao diện dùng HTML/CSS/JavaScript thuần, gọi GraphQL qua `POST /graphql`.

## Chạy nhanh với H2

Mở terminal tại thư mục dự án rồi chạy:

```powershell
mvn spring-boot:run
```

Mở các trang:

- Trang chủ: <http://localhost:8082/>
- Quản trị Product và Category: <http://localhost:8082/admin>
- GraphQL endpoint: <http://localhost:8082/graphql>
- H2 Console: <http://localhost:8082/h2-console> (JDBC URL `jdbc:h2:file:./data/day8graphql`, user `sa`, password để trống).

Lần chạy đầu tự tạo 4 danh mục và 8 sản phẩm mẫu. Tắt ứng dụng bằng `Ctrl+C` trong terminal.

## Chạy với SQL Server

1. Tạo database `Day8GraphQL` trong SQL Server.
2. Đặt thông tin đăng nhập bằng biến môi trường trong PowerShell (điền mật khẩu SQL Server của máy bạn):

```powershell
$env:DB_USERNAME = "sa"
$env:DB_PASSWORD = "mat-khau-cua-ban"
mvn spring-boot:run "-Dspring-boot.run.profiles=sqlserver"
```

Hoặc chạy file `src/main/resources/database/Day8GraphQL.sql` trong SSMS trước. Cấu hình kết nối nằm trong `application-sqlserver.properties`; cổng SQL Server mặc định là `1433`.

## Các truy vấn GraphQL chính

- `categories(keyword, page, size)` và `products(keyword, categoryId, page, size, sortBy, direction)` trả kết quả có thông tin phân trang.
- `allCategories` phục vụ bộ lọc; `homeProducts(categoryId)` trả các sản phẩm theo giá tăng dần.
- Mutations: `createCategory`, `updateCategory`, `deleteCategory`, `createProduct`, `updateProduct`, `deleteProduct`.
- `Category` không xóa được khi vẫn còn sản phẩm liên kết. Hãy chuyển hoặc xóa các sản phẩm đó trước.

Mẫu gọi endpoint bằng HTTP JSON:

```json
{
  "query": "query { products(keyword: \"pate\", page: 0, size: 5) { content { id name price categoryName } totalElements totalPages } }"
}
```

## Cấu trúc thư mục

```text
src/main/java/vn/edu/hcmute/day8graphql/
  config/       dữ liệu mẫu
  domain/       entity Category, Product
  dto/          kiểu dữ liệu GraphQL và phân trang
  repository/   Spring Data JPA
  service/      nghiệp vụ và kiểm tra dữ liệu
  web/          trang Thymeleaf, GraphQL queries/mutations, xử lý lỗi
src/main/resources/
  graphql/      schema.graphqls
  templates/    trang chủ, quản trị và fragments
  static/       CSS, JavaScript AJAX, ảnh mặc định
```
