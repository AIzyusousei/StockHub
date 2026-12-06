# backendAPI定義書

本書ではBackend APIの契約を定義する。対象APIの実装前にendpoint・request・response・
status・エラー・認証認可の詳細を補完し、`docs/verifiation/API_CONTRACT.md` に
対応するテスト項目を定める。

## Internal API

FrontendとBackend間ではREST APIを使用する。

Base path:

`/api`

resource名は原則として複数形の名詞を使用する。

例:

- `GET /api/watchlists`
- `GET /api/stocks`
- `POST /api/custom-indicies`
- `GET /api/market-overview`



## DTO

ControllerからEntityを直接返さず、
Request / Response DTOを使用する。


## Analytics通信

Analyticsは現在、外部公開APIを提供しない。日次バッチが`httpx`でSpring Bootの
Internal Market Data APIを呼び出す。


## Stock Data Provider

StockHubではAnalyticsの`providers/`からyfinanceを利用する。

将来のIndexArenaではmarketstackやfiazon等への変更を想定する。

business logicをprovider固有仕様へ直接依存させず、
providerから取得したdataは共通modelへ変換して利用する。
