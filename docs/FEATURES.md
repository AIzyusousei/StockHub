# 機能要件定義書

本書では機能の目的・振る舞い・受入条件を定義する。既存の機能一覧を引き継いでおり、
対象機能の実装前に詳細と受入条件を補完し、`docs/verifiation/E2E.md` および
`docs/verifiation/UI_INTERACTION.md` の対応するテスト項目を定める。

## StockHub

### Implemented

- StockHub Hub画面のMarket Overview表示
- 日経平均、TOPIX連動ETF、ドル円、NASDAQ、S&P500、米国10年国債利回りの日足表示
- Spring Boot API経由の市場データ取得
- Lightweight Chartsによるローソク足チャート
- RechartsによるWatchlist sparkline

### Planned

以下の機能を予定する。

- Watchlistの作成・閲覧・編集
- 銘柄検索・基本情報確認
- 自作Screening
- Custom Index作成
- Custom Indexのperformance確認
- ユーザーによる画面表示のcustomize
- 外部株式情報siteへの遷移
- 投資予想と結果の振り返り（答え合わせ機能）
- IN / OUT pointの記録
- 投資日記の記載
- jevによる強いチャート判定・チャート形状分類
- 設定した値段に来たら通知する
- 陰陽線ヒートマップ
- チャートを重ねる機能
- 自作indicator機能
- 直感的に色で良さが分かるようにしたい


## IndexArena

将来的に以下を追加予定。

- Custom Indexのperformance competition
- Indexのhigh weight採用情報等を利用した大衆心理分析
- 有用な投資情報の整理・共有
- 投資家の成長につながる振り返り
- 過去の予想・実績を踏まえた情報評価
- 
