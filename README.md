# Java Pi Monitor

**センサーが手元になくても動作を確認できる、Java / Linux の温度監視 API**

温度センサーのない開発環境と、温度情報をファイルとして公開する Linux 機器で、同じ監視ロジックを使用することを目的とした小規模なバックエンドプロジェクトです。Java 17 を使用し、温度取得、状態判定、HTTP 応答を分離しています。

`/status` にアクセスすると、その時点の温度（℃）と状態を JSON で返します。固定値による開発用モードと Linux の温度ファイルを読むモードの切り替えが可能です。

## 主な機能

| 機能 | 内容 |
| :--- | :--- |
| 温度取得 | 固定値（デモ）または Linux の温度ファイル |
| 状態判定 | NORMAL / WARNING / CRITICAL の3段階 |
| HTTP API | `/status` で温度と判定を JSON として返す |
| コンテナ | Docker / Docker Compose による実行 |
| 単体テスト | JUnit によるしきい値の境界条件の確認 |

## システム構成

```mermaid
flowchart LR
    F["固定値<br/>FixedTemperatureReader"] --> R["TemperatureReader<br/>共通インターフェース"]
    L["Linux 温度ファイル<br/>LinuxTemperatureReader"] --> R
    R --> H["StatusHandler"]
    H --> E["TemperatureEvaluator<br/>状態判定"]
    E --> H
    H --> A["HTTP /status<br/>JSON"]
```

| 技術 | 用途 |
| :--- | :--- |
| Java 17 | 温度取得・状態判定・HTTP サーバー |
| Gradle Wrapper | ビルド・依存関係管理 |
| JUnit | 状態判定の自動テスト |
| Docker | Ubuntu Jammy ベースの Java 実行環境 |
| Docker Compose | コンテナ実行設定 |

## 設計上の工夫

- **入力元の抽象化**：`TemperatureReader` インターフェースを利用して、固定値と Linux ファイルの読み取り実装を交換できます。
- **判定処理の分離**：`TemperatureEvaluator` は温度のみを入力として扱い、センサーや HTTP サーバーなしで単体テストできます。
- **リクエスト単位の読み取り**：Linux モードでは HTTP リクエストごとに温度ファイルを読み、ミリ℃から ℃ に変換して状態を判定します。
- **環境設定の分離**：環境変数で入力元と Linux 温度ファイルのパスを切り替えます。

## 判定条件

| 温度（℃） | 状態 |
| :--- | :--- |
| 60 未満 | NORMAL |
| 60 以上、80 未満 | WARNING |
| 80 以上 | CRITICAL |

しきい値は開発・動作確認用であり、特定の CPU の安全限界を示すものではありません。

## 実行方法

必要なもの：Java 17（JDK）、Docker（または Docker Desktop）、Docker Compose。

Dockerfile は Gradle が生成した JAR をコピーする構成なので、初回・ソース変更後に先に JAR をビルドします。

```bash
./gradlew clean test jar
docker build -t java-pi-monitor:local .
```

### 1. 固定値によるデモ

```bash
docker run --rm -p 127.0.0.1:8080:8080 \
  -e TEMPERATURE_MODE=fixed java-pi-monitor:local
```

別のターミナルから：

```bash
curl http://127.0.0.1:8080/status
```

応答例：

```json
{"temperature": 72.5, "status": "WARNING"}
```

72.5℃ は固定値のデモであり、実測値ではありません。

### 2. 温度ファイルによる検証例

同じアプリケーションで異なる温度値を判定できることを、Linux の温度ファイルを模したデータで確認できます。固定値モードのコンテナを停止した後、用意したファイルを読み取り専用でマウントします。

```bash
mkdir -p "$HOME/pi-monitor-demo"
printf '59500\n' > "$HOME/pi-monitor-demo/temp"

docker run --rm -p 127.0.0.1:8080:8080 \
  -e TEMPERATURE_MODE=linux \
  -e TEMPERATURE_PATH=/host/thermal/temp \
  --mount "type=bind,source=$HOME/pi-monitor-demo/temp,target=/host/thermal/temp,readonly" \
  java-pi-monitor:local
```

別のターミナルで：

```bash
curl http://127.0.0.1:8080/status
printf '60000\n' > "$HOME/pi-monitor-demo/temp"
curl http://127.0.0.1:8080/status
printf '80000\n' > "$HOME/pi-monitor-demo/temp"
curl http://127.0.0.1:8080/status
```

期待される判定：

| ファイルの内容（ミリ℃） | 温度（℃） | 状態 |
| :--- | :--- | :--- |
| 59500 | 59.5 | NORMAL |
| 60000 | 60.0 | WARNING |
| 80000 | 80.0 | CRITICAL |

この例は模擬ファイルを使用した動作確認手順であり、実際の温度測定ではありません。

### 3. Linux 機器で使用する場合

監視したい CPU の thermal zone が温度をミリ℃単位で公開していることを確認します。例えば、Linux ホストの `/sys/class/thermal/thermal_zone0/temp` をコンテナ側の `/host/thermal/temp` へ読み取り専用でマウントします。

機種によって参照先が異なります。macOS の Docker Desktop 内の Linux 環境から Mac や Raspberry Pi 本体の CPU 温度を直接取得できるとは限りません。

なお、リポジトリには [固定値用 Compose](compose.yaml) と [Linux 用 Compose](src/main/compose.yaml) が含まれています。Linux 用はリポジトリのルートで `docker compose --project-directory "$PWD" -f src/main/compose.yaml config` を使用し、ビルドパスとマウント先を確認してください。既存の Compose は全インターフェースにポートを公開する設定なので、ローカルデモでは上記の loopback 指定を推奨します。

## 動作確認と制約

既存の JUnit テストは、50.0 / 59.9 / 60.0 / 70.0 / 79.9 / 80.0 / 90.0℃ の7ケースを対象としています。2026年8月の保存済みテスト結果では7件すべて通過しています。

本リポジトリは温度取得と状態判定の学習・開発用 API です。連続的な履歴保存、アラート通知、ダッシュボード、認証や TLS は含まれていません。温度ファイル取得失敗時の HTTP エラー応答や実機での長時間運用は別途検証・改善が必要です。Docker コンテナと実機での今回の再検証は行っていません。

## 主な実装ファイル

- [TemperatureReader.java](src/main/java/TemperatureReader.java)：温度取得の共通インターフェース
- [FixedTemperatureReader.java](src/main/java/FixedTemperatureReader.java)：固定値によるデモ入力
- [LinuxTemperatureReader.java](src/main/java/LinuxTemperatureReader.java)：温度ファイルの読取りと単位変換
- [TemperatureEvaluator.java](src/main/java/TemperatureEvaluator.java)：しきい値による状態判定
- [StatusHandler.java](src/main/java/StatusHandler.java)：HTTP 応答
- [Main.java](src/main/java/Main.java)：動作モード切り替えとサーバー起動
- [TemperatureEvaluatorTest.java](src/test/java/TemperatureEvaluatorTest.java)：温度判定の境界条件テスト
- [Dockerfile](Dockerfile)：コンテナ実行環境
