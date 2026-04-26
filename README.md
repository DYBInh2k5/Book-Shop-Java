# Book Shop Java

Ung dung shop ban sach bang `Spring Boot`, co giao dien `Thymeleaf`, tai khoan khach hang, dang nhap admin, quan ly sach, gio hang va checkout.

## Chuc nang

- Trang cua hang co tim kiem, loc theo danh muc, phan trang va trang chi tiet sach
- Gio hang luu trong session, cap nhat so luong, xoa san pham
- Checkout tao don hang, tru ton kho, gan tai khoan khach hang va sinh link tra cuu don hang an toan theo token
- Khach co the tra cuu don bang `ma don + so dien thoai`
- Khach co the dang ky, dang nhap, xem lich su don hang va cap nhat ho so
- Admin login bang `Spring Security`
- Admin co dashboard tong quan, CRUD sach, upload anh bia va cap nhat trang thai don hang
- Seed du lieu mau cho sach va tai khoan admin
- Ho tro `H2` de chay nhanh va `MySQL` de luu du lieu that
- Co anh bia sach, validation du lieu cho form admin/checkout va API JSON co ban cho sach/don hang

## Tai khoan mac dinh

- Username: `admin`
- Password: `admin123`

## Cong nghe

- `Spring Boot 3`
- `Spring Web`
- `Spring Data JPA`
- `Spring Security`
- `Thymeleaf`
- `H2 Database`
- `MySQL`

## Cach chay

Yeu cau:

- `JDK 17+`
- `Maven 3.9+`

Chay voi H2 mac dinh:

```bash
./mvnw spring-boot:run
```

Sau khi chay:

- Trang chu: `http://localhost:8080`
- Dang nhap admin: `http://localhost:8080/login`
- Dang ky khach hang: `http://localhost:8080/register`
- Tai khoan khach hang: `http://localhost:8080/account`
- H2 Console: `http://localhost:8080/h2-console`

Thong tin H2:

- JDBC URL: `jdbc:h2:mem:bookshop`
- User: `sa`
- Password: de trong

## Chay voi MySQL

Tao MySQL local va sua thong tin trong `src/main/resources/application-mysql.properties`.

Sau do chay:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## Cau truc chinh

- `controller`: xu ly route cho store, cart, checkout, auth, account, admin
- `service`: nghiep vu sach, gio hang, don hang, tai khoan, upload, user details
- `model`: entity JPA
- `repository`: truy cap du lieu
- `templates`: giao dien Thymeleaf
- `static/css`: giao dien CSS
- `api`: endpoint JSON cho danh sach sach, chi tiet sach, tra cuu don va lich su don cua tai khoan

## Review ky thuat

- Da khoa lai route xem don hang cong khai bang access token, tranh doan `id` de xem don cua nguoi khac
- Da sua logic checkout de tru ton kho tren entity `Book` duoc nap trong transaction, tranh mat cap nhat
- Da bo phu thuoc `Open Session in View`
- Da bo sung test cho storefront, service tim kiem sach, dat hang, dashboard/lookup va route account/register

## Luu y

- Du an da co `mvnw` va `mvnw.cmd`, nen khong can cai Maven rieng neu da co `JDK 17+`
- H2 duoc dung mac dinh cho local dev; neu chuyen sang MySQL, nen tao schema rieng va doi thong tin ket noi trong profile `mysql`
- Anh upload local duoc luu trong thu muc `uploads/` o root project va duoc public qua `/uploads/**`
