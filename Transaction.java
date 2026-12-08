import java.text.DecimalFormat;
import java.time.LocalDate;

// 수입과 지출 내역의 공통 속성과 동작을 정의하는 추상 부모 클래스이다
public abstract class Transaction {
    private int id;
    private LocalDate date;
    private String category;
    private int amount;
    private String memo;

    public Transaction(int id, LocalDate date, String category, int amount, String memo) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.amount = amount;
        this.memo = memo;
    }

    // 거래 유형("수입" 또는 "지출")을 반환하는 추상 메서드이다
    public abstract String getType();

    // 잔액 계산을 위해 부호가 반영된 금액을 반환하는 추상 메서드이다
    public abstract int getSignedAmount();

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    // CSV 파일 저장용 한 줄 문자열로 변환한다
    public String toCsvRow() {
        String safeMemo = (memo == null || memo.trim().isEmpty()) ? "-" : memo.replace(",", ";");
        return id + "," + getType() + "," + date + "," + category + "," + amount + "," + safeMemo;
    }

    // 콘솔 표 출력을 위해 포맷팅된 문자열을 반환한다
    @Override
    public String toString() {
        DecimalFormat df = new DecimalFormat("#,###");
        String sign = getType().equals("수입") ? "+" : "-";
        return String.format("%-4d | %-4s | %-10s | %-8s | %12s원 | %s",
                id, getType(), date, category, sign + df.format(amount), memo);
    }
}