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
- Bảng tạo bằng `CREATE TABLE IF NOT EXISTS` trong `Database.createTables()`.
  `onUpgrade` trống nên khi đổi cấu trúc bảng phải gỡ app (hoặc xóa dữ liệu app) rồi cài lại.
- Chuỗi người dùng nhập phải bọc bằng `DatabaseUtils.sqlEscapeString` trước khi ghép vào SQL.
- Duyệt kết quả bằng `while (rs.moveToNext())`, tạo đối tượng entity, thêm vào `ArrayList`, rồi `close()`.

### Entity
Class thường: field `private`, constructor đủ tham số, getter/setter cho từng field.

### Danh sách
- Dùng `ListView` + adapter kế thừa `BaseAdapter` (không dùng RecyclerView).
- Mỗi dòng có layout riêng (`res/layout/layout_<ten>_chitiet.xml`, gốc `LinearLayout`),
  có `ImageView` sửa/xóa (`res/drawable`).
- Adapter có constructor `(Context context, int layout, List<T> list)`, dùng `ViewHolder` + `setTag/getTag`.
- Activity: `findViewById` ListView, tạo `ArrayList`, tạo adapter, `setAdapter`, nạp dữ liệu,
  `notifyDataSetChanged()`.
- Chuyển màn hình bằng `Intent` + `startActivity`; sự kiện dùng `setOnClickListener`.

### Thêm / sửa / xóa
- Thêm: item trên OptionMenu (`res/menu/`, `onCreateOptionsMenu`, `onOptionsItemSelected`)
  mở `Dialog` với layout `dialog_them_<ten>` (gốc `RelativeLayout`).
- Sửa: `ImageView` sửa trên dòng gọi method `public displayDialogCapNhat(...)` của Activity,
  layout `dialog_sua_<ten>` (gốc `LinearLayout`), điền sẵn dữ liệu bản ghi.
- Xóa: `ImageView` xóa gọi `public displayDialogXoa(id, ten)`, hỏi bằng `AlertDialog` nút "Có" / "Không".
- Adapter nhận kiểu Activity cụ thể (không phải `Context`) để gọi được các method trên.
- Kiểm tra dữ liệu trước khi lưu, báo bằng `Toast`; xong thì `dismiss()` và gọi `hienThiDanhSach()`.
- Màn hình có OptionMenu dùng theme `Theme.SpendWise.ActionBar` (theme chung là `NoActionBar`).

`D:\Download\SpendWise_layouts` là bộ layout vẽ sẵn (RecyclerView, FAB, Toolbar) lệch với flow trên,
nên chỉ tham khảo màu và nhãn. Giao dịch được thêm/sửa bằng dialog, chưa dùng `TransactionFormActivity`.

`SessionManager.getUserId` đang trả về cố định 1 cho đến khi làm đăng nhập.

## Cơ sở dữ liệu (`spendwise.sqlite`, version 1)

| Bảng | Cột |
|---|---|
| users | id, username (unique), password (đã băm), full_name |
| categories | id, user_id, name, type |
| transactions | id, user_id, category_id, amount, type, note, date |
| budgets | id, user_id, category_id (có thể NULL), amount_limit, month (1-12), year, warning_percent (mặc định 80) |

- `type`: 0 = chi tiêu, 1 = thu nhập (hằng số `Category.TYPE_EXPENSE` / `TYPE_INCOME`)
- `amount`, `amount_limit`: số nguyên, Java dùng `long`
- `date`: Unix timestamp mili giây, Java dùng `long`
- Dữ liệu thuộc từng người dùng: mọi truy vấn phải lọc theo `user_id`
- Không xóa được danh mục đang có giao dịch (`CategoryModel.delete` trả về `false`)

## Cấu trúc thư mục (dưới `app/src/main/java/com/example/spendwise`)

```
entity/   User, Category, Transaction, Budget
model/    Database, UserModel, CategoryModel, TransactionModel, BudgetModel
view/
  auth/         LoginActivity, RegisterActivity
  home/         MainActivity
  transaction/  TransactionFormActivity
  report/       ReportActivity
  category/     CategoryActivity
  budget/       BudgetActivity
  adapter/      TransactionAdapter, CategoryAdapter, BudgetAdapter
util/     SessionManager, DateUtils, MoneyFormat, PasswordUtils
```

Đây là cấu trúc đích, chưa phải file nào cũng đã có.

## Quy ước

- Comment tiếng Việt không dấu, ngắn gọn, giống tài liệu của thầy.
- Activity mới phải khai báo trong `AndroidManifest.xml` với đúng đường dẫn package
  (ví dụ `.view.auth.LoginActivity`).
- Làm trên nhánh tính năng (`feature/...`, `layout/...`), gộp vào `main` qua pull request.
  Chỉ commit/push khi người dùng yêu cầu.
