# CLAUDE.md

Hướng dẫn cho Claude Code khi làm việc trong dự án này.

## Dự án

SpendWise: app Android quản lý chi tiêu, bài tập lớn môn Lập trình ứng dụng di động.
Trao đổi bằng tiếng Việt.

- Java (không dùng Kotlin), giao diện XML, SQLite thuần qua `SQLiteOpenHelper` (không Room, không ORM)
- Package gốc: `com.example.spendwise`
- minSdk 24, targetSdk 37, Gradle Kotlin DSL

Build: `./gradlew assembleDebug` (PowerShell: `.\gradlew.bat assembleDebug`).

## Yêu cầu quan trọng: làm theo flow của thầy

Giảng viên chấm theo đúng cách làm đã dạy. Ưu tiên flow này hơn các "best practice" Android hiện đại.
Muốn làm khác thì hỏi người dùng trước.

Tài liệu gốc (ngoài repo, ở `D:\Download`):
- `Huong dan phat trien app QLTC Phan I - Tao CSDL.pdf`
- `Huong dan phat trien app QLTC Phan II - List.pdf`
- `Huong dan phat trien app QLTC Phan III - Them.pdf`
- `Huong dan phat trien app QLTC Phan IV - Cap nhat.pdf`
- `Huong dan phat trien app QLTC Phan V - Xoa.pdf`
- `spendwise_database_structure.md`

### Tầng dữ liệu
- `model/Database` kế thừa `SQLiteOpenHelper`, constructor 4 tham số `(context, name, factory, version)`.
  `onCreate` / `onUpgrade` để trống.
- Mọi truy cập CSDL đi qua `executeSQL(String sql)` (thêm/sửa/xóa/tạo bảng) và
  `retrieveData(String sql)` (select, trả về `Cursor`). SQL viết dạng chuỗi,
  không dùng `ContentValues`, `db.insert()`, `db.query()`.
- Câu SQL viết ngay trong Activity như tài liệu của thầy (không có các class `...Model`). Mỗi Activity có
  `createDatabase()` và `hienThiDanhSach()`. Bảng tạo bằng `CREATE TABLE IF NOT EXISTS` trong `Database.createTables()`.
  `onUpgrade` trống nên khi đổi cấu trúc bảng phải gỡ app (hoặc xóa dữ liệu app) rồi cài lại.
- Chuỗi người dùng nhập phải bọc bằng `DatabaseUtils.sqlEscapeString` trước khi ghép vào SQL.
- Duyệt kết quả bằng `while (rs.moveToNext())`, tạo đối tượng entity, thêm vào `ArrayList`, rồi `close()`.

### Entity
Class thường: field `private`, constructor đủ tham số, getter/setter cho từng field.

### Danh sách
- Dùng `ListView` + adapter kế thừa `BaseAdapter` (không dùng RecyclerView). Ô chọn danh mục dùng `GridView`.
- Mỗi dòng có layout riêng (`res/layouts/<chuc nang>/layout/layout_<ten>_chitiet.xml`, gốc `LinearLayout`).
- Phần đầu / cuối trang cuộn cùng danh sách bằng `addHeaderView` / `addFooterView`.
  Riêng màn chính: toàn bộ nằm trong `activity_main` (`ScrollView` + `FullListView`), không tách header.
- Layout chia theo chức năng `res/layouts/{auth,home,category,budget,report}/layout`, khai báo trong `app/build.gradle.kts`.
  Thư mục chức năng mới phải thêm tên vào danh sách `sourceSets`. `MainActivity` là màn hình khởi động.
- Adapter viết giống `ThuChiAdapter` (`inflate(layout, null)`, `private class ViewHolder`), constructor `(Context context, int layout, List<T> list)`, dùng `ViewHolder` + `setTag/getTag`.
- Chuyển màn hình bằng `Intent` + `startActivity`; sự kiện dùng `setOnClickListener`.

### Thêm / sửa / xóa
Giao diện theo `D:\Download\Thiết kế app SpendWise.pdf`. Người dùng đã đồng ý khác flow thầy ở các điểm sau:
- Thêm giao dịch bằng nút **+** tròn (không dùng OptionMenu); bấm vào dòng để sửa, nút Xóa nằm trong form sửa.
- Form thêm/sửa giao dịch là `Dialog` toàn màn hình (`Theme.SpendWise.FullDialog`).
- Thêm danh mục bằng ô nhập ở cuối màn Danh mục; dòng danh mục vẫn có icon sửa/xóa.

Còn lại giữ như thầy dạy: `dialog_them_<ten>` / `dialog_sua_<ten>`, adapter nhận Activity cụ thể để gọi
`displayDialog...`, xóa hỏi bằng `AlertDialog` "Có" / "Không", kiểm tra dữ liệu rồi báo bằng `Toast`,
xong thì `dismiss()` và gọi `hienThiDanhSach()`.

Giao diện để đơn giản: theme `Theme.AppCompat.Light.NoActionBar`, nền trắng, `Button` / `EditText` / `RadioButton` mặc định, không làm thẻ bo góc hay style riêng.

App chỉ có giao diện sáng. Đăng nhập bằng email; id lưu trong `SessionManager`.
Tài khoản demo tạo sẵn khi mở app lần đầu (`model/DemoData`): `vinh@gmail.com` / `12345678`,
dữ liệu tháng 7 - 12/2026.

## Cơ sở dữ liệu (`spendwise.sqlite`, version 1)

| Bảng | Cột |
|---|---|
| users | id, email (unique), full_name, password_hash |
| categories | id, user_id, name, type |
| transactions | id, user_id, category_id, amount, type, note, date |
| budget_month | id, user_id, amount_limit, month (1-12), year (mỗi tháng 1 dòng) |
| budgets | id, user_id, category_id, amount_limit, month, year (hạn mức từng danh mục) |

- `type`: 0 = chi tiêu, 1 = thu nhập (hằng số `Category.TYPE_EXPENSE` / `TYPE_INCOME`)
- `amount`, `amount_limit`: số nguyên, Java dùng `long`
- `date`: Unix timestamp mili giây, Java dùng `long`
- Dữ liệu thuộc từng người dùng: mọi truy vấn phải lọc theo `user_id`
- Không xóa được danh mục đang có giao dịch (`CategoryActivity.displayDialogXoa` kiểm tra trước)
- Tổng hạn mức các danh mục không vượt ngân sách cả tháng

## Cấu trúc thư mục (dưới `app/src/main/java/com/example/spendwise`)

```
entity/   Category, Transaction, BudgetMonth, Budget_categories, CategorySpending
model/    Database, DemoData
view/
  auth/      LoginActivity, RegisterActivity
  home/      MainActivity
  report/    ReportActivity
  category/  CategoryActivity
  budget/    BudgetActivity
  adapter/   TransactionAdapter, CategoryAdapter, CategoryGridAdapter, BudgetAdapter, ReportAdapter
  widget/    FullGridView, FullListView
util/     SessionManager, DateUtils, MoneyFormat, PasswordUtils, Period, ViewUtils, CategoryIcon
```

## Quy ước

- Comment tiếng Việt không dấu, ngắn gọn, giống tài liệu của thầy.
- Activity mới phải khai báo trong `AndroidManifest.xml` với đúng đường dẫn package
  (ví dụ `.view.auth.LoginActivity`).
- Làm trên nhánh tính năng (`feature/...`, `layout/...`), gộp vào `main` qua pull request.
  Chỉ commit/push khi người dùng yêu cầu.
