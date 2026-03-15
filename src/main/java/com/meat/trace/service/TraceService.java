package com.meat.trace.service;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Collections;
import java.util.Set;

@Service
public class TraceService {

    public void runTrace(String traceNo) {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");

        // [추가] 화질 개선 핵심 옵션: 기기 배율을 2배로 높임 (레티나 효과)
        options.addArguments("--force-device-scale-factor=2");
        options.addArguments("--high-dpi-support=1");

        // [추가] 폰트가 깨지지 않게 부드럽게 렌더링
        options.addArguments("--disable-font-subpixel-positioning");

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 1. 저장할 경로를 미리 설정
        String uploadDir = "src/main/resources/static/images/";

        try {
            // 경로 폴더가 없으면 생성
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            // 사이트 접속 및 조회 로직 시작
            String directUrl = "https://www.ekape.or.kr/kapecp/oneservicemng/oneSrvcMng/combineSearchOne.do?searchKeyword=" + traceNo;
            driver.get(directUrl);

            // 탭 클릭
            WebElement slaughterTab = wait.until(ExpectedConditions.elementToBeClickable(By.id("_tab2")));
            slaughterTab.click();
            Thread.sleep(1500);

            // 증명서 보기 버튼 클릭
            WebElement viewBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[contains(text(), '열람용 도축검사증명서 보기')]")));
            viewBtn.click();
            Thread.sleep(5000);

            // 팝업창 전환
            String mainWindowHandle = driver.getWindowHandle();
            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(mainWindowHandle)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }

            // WholePage 설정
            WebElement zoomSelectElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//select[option[text()='WholePage']]")));
            new Select(zoomSelectElement).selectByVisibleText("WholePage");
            Thread.sleep(2000);

            // 2. 스크린샷 찍기 (static/images 폴더로 저장)
            String rawFileName = uploadDir + "raw_" + traceNo + ".png";
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), new File(rawFileName).toPath(), StandardCopyOption.REPLACE_EXISTING);

            // 3. 이미지 크롭 작업 시작
            File inputFile = new File(rawFileName);
            BufferedImage fullImage = ImageIO.read(inputFile);
            int width = fullImage.getWidth();
            int height = fullImage.getHeight();

            int startY = 150;
            int minX = width, minY = height, maxX = 0, maxY = 0;
            boolean found = false;

            for (int y = startY; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = fullImage.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    if (r > 250 && g > 250 && b > 250) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                        found = true;
                    }
                }
            }

            if (found) {
                minX = Math.max(0, minX - 10);
                minY = Math.max(startY, minY - 10);
                maxX = Math.min(width, maxX + 10);
                maxY = Math.min(height, maxY + 10);

                BufferedImage croppedImage = fullImage.getSubimage(minX, minY, maxX - minX, maxY - minY);

                // 4. 최종 정제된 이미지 저장 (static/images 폴더로 저장)
                String finalPath = uploadDir + "Clean_Proof_" + traceNo + ".png";
                ImageIO.write(croppedImage, "png", new File(finalPath));

                System.out.println("이미지 저장 완료: " + finalPath);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}