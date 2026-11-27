# EAP Manager

JBoss / WildFly EAP の起動・停止、複数 WAR プロジェクトのビルドとデプロイを、Java Swing + FlatLaf の GUI から操作するツールです。

## できること

- EAP の起動 / デバッグ起動 / 停止（`standalone --debug` と `jboss-cli`）。稼働中は管理ポートから PID を表示（クリックでコピー）
- メイン画面（および EAP 設定）の **コンソールウィンドウで起動**（GUI 専用。オンだと別コンソールで `standalone` を起動し、サーバログはそちらに表示。VS Code の `tasks.json` には出さない）
- PID 取得時に **JVM ログを出力**（スレッドダンプ / ヒープヒストグラム / ヒープダンプを選択可）。`%USERPROFILE%\.eap-management\jvm-dumps\` へ保存し、**JVMログフォルダを開く** で参照
- ManagementRealm 用の管理ユーザ / パスワードは任意。両方そろっているときだけ jboss-cli に付け、空なら認証なし（パスワードは VS Code の `settings.json` には出さない）
- EAP 設定の **管理ユーザを作成** で `add-user` を実行し、管理コンソール用ユーザを作成・更新
- 選択プロジェクトへ VS Code 用 `launch.json`（Attach to EAP）と `tasks.json`（GUI と同じ起動 / 停止 / ビルド / デプロイ / アンデプロイ。パスは `settings.json` の `eap.*` を `${config:eap.home}` で参照）を出力
- 複数 WAR プロジェクトの登録・編集・削除
- 選択した WAR のビルド（Maven / Gradle をプロジェクトごとに選択。既定コマンドはツールに応じて切替）
- 選択した WAR のデプロイ / ビルド＋デプロイ（「既存の WAR を削除する」がオンなら既存 WAR をアンデプロイしてから配置）
- 共通 / プロジェクト単位の環境変数管理
- ライト / ダークテーマ

設定は `%USERPROFILE%\.eap-management\config.json` に保存されます。

## 必要環境

- Java 21+
- Maven 3.9+（ビルド時）
- 操作対象の JBoss EAP / WildFly
- WAR プロジェクト側のビルドツール（Maven または Gradle。Gradle は Wrapper 推奨）
- Gradle 動作確認用サンプル: [`samples/gradle-war-sample`](samples/gradle-war-sample)

## 起動方法

```bat
run.bat
```

または:

```bat
mvn -DskipTests package
java -jar target\eap-manager.jar
```

開発時:

```bat
mvn -q exec:java
```

## 使い方

1. メニューの **設定 → EAP 設定** で EAP ホーム（例: `C:\opt\jboss-eap-7.4`）を指定します。管理ユーザ / パスワードは任意です。ローカル認証のままなら空で構いません。認証が必要なときだけ入力し、必要なら **管理ユーザを作成** で EAP に登録します。再起動ボタン右の **コンソールウィンドウで起動** をオンにすると EAP を別コンソールで起動し、ログは GUI ではなくそのウィンドウに出ます（状態監視・停止は管理ポート経由のまま）。テーマは **表示 → ダークテーマ** から切り替えます。
2. 左の **追加** から WAR プロジェクトを登録します。
   - プロジェクトディレクトリ（`pom.xml` / `build.gradle*` があればビルドツールを初期推定）
   - ビルドツール（Maven / Gradle）
   - ビルドコマンド（Maven 既定: `mvn -DskipTests package`、Gradle 既定: `gradlew(.bat) build -x test`）
   - WAR パス（Maven: `target/*.war`、Gradle: `build/libs/*.war`）
   - デプロイ名（空なら WAR ファイル名）
   - projectName (launch.json)（空なら Maven は `<artifactId>`、Gradle は `rootProject.name`、なければディレクトリ名）
   - YAML 設定 (-y)（空なら未使用。相対なら `standalone/configuration`。選択中プロジェクトの値が EAP 起動に使われる）
3. 左リストで「デプロイする WAR」を選びます。
4. **起動** で EAP を起動し、**ビルド** / **デプロイ** / **ビルド＋デプロイ** で成果物を配置します。
   既定で **既存の WAR を削除する** がオンです。オフにすると既存のデプロイを残したまま追加配置します。
5. **launch.json を出力** / **tasks.json を出力** で VS Code 用設定を書き出します。タスクの実行から **起動 / デバッグ起動 / 停止 / 再起動 / ビルド / デプロイ / アンデプロイ / ビルド＋デプロイ** を GUI と同じ手順で実行できます。デプロイ方式がディレクトリコピーなら `deployments` へコピーし、jboss-cli なら CLI デプロイします。EAP ホーム、WAR ファイル、ヒープ、ポート、管理ユーザ名は `.vscode/settings.json` の `eap.*` に出し、`tasks.json` からは `${config:eap.home}` / `${config:eap.warFile}` のように参照します。管理パスワードはプロジェクト側には書き出さないため、VS Code から認証付き CLI を使う場合は `settings.json` に手で足すか、GUI から実行してください。

環境変数は画面右側で編集します。

- **共通**: EAP 起動とすべてのビルドに付与
- **選択プロジェクト**: 選択中 WAR のビルドと、その状態での EAP 起動に付与（同名はプロジェクト側が優先）

## デプロイ方式

- **ディレクトリコピー**（既定）: `standalone/deployments` に WAR をコピーします。EAP 停止中でも配置できます。
- **jboss-cli**: 起動中の EAP に `deploy` / `undeploy` します。
