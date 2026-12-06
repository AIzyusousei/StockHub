# Directory

## Root

- `frontend/`: Next.js
- `backend/`: Spring Boot
- `analytics/`: Python
- `docs/`: 仕様書・テスト項目書・開発用document



## Frontend

- `app/`: page・layout・routing。特定画面でのみ使用するcomponentも画面配下に配置
- `features/`: 機能単位のFrontend実装
  - `diary/`: 投資日記
  - `orgindex/`: 自作Index
  - `recommendation/`: 推薦
  - `screening/`: スクリーニング
  - `watchlist/`: ウォッチリスト
- `features/<feature>/components/`: 同一feature内の複数画面で使用するcomponent
- `features/<feature>/hooks/`: feature固有のcustom hook
- `features/<feature>/api/`: feature固有のBackend API通信
- `features/<feature>/api/mapper/`: API response / requestとFrontend modelの変換
- `features/<feature>/api/types/`: API request / response型
- `features/<feature>/mocks/`: feature固有のmock
- `features/<feature>/types/`: feature内部で使用するTypeScript型
- `features/<feature>/utils/`: feature固有のutility
- `components/`: 複数featureで使用する共通UI component
- `hooks/`: 複数featureで使用する共通custom hook
- `lib/api/`: Backend API通信の共通client
- `lib/auth/`: 認証・認可の共通処理
- `mocks/`: Frontend全体のmock基盤
- `types/`: 複数featureで使用する共通TypeScript型
- `utils/`: 汎用utility



## Backend

Java package rootは `src/main/java/com/stockhub/backend/` とする。

- `auth/`: 認証・ログイン関連
- `diary/`: 投資日記
- `orgindex/`: 自作Index
- `recommendation/`: 推薦
- `screening/`: スクリーニング
- `stock/`: 銘柄情報・銘柄検索など、複数featureから利用される株式domain
- `watchlist/`: ウォッチリスト
- `common/`: 特定featureに属さない共通処理
  - `config/`: application・framework設定
  - `exception/`: 共通exception・exception handling
  - `security/`: Spring Securityなどの認証・認可基盤
  - `validation/`: 共通validation
  - `dto/`: featureをまたいで使用するDTO
  - `entity/`: featureをまたいで使用する共通entity
  - `util/`: 汎用utility

各feature / domain内では必要に応じて以下を配置する。

- `controller/`: HTTP request / response
- `service/`: business logic
- `dao/`: Domaによるdatabase access
- `entity/`: database entity
- `dto/`: data transfer object

Entity・DTOのaccessorとconstructorはLombokで生成する。

Domaの外部SQLは `src/main/resources/META-INF/com/stockhub/backend/` 以下に、Java側のfeature・DAO packageと対応する構造で配置する。



## Analytics

engine/

- `common/`: Analytics全体で使用する共通基盤
  - `config/`: 設定・環境変数
  - `exceptions/`: 共通exception
- `clients/`: Analyticsから他serviceへの通信
  - `backend/`: Spring Boot内部APIとの通信
- `acquisition/`: 外部データの取得・正規化
  - `market_data/`: 株価・出来高などのmarket data取得
    - `providers/`: yfinance・marketstackなどの外部data provider
- `analysis/`: 取得済みデータを用いた分析処理
  - `indicators/`: MACD・RSIなどのtechnical indicator計算
  - `screening/`: screening条件判定・分析
  - `orgindex/`: 自作Indexのweighting・Index値計算
- `jobs/`: 定期実行・batch処理のentry point

data取得処理は`acquisition/`、分析logicは`analysis/`に配置する。

Analytics全体で使用する設定・exceptionなどの技術的な共通処理は`common/`に配置する。domain固有のmodel・処理は`common/`に置かず、それぞれのdomain配下に配置する。

AnalyticsはDB接続用の`repositories/`を持たず、DBの読み書きはSpring Bootへ委譲する。



## docs

