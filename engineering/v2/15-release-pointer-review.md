# Kiểm tra trạng thái phát hành sau mốc lưu trữ

Ngày 19/12/2026 UTC. Đã đọc lại mục tiêu rebuild và kiểm tra thông tin GitHub trực tiếp sau khi bản ghi trong bản sao `dev` gốc được phát hiện cũ.

## Kết quả xác minh

- Bản stable mới nhất là [`v1.159.0`](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.159.0), công bố lúc `2026-12-18T15:54:36Z`, trỏ tới commit `57aeaf17dec61022dcf3099da92ddb46eab7b31e`.
- Tài sản `patches-1.159.0.mpp` có kích thước 34,513,478 byte và SHA-256 `ccfdcdca997fc664c22c11bc37744340394a0d35368c1dba0b834db155e5715b` theo API GitHub.
- Bản ghi `engineering/RELEASE_STATE.json` tại commit công bố `ef22f7080dc7b5d7fc989199d8fb94431e6ad3de` đã chứa đúng release stable đó. Tài liệu [kiểm tra liên kết tải](13-template-and-pointers.md) đã đối chiếu trực tiếp release, thẻ, manifest, catalog, Gradle, tài sản và băm.
- Chạy `PYTHONIOENCODING=utf-8 python engineering/v2/release_pointer.py`: **PASS** cho hai nhánh kiểm tra lịch sử và các trường hợp sai lệch đơn lẻ.
- Vì file ở commit phát hành là bản ghi gắn với trạng thái lúc công bố, không sửa ngược lại bản ghi lịch sử. Bản sao `dev` cũ ở thư mục làm việc ban đầu không phải worktree `rebuild/v2` và không bị thay đổi.

## Trạng thái tích hợp

PR [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347) vẫn mở tới `dev`, trạng thái hợp nhất `CLEAN`; CI, CodeQL, kiểm tra tài liệu và chuẩn bị phát hành đều **PASS** tại commit `69c6a57001bcb730bd6f96c2ba7b5ae26b63408f`. Chưa có review hoặc reviewer được yêu cầu. Cổng chạy ứng dụng của candidate vẫn **BLOCKED** bởi Zalo API 34/API 35 và yêu cầu kiểm tra Locket trên thiết bị thật; vì vậy chưa đủ điều kiện hợp nhất hoặc phát hành.
