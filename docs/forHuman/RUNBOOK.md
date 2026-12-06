# Runbook

## 開発環境（2026-12-06更新）

| 対象 | 使用バージョン |
| --- | --- |
| Node.js | 24系LTS（`frontend/.node-version`、`package.json`の`engines`） |
| Next.js / React | 16.5.0 / 19.3.1 |
| TypeScript / Tailwind CSS / Biome | 7.0.2 / 4.3.5 / 2.5.14 |
| Java | 25 LTS（Gradle toolchain） |
| Spring Boot / Gradle Wrapper | 4.2.0 / 9.9.3 |
| Doma Core / Processor / SLF4J | 3.16.0（同じバージョンを使用） |
| Doma Spring Boot Starter | 3.0.0 |
| Python | 3.14系（`analytics/.python-version`） |
| pandas | 3.0.5（Windowsで動作確認したバージョンに固定） |

Node.js・Java・Python・PostgreSQL本体のインストールは各開発環境で行う。
JavaはLTSの25、Node.jsとPythonは既存の24系・3.14系を使用する。
Pythonライブラリの解決結果は`analytics/uv.lock`、Frontendは`frontend/package-lock.json`に保存する。
PostgreSQL本体はこのリポジトリで管理していないため、今回の更新対象に含めない。

### Doma 3とSpring Bootの連携

[`doma-spring-boot-starter`の3系](https://github.com/domaframework/doma-spring-boot#requirements)による
公式の自動設定を使用する。Doma 2用に追加した独自の`DomaConfig`は削除した。
PostgreSQL用のDialectは`application.yml`の`doma.dialect: postgres`で指定する。
テストでは`src/test/resources/application.yml`のH2設定を使用し、実DBへ接続しない。

DAOを追加するときは`@Dao`で生成した実装をSpringの`@Bean`で登録し、
コンストラクターへStarterが提供する`org.seasar.doma.jdbc.Config`を渡す
（例：`new StockDaoImpl(config)`）。SQLファイルの配置は`docs/DIRECTORY.md`に従う。
Serviceの更新処理ではSpringの`@Transactional`を使う。
DomaのローカルトランザクションAPIは使わない。
GradleのDomaコンパイルプラグイン4.0.4はビルド用ツールのバージョンであり、
Doma Core / Processorの3.16.0とは別に管理する。

### 依存バージョンの固定

Backendにも`backend/gradle.lockfile`を追加した。
通常のビルドではこのファイルを使い、依存関係を更新したときはBackendで
`.\gradlew.bat dependencies --write-locks`を実行して差分を確認する。
Core・Processor・SLF4Jのバージョンは`build.gradle`の`domaVersion`でそろえる。
lockfileを更新した後はテストとビルドを実行する。

### 更新後の確認

```powershell
# frontend/で実行
npm ci
npm run typecheck
npm run build
npm run lint
npm audit

# backend/で実行（テストはH2を使用し、実DBの認証情報は不要）
.\gradlew.bat test bootJar

# analytics/で実行
uv sync --locked
uv run --locked ruff check .
uv run --locked python -m pytest
```

今回の確認ではFrontendのLint・型チェック・本番ビルド、npm audit（脆弱性0件）、Backendの
起動テストとDoma/Springのロールバックテスト、PythonのRuffチェックと主要依存のimportを実施した。
Analyticsにはまだテストがなく、pytestは0件を収集する。
Biome 2.6.10とpandas 3.1.2はWindowsの実行制御でブロックされたため、
それぞれ2.5.14・3.0.5に戻して固定した。Windowsの保護設定は変更せず、両方の実行を確認した。
主要依存のimport成功は、株価取得や分析処理全体の動作確認を意味しない。
H2によるテストはPostgreSQL実機での接続確認を代替しない。

## 起動順序

```text
PostgreSQL → Spring Boot Backend → Analytics batch → Next.js Frontend
```

## Backend

```powershell
cd C:\Universe\Projects\StockHub\backend
$env:STOCKHUB_DB_PASSWORD = "<DB password>"
$env:STOCKHUB_DB_USER = "stockhub_user"
$env:STOCKHUB_JDBC_URL = "jdbc:postgresql://localhost:5432/stockhub"
.\gradlew.bat bootRun
```

Backend APIは`http://localhost:8080`で起動する。

## Analytics batch

現時点では日次バッチと保存用APIは未実装。
`pyproject.toml`に登録された`stockhub-update-market-data`も、参照する実装ファイルがないため実行できない。
環境確認では`uv sync --locked`と主要依存のimport確認までを実施する。
起動順序のAnalytics batchは実装後に追加する段階であり、現在はスキップする。

## Frontend

```powershell
cd C:\Universe\Projects\StockHub\frontend
npm ci
if (-not (Test-Path .env.local)) {
    Copy-Item .env.example .env.local
}
npm run dev
```

`frontend/.env.local`には以下を設定する。

```env
BACKEND_API_URL=http://localhost:8080
```

Frontendは`http://localhost:3000`で起動し、`/demo-user/hub`へアクセスする。

## DB初期化

現在、マイグレーションSQLは未実装。Backendの起動だけで市場データ用テーブルは作成されない。
DBと接続ユーザーを準備した後、テーブル仕様に合わせてマイグレーションを追加する。
パスワードなどの秘密情報はリポジトリへ保存しない。

このPCでの環境設定・確認結果と残作業は[環境更新後の手順](../memos/環境更新後の手順.md)を参照。
