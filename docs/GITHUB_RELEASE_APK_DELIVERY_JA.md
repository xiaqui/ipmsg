# Android APKの通常Release配送（0.6.0以降）

倫の品質審査 → 審査済みPR headの正式署名・通常Release → AppDate実機検収 → 社長「まじおk」 → 同一headの製品PRをmerge。実機で検収したRelease APKが配布物となる。

## 現在の状態

0.6.0/code 7は初回導入、通常Release、実機検収、PR #41のmergeまで完了済み。以下の初回先行反映を繰り返さない。次回は品質合格後の指定headで配送要求を更新する。配送workflowが変更された場合だけ必要な差分を先行反映する。署名・検証はBuild-Tools 35.0.0固定。次回配送前に旧0.5.1 APK固定照合を直近公開Android版の取得へ最小修正する。追加Environment・Secrets移設・再配送は不要。

## PR #41の初回導入（完了済み・履歴）

1. 倫の再品質審査と社長の初回導入承認を得る。配送workflowは既存の `KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD` を署名stepで参照する。内部ブランチがworkflowを変更した場合のSecretsへのアクセス制限は、今回の導入とは別の権限強化課題とする。鍵漏洩や旧APKとの証明書不一致が判明した場合は配送を停止する。
2. 審査済みPR headから次の4ファイルだけをmainへ先行反映する。既存CIから正式鍵参照を除く2本とRelease定義に加え、タグ対象とのworkflowツリー照合に必要なWindows CIを含む。Windows CIの変更はStore.kt差分時の互換試験トリガーだけで、Windows Release定義には触れない。
   - `.github/workflows/build-android-apk.yml`
   - `.github/workflows/build-latest-signed-artifact.yml`
   - `.github/workflows/release-android-apk.yml`
   - `.github/workflows/windows-ci.yml`

   最新mainからの独立差分で実施する。例えば隔離ブランチで `git restore --source=<審査済みSHA> --staged --worktree -- <上記4パス>` として、`git diff --cached --name-only` と内容を確認する。製品PRのマージはこの段階では不要。配送要求ファイルを含まない先行反映では新Releaseは発火しない。反映後、mainと審査対象SHAの `git rev-parse <ref>:.github/workflows` が一致すること、古いAndroid配送runが待機・実行中でないことを確認する。
3. 倫の審査と配送承認が指すSHAがPR #41の現在のheadと一致することを再確認し、信頼済みmainへ `.github/release/request.json` だけを変更した承認済みコミットを反映する。内容は `{"pr":41,"head":"<審査済みの40桁SHA>","version":"0.6.0","code":7}`。製品PRにはこのファイルを追加しない。通常のPR push、製品merge、旧 `[release-test]`、手動dispatchでは配送は起動しない。

## 署名・公開・検収

- 要求を検証するjob、指定headの製品をビルドするjob、正式署名・公開jobを別runnerで実行する。受け渡しは同一runの候補APK1個（保持1日）。容量不足は署名前に停止する。
- 正式署名前にPR head、版、パッケージ、minSdk 23、Release/tag衝突を照合する。直近の通常Android Releaseから版付きAPK実体を取得し、版とversionCodeを読み取る。新しいversionCodeが旧版より大きいことを確認し、旧証明書と署名鍵の証明書を比較する。結果が異なる場合は署名せず停止する。
- 0.6.0は `ipmsg-v0.6.0` / `IPMessenger-v0.6.0.apk`。既存のドラフトを含むRelease、対象タグ・同版preview、記録済みversionCodeの衝突時は停止する。ドラフトへの添付後、認証付きで再取得し、サイズ、SHA-256、API 23での署名を照合して通常Releaseにする。公開tagのコミットとsource SHAを確認する。途中停止時はrun、tag、ドラフト、APKを照合し、無条件に再実行・上書きしない。
- AppDateで通常Releaseを取得し、旧版からの上書き更新、履歴・保留、返信・IME、Android 6での動作を検収する。SHAとAPKの同一性を記録し、社長「まじおk」後に同じPR headをmergeする。旧版のReleaseとAssetは保存する。

従来の完成main署名・テストprereleaseの実績は [作業記録](WORK_PROGRESS.md) に記載。
