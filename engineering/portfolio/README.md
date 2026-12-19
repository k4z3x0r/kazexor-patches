# Hồ sơ 08 · Phạm vi tái phát triển theo gói Android

Mốc kiểm tra `87826ed54221b2aaeab5b7e88460748cc01d99fb` trên `rebuild/v2`. [Danh mục tác vụ](inventory.json) ghi tên lịch sử, số thẻ, số danh mục có bản phát hành, mốc đầu và cuối theo thời điểm công bố UTC, nhánh, thư mục, phân công và trạng thái. Mỗi kênh, thiết bị đích hoặc mã gói khác nhau cần một quyết định riêng về tương thích. Tên hiển thị khác nhau của cùng gói được gộp lại.

## Đối chiếu phạm vi

- PASS cho phạm vi danh mục. Đối chiếu từng cặp thẻ và commit tại máy với [sổ lịch sử](../v2/history/tags.jsonl), sau đó đọc trực tiếp `<commit>:patches-list.json` qua `git cat-file --batch`. Cả 378 tập `patches[].compatiblePackages[].packageName` khớp chính xác từng dòng sổ. Hợp của 373 bản phát hành có 58 gói. Năm thẻ không kèm bản phát hành không bổ sung gói.
- Quét từng đường dẫn bằng `git rev-list --all --objects -- <path>` rồi lọc các dòng kết thúc bằng đúng tên đường dẫn, đọc từng đối tượng JSON theo mã Git. Trong các tham chiếu tại mốc kiểm tra, 562 phiên bản nội dung khác nhau của `patches-list.json` có cùng hợp 58 gói. Một phiên bản `v2/patches-list.json` có hai gói. 19 phiên bản `docs/registries/app-registry.json` ghi 51 gói có `kazexor_live_patch_count > 0`. 14 phiên bản `docs/compatibility/version-sources.json` có 57 gói trong `packageChannels`. Hai danh sách bổ sung không có gói nào nằm ngoài 58 gói. Số đối tượng trên mọi nhánh có thể tăng khi tham chiếu thay đổi.
- Chỉ [hai gói thử nghiệm](../../patches-list.json) được khai báo ở mốc v2. Xác nhận sự có mặt trong metadata không chứng minh bản vá từng chạy, nội dung nhị phân, quyền phân phối hoặc khả năng dùng phiên bản hiện hành. Ví dụ, đề xuất Instants ở #295 chưa chứng minh hỗ trợ. Không lấy tên lớp, tài nguyên, thuật toán hay luồng thực thi từ bản vá cũ.
- Mỗi mã R-NN đại diện cho một vị trí kỹ sư riêng khi mở tác vụ. Đã tạo nhánh và thư mục riêng cho 56 gói ngoài danh mục. Mỗi liên kết ở cột cuối dẫn đến hồ sơ đánh giá riêng. Nhóm 08 điều phối việc lập hồ sơ. Nhóm 03 và 04 theo dõi hai ứng viên hiện tại. Không chuyển kết quả từ kênh này sang kênh khác.

## Điều kiện thực hiện

