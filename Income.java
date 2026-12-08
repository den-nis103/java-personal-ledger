import java.time.LocalDate;

// 수입 내역을 표현하는 자식 클래스이다
public class Income extends Transaction {
    public Income(int id, LocalDate date, String category, int amount, String memo) {
        super(id, date, category, amount, memo);
    }

    @Override
    public String getType() {
        return "수입";
    }

    @Override
    public int getSignedAmount() {
        return getAmount();
    }
}