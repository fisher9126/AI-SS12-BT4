# BÀI TẬP 04 — File 02: Bảng danh sách Test Case

**Chức năng kiểm thử:** API Đăng ký tài khoản ngân hàng trực tuyến (eKYC)
**Endpoint:** `POST /api/v1/customers/register`
**Các trường:** `fullName`, `email`, `phone`, `citizenId`

## Quy tắc validation (dựa trên SRS Bài 2/3)

| Trường | Ràng buộc |
|---|---|
| fullName | Bắt buộc, 2–100 ký tự, chỉ chữ cái + khoảng trắng |
| email | Bắt buộc, đúng định dạng email, không trùng, tối đa 100 ký tự |
| phone | Bắt buộc, đúng 10 số, đầu số VN hợp lệ (03/05/07/08/09) |
| citizenId | Bắt buộc, đúng 12 chữ số, không trùng |

## Positive Test Cases

| ID | Mô tả | Trường | Dữ liệu đầu vào | Kết quả mong đợi | Loại |
|---|---|---|---|---|---|
| TC_P01 | Đăng ký hợp lệ đầy đủ | Tất cả | fullName="Nguyen Van An", email="an.nguyen@gmail.com", phone="0912345678", citizenId="012345678901" | 201 Created, trả về customerId | Positive |
| TC_P02 | Tên có dấu tiếng Việt | fullName | fullName="Trần Thị Bích", các trường khác hợp lệ | 201 Created | Positive |
| TC_P03 | Đầu số 03 hợp lệ | phone | phone="0387654321" | 201 Created | Positive |
| TC_P04 | Đầu số 05 hợp lệ | phone | phone="0567891234" | 201 Created | Positive |
| TC_P05 | Email có dấu chấm và số | email | email="le.van.c2000@yahoo.com" | 201 Created | Positive |

## Negative Test Cases

| ID | Mô tả | Trường | Dữ liệu đầu vào | Kết quả mong đợi | Loại |
|---|---|---|---|---|---|
| TC_N01 | fullName để trống | fullName | fullName="" | 400, "fullName không được để trống" | Negative |
| TC_N02 | fullName chứa số | fullName | fullName="Nguyen Van 123" | 400, "fullName không hợp lệ" | Negative |
| TC_N03 | email sai định dạng | email | email="abc@@gmail" | 400, "email không hợp lệ" | Negative |
| TC_N04 | email để trống | email | email="" | 400, "email không được để trống" | Negative |
| TC_N05 | email đã tồn tại | email | email="existing@gmail.com" | 409 Conflict, "email đã được sử dụng" | Negative |
| TC_N06 | phone chứa chữ | phone | phone="09abc45678" | 400, "phone không hợp lệ" | Negative |
| TC_N07 | phone sai đầu số | phone | phone="0212345678" | 400, "đầu số điện thoại không hợp lệ" | Negative |
| TC_N08 | phone để trống | phone | phone="" | 400, "phone không được để trống" | Negative |
| TC_N09 | citizenId chứa chữ | citizenId | citizenId="01234567ABCD" | 400, "citizenId không hợp lệ" | Negative |
| TC_N10 | citizenId đã tồn tại | citizenId | citizenId="099999999999" (đã tồn tại) | 409 Conflict, "citizenId đã được sử dụng" | Negative |
| TC_N11 | Toàn bộ để trống | Tất cả | {} | 400, danh sách lỗi cho từng trường | Negative |

## Boundary Test Cases

| ID | Mô tả | Trường | Dữ liệu đầu vào | Kết quả mong đợi | Loại |
|---|---|---|---|---|---|
| TC_B01 | fullName 1 ký tự (dưới min) | fullName | fullName="A" | 400, "fullName tối thiểu 2 ký tự" | Boundary |
| TC_B02 | fullName đúng 2 ký tự (min) | fullName | fullName="Ly" | 201 Created | Boundary |
| TC_B03 | fullName 101 ký tự (trên max) | fullName | fullName = chuỗi 101 ký tự | 400, "fullName tối đa 100 ký tự" | Boundary |
| TC_B04 | fullName đúng 100 ký tự (max) | fullName | fullName = chuỗi 100 ký tự | 201 Created | Boundary |
| TC_B05 | phone 9 số (thiếu) | phone | phone="091234567" | 400, "phone phải đủ 10 số" | Boundary |
| TC_B06 | phone 11 số (thừa) | phone | phone="09123456789" | 400, "phone phải đủ 10 số" | Boundary |
| TC_B07 | citizenId 11 số (thiếu) | citizenId | citizenId="01234567890" | 400, "citizenId phải đủ 12 số" | Boundary |
| TC_B08 | citizenId 13 số (thừa) | citizenId | citizenId="0123456789012" | 400, "citizenId phải đủ 12 số" | Boundary |
| TC_B09 | citizenId đúng 12 số (biên) | citizenId | citizenId="012345678901" | 201 Created | Boundary |

**Tổng:** 5 Positive + 11 Negative + 9 Boundary = **25 Test Case**.
