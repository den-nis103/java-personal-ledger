import java.time.LocalDate;

// 지출 내역을 표현하는 자식 클래스이다
public class Expense extends Transaction {
    public Expense(int id, LocalDate date, String category, int amount, String memo) {
        super(id, date, category, amount, memo);
    }

    @Override
    public String getType() {
        return "지출";
    }

    @Override
    public int getSignedAmount() {
        return -getAmount();
    }
}