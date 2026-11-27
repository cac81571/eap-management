# gradle-war-sample

EAP Manager の Gradle 対応を試すための最小 WAR サンプルです。

## ビルド

```bat
gradlew.bat build -x test
```

成果物: `build/libs/gradle-war-sample-1.0.0.war`

## EAP Manager への登録例

| 項目 | 値 |
|------|-----|
| プロジェクトディレクトリ | このフォルダ |
| ビルドツール | Gradle |
| ビルドコマンド | `gradlew.bat build -x test` |
| WAR パス | `build/libs/*.war` |
| projectName (launch.json) | 空なら `gradle-war-sample`（`settings.gradle` の `rootProject.name`） |
| アプリ URL | `/gradle-war-sample/` または `/gradle-war-sample/hello` |
