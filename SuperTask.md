<!-- - revert lại entry_ref, vẫn query từ bảng senses (24K senses ) thay vì entry_ref, chưa xóa entry_ref vội
- sử dụng REA mcp và browse mcp để lấy thông tin về cách hoạt động, chức năng từ vựng của web https://parroto.app/vi/dashboard, viết vào 1 bản báo cáo chi tiết về cách hoạt động vào file parroto.md, sau đó thực hiện code các chức năng đó ở Kotlin, một số chức năng đã note được ở dưới đây để cho vào app hiện tại là :
- chức năng tra từ đã tra được từ, nhưng khi bấm vào từ để tra thì không thể bấm để hiện ra toàn bộ thông tin của từ
- trong dictionary.db đã có relation_word ( có thể có từ đồng nghĩa, trái nghĩa, collocations,... tôi không rõ, bạn tự kiểm tra bằng [sql_query_example.ts](db_building/dataset/sql_query_example.ts) [sql_test.ts](db_building/dataset/sql_test.ts) và sql query vào dictionary.db) thì nó tương đương senses_aliases, bạn có thể build thêm với trái nghĩa,....
- CEFR trong bảng words là sai, CEFR nên ở bảng senses là vì CEFR là được gán theo 2 tiêu chí là theo nghĩa của từ và mức độ phổ thông của nghĩa đó khi dùng với từ đó ( quá cổ so với modern english thì coi là C2 ).
- hierachy khi bấm vào nút học từ vựng là:
    - trên giao diện có hiện ra 2 loại nút là việt anh, flashcard nhỏ
    - dưới 2 nút đó là liệt kê các nút và label là thuộc về danh sách các context ( ví dụ nút context 'home' )
    - khi bấm vào nút context nào đó thì sẽ hiện tiếp
        - A1
        - A2
        - B1
        - B2
        - C1
        - C2
        - khi bấm vào 1 trong 6 bất kì sẽ hiện ra 1 list các lesson, mỗi lesson có tối đa 30 từ
            - khi bấm vào lesson sẽ là hiện lên học từ
            - phải cho phép học lại lesson. mỗi lần học lại phải đảo thứ tự từ trong lesson đó
            - khi học xong 1 từ bằng flashcard/việt -> anh đều tính là học thuộc từ và cho vào list từ vựng cần ôn, sau khi học từ đó xong thì có 4 level và phải do chính người chơi lựa chọn, dựa vào đó sẽ theo thuật toán SM-2 để tính toán
- list từ vựng cần ôn là cách mà thuật toán SM-2 hoạt động trong đó. trường hợp 1 từ mà được học nhiều lần và cho vào list từ vựng cần ôn thì cứ cho vào, không cần làm unique.
- mỗi lần ôn từ trong list từ vựng cần ôn là 1 batch tối đa 50 từ. -->


Repo này có sẵn đồ thị kiến trúc ở graphify-out/. Trước khi tìm kiếm code trên diện rộng hoặc refactor, hãy dùng graphify query / graphify affected (hoặc đọc graphify-out/GRAPH_REPORT.md) để định vị đúng các file và phụ thuộc liên quan. Không đọc toàn bộ graph.json; luôn kiểm tra nội dung file code gốc trước khi chỉnh sửa.
mỗi 1 từ trong vocabulary.sqlite có nhiều nghĩa, và trong đó có một số nghĩa bị trùng với nhau hay một số nghĩa có phần tương đương nhau. 
ví dụ : từ A có 3 nghĩa A, B, C, D; trong đó nghĩa A và B có nghĩa tương đương nhau, nghĩa C và D có nghĩa tương đương nhau, vậy thì bạn sẽ tiến hành gộp như sau : (A, B) thành nghĩa E, (C, D) thành nghĩa F. 2 nghĩa E và F này phải được giải thích rõ ràng, vẫn mang ý nghĩa của (A, B), (C, D). từ B có (A, B, C,... ( hoặc nhiều hơn nữa)), (X, Y, Z,....(hoặc nhiều hơn nữa)) cũng làm theo gộp tương tự.
nhiệm vụ của bạn là gộp các nhóm nghĩa tương đương với nhau lại với nhau thành các nghĩa duy nhất. Bạn có thể tham khảo các từ điển anh-việt trên mạng, wordnet ( tôi đã tải sẵn vào db_building/dataset/wordnet_dictionary ) và các từ điển khác để hỗ trợ làm tham khảo ( web search ). lên kế hoạch cho nhiệm vụ này bằng cách ghi vào file markdown combines_task.md, cùng cấp với SuperTask.md
bạn sẽ hoạt động chỉnh sửa các nghĩa trên bảng senses của vocabulary.sqlite, sử dụng các câu lệnh SQL 
khi gộp nhóm nghĩa nào thành 1 nghĩa duy nhất thì hãy ghi log vào db_building/logs/logs.md. 
trước hết hãy làm với khoảng 10 từ bất kì nhưng chưa trực tiếp thao tác trên vocabulary.sqlite và cho tôi xem mẫu bạn đã làm có đúng ý tôi không vào file reports.md ( file logs/logs.md tạm thời chưa dùng tới ), sau đó tôi mới chốt.