import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 가계부 내역의 CRUD, 검색, 통계 분석을 관리하는 핵심 로직 클래스이다
public class LedgerManager {
    private final ArrayList<Transaction> transactions;
    private final LedgerFileHandler fileHandler;
    private int nextId;

    public LedgerManager(String filePath) {
        this.fileHandler = new LedgerFileHandler(filePath);
        this.transactions = new ArrayList<>(fileHandler.loadTransactions());
        this.nextId = calculateNextId();
    }

    // 기존 내역 중 가장 큰 ID를 찾아 다음 부여할 ID를 계산한다
    private int calculateNextId() {
        int maxId = 0;
        for (Transaction t : transactions) {
            if (t.getId() > maxId) {
                maxId = t.getId();
            }
        }
        return maxId + 1;
    }

    // 새로운 수입 또는 지출 내역을 등록하고 파일에 저장한다
    public Transaction addTransaction(String type, LocalDate date, String category, int amount, String memo) {
        Transaction transaction;
        if ("수입".equals(type)) {
            transaction = new Income(nextId++, date, category, amount, memo);
        } else {
            transaction = new Expense(nextId++, date, category, amount, memo);
        }
        transactions.add(transaction);
        fileHandler.saveTransactions(transactions);
        return transaction;
    }

    // 날짜 오름차순으로 정렬된 전체 거래 내역을 반환한다
    public List<Transaction> getAllTransactions() {
        List<Transaction> sorted = new ArrayList<>(transactions);
        sorted.sort(Comparator.comparing(Transaction::getDate).thenComparingInt(Transaction::getId));
        return sorted;
    }

    // ID로 특정 거래 내역을 검색한다
    public Transaction findById(int id) {
        for (Transaction t : transactions) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    // 기존 거래 내역의 구분, 날짜, 카테고리, 금액, 메모를 수정하고 저장한다
    public boolean updateTransaction(int id, String newType, LocalDate newDate,
                                     String newCategory, int newAmount, String newMemo) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == id) {
                Transaction updated;
                if ("수입".equals(newType)) {
                    updated = new Income(id, newDate, newCategory, newAmount, newMemo);
                } else {
                    updated = new Expense(id, newDate, newCategory, newAmount, newMemo);
                }
                transactions.set(i, updated);
                fileHandler.saveTransactions(transactions);
                return true;
            }
        }
        return false;
    }

    // ID에 해당하는 거래 내역을 삭제하고 파일에 반영한다
    public boolean deleteTransaction(int id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == id) {
                transactions.remove(i);
                fileHandler.saveTransactions(transactions);
                return true;
            }
        }
        return false;
    }

    // 카테고리 키워드가 포함된 거래 내역을 검색한다
    public List<Transaction> searchByCategory(String keyword) {
        List<Transaction> result = new ArrayList<>();
        String target = keyword.trim().toLowerCase();

        for (Transaction t : transactions) {
            if (t.getCategory().toLowerCase().contains(target)) {
                result.add(t);
            }
        }
        result.sort(Comparator.comparing(Transaction::getDate).thenComparingInt(Transaction::getId));
        return result;
    }

    // 특정 연월(YYYY-MM)에 해당하는 거래 내역을 검색한다
    public List<Transaction> searchByMonth(String yearMonth) {
        List<Transaction> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (Transaction t : transactions) {
            if (t.getDate().format(formatter).equals(yearMonth)) {
                result.add(t);
            }
        }
        result.sort(Comparator.comparing(Transaction::getDate).thenComparingInt(Transaction::getId));
        return result;
    }

    // 특정 연월의 총수입, 총지출, 잔액을 HashMap으로 집계하여 반환한다
    public Map<String, Integer> getMonthlySummary(String yearMonth) {
        Map<String, Integer> summary = new HashMap<>();
        int totalIncome = 0;
        int totalExpense = 0;

        for (Transaction t : searchByMonth(yearMonth)) {
            if ("수입".equals(t.getType())) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
            }
        }

        summary.put("총수입", totalIncome);
        summary.put("총지출", totalExpense);
        summary.put("잔액", totalIncome - totalExpense);
        return summary;
    }

    // 특정 연월(또는 전체)의 카테고리별 합계를 HashMap으로 집계하여 반환한다
    public Map<String, Integer> getCategoryStats(String yearMonth, String type) {
        Map<String, Integer> categoryMap = new HashMap<>();
        List<Transaction> targetList = (yearMonth == null || yearMonth.isEmpty())
                ? transactions
                : searchByMonth(yearMonth);

        for (Transaction t : targetList) {
            if (t.getType().equals(type)) {
                categoryMap.put(t.getCategory(),
                        categoryMap.getOrDefault(t.getCategory(), 0) + t.getAmount());
            }
        }
        return categoryMap;
    }

    // 기능 테스트 및 시연을 위한 샘플 데이터를 일괄 추가한다
    public void loadSampleData() {
        addTransaction("수입", LocalDate.of(2026, 11, 1), "급여", 900000, "11월 아르바이트 급여");
        addTransaction("지출", LocalDate.of(2026, 11, 4), "식비", 11000, "점심 제육덮밥");
        addTransaction("지출", LocalDate.of(2026, 11, 9), "교통", 55000, "대중교통 정기 이용권");
        addTransaction("지출", LocalDate.of(2026, 11, 16), "쇼핑", 49000, "가을 맨투맨 구매");
        addTransaction("지출", LocalDate.of(2026, 11, 22), "공과금", 45000, "휴대폰 통신비");
        addTransaction("수입", LocalDate.of(2026, 12, 1), "급여", 900000, "12월 아르바이트 급여");
        addTransaction("수입", LocalDate.of(2026, 12, 2), "용돈", 150000, "월 용돈");
        addTransaction("지출", LocalDate.of(2026, 12, 3), "식비", 22000, "저녁 치킨 배달");
        addTransaction("지출", LocalDate.of(2026, 12, 5), "카페/간식", 6500, "아메리카노 및 편의점 간식");
        addTransaction("지출", LocalDate.of(2026, 12, 7), "문화/여가", 15000, "영화 관람 및 OTT 구독");
    }
}