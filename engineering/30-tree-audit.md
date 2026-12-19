# Nhiệm vụ 05 · kiểm kê toàn cây Git

Ngày 19/12/2026 UTC. **PASS** về bao phủ và so khớp mã băm tại commit `2a97ce6a9ee8f5d16b83a8b402db01ae7683c0ec`, cây `46fce5a2a1be8fa7cce384a3a64929a2cb69e964`. **UNVERIFIED** về nguồn gốc của 19 mục. **BLOCKED** đối với phân phối. [Bảng kiểm kê](30-tree-audit.tsv) có SHA-256 `2d7843848bb7f6cb826fd4eeae6ca6db9eca15d18165915a10986e9ef3041ac8` theo byte LF. Báo cáo và bảng được ghi sau mốc quét.

## Phạm vi

Đọc 639/639 blob, kể cả 438 đường dẫn không hiện trong cây làm việc thưa. Mỗi dòng lưu đường dẫn, phân loại, mã đối tượng, SHA-256 theo byte Git, kích thước, ghi nhận từ [sổ nguồn](../docs/provenance-registry.json), đối chiếu và dấu hiệu văn bản. Dấu gạch ngang là trường không có dữ liệu. Không suy ra quyền phân phối từ tên tệp hoặc từ việc chưa tìm thấy nguồn khác.

| Nhóm | Số tệp | Nội dung |
|---|---:|---|
| product | 3 | Hai bản vá thử và trình tạo danh mục Morphe |
| tests, probe, tooling | 22 | 1 kiểm thử Kotlin, 2 tệp thăm dò và 19 công cụ |
| workflow, community | 20 | 5 quy trình GitHub Actions, 15 tệp cộng đồng, đồ họa và công cụ GitHub |
| gradle, terms, root | 29 | 4 tệp Gradle, 1 giấy phép Apache và 24 tệp còn lại tại gốc hoặc cấu hình dựng |
| documentation, evidence | 68 | 10 tài liệu hoặc dữ liệu kỹ thuật và 58 hồ sơ nghiệm thu, lịch sử và danh mục |
| history, legacy | 497 | 61 tệp ở engineering/v2 và 436 ở engineering/archive phục vụ đối chiếu lịch sử |

## Kết quả

