import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// 콘솔 UI 및 사용자 입력 예외 처리를 담당하는 메인 실행 클래스이다
public class Main {
    private static final String FILE_PATH = "ledger.csv";
    private static final Scanner scanner = new Scanner(System.in);
    private static final DecimalFormat df = new DecimalFormat("#,###");
    private static LedgerManager manager;

    public static void main(String[] args) {
        manager = new LedgerManager(FILE_PATH);
        System.out.println("============================================================");
        System.out.println("              개인 가계부 관리 프로그램 (Personal Ledger)");
        System.out.println("============================================================");
        System.out.println("[안내] 저장 파일(" + FILE_PATH + ") 로드 완료 (현재 "
                + manager.getAllTransactions().size() + "건)");

        while (true) {
            printMenu();
            int choice = readInt("메뉴 번호를 선택하세요: ");

            switch (choice) {
                case 1:
                    handleAdd();
                    break;
                case 2:
                    handleViewAll();
                    break;
                case 3:
                    handleUpdate();
                    break;
                case 4:
                    handleDelete();
                    break;
                case 5:
                    handleSearch();
                    break;
                case 6:
                    handleStatistics();
                    break;
                case 7:
                    manager.loadSampleData();
                    System.out.println("[완료] 테스트용 샘플 데이터 9건이 추가 및 저장되었습니다.");
                    break;
                case 0:
                    System.out.println("[종료] 모든 변경사항이 " + FILE_PATH + "에 저장되었습니다. 프로그램을 종료합니다.");
                    scanner.close();
                    return;
                default:
                    System.out.println("[경고] 0~7 사이의 올바른 메뉴 번호를 입력하세요.");
            }
        }
    }

    // 메인 메뉴를 콘솔에 출력한다
    private static void printMenu() {
        System.out.println("\n------------------------------------------------------------");
        System.out.println(" 1. 수입/지출 내역 등록");
        System.out.println(" 2. 전체 내역 조회");
        System.out.println(" 3. 내역 수정 (ID 선택)");
        System.out.println(" 4. 내역 삭제 (ID 선택)");
        System.out.println(" 5. 조건 검색 (카테고리별 / 월별)");
        System.out.println(" 6. 월별 합계 및 카테고리별 통계 분석");
        System.out.println(" 7. 테스트용 샘플 데이터 추가");
        System.out.println(" 0. 프로그램 종료");
        System.out.println("------------------------------------------------------------");
    }

    // 1. 수입 또는 지출 내역을 입력받아 등록한다
    private static void handleAdd() {
        System.out.println("\n[1. 수입/지출 내역 등록]");
        String type = readType();
        LocalDate date = readDate("날짜 입력 (YYYY-MM-DD, 오늘 날짜는 Enter): ", true);
        String category = selectCategory(type);
        int amount = readPositiveInt("금액 입력 (원): ");
        System.out.print("메모 입력 (생략 시 Enter): ");
        String memo = scanner.nextLine().trim();
        if (memo.isEmpty()) {
            memo = "-";
        }

        Transaction created = manager.addTransaction(type, date, category, amount, memo);
        System.out.println("[등록 완료] " + created);
    }

    // 2. 저장된 전체 내역을 표 형식으로 출력한다
    private static void handleViewAll() {
        System.out.println("\n[2. 전체 가계부 내역 조회]");
        List<Transaction> list = manager.getAllTransactions();
        printTransactionTable(list);
    }

    // 3. ID를 기준으로 기존 거래 내역을 수정한다
    private static void handleUpdate() {
        System.out.println("\n[3. 가계부 내역 수정]");
        List<Transaction> list = manager.getAllTransactions();
        if (list.isEmpty()) {
            System.out.println("[안내] 수정할 거래 내역이 없습니다.");
            return;
        }
        printTransactionTable(list);

        int id = readInt("수정할 내역의 ID를 입력하세요: ");
        Transaction target = manager.findById(id);
        if (target == null) {
            System.out.println("[오류] ID " + id + "번에 해당하는 내역이 존재하지 않습니다.");
            return;
        }

        System.out.println("선택된 내역: " + target);
        String newType = readType();
        LocalDate newDate = readDate("새 날짜 입력 (YYYY-MM-DD, 오늘 날짜는 Enter): ", true);
        String newCategory = selectCategory(newType);
        int newAmount = readPositiveInt("새 금액 입력 (원): ");
        System.out.print("새 메모 입력 (생략 시 Enter): ");
        String newMemo = scanner.nextLine().trim();
        if (newMemo.isEmpty()) {
            newMemo = "-";
        }

        if (manager.updateTransaction(id, newType, newDate, newCategory, newAmount, newMemo)) {
            System.out.println("[수정 완료] ID " + id + "번 내역이 업데이트되었습니다.");
        }
    }