1. Cả 56 gói ngoài danh mục ở trạng thái BLOCKED. [Hồ sơ APK gốc](../../docs/compatibility/stock.json) hiện chỉ định danh hai gói. Cần có nguồn được phép, mã băm của từng phần, chứng thư nhà phát hành, phiên bản, thiết bị đúng loại và bằng chứng tái hiện nhu cầu trên bản gốc. Kiểm tra tính năng có sẵn trước. Loại đề xuất nếu đã có giải pháp tương đương hoặc không tạo được lợi ích đo lường được. Không phân phối khi thiếu bằng chứng.
2. Mỗi dòng dưới đây là giả thuyết cần thử. Ưu tiên thay đổi XML cục bộ, tĩnh, chọn riêng và tắt mặc định. Chỉ nhận diện bằng cấu trúc, vai trò, quan hệ cha con và kiểu tài nguyên đã được xác nhận trong chính APK gốc. Áp dụng riêng từng biến thể cấu hình. Khi tài nguyên dùng chung, thiếu, trùng, sinh động hoặc không thể tách biệt thì dừng trước khi ghi. Không suy đoán điểm chèn DEX. Nếu cần xử lý lúc chạy, phải lập đặc tả mới về vòng đời, công tắc, quyền, thao tác hủy và phạm vi dữ liệu trước khi viết mã.
3. Tự tạo mẫu kiểm thử tối thiểu cho mỗi dòng. Kiểm tra thay đổi dự kiến, biến thể âm ở cột cuối, kết quả chạy lần hai, từ chối sai gói, chữ ký, phiên bản, cấu trúc và bảo toàn mọi nội dung ngoài phạm vi. Thử giao diện sáng, tối, chữ lớn, tiếng Việt và chữ phải sang trái khi thích hợp. Giữ nguyên quyền, liên kết, giao dịch, nội dung, xác thực, kiểm soát gia đình và kiểm tra bảo mật. Chỉ dùng dữ liệu tổng hợp ngoại tuyến và tài khoản thử được phép.
4. Trước khi tích hợp phải có hồ sơ tác giả và nguồn gốc theo tệp, rà giấy phép, kiểm thử Gradle, API và DEX, kiểm tra nghiêm nguồn gốc, Morphe validate, kiểm tra đúng danh mục trong MPP và hướng dẫn sử dụng cùng cách gỡ. Đối chiếu trên máy riêng không root với bản gốc, bản đóng gói ký lại và ứng viên. Lưu mã băm, phiên bản hệ điều hành, kết quả và bằng chứng đã lọc. Mọi khác biệt chưa giải thích ở nhóm đối chứng đều chặn phát hành.
5. Tiêu chí chung tham chiếu [tài nguyên thay thế](https://developer.android.com/guide/topics/resources/providing-resources), [khả năng tiếp cận](https://developer.android.com/guide/topics/ui/accessibility/apps), [kiểm thử trợ năng](https://developer.android.com/guide/topics/ui/accessibility/testing) và [điều hướng TV](https://developer.android.com/training/tv/get-started/navigation). Đây là hướng dẫn thiết kế. Chưa xác nhận nhà phát hành dùng các bố cục đề xuất. Ưu tiên vùng chạm tối thiểu 48 dp và độ tương phản 4,5 trên 1 cho chữ thường.
6. Đã xem danh sách vấn đề mở có phân trang và đối thoại công khai liên quan. Số # dẫn đến mục tương ứng trong [kho vấn đề](https://github.com/k4z3x0r/kazexor-patches/issues). Chỉ dùng biểu hiện do cộng đồng nêu làm tình huống hồi quy. #282 có bình luận về Locket dù tiêu đề ghi WARP. #315 liên quan môi trường root. #317 có xác nhận hết chồng lấn trên bản cũ. Không coi các trường hợp này là nguyên nhân đã xác minh trên v2.

## Đặc tả và kiểm thử theo tác vụ

| Mã và ứng dụng | Tên làm việc | Thay đổi đề xuất và giới hạn | Kiểm thử tự động rồi nghiệm thu trên thiết bị |
|---|---|---|---|
| APP-01 Lightroom Mobile | Keep crop ratios readable | Cho nhãn tỷ lệ trong khay cắt tăng chiều cao khi chữ lớn. Giữ nguyên khung ảnh. | Mẫu ngang không đổi kích thước vùng xem. Chọn 16×9 rồi hoàn tác khi chữ 200%. [Hồ sơ](APP-01.md) |
| APP-02 Alight Motion | Separate keyframe controls | Giãn khoảng cách giữa nút thêm và xóa điểm khóa trên dòng thời gian. | Hai vùng chạm không giao nhau tại chiều rộng 320 dp. Thêm rồi xóa đúng một điểm trong dự án thử. [Hồ sơ](APP-02.md) |
| APP-03 File Manager Plus | Show complete move destinations | Cho đường dẫn đích ở hộp xác nhận di chuyển xuống dòng thay vì mất thư mục cuối. | Không đổi nhãn nguồn. Phân biệt hai đích cùng tiền tố, hủy và xác nhận tệp gốc còn nguyên. [Hồ sơ](APP-03.md) |
| APP-04 Amazon Music | Clarify queue reordering | Liên kết tay nắm sắp xếp với nhãn thao tác đã dịch riêng của hàng đợi. | Từ chối nhãn phát nhạc dùng chung. TalkBack phân biệt kéo với phát, thứ tự thử được khôi phục. [Hồ sơ](APP-04.md) |
| APP-05 Remini | Distinguish before and after | Tăng tương phản nhãn hai phía của thanh so sánh, chỉ trên lớp giao diện. | Mẫu nền sáng và tối đạt ngưỡng. Kéo hai đầu và kiểm tra ảnh xuất không chứa nhãn. [Hồ sơ](APP-05.md) |
| APP-06 Booking | Keep cancellation terms in view | Bỏ giới hạn dòng của điều kiện hủy trong thẻ tóm tắt có thể cuộn. | Không đổi văn bản giá hay tiền tệ. Đọc đủ ngày và múi giờ ở cỡ chữ lớn, thoát trước thanh toán. [Hồ sơ](APP-06.md) |
| APP-07 Brave Browser | Separate close and switch tabs | Tách vùng đóng khỏi vùng chọn trong thẻ thu nhỏ của trình chuyển tab. | Không đổi bố cục riêng tư. Chuyển giữa ba tab thử không đóng nhầm tab. [Hồ sơ](APP-07.md) |
| APP-08 Brave Beta | Preserve the full download warning | Cho thân cảnh báo tải xuống cuộn độc lập khi xoay ngang. | Nút hủy giữ nguyên thứ tự và tiêu điểm. Dùng tệp thử vô hại, đọc trọn cảnh báo rồi hủy. [Hồ sơ](APP-08.md) |
| APP-09 Brave Nightly | Highlight find toolbar focus | Thêm viền tiêu điểm bàn phím cho cặp nút tìm trước và sau trên trang. | Không thay trạng thái vô hiệu. Dùng Tab và Shift+Tab tìm hai kết quả trên trang cục bộ. [Hồ sơ](APP-09.md) |
| APP-10 InShot | Keep export dimensions visible | Cho chiều rộng và chiều cao trong bộ chọn đầu ra đủ chỗ cạnh tỷ lệ khung hình. | Giữ nguyên giá trị và mã tùy chọn. Xuất đoạn thử và so kích thước với mục đã chọn. [Hồ sơ](APP-10.md) |
| APP-11 Chess.com | Enlarge move history text | Dùng đơn vị co giãn theo phông cho ký hiệu nước đi trong lịch sử ván đã kết thúc. | Không sửa bàn cờ hoặc đồng hồ. Phát lại ván mẫu đến cuối và quay về nước đầu. [Hồ sơ](APP-11.md) |
| APP-12 1.1.1.1 WARP | Clarify connection status | Tăng độ tương phản dòng trạng thái kết nối, giữ nguyên nhãn và màu lỗi riêng. | Không đổi khai báo VPN. Thử khởi động nguội và từ chối quyền VPN, hiển thị đúng trạng thái ngắt (xem phân loại #349 và #282 trong [hồ sơ WARP](APP-12.md)). [Hồ sơ](APP-12.md) |
| APP-13 Discord | Separate mute and disconnect | Tăng khoảng cách nút tắt mic và ngắt cuộc gọi trong thanh thoại thu gọn. | Không đổi bộ xử lý nút. Tắt mic ở phòng thử vẫn ở trong cuộc gọi, rồi thoát có chủ đích. [Hồ sơ](APP-13.md) |
| APP-14 Duolingo | Make lesson prompts fit | Cho hướng dẫn bài tập nhiều dòng cuộn trong vùng riêng, không đẩy nút tiếp tục ra ngoài. | Mẫu câu dài giữ vùng trả lời. Mở nguội, vào lộ trình hơn 60 giây và hoàn tất một bài (#296). [Hồ sơ](APP-14.md) |
| APP-15 Facebook | Keep search results selectable | Tách vùng nhấn tên kết quả khỏi nút phụ liền kề bằng khoảng đệm hàng. | Bảo toàn hành động của cả hai vùng. Tìm và mở hồ sơ thử rồi quay lại mà không gửi lời mời. Tách lỗi mở hồ sơ ở [#322](APP-15.md) khỏi giả thuyết vùng chạm. [Hồ sơ](APP-15.md) |
| APP-16 Facebook Lite | Fit offline retry controls | Cho nút thử lại nằm dưới thông báo ngoại tuyến khi chiều ngang hẹp. | Bố cục trực tuyến không đổi. Khởi động thiếu mạng ba lần rồi nối mạng và thử lại. Kiểm tra lỗi sau đăng nhập ở [#240](APP-16.md) riêng. [Hồ sơ](APP-16.md) |
| APP-17 Messenger | Space conversation shortcuts | Tách đích chạm của lối tắt hội thoại và nút đóng trong vùng xem trước. | Giữ nguyên sự kiện mở. Đóng bản xem trước không mở cuộc trò chuyện thử hoặc phát sinh hành động đọc. [#168](APP-17.md) chưa xác định điểm chạm gây mở. [Hồ sơ](APP-17.md) |
| APP-18 Google Maps | Keep distance units together | Để nhãn khoảng cách ở danh sách tuyến tự lấy đủ chiều ngang, tránh cắt mất đơn vị. | Không chuyển đổi trị số. Đổi giữa dặm và km khi xem trước tuyến, kiểm tra đơn vị và nút định vị không bị che. Xem [phạm vi khác của #250 và #285](APP-18.md). [Hồ sơ](APP-18.md) |
| APP-19 Google Photos | Protect photo selection targets | Đo vùng chọn thực tế trước khi sửa. Đã có kích thước khai báo 48 dp. Không thêm lớp nổi. | Vùng chọn nằm trong ô. Chọn và bỏ chọn hai ảnh giả, sau đó mở ảnh riêng khi xoay ngang. Tách [#317 về cài đặt sao lưu](APP-19.md). [Hồ sơ](APP-19.md) |
| APP-20 YouTube Kids | Readable parent timer labels | Cho giá trị bộ hẹn giờ và đơn vị hiển thị đầy đủ trong vùng phụ huynh. | Không sửa đường vào hoặc giới hạn giờ. Người lớn thử xác thực bình thường và hủy thay đổi, không dùng tài khoản trẻ em. [Hồ sơ](APP-20.md) |
| APP-21 YouTube TV di động | Differentiate recording actions | Phân cách nút quản lý bản ghi khỏi nút xem trực tiếp trong bảng chương trình. | Không đổi trạng thái đăng ký. Chỉ mở bảng rồi quay lại, không bấm thêm hoặc xóa. Xác nhận lịch ghi không đổi. [Hồ sơ](APP-21.md) |
| APP-22 YouTube VR | Improve headset menu contrast | Tăng tương phản nhãn menu tĩnh nếu tồn tại tài nguyên Android riêng cho giao diện kính. | Loại mẫu bề mặt kết xuất dùng chung. Trên kính thật kiểm tra nhãn ở hai mắt và đưa con trỏ ra ngoài không kích hoạt. [Hồ sơ](APP-22.md) |
| APP-23 Gmail | Reveal attachment sizes | Cho trường dung lượng tệp đính kèm giữ chiều rộng tối thiểu, thu gọn tên tệp trước. | Giữ nguyên hậu tố đơn vị. Tạo thư nháp với hai tệp thử, đọc đúng dung lượng và xóa nháp không gửi. [Hồ sơ](APP-23.md) |
| APP-24 Gboard | Increase number row legibility | Tăng tương phản ký tự hàng số khi có kiểu riêng. Không đụng vùng nhập. | Loại kiểu dùng chung với gợi ý. Gõ chuỗi số giả hai hướng màn hình và so thứ tự, không ghi nội dung. [Hồ sơ](APP-24.md) |
| APP-25 YouTube cho Android TV | Restore focus to player controls | Đặt lộ trình D-pad từ thanh tiến trình về hàng điều khiển đang hiện. | Đồ thị tiêu điểm không có vòng cụt. Nhấn xuống rồi lên, quay lại video và thoát bằng Back. [Hồ sơ](APP-25.md) |
| APP-26 YouTube TV cho Android TV | Mark the focused guide cell | Tăng độ dày viền ô lịch đang có tiêu điểm mà không che chỉ báo trực tiếp. | Chỉ trạng thái có tiêu điểm đổi. Đi qua hai hàng và ba khung giờ bằng điều khiển TV, không tự mở kênh. [Hồ sơ](APP-26.md) |
| APP-27 Instagram | Separate draft discard actions | Đặt thêm khoảng cách giữa lưu và bỏ bản nháp trên bảng xác nhận. | Không đổi hành động mặc định. Dùng ảnh giả, lưu rồi mở lại, không đăng công khai. [#205](APP-27.md) chưa xác nhận lỗi bản nháp. [Hồ sơ](APP-27.md) |
| APP-28 Threads | Keep reply audience visible | Cho nhãn phạm vi người trả lời xuống dòng trong màn soạn thảo. | Không đổi giá trị chọn sẵn. Mở bàn phím với phông lớn, đối chiếu nhãn với bảng chọn rồi hủy. [Hồ sơ](APP-28.md) |
| APP-29 CamScanner | Clarify page rotation buttons | Phân biệt hai nút xoay bằng nhãn trợ năng có sẵn đúng chiều. | Từ chối khi thiếu bản dịch. Dùng TalkBack xoay trái rồi phải, đối chiếu hướng trang kiểm thử ban đầu. [Hồ sơ](APP-29.md) |
| APP-30 Subway Surfers | Enlarge the pause target | Tăng vùng chạm nút tạm dừng trong lớp điều khiển nếu tách được khỏi vùng chơi. | Không đổi bộ đếm hoặc điều khiển chuyển làn. Tạm dừng, tiếp tục rồi thử vuốt sát mép nút trên máy thật. [Hồ sơ](APP-30.md) |
| APP-31 Candy Crush Saga | Distinguish exit from resume | Tách hai hành động trong hộp tạm dừng bằng khoảng cách dọc. | Bảo toàn hộp xác nhận thoát. Chọn tiếp tục không trừ lượt hoặc kích hoạt mua hàng. [Hồ sơ](APP-31.md) |
| APP-32 CapCut | Separate split and delete tools | Thêm khoảng trống giữa công cụ cắt và xóa trong thanh biên tập. | Không đổi thứ tự mục. Chia đoạn mẫu thành hai phần và hoàn tác mà không mất khung hình. [Hồ sơ](APP-32.md) |
| APP-33 Locket | Allow a narrower home screen widget | Ứng viên tĩnh hiện có chỉ hạ hai ngưỡng đổi kích thước từ 110 xuống 48 dp, giữ lưới ban đầu 2×2. | Từ chối sai ngưỡng, so XML. BLOCKED sau khi dịch vụ từ chối yêu cầu đăng nhập trên bản ký thử. Cần thử lại xác thực, điều hướng, camera, đồng bộ, tiện ích, thông báo và độ ổn định. [Hồ sơ](../43-locket-auth.md) |
| APP-34 Netflix di động | Keep subtitle previews readable | Chừa khoảng đệm cho mẫu phụ đề dưới bộ chỉnh kiểu chữ. | Chỉ quan sát ở cỡ chữ hệ thống lớn. Nếu xoay được, kiểm tra mẫu và điều khiển không che nhau. Không đổi tùy chọn hồ sơ vì [Android tự lưu](APP-34.md). [Hồ sơ](APP-34.md) |
| APP-35 Netflix cho Android TV | Trace remote focus across profiles | Tăng tương phản khung hồ sơ đang chọn bằng điều khiển TV. | Không đổi trạng thái khóa. Di chuyển qua hồ sơ có mã PIN, quay lại mà không mở hoặc thay hồ sơ. [Hồ sơ](APP-35.md) |
| APP-36 KineMaster | Make layer lock state visible | Dùng viền khác nhau cho hai trạng thái khóa của hàng lớp. | Mẫu trạng thái tắt không đổi chức năng. Khóa một lớp, chọn lớp khác rồi mở khóa đúng lớp ban đầu. [Hồ sơ](APP-36.md) |
| APP-37 ChatGPT | Separate copy and feedback controls | Tách các đích chạm sao chép và phản hồi dưới câu trả lời. | Không đổi menu chia sẻ. Với hội thoại giả, thao tác sao chép không mở bảng phản hồi hoặc gửi đánh giá. [Hồ sơ](APP-37.md) |
| APP-38 PicsArt | Keep brush size labels clear | Đặt nhãn cỡ cọ ngoài đường trượt để ngón tay không che trị số. | Không thay miền giá trị. Kéo đến mức thấp, giữa, cao rồi đối chiếu nét trên ảnh mẫu. [Hồ sơ](APP-38.md) |
| APP-39 Pinterest | Reveal board names before saving | Cho tên bảng trong hộp chọn nơi lưu hiển thị hai dòng. | Giữ chỉ báo riêng tư. Phân biệt hai bảng thử cùng tiền tố rồi hủy, không lưu ghim. [Hồ sơ](APP-39.md) |
| APP-40 Reddit | Improve comment depth guides | Tăng độ tương phản vạch thụt đầu dòng ở cây bình luận, giữ nguyên độ sâu. | Không đổi vùng thu gọn. Thu một nhánh ba cấp, xác nhận nhánh bên cạnh vẫn mở. [Hồ sơ](APP-40.md) |
| APP-41 Snapchat | Separate camera flip and flash | Tăng khoảng cách giữa nút đổi camera và nút đèn khi chụp dọc. | Không đổi yêu cầu quyền. Trên máy thử chuyển camera hai lần, trạng thái đèn không đổi và không gửi ảnh. [Hồ sơ](APP-41.md) |
| APP-42 SoundCloud | Keep waveform time labels apart | Đo khoảng trống thực của hai nhãn cạnh dạng sóng. Đã có [đệm và vạch phân cách](APP-42.md), chưa đủ căn cứ để tăng. | Mẫu dài hơn một giờ không cắt chữ. Tua tệp thử tới cuối và đối chiếu nhãn với thanh tiến trình. [Hồ sơ](APP-42.md) |
| APP-43 Spotify | Boost mini-player control contrast | Điều chỉnh tương phản biểu tượng phát và dừng của thanh thu nhỏ, giữ nguyên nền ảnh bìa. | Bỏ qua kiểu màu dùng chung. Đăng nhập hợp lệ, phát rồi tạm dừng từ tìm kiếm và thư viện, kiểm tra màu ở cả hai nơi (#324, #327, #331). [Hồ sơ](APP-43.md) |
| APP-44 Tinder | Distinguish report and dismiss | Tăng khoảng cách giữa đóng và báo cáo trong bảng an toàn. | Giữ nguyên mọi lựa chọn an toàn. Với hồ sơ mẫu được phép, đóng bảng không gửi báo cáo hoặc tạo lượt tương tác. [Hồ sơ](APP-44.md) |
| APP-45 Truecaller | Clarify blocked call indicators | Tăng tương phản nhãn cuộc gọi bị chặn, không sửa danh bạ hoặc luật chặn. | Mẫu cuộc gọi nhỡ không đổi. Dùng số thử trên thiết bị riêng, phân biệt hai trạng thái mà không xuất nhật ký. [Hồ sơ](APP-45.md) |
| APP-46 X | Show the full audience selector | Cho nút phạm vi bài đăng tăng chiều cao khi văn bản dài. | Không đổi phạm vi mặc định. Mở bản nháp có bàn phím, đọc bằng TalkBack và hủy trước khi đăng. [Hồ sơ](APP-46.md) |
| APP-47 VSCO | Highlight the selected preset | Thêm viền cho trạng thái bộ lọc đang chọn, không chỉnh dữ liệu ảnh. | Không lẫn với trạng thái khóa. Chuyển qua hai bộ lọc được phép rồi trở về ảnh gốc. [Hồ sơ](APP-47.md) |
| APP-48 Waze | Make route alternatives readable | Chừa chỗ cho thời gian đến trong thẻ tuyến thay thế khi có cả phí đường. | Không thay xếp hạng. Khi đứng yên, xem hai tuyến mẫu, đọc đủ giờ và phí rồi thoát trước điều hướng. [Hồ sơ](APP-48.md) |
| APP-49 WhatsApp | Separate voice recording cancellation | Chừa khoảng cách giữa hủy ghi âm và vùng xác nhận trong chế độ khóa ghi. | Không đổi hành động gửi. Ghi âm thử trong phòng riêng rồi hủy, không tạo tin nhắn. [Hồ sơ](APP-49.md) |
| APP-50 Hypic | Show retouch intensity values | Tách nhãn cường độ khỏi thanh trượt của bảng chỉnh sửa cục bộ. | Bảo toàn hai đầu miền. Điều chỉnh rồi đặt lại trên hình mẫu không chứa khuôn mặt thật, kiểm tra trị số gốc. [Hồ sơ](APP-50.md) |
| APP-51 TikTok | Improve caption editor spacing | Thêm khoảng cách dòng cho phần chỉnh thời điểm phụ đề. | Mốc thời gian không đổi. Chỉ sửa khi có bảng thời điểm và xem trước được tại máy. Hủy trước khi tải lên. [Hồ sơ](APP-51.md) |
| APP-52 TikTok Lite | Make data saver status explicit | Nối công tắc tiết kiệm dữ liệu với nhãn trạng thái trợ năng đã bản địa hóa. | Không thêm phát âm trùng. Bật và tắt khi dùng mạng thử, mở lại xác nhận trạng thái với TalkBack. [Hồ sơ](APP-52.md) |
| APP-53 Zalo | Hide conversation shortcuts in Android sharing | Ứng viên tĩnh hiện có bỏ khai báo lối tắt cuộc trò chuyện, giữ hành động chia sẻ thường. | Từ chối cấu trúc không khớp. BLOCKED vì đối chứng ký lại tự thoát. Phải giải thích lần thoát đầu tiên trước khi thử bảng chia sẻ sạch và có bộ nhớ đệm. [Hồ sơ](../34-zalo-reverse.md) |
| APP-54 Deezer | Clarify repeat mode indicators | Phân biệt lặp một bài và lặp danh sách bằng viền và biểu tượng trạng thái hiện có. | Không đổi chế độ ngẫu nhiên. Duyệt đủ ba chế độ lặp và kiểm tra bài tiếp theo bằng nội dung được phép. [Hồ sơ](APP-54.md) |
| APP-55 LINE | Keep sticker previews dismissible | Giữ nút đóng bản xem trước nhãn dán trong giới hạn khay khi màn hình nằm ngang. | Xác nhận đã bật xem trước trước khi chạm. Chỉ xoay và đóng, không gửi nhãn dán. [Hồ sơ](APP-55.md) |
| APP-56 Telegram | Read full folder names | Cho nhãn thư mục dài trong hộp chuyển thư mục sử dụng thêm một dòng. | Không thay bộ lọc. Chọn hai thư mục thử tên gần giống, xác nhận đúng thư mục đang hiển thị. [Hồ sơ](APP-56.md) |
| APP-57 Telegram bản tải trực tiếp | Protect update dialog readability | Cho phần ghi chú cập nhật cuộn riêng để giữ các hành động sẵn có trên màn hình. | Từ chối APK kênh cửa hàng. Kiểm tra hộp cập nhật chính thức ở cỡ chữ lớn. Chỉ hoãn khi có lựa chọn này. Giữ nguyên yêu cầu cập nhật bắt buộc, không tải hoặc sửa trình cập nhật. [Hồ sơ](APP-57.md) |
| APP-58 Twitch | Separate chat and stream volume | Tách nút mở trò chuyện khỏi vùng chỉnh âm lượng khi xem ngang. | Không thay luồng âm thanh. Mở và đóng trò chuyện ở hai mức âm lượng, xác nhận không đổi tiếng hoặc gửi tin. [Hồ sơ](APP-58.md) |

## Kiểm tra lại mà không chạy mã cũ

Chạy đoạn Python sau từ gốc thư mục có đầy đủ thẻ lịch sử. Chỉ đọc JSON qua Git. Đối chiếu giới hạn theo sổ thẻ đã lưu, không tính các thẻ mới sau mốc kiểm tra.

```python
from pathlib import Path
import json
import subprocess

root = Path("engineering/portfolio")
tasks = json.loads((root / "inventory.json").read_text(encoding="utf8"))
specs = [s.split("|") for s in (root / "README.md").read_text(encoding="utf8").splitlines()
         if s.startswith("| APP-")]
history = [json.loads(s) for s in Path("engineering/v2/history/tags.jsonl").read_text(encoding="utf8").splitlines()]
assert len(history) == len({r["tag"] for r in history}) == 378
assert sum(bool(r["release"]) for r in history) == 373
assert len(specs) == len(tasks) == 58
assert [s[1].split()[0] for s in specs] == [t["task"] for t in tasks]
assert len({s[2].strip() for s in specs}) == len(tasks)
assert all(len(s) == 6 and all(v.strip() for v in s[1:5]) for s in specs)
for key in ("owner", "branch", "worktree", "package"):
    assert len({t[key] for t in tasks}) == len(tasks)

def packages(revision):
    raw = subprocess.check_output(["git", "show", revision + ":patches-list.json"])
    return {a["packageName"] for p in json.loads(raw)["patches"] for a in p.get("compatiblePackages") or []}

refs = subprocess.check_output(["git", "for-each-ref", "--format=%(refname:short) %(objectname)", "refs/tags"])
tags = dict(s.split() for s in refs.decode().splitlines())
for r in history:
    assert tags[r["tag"]] == r["commit"]
    assert packages(r["commit"]) == set(r["catalogPackages"]), r["tag"]
assert {t["package"] for t in tasks} == {p for r in history for p in r["catalogPackages"]}
assert {t["package"] for t in tasks if t["scope"] == "experimental"} == packages("87826ed54221b2aaeab5b7e88460748cc01d99fb")
for t in tasks:
    rows = [r for r in history if t["package"] in r["catalogPackages"]]
    releases = sorted((r for r in rows if r["release"]), key=lambda r: r["release"]["published"])
    assert (len(rows), len(releases)) == (t["tags"], t["publishedCatalogs"])
    assert (releases[0]["tag"], releases[-1]["tag"]) == (t["firstPublishedTag"], t["lastPublishedTag"])
print("PASS", len(tasks), len(history))
```

## Kiểm kê đầu vào tại máy phát triển

Ngày 19/12/2026 UTC đã kiểm tra [62 phần APK của 18 gói](local-inputs.json) bằng Android Build Tools 36.0.0. Chỉ đọc các APK nằm trực tiếp trong thư mục có base.apk. Không đưa APK đã vá ở thư mục con, tệp lưu trữ hay gói dịch vụ ngoài danh mục vào phép đếm. Với mỗi tệp, tính SHA-256, dùng `aapt2 dump badging` lấy tên gói và mã phiên bản, chạy `apksigner verify --print-certs` và lấy mọi SHA-256 chứng thư kể cả các dòng riêng theo khoảng SDK. Từng bộ cùng tên gói, mã phiên bản và tập chứng thư. Chữ ký từng phần hợp lệ chưa chứng minh nguồn tải, quyền phân phối, bộ tách đầy đủ hoặc khả năng khởi chạy.

Hai bộ khớp danh sách chứng thư và từng phần đã ghim. Ở lần đầu, 16 bộ khác chưa được đối chiếu riêng, 40 gói không có trong tập đầu vào này. Giữ tất cả 56 ngoài danh mục thử. Không thay đổi cấu hình tương thích dựa vào hồ sơ này.

## Rà tiếp từng gói

Xem [nguồn công khai theo sản phẩm](public-sources.md) và trường publisherEvidence trong [sổ đầu vào](local-inputs.json). Đối chiếu chính xác namespace android_app, mã gói và quan hệ handle_all_urls theo [hướng dẫn Android](https://developer.android.com/training/app-links/configure-assetlinks). Ngoài hai gói ban đầu, cả ba bộ dưới đây khớp đầy đủ tập chứng thư. Maps, Photos, Instagram và Netflix chỉ khớp một trong hai dấu vân tay cục bộ, giữ UNVERIFIED. Chín bộ khác chưa đủ chứng cứ. Không suy diễn từ kết quả thiếu hoặc trang không đọc được rằng gói bị giả mạo.

- [Duolingo](APP-14.md) dùng chung bố cục cho nhiều loại bài, chưa chứng minh lỗi cắt hướng dẫn.
- [Reddit](APP-40.md) có mảng màu trong chủ đề nhưng chưa tách được tham chiếu cho vạch bình luận.
- [Spotify](APP-43.md) không có thuộc tính màu riêng đã xác minh trong nút của trình phát thu nhỏ. Dừng phương án sửa màu toàn cục.


## Đối chiếu yêu cầu trên ba bộ chưa xác minh nhà phát hành

- [Booking.com](APP-06.md) cần tái hiện lỗi cắt điều kiện hủy của từng phương án trước khi đặt. Không can thiệp giá, thời hạn hoặc giao dịch.
- [WARP](APP-12.md) chưa có mô tả triệu chứng ở #349. Nội dung #282 nói về Locket dù có nhãn WARP. Không dùng hai báo cáo làm bằng chứng lỗi tương phản.
- [Waze](APP-48.md) đã có danh sách tuyến và phí ước tính. Chỉ xét lỗi trình bày nếu tái hiện được khi đứng yên, trước khi bắt đầu dẫn đường.


## Đối chiếu chứng thư và lần khởi động

[Hồ sơ đo](verified-inputs.json) và [quy trình tái lập](../39-portfolio-inputs.md) phân biệt khóa ứng dụng theo phiên bản Android với chứng thư dấu nguồn. Đã so từng phần của 18 bộ. Cả 16 ứng dụng trong số này ngoài danh mục hiện hành đều có biên bản riêng. Các bộ còn lại chưa có APK đủ điều kiện. Ba lần mở ứng dụng gốc trên máy ảo không thay thế nghiệm thu tính năng.

## Đối chiếu chứng thư sau f1166f35

[Kiểm tra lại 62 tệp](../47-publisher-links.md) cho kết quả 14/18 bộ khớp đầy đủ danh tính ký. Còn thiếu căn cứ cho WARP, Maps, Photos và Netflix. 56 gói vẫn ngoài danh mục v2. 57 vấn đề đang mở khi rà lại, đã phân loại thêm #353.

## Bằng chứng đổi khóa ký

[Kiểm tra 25 phần APK](../48-signing-lineage.md) xác nhận chuỗi chứng thư cho bảy ứng dụng. Maps, Photos và Netflix có chuỗi nối tới khóa cũ đã công bố. Không thay số bộ khớp trực tiếp hoặc mở thêm bản vá.
