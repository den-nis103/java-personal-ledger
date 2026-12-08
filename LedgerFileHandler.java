import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// CSV 파일 저장과 불러오기를 전담하는 입출력 클래스이다
public class LedgerFileHandler {
    private final String filePath;

    public LedgerFileHandler(String filePath) {
        this.filePath = filePath;
    }

    // 프로그램 시작 시 CSV 파일에서 기존 내역을 읽어온다
    public List<Transaction> loadTransactions() {
        List<Transaction> list = new ArrayList<>();
        File file = new File(filePath);

        // 파일이 아직 없으면 빈 리스트를 반환한다
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    if (line.startsWith("ID,")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }

                Transaction t = parseCsvLine(line);
                if (t != null) {
                    list.add(t);
                }
            }
        } catch (IOException e) {
            System.out.println("[오류] 데이터를 불러오는 중 파일 오류가 발생했습니다: " + e.getMessage());
        }
        return list;
    }

    // CSV 한 줄을 파싱하여 Income 또는 Expense 객체로 변환한다
    private Transaction parseCsvLine(String line) {
        String[] parts = line.split(",", 6);
        if (parts.length < 6) {
            return null;
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String type = parts[1].trim();
            LocalDate date = LocalDate.parse(parts[2].trim());
            String category = parts[3].trim();
            int amount = Integer.parseInt(parts[4].trim());
            String memo = parts[5].trim();

            if ("수입".equals(type)) {
                return new Income(id, date, category, amount, memo);
            } else if ("지출".equals(type)) {
                return new Expense(id, date, category, amount, memo);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            System.out.println("[경고] 손상된 데이터 행을 건너뜁니다: " + line);
        }
        return null;
    }

    // 전체 거래 내역을 CSV 파일에 덮어써서 저장한다
    public void saveTransactions(List<Transaction> transactions) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            bw.write("ID,구분,날짜,카테고리,금액,메모");
            bw.newLine();

            for (Transaction t : transactions) {
                bw.write(t.toCsvRow());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("[오류] 파일 저장에 실패했습니다: " + e.getMessage());
        }
    }
}