    // 4. ID를 기준으로 기존 거래 내역을 삭제한다
    private static void handleDelete() {
        System.out.println("\n[4. 가계부 내역 삭제]");
        List<Transaction> list = manager.getAllTransactions();
        if (list.isEmpty()) {
            System.out.println("[안내] 삭제할 거래 내역이 없습니다.");
            return;
        }
        printTransactionTable(list);

        int id = readInt("삭제할 내역의 ID를 입력하세요: ");
        Transaction target = manager.findById(id);
        if (target == null) {
            System.out.println("[오류] ID " + id + "번에 해당하는 내역이 존재하지 않습니다.");
            return;
        }

        System.out.println("삭제 대상: " + target);
        System.out.print("정말 삭제하시겠습니까? (Y/N): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("Y")) {
            manager.deleteTransaction(id);
            System.out.println("[삭제 완료] ID " + id + "번 내역이 삭제되었습니다.");
        } else {
            System.out.println("[취소] 삭제가 취소되었습니다.");
        }
    }

    // 5. 카테고리별 또는 월별 조건 검색을 처리한다
    private static void handleSearch() {
        System.out.println("\n[5. 조건 검색]");
        System.out.println(" 1. 카테고리별 검색");
        System.out.println(" 2. 월별 검색 (YYYY-MM)");
        int subChoice = readInt("검색 방식을 선택하세요: ");

        if (subChoice == 1) {
            System.out.print("검색할 카테고리 키워드를 입력하세요 (예: 식비, 급여): ");
            String keyword = scanner.nextLine().trim();
            if (keyword.isEmpty()) {
                System.out.println("[경고] 검색어를 입력해야 합니다.");
                return;
            }
            List<Transaction> result = manager.searchByCategory(keyword);
            System.out.println("\n[검색 결과 - 카테고리: '" + keyword + "']");
            printTransactionTable(result);
        } else if (subChoice == 2) {
            String yearMonth = readYearMonth("검색할 연월을 입력하세요 (YYYY-MM): ");
            List<Transaction> result = manager.searchByMonth(yearMonth);
            System.out.println("\n[검색 결과 - 기간: " + yearMonth + "]");
            printTransactionTable(result);
        } else {
            System.out.println("[경고] 1 또는 2를 선택하세요.");
        }
    }

    // 6. 월별 총수입·총지출·잔액 및 카테고리별 통계 분석을 출력한다
    private static void handleStatistics() {
        System.out.println("\n[6. 월별 합계 및 카테고리별 통계]");
        if (manager.getAllTransactions().isEmpty()) {
            System.out.println("[안내] 분석할 데이터가 없습니다. 먼저 내역을 등록하세요.");
            return;
        }

        String yearMonth = readYearMonth("통계를 조회할 연월을 입력하세요 (YYYY-MM): ");
        Map<String, Integer> summary = manager.getMonthlySummary(yearMonth);

        int totalIncome = summary.get("총수입");
        int totalExpense = summary.get("총지출");
        int balance = summary.get("잔액");

        System.out.println("\n==================== [" + yearMonth + " 월별 요약] ====================");
        System.out.printf(" • 총 수입 : +%12s원\n", df.format(totalIncome));
        System.out.printf(" • 총 지출 : -%12s원\n", df.format(totalExpense));
        System.out.printf(" • 월 잔액 :  %12s원\n", (balance >= 0 ? "+" : "") + df.format(balance));

        System.out.println("\n-------------------- [카테고리별 지출 통계] --------------------");
        Map<String, Integer> expenseStats = manager.getCategoryStats(yearMonth, "지출");
        if (expenseStats.isEmpty()) {
            System.out.println(" 해당 월에 등록된 지출 내역이 없습니다.");
        } else {
            List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(expenseStats.entrySet());
            sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            for (Map.Entry<String, Integer> entry : sortedEntries) {
                double ratio = (totalExpense > 0) ? (entry.getValue() * 100.0 / totalExpense) : 0.0;
                System.out.printf(" • %-10s : %12s원 (%.1f%%)\n",
                        entry.getKey(), df.format(entry.getValue()), ratio);
            }
        }
        System.out.println("================================================================");
    }

