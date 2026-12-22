# HUD CYD
## Build
1. Tạo repo trên GitHub, đẩy toàn bộ thư mục này lên (nhớ cả thư mục ẩn `.github`).
2. Tab Actions -> build -> chờ xong, tải artifact `apk` và `firmware-bin`.
## Nạp ESP32-CYD
Mở espressif.github.io/esptool-js, Connect, Flash Address `0x0`, chọn `cyd-0x0.bin` (bản 1 cổng USB, ILI9341) hoặc `cyd2usb-0x0.bin` (2 cổng USB, ST7789), Program, rồi bấm RST.
## Dùng
- WazeMod -> CYD: ghép đôi `CYD-HUD` trong Cài đặt Android; trong Waze: Cài đặt Mod > Thiết bị > HUD Link, chọn Classic SPP, chọn CYD-HUD. Không cần app.
- GOFA -> app -> CYD: cài APK, cho phép đọc thông báo, chọn CYD-HUD. (Thử nghiệm: GOFA không công bố giao thức.)
- CYD chỉ nhận một nguồn tại một thời điểm.
- APK debug: khi cài bản build mới có thể phải gỡ bản cũ.
Giao thức HLP/1: https://github.com/quangdo92/waze-hud
- CYD: khi quá giới hạn tốc độ, viền màn hình nháy đỏ.
