package com.meat.trace;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Collections;
import java.util.Set;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class MeatTraceApp {
    public static void main(String[] args) {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("user-agent=Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        options.addArguments("--window-size=1920,1080");

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            // 1. 분석하신 다이렉트 URL로 바로 접속
            String traceNo = "002190150255";
            String directUrl = "https://www.ekape.or.kr/kapecp/oneservicemng/oneSrvcMng/combineSearchOne.do?searchKeyword=" + traceNo;

            driver.get(directUrl);
            System.out.println("상세 페이지 다이렉트 접속 완료: " + traceNo);

            // 1. '도축검사정보' 탭 클릭 (ID: _tab2)
            // wait를 사용하여 요소가 나타날 때까지 기다린 후 클릭합니다.
            WebElement slaughterTab = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("_tab2")
            ));
            slaughterTab.click();
            System.out.println("도축검사정보 탭(_tab2) 클릭 완료");
            Thread.sleep(2000); // 탭 내용이 렌더링될 시간 대기

            // 3. '열람용 도축검사증명서 보기' 버튼 클릭
            WebElement viewBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[contains(text(), '열람용 도축검사증명서 보기')]")
            ));
            viewBtn.click();
            System.out.println("증명서 보기 버튼 클릭! 팝업을 대기합니다.");
            Thread.sleep(5000);


            // 1. 모든 창 핸들(ID) 가져오기
            String mainWindowHandle = driver.getWindowHandle();
            Set<String> allHandles = driver.getWindowHandles();

            // 2. 리포트 팝업창으로 제어권 전환
            for (String handle : allHandles) {
                if (!handle.equals(mainWindowHandle)) {
                    driver.switchTo().window(handle);
                    System.out.println("리포트 팝업창으로 전환 성공!");
                    break;
                }
            }

            // 3. 리포트 로딩 대기 및 화면 최대화
            Thread.sleep(5000); // 리포트가 완전히 그려질 때까지 넉넉히 대기
            driver.manage().window().maximize();

            try {
                // 1. 드롭다운 요소(Select 태그) 찾기
                // 이미지상 위치를 볼 때 id가 'zoomMode'나 'pageWidth' 등일 확률이 높습니다.
                // 만약 ID를 모른다면 CSS Selector로 'WholePage' 텍스트를 가진 옵션을 찾습니다.
                WebElement zoomSelectElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//select[option[text()='WholePage']]")
                ));

                // 2. Select 객체로 변환하여 'WholePage' 선택
                Select zoomSelect = new Select(zoomSelectElement);
                zoomSelect.selectByVisibleText("WholePage");

                System.out.println("페이지 비율을 'WholePage'로 변경했습니다.");

                // 3. 화면이 조정될 시간을 잠시 대기
                Thread.sleep(2000);

                // 4. 이제 스크린샷을 찍으면 문서 전체가 한 화면에 들어온 상태로 저장됩니다.
                java.io.File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                String fileName = "WholePage_Report_002190150255.png";
                java.nio.file.Files.copy(screenshot.toPath(), java.nio.file.Paths.get(fileName), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            } catch (Exception e) {
                System.out.println("드롭다운 선택 중 오류 발생: " + e.getMessage());
                // 만약 일반적인 Select 태그가 아니라면 클릭 이벤트를 직접 보내야 할 수도 있습니다.
            }

            // 파일명을 번호와 시간을 조합해 유니크하게 만듭니다.
            String resultFileName = "Slaughter_Report_002190150255.png";

            // 4. 스크린샷 찍기 (java.io.File 임포트 확인!)
            try {
                java.io.File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

                // 현재 프로젝트 폴더에 저장
                java.nio.file.Files.copy(screenshot.toPath(),
                        java.nio.file.Paths.get(resultFileName),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                System.out.println("증명서 저장 완료: " + resultFileName);
                System.out.println("저장 위치: " + new java.io.File(resultFileName).getAbsolutePath());

            } catch (Exception e) {
                System.err.println("스크린샷 저장 중 오류 발생: " + e.getMessage());
            }

            try {
                File inputFile = new File(resultFileName);
                BufferedImage fullImage = ImageIO.read(inputFile);
                int width = fullImage.getWidth();
                int height = fullImage.getHeight();

                // 1. 메뉴바 강제 제외 (이미지 상단을 보면 메뉴바가 약 15% 정도 차지합니다)
                // 위에서부터 150픽셀 정도는 아예 무시하고 스캔 시작
                int startY = 150;

                int minX = width, minY = height, maxX = 0, maxY = 0;
                boolean found = false;

                // 2. 전체 픽셀을 돌며 '진짜 흰색'에 가까운 영역의 최소/최대 좌표를 찾습니다.
                for (int y = startY; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int rgb = fullImage.getRGB(x, y);
                        int r = (rgb >> 16) & 0xFF;
                        int g = (rgb >> 8) & 0xFF;
                        int b = rgb & 0xFF;

                        // 배경(회색)은 보통 r,g,b 값이 240 근처입니다.
                        // 순수한 흰색(255)에 아주 가까운 것들만 문서로 간주합니다.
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
                    // 여백을 10픽셀 정도 넉넉히 줍니다.
                    minX = Math.max(0, minX - 10);
                    minY = Math.max(startY, minY - 10);
                    maxX = Math.min(width, maxX + 10);
                    maxY = Math.min(height, maxY + 10);

                    int croppedWidth = maxX - minX;
                    int croppedHeight = maxY - minY;

                    // 3. 잘라내기 수행
                    BufferedImage croppedImage = fullImage.getSubimage(minX, minY, croppedWidth, croppedHeight);

                    String finalFileName = "Clean_Proof_" + traceNo + ".png";
                    ImageIO.write(croppedImage, "png", new File(finalFileName));

                    System.out.println("정제 완료! 파일명: " + finalFileName);
                } else {
                    System.out.println("문서 영역을 찾지 못해 원본을 유지합니다.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 결과 확인을 위해 잠시 유지 후 종료하려면 아래 주석 해제
            // driver.quit();
        }
    }
}