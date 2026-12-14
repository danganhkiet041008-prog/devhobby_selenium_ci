package poly.edu.gundamshop;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

public class PassFailReportListener implements ITestListener {

    private final StringBuilder csvRows = new StringBuilder(
            "TestCaseID,ClassName,MethodName,Parameters,Status,ErrorMessage,DurationMs\n"
    );

    @Override
    public void onTestSuccess(ITestResult result) {
        record(result, "PASS", "");
        System.out.println("[PASS] " + extractTcId(result) + " - " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String err = result.getThrowable() != null ? result.getThrowable().getMessage() : "Assertion failed";
        record(result, "FAIL", err);
        System.err.println("[FAIL] " + extractTcId(result) + " - " + err);
        captureScreenshot(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        record(result, "SKIP", "Skipped");
    }

    @Override
    public void onFinish(ITestContext context) {
        try {
            Path outDir = Paths.get("target");
            Files.createDirectories(outDir);
            File csvFile = outDir.resolve("test-results.csv").toFile();
            try (FileOutputStream fos = new FileOutputStream(csvFile);
                 OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
                 PrintWriter pw = new PrintWriter(osw)) {
                pw.write('\ufeff'); // UTF-8 BOM để Excel hiển thị đúng tiếng Việt
                pw.write(csvRows.toString());
            }
            System.out.println("=== Đã xuất báo cáo PASS/FAIL tại: " + csvFile.getAbsolutePath() + " ===");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String extractTcId(ITestResult result) {
        Object[] params = result.getParameters();
        if (params != null && params.length > 0 && params[0] != null) {
            return params[0].toString();
        }
        return result.getMethod().getMethodName();
    }

    private void record(ITestResult result, String status, String error) {
        String tcId = escapeCsv(extractTcId(result));
        String cls = escapeCsv(result.getTestClass().getRealClass().getSimpleName());
        String method = escapeCsv(result.getMethod().getMethodName());
        String params = escapeCsv(Arrays.toString(result.getParameters()));
        String msg = escapeCsv(error == null ? "" : error.replaceAll("[\\r\\n]+", " "));
        long duration = result.getEndMillis() - result.getStartMillis();

        csvRows.append(String.join(",", tcId, cls, method, params, status, msg, String.valueOf(duration)))
                .append("\n");
    }

    private String escapeCsv(String val) {
        if (val == null) return "\"\"";
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }

    private void captureScreenshot(ITestResult result) {
        Object instance = result.getInstance();
        if (instance instanceof BaseSeleniumTest base && base.driver != null) {
            try {
                Path dir = Paths.get("target", "screenshots");
                Files.createDirectories(dir);
                File src = ((TakesScreenshot) base.driver).getScreenshotAs(OutputType.FILE);
                String name = extractTcId(result).replaceAll("[^a-zA-Z0-9_-]", "_") + ".png";
                Files.copy(src.toPath(), dir.resolve(name), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception ignored) {
            }
        }
    }
}