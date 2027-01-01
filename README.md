# 年度利息計算機

使用 JavaFX 製作的年度利息計算器，可輸入存入金額與年利率，選擇單利或複利，並查看每一年的預期收益。

## 功能

- 輸入存入金額與年利率
- 切換單利或複利
- 使用滑桿選擇 1 到 30 年
- 顯示每年利息、期末總金額及累計利息
- 檢查無效或超出範圍的輸入

## 使用技術

- Java 17
- JavaFX 17
- Maven
- Apache NetBeans

## 專案資料夾

```text
年度利息計算機/
├─ src/
│  └─ main/
│     ├─ java/
│     │  ├─ module-info.java
│     │  └─ tw/ji3ap7/interestcalculator/InterestCalculatorApp.java
│     └─ resources/style.css
├─ screenshots/       執行畫面截圖
├─ nbactions.xml      NetBeans 的 JavaFX Run 設定
├─ pom.xml            Maven 與 JavaFX 設定
└─ README.md
```

## 在 NetBeans 執行

1. 開啟 Apache NetBeans，選擇「File」→「Open Project」。
2. 選取這個 `年度利息計算機` 資料夾。
3. 等待 Maven 第一次下載 JavaFX 套件。
4. 對專案按右鍵選「Run」，或按工具列綠色播放鍵。
5. JavaFX 視窗開著時，NetBeans 顯示 `running` 是正常的；關閉計算器視窗後執行才會結束。

第一次執行需要網路下載 JavaFX 相依套件。

## 計算方式

- 單利：每年以原始存入金額計算利息。
- 複利：每年將利息加入金額，下一年以累積後的金額計算利息。

此程式為固定年利率的數學試算，不代表實際投資報酬；顯示金額四捨五入至小數點後兩位。

## 操作影片

（請將你錄製的操作影片連結貼在這裡。）

## 執行畫面

請將程式截圖放入 `screenshots` 資料夾，再於此處加入圖片，例如：

```markdown
![年度利息計算器執行畫面](screenshots/app.png)
```

## 上傳到 GitHub

建立或開啟你要使用的 GitHub repository，再將本資料夾中的專案檔案上傳。請不要上傳 `target` 建置資料夾；`.gitignore` 已將它排除。