- [基本情報・開発手順](../AGENTS.md): `AGENTS.md`
- [ディレクトリ構造](DIRECTORY.md): `docs/DIRECTORY.md`
- `docs/specification/`: 仕様書を以下の6種類のディレクトリに分類して配置する。
- `docs/verification/`: テスト項目書を以下の5種類のディレクトリに分類して配置する。
- `docs/forHuman/`: 人間向けの運用・参照資料。[起動手順](forHuman/RUNBOOK.md)などを配置する。
- `docs/memos/`: 検討メモ・過去の資料。仕様を確定する際は仕様書へ反映する。

ディレクトリ名の大文字・小文字は以下の表記に合わせる。

```text
docs/
├── specification/
│   ├── Architecture/
│   ├── backendAPI/
│   ├── Database/
│   ├── functional/
│   ├── NonFunctional/
│   └── UI/
└── verification/
    ├── API/
    ├── Architecture/
    ├── e2e/
    ├── NonFunctional/
    └── UI/
```

### 仕様書

| 文書 | 配置先 | 定義する内容 |
| --- | --- | --- |
| 機能要件定義書 | `specification/functional/` | 機能の目的・振る舞い・受入条件 |
| backendAPI定義書 | `specification/backendAPI/` | endpoint・request・response・エラー・認証認可 |
| 画面定義書 | `specification/UI/` | 画面構成・表示項目・画面遷移・操作・状態 |
| データベース定義書 | `specification/Database/` | table・column・制約・relation |
| アーキテクチャ定義書 | `specification/Architecture/` | 各構成要素の責務・依存方向・通信境界 |
| 非機能要件定義書 | `specification/NonFunctional/` | 性能・可用性・セキュリティ・運用などの要件と判定基準 |

仕様書は上記の各ディレクトリ内で管理する。詳細が未定義の箇所は対象機能の実装前に補完する。

### テスト項目書

テスト項目書は上記の分類に対応する以下のディレクトリ内で管理する。

| 文書 | 配置先 | 主に参照する仕様書・検証内容 |
| --- | --- | --- |
| API契約テスト項目書 | `verification/API/` | backendAPI定義書。request・response・status・エラー・認証認可の契約 |
| E2Eテスト項目書 | `verification/e2e/` | 機能要件・画面・API・DB定義書。画面から保存・再表示までの業務シナリオ |
| 非機能要件テスト項目書 | `verification/NonFunctional/` | 非機能要件定義書。測定条件・手順・判定基準 |
| アーキテクチャテスト項目書 | `verification/Architecture/` | アーキテクチャ定義書。責務・依存方向・通信境界の遵守 |
| UI操作テスト項目書 | `verification/UI/` | 画面・機能要件定義書。入力・validation・表示状態・操作・遷移 |

テスト項目には、項目ID・対応する仕様の項目IDまたは見出し・前提条件・操作や入力・期待結果・検証方法（自動／手動）を記載する。
E2Eでは複数の構成要素を通じた業務シナリオ、UI操作では画面内の個々の操作や表示状態を検証する。
テストコードは `docs/verification/` に置かず、Frontend・Backend・Analyticsそれぞれの実装領域に配置する。
開発の順序は [AGENTS.mdのDevelopment Workflow](../AGENTS.md#development-workflow) に従う。




## Directory Policy

関連性の高いコードを近くに配置するFeature-based構成を基本とする。

実装に際しては、本mdファイルの## frontend, ## backend, ## analyticsに書いてあるディレクトリ構造に従って、適切なファイルに実装すること。
Frontendは「画面固有 → `app/`」「feature内共有 → `features/`」「全体共有 → `src`直下」で分ける。
Backendはfeature / domain単位で分け、その内部を`controller`・`service`・`dao`などのlayerに分ける。複数featureから使用される場合でも、明確なdomainがあるものは`common/`ではなく、そのdomainが所有する。
これにより、変更時に探索する範囲を限定し、人間およびCoding Agentのコード探索量を抑える。