    // 거래 내역 리스트를 정렬된 표 형태로 출력한다
    private static void printTransactionTable(List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println("[안내] 표시할 거래 내역이 없습니다.");
            return;
        }

        int incomeSum = 0;
        int expenseSum = 0;
        System.out.println("==========================================================================");
        System.out.printf("%-4s | %-4s | %-10s | %-8s | %13s | %s\n",
                "ID", "구분", "날짜", "카테고리", "금액", "메모");
        System.out.println("--------------------------------------------------------------------------");

        for (Transaction t : list) {
            System.out.println(t);
            if ("수입".equals(t.getType())) {
                incomeSum += t.getAmount();
            } else {
                expenseSum += t.getAmount();
            }
        }
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("조회 건수: %d건 | 수입 합계: +%s원 | 지출 합계: -%s원 | 순합계: %s원\n",
                list.size(), df.format(incomeSum), df.format(expenseSum),
                df.format(incomeSum - expenseSum));
        System.out.println("==========================================================================");
    }

    // 수입 또는 지출 구분을 안전하게 입력받는다
    private static String readType() {
        while (true) {
            System.out.print("구분 선택 (1. 수입 / 2. 지출): ");
            String input = scanner.nextLine().trim();
            if ("1".equals(input) || "수입".equals(input)) {
                return "수입";
            } else if ("2".equals(input) || "지출".equals(input)) {
                return "지출";
            }
            System.out.println("[경고] 1(수입) 또는 2(지출)를 입력하세요.");
        }
    }

    // 구분에 따른 추천 카테고리를 보여주고 직접 입력도 허용한다
    private static String selectCategory(String type) {
        String[] presets = "수입".equals(type)
                ? new String[]{"급여", "용돈", "장학금", "기타"}
                : new String[]{"식비", "교통", "쇼핑", "문화/여가", "공과금", "기타"};

        System.out.print("추천 카테고리 [");
        for (int i = 0; i < presets.length; i++) {
            System.out.print((i + 1) + "." + presets[i] + (i < presets.length - 1 ? ", " : ""));
        }
        System.out.println("]");

        while (true) {
            System.out.print("번호 선택 또는 카테고리 직접 입력: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("[경고] 카테고리를 비워둘 수 없습니다.");
                continue;
            }
            try {
                int idx = Integer.parseInt(input);
                if (idx >= 1 && idx <= presets.length) {
                    return presets[idx - 1];
                }
            } catch (NumberFormatException ignored) {
                // 숫자가 아니면 사용자가 직접 입력한 카테고리명으로 처리한다
            }
            return input;
        }
    }

    // 정수를 예외 처리하여 입력받는다
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[경고] 유효한 숫자를 입력하세요.");
            }
        }
    }

    // 0보다 큰 양의 정수 금액을 입력받는다
    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("[경고] 금액은 1원 이상이어야 합니다.");
        }
    }

    // YYYY-MM-DD 형식의 날짜를 예외 처리하여 입력받는다
    private static LocalDate readDate(String prompt, boolean allowTodayDefault) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (allowTodayDefault && input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("[경고] 날짜 형식이 올바르지 않습니다. (예: 2026-12-06)");
            }
        }
    }

    // YYYY-MM 형식의 연월을 예외 처리하여 입력받는다
    private static String readYearMonth(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                YearMonth.parse(input);
                return input;
            } catch (DateTimeParseException e) {
                System.out.println("[경고] 연월 형식이 올바르지 않습니다. (예: 2026-12)");
            }
        }
    }
}