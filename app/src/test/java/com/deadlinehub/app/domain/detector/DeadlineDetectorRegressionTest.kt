package com.deadlinehub.app.domain.detector

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DeadlineDetectorRegressionTest {
    private lateinit var detector: DeadlineDetector

    @Before
    fun setup() {
        detector = RuleBasedDeadlineDetector()
    }

    // ==========================================
    // 1. VIETNAMESE POSITIVE FIXTURES (>= 25)
    // ==========================================
    private val vietnamesePositiveFixtures =
        listOf(
            "@Huy mai trước 13h gửi anh slide nhé.",
            "Hạn chót nộp báo cáo quý là 17h chiều nay.",
            "Deadline nộp bài tập lớn vào ngày 25/08/2026 nhé mọi người.",
            "Chậm nhất 12h trưa mai các bạn gửi lại danh sách.",
            "Vui lòng nộp tài liệu trước thứ sáu tuần này.",
            "Anh em hoàn thành task trước 18h tối nay nha.",
            "Mọi người gửi lại feedback trước 5pm hôm nay giúp mình.",
            "Deadline dự án là 30/08, nhớ hoàn thành đúng hạn.",
            "Nhờ bạn chỉnh sửa bản vẽ trước 10h sáng mai.",
            "Hạn nộp hồ sơ trước ngày 15/09 nhé các em.",
            "Team nhớ chốt phương án trước 16h chiều mai.",
            "Nộp báo cáo tài chính chậm nhất thứ 5 tuần này.",
            "Bác gửi lại hợp đồng đã ký trước 11h30 trưa nay ạ.",
            "Vui lòng gửi file thiết kế trước ngày 28/08.",
            "Mọi người chuẩn bị slide demo trước thứ hai tuần sau.",
            "Nhớ submit code trước 23h59 đêm nay nhé team.",
            "Giao hàng cho khách chậm nhất 15h chiều nay.",
            "Hạn cuối phản hồi email này là trước 17h ngày 26/08.",
            "Gửi lại số liệu trước ngày kia nhé bạn.",
            "Yêu cầu hoàn thành kiểm thử trước cuối tuần này.",
            "Nhờ em push code lên nhánh release trước 14h chiều mai.",
            "Chốt danh sách người tham gia trước 18h ngày mai nha.",
            "Cần gửi bài viết trước ngày 1/9 để kịp duyệt bài.",
            "Deadline nộp đơn xin nghỉ phép là trước thứ 4.",
            "Mọi người xác nhận tham gia trước 20h tối nay nhé."
        )

    @Test
    fun `Vietnamese positive fixtures are accepted`() {
        for (fixture in vietnamesePositiveFixtures) {
            val result = detector.detect(fixture)
            assertTrue(
                "Expected positive fixture to be accepted: '$fixture', result: $result",
                result.accepted
            )
        }
    }

    // ==========================================
    // 2. VIETNAMESE NEGATIVE FIXTURES (>= 20)
    // ==========================================
    private val vietnameseNegativeFixtures =
        listOf(
            "Công ty tổ chức picnic ngày 28/8.",
            "Mã xác thực của bạn là 250826.",
            "Hôm nay trời đẹp quá đi uống cafe không?",
            "Cảm ơn bạn đã mua hàng tại cửa hàng chúng tôi.",
            "Chúc mừng sinh nhật bạn nhé!",
            "Tài khoản của quý khách đã được cộng 50.000đ.",
            "Tôi vừa gửi tin nhắn lúc 10h sáng.",
            "Cuộc họp diễn ra vào thứ hai tuần trước.",
            "Đơn hàng của bạn đang trên đường giao.",
            "Chào buổi sáng mọi người.",
            "Hôm qua mình đi siêu thị mua đồ.",
            "OTP xác nhận giao dịch của bạn là 849201.",
            "Thông báo: Hệ thống sẽ bảo trì vào 00:00 sáng chủ nhật.",
            "Số điện thoại liên hệ là 0912345678.",
            "Hôm nay ăn gì nhỉ mọi người ơi?",
            "Tôi thích xem phim vào cuối tuần.",
            "Đã nhận được tiền chuyển khoản nhé.",
            "Chúc bạn một ngày làm việc vui vẻ.",
            "Địa chỉ văn phòng là 123 đường Nguyễn Huệ.",
            "Bạn có khỏe không?"
        )

    @Test
    fun `Vietnamese negative fixtures are rejected`() {
        for (fixture in vietnameseNegativeFixtures) {
            val result = detector.detect(fixture)
            assertFalse(
                "Expected negative fixture to be rejected: '$fixture', result: $result",
                result.accepted
            )
        }
    }

    // ==========================================
    // 3. ENGLISH POSITIVE FIXTURES (>= 15)
    // ==========================================
    private val englishPositiveFixtures =
        listOf(
            "Please submit the report by Friday 5pm.",
            "Deadline for project proposals is August 25th.",
            "Make sure to send the updated presentation before tomorrow 10am.",
            "The document is due by EOD today.",
            "Kindly finish the code review no later than Thursday noon.",
            "All invoices must be submitted before 25/08/2026.",
            "Please complete your self-assessment by end of week.",
            "Remember to reply to the client by 2pm today.",
            "Target date for sprint delivery is next Monday 9:00 AM.",
            "Could you please revise the contract and send it before tomorrow?",
            "Final submission deadline is September 1st.",
            "Please turn in your homework assignment before Friday.",
            "We need to finalize the quarterly budget no later than tomorrow.",
            "Send your confirmation by tonight at 8pm.",
            "Please deliver the test results before Wednesday 3pm."
        )

    @Test
    fun `English positive fixtures are accepted`() {
        for (fixture in englishPositiveFixtures) {
            val result = detector.detect(fixture)
            assertTrue(
                "Expected English positive fixture to be accepted: '$fixture', result: $result",
                result.accepted
            )
        }
    }

    // ==========================================
    // 4. ENGLISH NEGATIVE FIXTURES (>= 10)
    // ==========================================
    private val englishNegativeFixtures =
        listOf(
            "The company picnic is on August 28th.",
            "Your verification code is 492019.",
            "Thanks for joining our meeting yesterday.",
            "Good morning team, have a great day!",
            "Your package has been delivered.",
            "I will be on annual leave next week.",
            "Our office is located on 5th Avenue.",
            "Let's grab lunch together today.",
            "Payment of $50 received on Monday.",
            "The server was restarted at 3am."
        )

    @Test
    fun `English negative fixtures are rejected`() {
        for (fixture in englishNegativeFixtures) {
            val result = detector.detect(fixture)
            assertFalse(
                "Expected English negative fixture to be rejected: '$fixture', result: $result",
                result.accepted
            )
        }
    }

    // ==========================================
    // 5. JAPANESE POSITIVE FIXTURES (>= 15)
    // ==========================================
    private val japanesePositiveFixtures =
        listOf(
            "明日の13時までに資料を修正してください。",
            "企画書の提出期限は8月25日17時です。",
            "金曜日の18時までに週報を送ってください。",
            "見積書を本日中に送付願います。",
            "来週の月曜日までにレビューを完了してください。",
            "納品期限は8月30日必着となります。",
            "明日までに修正版の共有をお願いします。",
            "本日15時までに確認のご返信をいただけますでしょうか。",
            "締切日は今週の金曜日です。よろしくお願いします。",
            "設計書を明日10時までに提出してください。",
            "契約書の締切は9月1日厳守でお願いいたします。",
            "明日中にテスト結果を報告してください。",
            "水曜日までに請求書を送付願います。",
            "本件の対応は今週中にお願いいたします。",
            "明日の夕方までに確認作業を完了してください。"
        )

    @Test
    fun `Japanese positive fixtures are accepted`() {
        for (fixture in japanesePositiveFixtures) {
            val result = detector.detect(fixture)
            assertTrue(
                "Expected Japanese positive fixture to be accepted: '$fixture', result: $result",
                result.accepted
            )
        }
    }

    // ==========================================
    // 6. JAPANESE NEGATIVE FIXTURES (>= 10)
    // ==========================================
    private val japaneseNegativeFixtures =
        listOf(
            "社内イベントは8月28日に開催されます。",
            "認証コードは839201です。",
            "おはようございます。今日もよろしくお願いします。",
            "昨日はお疲れ様でした。",
            "ご注文の商品を発送いたしました。",
            "来週は夏季休暇をいただきます。",
            "東京オフィスでお待ちしております。",
            "ランチに行きませんか？",
            "500円の支払いを受信しました。",
            "昨日の会議は15時に終了しました。"
        )

    @Test
    fun `Japanese negative fixtures are rejected`() {
        for (fixture in japaneseNegativeFixtures) {
            val result = detector.detect(fixture)
            assertFalse(
                "Expected Japanese negative fixture to be rejected: '$fixture', result: $result",
                result.accepted
            )
        }
    }

    // ==========================================
    // 7. MIXED-LANGUAGE / LONG / EDGE FIXTURES (>= 10)
    // ==========================================
    private val mixedAndEdgeFixtures =
        listOf(
            // Mixed VN-EN positive
            Pair(
                "@channel mọi người chú ý, deadline submit sprint report là 17h Friday nhé!",
                true
            ),
            // Mixed JA-EN positive
            Pair(
                "Project release schedule: 8月25日までにPlease finish review.",
                true
            ),
            // Long message with a deadline embedded positive
            Pair(
                """Hi all, regarding our discussion on the new architecture design and database schema:
                We have reviewed the requirements from the client and prepared the preliminary specifications.
                Please review the attached document and submit your feedback before tomorrow 5pm.
                Thank you!
                """.trimIndent(),
                true
            ),
            // Long conversation quote without deadline negative
            Pair(
                """Hello team,
                Here are the meeting notes from yesterday's retrospective.
                We discussed various topics including tooling, productivity, and team lunch.
                Looking forward to our next sync.
                """.trimIndent(),
                false
            ),
            // Standalone OTP numeric string with keyword negative
            Pair(
                "Mã OTP xác thực đăng nhập DeadlineHub của bạn là 582910. Mã này có hiệu lực trong 5 phút.",
                false
            ),
            // Date-only announcement positive date pattern but no action/constraint negative
            Pair(
                "Thông báo lịch nghỉ lễ Quốc khánh từ ngày 01/09/2026 đến hết ngày 03/09/2026.",
                false
            ),
            // Truncated notification positive
            Pair(
                "@Huy deadline nộp bài 17h mai...",
                true
            ),
            // Mixed VN-JA positive
            Pair(
                "Hạn nộp tài liệu là 明日12時 nhé bạn.",
                true
            ),
            // General polite chat negative
            Pair(
                "Anh ơi hôm nay anh rảnh không, em nhờ chút việc nhỏ với ạ.",
                false
            ),
            // Direct request with time positive
            Pair(
                "@Linh nhờ bạn gửi lại file excel trước 11h trưa nay nha.",
                true
            )
        )

    @Test
    fun `Mixed language, long messages, and edge fixtures match expected decisions`() {
        for ((fixture, expected) in mixedAndEdgeFixtures) {
            val result = detector.detect(fixture)
            if (expected) {
                assertTrue(
                    "Expected positive decision for '$fixture', result: $result",
                    result.accepted
                )
            } else {
                assertFalse(
                    "Expected negative decision for '$fixture', result: $result",
                    result.accepted
                )
            }
        }
    }
}