- Khớp 35/35 mã băm nguồn và 23/23 mã băm ghim. Ba tệp dẫn xuất đã đăng ký có dòng nguồn và người sửa. Hai tệp mẫu nguyên trạng khớp Git blob. Trong 19 mục UNVERIFIED có 2 bản vá, 2 tệp thăm dò, 1 tệp kiểm thử Kotlin và 14 công cụ Python. Cần rà soát độc lập quá trình hình thành từng tệp. Commit nhập hai bản vá ở đường dẫn hiện tại là `0dcbfca1`. Mốc nhập không chứng minh tác giả.
- So với [mẫu Morphe](https://github.com/MorpheApp/morphe-patches-template/tree/14c57f5ed8013ca20bc8e39b0b5fd558a859331e), 10 blob trùng tại cùng đường dẫn. Ngoài hai tệp mẫu đã đăng ký còn có LICENSE, .editorconfig, ba SVG ghi trong [nguồn tham chiếu](../docs/UPSTREAM.md), gradlew, gradlew.bat và JAR trình bao. Giữ nguyên ghi nhận Gradle, Morphe và điều khoản gốc.
- Quy tắc ứng xử ghi nguồn Contributor Covenant 2.1. Hai PNG trong .github/brand xuất hiện ở `3a2c6b54`, chưa có hồ sơ tác giả và quyền sử dụng riêng trong sổ. Rà trước khi tái sử dụng. Không có PNG trong danh mục thành phần gói thử.
- Quy trình open_pull_request.yml ban đầu trùng mẫu. So với commit đầu sau khi bỏ khoảng trắng hai đầu, bản hiện tại còn 1 dòng chung dài ít nhất 35 ký tự. Cùng cách đo, release.yml còn 4 dòng chung, dependabot.yml còn 4 và .releaserc còn 15. Ba tệp sau đã khác bản mẫu ghim ngay tại lần nhập. Cần xác định phiên bản mẫu tại thời điểm nhập và kiểm tra phần giữ lại trước khi ghi tác giả. Không kết luận sao chép bằng phép đếm dòng. Các quy trình chưa được sổ 35 nguồn bao phủ.
- Có dấu hiệu tuyên bố nguồn quá mức tại 138 đường dẫn và cụm hạn chế thương hiệu riêng tại 1 đường dẫn. Bên ngoài vùng lịch sử chỉ còn mẫu thử phủ định trong scripts/test_gate.py và biểu thức ngăn điều khoản trong scripts/provenance_attribution_gate.py. Không thấy khớp ở tài liệu hoạt động. Kiểm tra CRC và tên trùng đạt cho JAR trình bao gồm 33 lớp, giấy phép và manifest cùng ZIP lưu trữ gồm 644 Markdown và 1 JSON. Không chạy nội dung lưu trữ.
- [Hồ sơ phụ thuộc](../docs/dependency-evidence.json) ghi 229 tọa độ và 398 tệp, 164 mục có hồ sơ giấy phép, 89 thông báo nhúng. Cả 194 mục ngoài gốc trong package-lock.json có trường integrity và license. Đây là kiểm kê khai báo. Cần tiếp tục xem phạm vi ANTLR, kXML và JDOM theo [ghi chú giấy phép](../docs/LICENSE_COMPLIANCE.md), không quy đổi nhãn POM thành kết luận pháp lý. Xem [đối chiếu phát hành](history-reconciliation.md) về các vấn đề lịch sử.

## Tái lập

Chạy đoạn Python sau tại gốc kho để đối chiếu độc lập toàn bộ đường dẫn, kích thước, mã Git và SHA-256 mà không cần đổi nhánh hoặc mở rộng cây làm việc.

```python
import csv, hashlib, subprocess
ref = '2a97ce6a9ee8f5d16b83a8b402db01ae7683c0ec'
tree = subprocess.check_output(['git', 'ls-tree', '-rz', ref]).split(b'\0')[:-1]
with open('engineering/30-tree-audit.tsv', encoding='utf8', newline='') as f:
    rows = list(csv.DictReader(f, delimiter='\t'))
assert len(rows) == len(tree) == 639
with subprocess.Popen(['git', 'cat-file', '--batch'], stdin=-1, stdout=-1) as p:
    for entry, row in zip(tree, rows):
        meta, path = entry.split(b'\t', 1)
        oid = meta.split()[2]
        assert path.decode() == row['path'] and oid.decode() == row['blob']
        p.stdin.write(oid + b'\n')
        p.stdin.flush()
        obj, typ, size = p.stdout.readline().split()
        assert obj == oid and typ == b'blob' and int(size) == int(row['bytes'])
        data = p.stdout.read(int(size))
        assert p.stdout.read(1) == b'\n'
        assert hashlib.sha256(data).hexdigest() == row['sha256']
    p.stdin.close()
    assert p.wait() == 0
print('PASS', len(rows))
```

Cột initialBlob lấy theo cùng đường dẫn ở `2426574f8aa2cfee277dcc0afa6a5ff82ef64045`. Cột templateBlob lấy từ cây đệ quy của phiên bản mẫu nêu trên. Cột verifiedAgainst ghi so khớp theo Git blob cho initial và template, theo SHA-256 cho registry và pin sau khi chuẩn hóa CRLF về LF trừ JAR. Cột signals dò byte NUL, thông báo bản quyền, ghi nguồn, ghi sửa và các cụm cần kiểm tra. Đối chiếu thay đổi sau mốc bằng `git diff --name-status 2a97ce6a HEAD` và đánh giá riêng từng đường dẫn mới hoặc thay đổi.
