# Android APKの通常Release配送（0.6.0以降）

倫の品質審査 → 審査済みPR headの正式署名・通常Release → AppDate実機検収 → 社長「まじおk」 → 同一headの製品PRをmerge。実機で検収したRelease APKが配布物となる。

## PR #41の初回導入

1. 倫の再品質審査と社長の初回導入承認を得る。対象repoのmainを保護し、配送workflowと配送要求を承認済みの変更だけが更新できるようにする。force pushと削除を制限し、承認済み操作の経路を確保する。
2. GitHubの `android-release` Environmentでデプロイ可能なブランチを `main` のみに限定する。タグ規則は追加しない。既存の4つの署名Secretsを同じ名前でこのEnvironmentに移す。repo／組織から同じ鍵が当repoの内部ブランチへ提供されないよう旧scopeの値または対象repoへの付与を外す。値を表示せず、メタデータと設定で確認する。保護または鍵の境界が確認できなければ配送要求を投入しない。
3. 審査済みPR headから次の4ファイルだけをmainへ先行反映する。既存CIから正式鍵参照を除く2本とRelease定義に加え、タグ対象とのworkflowツリー照合に必要なWindows CIを含む。Windows CIの変更はStore.kt差分時の互換試験トリガーだけで、Windows Release定義には触れない。
   - `.github/workflows/build-android-apk.yml`
   - `.github/workflows/build-latest-signed-artifact.yml`
   - `.github/workflows/release-android-apk.yml`
   - `.github/workflows/windows-ci.yml`

   最新mainからの独立差分で実施する。例えば隔離ブランチで `git restore --source=<審査済みSHA> --staged --worktree -- <上記4パス>` として、`git diff --cached --name-only` と内容を確認する。製品PRのマージはこの段階では不要。配送要求ファイルを含まない先行反映では新Releaseは発火しない。反映後、mainと審査対象SHAの `git rev-parse <ref>:.github/workflows` が一致すること、古いAndroid配送runが待機・実行中でないことを確認する。
4. 倫の審査と配送承認が指すSHAがPR #41の現在のheadと一致することを再確認し、信頼済みmainへ `.github/release/request.json` だけを変更した承認済みコミットを反映する。内容は `{"pr":41,"head":"<審査済みの40桁SHA>","version":"0.6.0","code":7}`。製品PRにはこのファイルを追加しない。通常のPR push、製品merge、旧 `[release-test]`、手動dispatchでは配送は起動しない。

## 署名・公開・検収

- 要求を検証するjob、指定headの製品をビルドするjob、正式署名・公開jobを別runnerで実行する。受け渡しは同一runの候補APK1個（保持1日）。容量不足は署名前に停止する。
- 正式署名前にPR head、版、パッケージ、minSdk 23、Release/tag衝突を照合する。公開済み0.5.1-previewのAPK実体を取得し、旧証明書と署名鍵の証明書を比較する。結果が異なる場合は署名せず停止する。
- 0.6.0は `ipmsg-v0.6.0` / `IPMessenger-v0.6.0.apk`。既存のドラフトを含むRelease、対象タグ・同版preview、記録済みversionCodeの衝突時は停止する。ドラフトへの添付後、認証付きで再取得し、サイズ、SHA-256、API 23での署名を照合して通常Releaseにする。公開tagのコミットとsource SHAを確認する。途中停止時はrun、tag、ドラフト、APKを照合し、無条件に再実行・上書きしない。
- AppDateで通常Releaseを取得し、旧版からの上書き更新、履歴・保留、返信・IME、Android 6での動作を検収する。SHAとAPKの同一性を記録し、社長「まじおk」後に同じPR headをmergeする。旧版のReleaseとAssetは保存する。

従来の完成main署名・テストprereleaseの実績は [作業記録](WORK_PROGRESS.md) に記載。
