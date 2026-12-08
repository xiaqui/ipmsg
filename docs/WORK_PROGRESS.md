# PR #42 0.6.1 正式配送・基本通信実機検収・統合完了（2026-12-09 JST）

- PR #42は社長「すばらしまじおk」により基本通信の実機検収合格・merge承認。検収対象head `c56c94958da34e0aa274fc102c7b944867460a78`、merge `60887b7721de8d84514e159a5a82c692f186ce94`。統合直後の検収対象との差は配送要求ファイルのみ。
- 片側NoRoot Firewall ONの同一LANで双方向探索、B（OFF）→A（ON）の本文送信・ACK、Firewallによるipmsg認識を確認。A→Bは当初TCP接続タイムアウトだったが、社長がFirewallでWi-Fi通信を許可すると本文が到着。Firewallの通常の許可設定に従った基本通信の改善を合格とする。追加検収（2026-12-09 JST）：社長からZ3TC（Android 6）を含む両端末NoRoot Firewall ONの条件でも送受信OKとの報告。本文の双方向通信として合格を追記する。相手端末・詳細条件は未報告。ファイル転送、常駐受信、Wi-Fi復帰、全OSの実機回帰は未検収。追加製品修正は行わない。
- [通常Release 0.6.1/code 8](https://github.com/xiaqui/ipmsg/releases/tag/ipmsg-v0.6.1)、APK `IPMessenger-v0.6.1.apk`、SHA-256 `1cc00ef724f4802d52072895d71475d8dc62d1b68ff95a2ac06beb4ac64a9314`、2,205,279 bytes。[配送run 48109905422](https://github.com/xiaqui/ipmsg/actions/runs/48109905422) の全job成功、tag/source一致、最終Android/Windows CI成功。直近正式APKとの署名互換照合も配送jobで成功。検収済みAPKをそのまま維持し、merge後の正式配送を再実行しない。
- [承認・審査記録](https://github.com/xiaqui/ipmsg/pull/42#issuecomment-7524270633)。次の機能・未検収項目は別途指示待ち。

---

# NoRoot Firewall併用時のLAN経路修正（2026-12-09 JST、PR #42）

基準main `3547b573`、作業開始head `99a32d6`、製品・配送差分の検証対象 `8166dd91416201ba76736ab6383d0c15097d7170`。公開0.6.0/code 7を基準に0.6.1/code 8へ更新。着手時点で0.6.1の通常・previewタグに衝突なし。

- 公開版でA（NoRoot Firewall ON）のTCP試行2件は接続前に失敗し、最終エラーはネットワーク指定時のEPERM。本文1件が保留。AのUDP送信は0、相手UDP受信・探索検証成功は各3。B（OFF）の他端末UDP受信は0。カウンタは累積値。UDPの準備失敗の詳細、Firewallの許可状態、VPN経由のLAN可否は未確定。
- Androidがアプリに提示した既定NetworkがVPNの場合に限り、そのVPN自体へUDPとTCPのソケットを固定する。TCPの本文とファイルは同じ経路を使用。Androidの公開APIはAPI 23で使用できる。[ConnectivityManager](https://developer.android.com/reference/android/net/ConnectivityManager#getActiveNetwork())・[Network](https://developer.android.com/reference/android/net/Network)。
- LAN候補のIPv4プレフィックスで宛先を制限し、VPNではサブネットブロードキャストと既知のLAN端末だけに探索を送る。UDP送信直前とTCP接続・書込前に、VPN変更やLAN資格の喪失を確認する。VPNを選んだ送信が失敗した場合は他のネットワークを試さない。VPNなしでは従来のWi-Fi/Ethernet経路を採用。UDP準備失敗を例外型で記録し、停止と競合して送らなかったパケットを送信数に数えない。VPNサービスが使う実際の下位回線や転送可否は実機検収で確認する。
- 配送は公開済みの直近通常Android Releaseから版付きAPKを取得し、APKのパッケージ、版、versionCode、単一署名者を照合する。最新Releaseの対象asset欠落・版衝突・旧証明書不一致は停止。Build-Tools 35.0.0、正式鍵分離、重複防止を維持。模擬Release一覧で通常・preview・draft・Windowsの区別、直近APK欠落時の停止を確認。Bash構文と差分検査合格。
- 独立担当Codex `review` のP1（LAN切断後の古い宛先）とP2（直近ReleaseのAPK欠落時に旧版を採用）を修正し、再レビューで解消を確認。追加単体試験はVPN選択、代替経路の禁止、LAN消失・VPN変更時の停止を検証する。OSのVPNソケット操作・EPERMを再現する試験ではない。この検証の限界はP2の残確認として実機検収に引き継ぐ。
- [Android CI](https://github.com/xiaqui/ipmsg/actions/runs/48108430253) は161件成功、失敗・スキップ0。LintとデバッグAPKの検証も合格。[Windows CI](https://github.com/xiaqui/ipmsg/actions/runs/48108430264) はAndroidとの双方向互換・Windowsパッケージの両jobに合格。
- 最初の実機検収は同じLANのA/Bで片側FirewallをONにしたまま、設定の許可状態、相互探索、本文双方向と診断を比較する。NoRoot Firewall実機、ファイル、背景受信、Wi-Fi復帰の再検収は未実施。Draft PRで倫の品質審査へ提出。正式鍵使用、正式配送、Release公開、main反映、merge、設定変更は未実施。

---

# 片側Firewall ONの追加調査（2026-12-08 JST、PR #42）

**社長の実機観察**　公開版0.6.0で、A（NoRoot Firewall ON）の一覧にはB（OFF）が見え、Bの一覧にはAが見えなかった。Aから送った本文はBに届かなかった。B→Aの本文は未試験。Aの一覧には既知端末も残るため、この表示だけではBの新しいHELLOを受信した時刻も、通信が通った経路も特定できない。

**探索**　Aの `LanEngine.tick` はVPN以外のWi-Fi/Ethernetを列挙し、DatagramSocketを各Networkにbindして探索を送る。送信先ごとのsend失敗はイベントに残る一方、ソケット生成・bind・broadcast設定での失敗は外側のrunCatchingで記録されない。送信増分がゼロなら候補LANなし、準備失敗などが残る。増えてもBへの到着を保証しない。Bは通常のUDP待受で受信し、LAN範囲、HELLO署名や候補条件を確認してから他端末受信を数える。Bの待受・破棄・探索拒否も切り分け対象になる。

**本文**　Aでは承認済み宛先の保留、再送時刻、到達可能なLAN候補から送信を選び、暗号化後にTCP試行を数え、そのNetworkのsocketFactoryでソケットを作って接続する。試行増分ゼロでは接続拒否とは判定できない。接続後は書込・ACK待機／検証・配送記録が別段階。Bの「TCP受信」は接続受付直後ではなく、フレームを読み、承認済み送信者を特定した後、復号前に加算する。「ACK送信」は保存処理後、応答書込前に加算する。従ってBのACK増分だけでAへの到着は判定できない。

**次の実機確認はA→Bを1回だけ**　公開版のまま両画面を表示し、同じWi-Fiで両側の承認状態と、AのFirewallでこのLAN通信が許可・拒否・不明のどれかを控える。拒否設定なら、そのまま結果を記録して終了する。許可または不明の場合は、両側でLAN診断の初期値を控え、Aの「再探索・再送」を1回押し、AからBへ識別できるテスト本文を1通送る。約30秒後に診断を開き直し、同じ時間帯で次だけを照合する。

| 操作 | Aで確認 | Bで確認 | 判断 |
| --- | --- | --- | --- |
| 探索 | LAN候補有無、UDP送信の増分、同時刻のFirewall判定 | UDP待受、他端末受信・破棄の増分、探索拒否の段階 | Bで他端末受信が増えた場合はA由来か端末上で照合。増分なしならAの送信準備・途中経路・Bの待受をまだ区別できない。 |
| 本文1通 | TCP試行→接続→ACK受信の増分、最終失敗段階、当該送信の保留 | TCP受信→ACK送信の増分、当該本文が受信箱に現れたか | Bに本文があってAが保留ならACK経路・検証を重点確認。Aで接続できてもBに本文がなければ受信側の承認・復号・保存も候補に残る。 |

共有するのは増分、段階名、Firewallの許可／拒否／記録なしと操作の対応だけとする。診断全文・IP・端末名・本文は不要。Firewallの一覧に記録がないことだけでは許可／拒否を確定できない。

**変更と検証**　Androidのネットワーク指定はVPN側の設定に依存するため、A/Bの非対称性だけを根拠に経路を変更しない。[Android VPNガイド](https://developer.android.com/develop/connectivity/vpn) を再確認した。今回の差分は調査記録のみ。機種・OS・VPN設定・新たな診断値は未確認。0.6.0/code 7を維持し、前回のAndroid・Windows CIを再利用する。調査head `1ccf11d` の独立レビュー（Codex `review`）で観察と仮説の区別、UDP/TCP/ACKの計数位置、追加確認の範囲と秘匿性を確認。P0〜P2の指摘なし。

---

# NoRoot Firewall併用時のLAN通信調査（2026-12-08 JST）

基準main `3547b573f438b44a5dba90d445dd4844545971dd`。公開版は0.6.0/code 7。旧観察ではローカルVPN稼働中でも探索が見える一方で本文・ファイルが失敗した例がある。今回の「Firewall側に感知されない／一部機能が制限される」観察について、端末・OS・VPN設定・失敗段階は未特定。許可された通信を改善する変更を特定できるまで、製品の通信経路は変更しない。

| 観察箇所 | 現行コードと診断で判別できる範囲 |
| --- | --- |
| UDP探索 | `LanEngine.tick` は非VPNのWi-Fi/Ethernet候補に `Network.bindSocket` で送信ソケットを指定。UDP待受はポートを通常bindし、有効LANのIPv4プレフィックス、署名等を検査。送信増加は通常ローカルsendの手掛かりになるが、停止との競合ではsendをスキップしても増える場合がある。相手側の「他端末受信」と探索検証成功を併せて見る。送信ソケットの経路指定失敗は現在の外側の `runCatching` で握られるため、送信数が増えない理由はその値だけでは判別できない。 |
| 本文とACK | 同一LANと判定した候補の `Network.socketFactory` でTCP接続し、受信は通常のServerSocketで待つ。「試行→接続→TCP受信→ACK送信／受信」と保留件数で段階を分ける。TCP接続成功だけでは本文の配送完了を示さない。 |
| ファイル | 本文と同じ候補・TCP生成経路で別のプロトコルを使用。「送受信ファイル」の送信状態・相手の承諾・完了を別に採取する。本文のACK成功だけではファイル完了を示さない。 |
| 常駐・Wi-Fi復帰 | `LanRuntime` は表示中と常駐サービスで待受を共有。常駐OFFで画面を離れたときの停止は仕様。画面復帰やネットワーク復帰時は受信ポート・LAN候補・探索・保留復帰を順に確認する。 |

Androidの[VPNガイド](https://developer.android.com/develop/connectivity/vpn)では、VPNを経由しないネットワーク指定の可否はVPN側のallowBypass等に依存する。[Network API](https://developer.android.com/reference/android/net/Network)のソケット指定と通常待受の差から、Firewallのアプリ表示は経路判定の手掛かりになるが、実際の経路や拒否の証明にはならない。VPNの拒否やロックダウンを回避する変更、プロセス全体のbind、VPNの除外・切替は行わない。

## 実機での短い切り分け

1. NoRoot Firewallを稼働したまま、同じWi-Fi上で相互承認済みの2台を用意する。機種・OS、Firewallのバージョン、既知のLAN許可／VPN設定、常駐ON/OFFを記録。`LAN診断` で「VPN」「待受」「LANあり／なし」とカウンタの初期値を控える。
2. 両方を表示したまま「再探索・再送」を実行し、約30秒後にLAN診断を開き直して「他端末受信」と探索検証成功の増分を両側で比較する。続けて本文を双方向で1通ずつ送り、TCP試行・接続・受信、ACK、保留の増分を記録する。小さなテストファイルを1件承諾し、両側の完了を確認する。操作ごとにLAN診断を開き直し、Firewall画面にipmsgの表示・記録があるかと、確認できる場合は許可／拒否の判定を操作時刻に対応付ける。
3. 常駐OFFで一度ホームへ戻って再表示し、同じ確認を行う。次に常駐ONで背景受信を比較する。エンジンが再作成された場合はカウンタの初期値を取り直す。Wi-Fi切断中にテスト本文を1件送って保留を確認し、再接続後の配送とACKを確認する。組織や利用者が禁止した通信はそこで終了し、元のルールを維持する。
4. 結果はカウンタの差分・状態と最初に失敗した段階だけを共有する。診断の全文にはネットワークアドレス、端末名・IDの一部が含まれるため、公開PRへ貼らない。

検証はコード・Android公開仕様の照合と文書差分に限定。製品が同一のため、0.6.0の[Android CI](https://github.com/xiaqui/ipmsg/actions/runs/47806614717)・[Windows互換CI](https://github.com/xiaqui/ipmsg/actions/runs/47806614733)と既存の回帰証跡を再利用する。実機でのNoRoot Firewallの許可・拒否、背景受信、Wi-Fi復帰は未検証。ADB接続端末やVPN設定の実測がないため、原因や改善完了は未確定。独立レビュー（Codex `review`）のP2を受け、Firewall表示・時刻の照合、診断の再表示と再計測、切断中の保留作成、UDPカウンタの限界を明記。P0/P1指摘なし。

---

# PR #41 0.6.0 正式配送・実機検収・統合完了（2026-12-08 JST）

- PR #41は社長「まじおk」により実機検収合格・merge承認。審査・公開対象 `77ff96a250c83a594c519790f65b0c4ef4e26758`、merge `00144c0155b00a832387abee625264290afc1a1c`。実機の機種・項目別詳細は未報告。
- [通常Release 0.6.0/code 7](https://github.com/xiaqui/ipmsg/releases/tag/ipmsg-v0.6.0)、APK `IPMessenger-v0.6.0.apk`、SHA-256 `72bea0663d09e81c296ca6fad2ff8f547e9d6250f75c1ba3062b328e3e1ffe1c`。[配送run 47844703590](https://github.com/xiaqui/ipmsg/actions/runs/47844703590) は全job成功。旧失敗はBuild-Tools 35.0.0固定で解消。正式鍵分離、送信履歴オプション、個別返信、配送共通化は完了。通信プロトコル変更なし。検収APKをそのまま維持し、merge後の再配送は行わない。
- 初回導入完了。Environment・追加Secrets・設定変更なし。残る内部branchのSecrets権限強化、非debug化、その他TODOは別件。次回Android配送前に旧版照合の0.5.1固定を既存公開Android Releaseから直近版を取得する最小修正に変更する（新設定・台帳なし）。

- Build-Tools固定4箇所は論君の途中保存headを倫が引き継いで審査。鍵なし旧APK検証run [47844424698](https://github.com/xiaqui/ipmsg/actions/runs/47844424698) 成功。別エージェントの再レビューは行わず、実装者と別の倫が全修正差分を審査。検証workflowは削除済み、検証branchは残存。正式配送runは既存鍵での署名・再取得検証まで成功。
- 先行反映 `70d981ccc12e71ad37fc34fa2be04e5dca89d34b`、配送要求 `1db624766feaf602d2031f3147a29c0927058b97`。merge後の製品ツリーは公開対象と同一（差分はmainの配送要求ファイルのみ）。[社長承認・審査記録](https://github.com/xiaqui/ipmsg/pull/41#issuecomment-7487191707)。

---

# PR #41 配送設定の差戻し対応（2026-12-07 JST）

第1.0.1節に従い、配送workflowの署名jobから `environment: android-release` を削除。AGENTS・README・配送手順を既存の署名Secretsを使う手順に揃えた。以下の第1.0節当時のEnvironment・Secrets移設・main保護の導入条件は、第1.0.1節で撤回済み。内部ブランチのworkflow改変時のSecretsアクセス制限は、権限強化の別課題。漏洩や署名証明書の不一致が判明した場合は配送を停止する。

- 基準 `569444ddb167883830d5f8d0b08e2ab2fdb7b60c`。合格済み `4ee96aa` から基準への変更はTASKのみ。今回、workflowの意味上の差分はEnvironment指定の削除1行。mainの要求ファイルによる起動、指定SHA・版・既存証明書・公開物の照合、鍵なしビルド、別runnerの正式署名を維持。初回導入は承認後に既定の4 workflowをmainへ先行反映する。
- YAMLの差分比較、全runブロックのBash構文、起動条件、既存4 Secretsの参照箇所、文書・初回導入範囲、製品とWindows Releaseの差分なしを確認。独立担当 Codex `review` の未解決P0〜P2なし。合格済みAndroid・デバッグ鍵APK・Windows CIと、使い捨て鍵でのAPI 23再署名結果を再利用。
- Draft PR #41で倫の再審査待ち。正式鍵使用、main反映・配送要求、正式Release、merge、GitHub設定変更は未実施。

---

# PR #41 Android配送方式の共通化（2026-12-07 JST）

状態：配送差分を倫の再審査へ提出。製品審査合格head `6d7272b972a3be3d1fb65e89ffd6d54a89adf6a5` の app / windows 差分はゼロ。main `0c6195253e34ba0a320a9a2f756b47abd75edef5`、公開済みAndroid版は0.5.1-preview。0.6.0の通常・previewタグと公開Releaseの衝突なし。

- Bubble mainの要求ファイル方式、署名・公開スクリプト、通常Releaseの実績を照合。ipmsgは `ipmsg-v0.6.0` / `IPMessenger-v0.6.0.apk` を採用。AppDateの既存GitHub取得が扱う通常Releaseの単一APKと、package・versionCode・署名による更新判定に対応する。
- main専用の要求検証jobが対象PR・repo・head・版指定を固定する。鍵なしjobはそのSHAをビルドし、候補APKだけを別runnerの署名工程に渡す。公開済み旧APKを取得して証明書を照合し、署名後はドラフトからAPKを再取得してサイズ・SHA-256・署名を検証する。mergeや通常CIからの配送経路は持たない。
- ローカルでworkflow YAMLと全runブロックのBash構文を検査。Git一時repo、GitHub API/Androidツールの模擬応答で、正常な要求、SHA/PR repo不一致、無効SHA、通常コミット拒否、checkout/workflowツリー不一致、APK版不一致、preview/タグ/versionCode衝突、鍵なし停止、公開操作直前の分岐を確認。実Releaseへの書き込みは試験せず。差分検査合格。
- Android 157件・Lint・debug署名、Windows双方向互換・EXE、API23使い捨て鍵での再署名結果を再利用。今回は製品試験や署名コマンドを変更していない。独立担当 Codex `review` が配送差分を確認。P1の初回反映ファイル不足は4 workflowの明示とツリー照合手順で、P2の署名後の衝突・PR更新検出は署名前の再検査で解消。再レビューで未解決P0〜P2なし。
- 公開API上mainのprotectedはfalse、Environmentはcopilotのみ、Secrets一覧はHTTP 401。正式鍵scopeは未確認。main保護と `android-release` Environmentのmain制限・旧scopeからの鍵アクセス除去を確認するまで正式配送は停止。初回main導入、要求投入、正式鍵使用、公開、設定変更、製品mergeは未実施。AppDate検収も未実施。[初回導入・検収手順](GITHUB_RELEASE_APK_DELIVERY_JA.md)

---

# PR #41 倫の追加確認結果（2026-12-06 JST）

**P2の再署名経路を検証済み。Draftのまま再審査へ返す。** 審査対象 `50090245859129f3329998b31d44decaf1818598` から指示追加時点 `a5dd8021c5eaa0e893ee71f1b4da4be32a99a96e` まではTASK.mdのみの差分。今回も文書のみ更新し、製品・workflowは同じため既存CIを採用。

- [成功済み debug artifact](https://github.com/xiaqui/ipmsg/actions/runs/47637990988/artifacts/15982487981) を再利用。run `47637990988`、artifact `15982487981`、PR head `5009024`、artifact内のPR用ビルドSHA `ed0f529a83f5522e0fa7d2b7b407f48071151bbe`。取得ZIPのSHA-256をGitHubのartifact digestと照合し、展開したAPKも同梱SHA256SUMSと一致。
- Android SDK Build-Tools 35.0.0を使用。Release workflowの `Sign verified candidate` のrunブロックを取り出し、使い捨てRSA/JKS鍵を入力してそのまま実行。入出力とも `apksigner verify --verbose --print-certs --min-sdk-version 23` 成功。v1/v2とも有効、署名者は前後とも1名。旧debug証明書 SHA-256 `42dac5a76fa71c9f2c7aae138f44027cd69aede52ce229df4829c4197788ed97` は出力に残らず、新規証明書 SHA-256 `714d8ed160e0a9d6a3999a4ec7175493ee03e07d6ef561ffe70e47cae05f0f94` が鍵から算出した値と一致。
- `aapt dump badging` の全出力が入出力で一致。applicationId `com.xiaqui.ipmsg`、minSdk 23、versionName 0.6.0、versionCode 7。APK SHA-256は入力 `8b32b762950840379ccee7494e3c751346a78c19c0aa01dab0d5ed3ff17e9b6b`、再署名後 `a03411f060421f0bccc53bae99e2d3720dc3bbb0f6e9c254ad95de3e729c929b`。
- 独立担当は Codex のレビュー担当 `review`。初回対象 `8b4d35e03c15162825528d215d6b2581dafff98c`、再確認対象 `454c00651b182d175fb207a5fe18421d745902c5`。P2の旧DB移行・返信とチェック初期化の回帰不足、および中間Artifact容量依存の記録不足は、回帰試験・配送手順追記で解消を確認済み。今回の倫の再署名P2は上記の実行証跡を提出。正式鍵の保管scope・実機検収は未確認。正式鍵使用・Release公開・merge・設定変更の実績なし。

---

# v0.6.0 / code 7　倫の品質審査用（2026-12-06 JST）

[Draft PR #41](https://github.com/xiaqui/ipmsg/pull/41)、branch `work/ipmsg-060`。基準main `0c6195253e34ba0a320a9a2f756b47abd75edef5`、試験対象 `454c00651b182d175fb207a5fe18421d745902c5`。着手時の最新公開Android版は0.5.1-preview。版付きRelease一覧に0.6.0はなかった。

- 署名分離 `19088a6`。PR、手動artifact、main通常CIでは標準debug鍵を使用。検証jobで単体試験・Lint・assembleを行い、承認済みmainのRelease経路だけが別runnerへ候補APKを渡す。正式Secretsの参照は署名stepのみ。署名済みAPKの再取得・サイズ・SHA-256・署名照合後に公開する既存の順序を維持。
- 送信履歴 `f16fa94`。Android本文の確認画面で送信ごとに選択。既定は保存。DB v4は既存行を保存扱いに移行する。非保存を選んだ場合も未確認の宛先は保留し、認証済みACKの宛先だけ完了記録を除く。自分宛ては受信箱に残る。
- 個別返信 `8b4d35e`。送信時点の宛先検査に加え、返信ボタンを押した時点でも承認状態を確認。詳細と親受信箱を閉じ、下書きを保持して本文欄へのフォーカス・スクロール・IME表示を要求する。
- 追加回帰 `454c006`。旧DB保留・完了済み履歴の移行、混在宛先の部分ACK・再起動・重複ACK、返信の宛先・下書き・focus、チェック後のキャンセルと次回初期化を試験。既存の暗号・再送・拒否・ファイル・ライフサイクル回帰も実行。
- 独立レビュー2回。初回P2は旧DB・画面操作の試験不足と、配送時の中間Artifact容量依存の記録不足。回帰試験と配送手順書を追加し、再レビューで未解決P0/P1/P2は0。容量不足時は署名前に停止する。全workflowのYAMLを読み、Android側のrunシェル構文と正式Secretsの参照箇所を検査。差分の空白検査合格。
- [Android CI](https://github.com/xiaqui/ipmsg/actions/runs/47637333038) 成功。単体・回帰157件、失敗・エラー・skip 0、Lint・assembleDebug・署名検証合格。初回はRobolectricの依存取得がHTTP 429で失敗し、同一SHAの失敗job再実行で合格。
- [デバッグ鍵artifact CI](https://github.com/xiaqui/ipmsg/actions/runs/47637332999) 成功。テスト・Lint・assembleDebug、minSdk 23での署名検証、パッケージ照合を実行。artifact名は ipmsg-debug-test。正式配送用APKへの上書き試験には使わない。
- [Windows CI](https://github.com/xiaqui/ipmsg/actions/runs/47637333008) 成功。AndroidとWindowsの生成ベクトルの双方向互換、Python 28件、Ruff、Windows実行ファイル生成・起動確認まで実施。過去CIの代用なし。

### GitHub側の署名材保管と実機の残作業

公開APIでmainの protected は false、Environmentは copilot のみ（branch制限・保護ルールなし）。Secrets一覧はHTTP 401のため、現在の登録scopeは未確認。repositoryまたはorganization scopeで内部branchに配布可能な正式Secretsがあれば、そのbranchがworkflowを書き換えた場合のアクセスは今回のYAMLだけでは制限できない。最小案は既存の正式Secretsをmainのみ許可する配送用Environmentに移し、署名jobだけに指定し、旧scopeから同名の正式鍵を除くこと。main・workflow変更のレビュー保護も別途判断する。設定変更・正式署名・Release・mergeは実施していない。

物理端末は未検収。倫の審査・社長承認後に完成mainから正式署名して再取得照合し、旧版と同じ証明書で更新できること、旧履歴・保留が残ることを確認する。XZ1 CompactとAce IIIで相互承認し、保存ON/OFF、単一・複数・同報・自分宛て、片方オフライン→再起動→復帰で宛先別の受信箱・保留・完了履歴を照合する。下書き中に受信箱から個別返信し、宛先1件、親画面解放、スクロール、IME、入力・送信を確認する。承認解除済み相手への返信が阻止されることも確認する。Z3TC（Android 6）で同じ画面操作と更新を確認する。

---

# v0.5.1 実機部分検収（2026-11-23 JST）

- 社長がv0.5.1の検収①〜⑤を**全件OK**と報告。試験時の役割は「Z4T役＝XZ1 Compact（Android 8）」「Hand役＝Ace III（Android 10）」。常駐受信OFF・アプリ表示中の認識と双方向本文送受信、アプリ非表示／画面消灯での受信停止、再表示時の通信・保留配送復帰が対象。Z4T/Handそのものを用いた試験ではない。
- **未検収**：双方向ファイル転送、常駐ONでの背景受信、一時停止通知、Wi-Fi切断復帰、Android 6/7/9等への横展開。①〜⑤合格を全OS/全機能の合格と混同しない。
- UI観察：受信詳細の「個別に返信」で親の受信一覧が閉じない。mainの `MainActivity.showLetter` は返信相手の選択と本文入力欄へのfocusだけを行い、親の受信箱dialogを閉じる処理がない。同じ挙動は旧v0.5.0時点の実装にも存在。修正はTASK.mdの**未着手TODO**に登録。
- セキュリティ調査対応候補（署名鍵とPR検証の分離、4repoのbranch保護、署名実行refs限定、一般配布非debug化、過去Driveリンク整理）は各repoのTODOへ登録。**設定・workflow・署名材・配布物は変更していない**。

---

# v0.5.1 配布版番号・APK命名の是正（2026-11-22）

- 前回の0.5.0（versionCode 5）のまま、PR #39の通信分離機能をmainへマージしていた。Android同一署名・同一versionCodeの異なるAPKは更新判定を曖昧にするため、今回から **versionName 0.5.1 / versionCode 6** とする。履歴に残る0.5.0の古いReleaseを改名・削除・上書きしない。
- 署名Release workflowは `aapt dump badging` で完成APK実体の版を読み、`IPMessenger-v0.5.1-preview.apk` 型のファイル名、`ipmsg-v0.5.1-preview` 型のtag、版付きReleaseタイトルを生成する。SHA-256/署名の再ダウンロード検証と固定署名鍵運用を維持する。同じタグが既にあれば無条件の再公開を拒否する。
- 成果物の確認項目はsource SHA、versionName/versionCode、APK SHA-256/証明書、Actions run、Release Assetであり、**PRのコード/CI成功のみを実配布や実機合格と扱わない**。マージ後に一度だけ公開対象を決めてReleaseし、出荷の実体を確認する。
- 公開済みの0.5.0のAPKと0.5.1のAPKは**別実体**。Google Drive固定ファイルは今回の変更対象外。Android6(API23)対応は据え置き。
- **統合**：PR #40の最終head `d47b044e433e890cfa00a6de9cc635f30abb7a12` に対するAndroid Actions run `44972862914` のjob成功（製品テスト・lint・署名検査）。2026-11-22に `[release-test]` 付きsquash merge完了。完成main SHA `61cf9ce73ee36680ea953c7efd52875769d8645d`。Release workflowの起動条件は成立。**公開完了、Release Assetとそのハッシュ・署名は未確認**。PR CIの成功だけで配送済みにはしない。


---

# アプリ使用中LAN通信の分離（2026-11-22 JST）

状態：**PR #39の実装・自動検証・レビュー完了、2026-11-22にmainへマージ済み。実機検収は未実施。mainからの署名Release公開・APK実体の確認は未完了（配送成功とは扱わない）。Drive未更新。**

- 基準main: `781a0e5288bd02d37aa884d5c8c06a5f85a4a38d`。branch: `fix/foreground-lan-runtime`。コード検証済みhead: `25ea044c1f8a005ccf71c80bc246a610e1a7b86a`。本記録とTASKの結果追記はその後の文書変更だけで、製品・テストコードは同一。
- `LanRuntime`で表示中のActivityと常駐サービスの所有権を統合し、一つのエンジンを共有。OFFでも表示中は通信し、非表示・消灯・ロック時はソケットを閉じ、ワーカーとSAF最終保存の終了後にDBを解放する。再表示時は旧セッションの終了後に再bindする。
- pausedでも表示中の分割画面は継続。通知一時停止は背景所有権だけを解除し、開いたままの設定スイッチも既存の定期更新で追従する。新セッション開始時に古いONLINEを失効。初回DB作成はUI側で先に完了させる。StoreはAPI23–28でもuse/closeできるようCloseableを明示。
- プロトコル・DBスキーマ・Windows製品コード、minSdk23、applicationIdは維持。状態遷移と実機手順は [FOREGROUND_LAN_LIFECYCLE_JA.md](FOREGROUND_LAN_LIFECYCLE_JA.md)。

## 最終検証

- [Android CI 44932472066](https://github.com/xiaqui/ipmsg/actions/runs/44932472066)：**146件、失敗/エラー0、skip0**、Lint、assembleDebug、署名・package/minSdk検査が成功。追加試験はAPI23/26/28/29/34。実Activityの表示/非表示/消灯・設定追従、所有権競合・再生成・ON/OFF連打、ポート再利用、実UDP署名HELLO、暗号化TCP本文/ACK、保留再送、部分ファイル受信後の画面離脱とFILE_RESUMEを検証。
- [Windows CI 44932472070](https://github.com/xiaqui/ipmsg/actions/runs/44932472070)：Android↔Windows生成ベクトルの双方向試験、Python **28件すべて成功**、Ruff、Windows上の試験・PyInstaller・EXE --versionが成功。
- ローカル：Windows回帰28件中27成功/Android生成ベクトル1件skip（上記CIでは実行成功）、Ruff、compileall、git diff --checkが成功。SDK/Gradleの新規構築はしていない。
- 独立レビューのP2（未稼働時診断のONLINE表示、paused分割画面の扱い、実通信回帰不足）を修正。初回DB作成順序・通知からの設定同期も別担当が重点再レビューし、未解決P0/P1/P2なし。独立レビュー後の差分はテスト接続fixtureだけで、最終製品コードがレビュー対象と一致することを自己確認。
- 途中のCI失敗は旧APIのCloseable不足と、接続fixtureの隠しAPI・loopback拒否・複数NIC/接続先port指定の問題として修正。最終成功runだけを合格根拠とする。実機の通信成功や省電力動作を自動試験結果から推定しない。

## PR CIで一時生成したAPK（完成mainの配送物ではない）

| 項目 | 確認値 |
| --- | --- |
| ビルド元 | PR merge ref `e069e981a7aee8bcbcce39bb35c2ed2f9eb6bc41`（mainへのマージではない） |
| 対象head / run | 上記 `25ea044` / `44932472066` |
| package / minSdk | `com.xiaqui.ipmsg` / 23 |
| サイズ / SHA-256 | 2,198,977 bytes / `1fa6b1c11057c224095faa4841c6c6886d46e1cc68ed4187ed4b56b37625d48b` |
| 署名 | v1/v2成功、証明書SHA-256 `dcfd2c8122274ec4148473c96b1853989c8d22e58e445d6ec4889ad5b34dffb2` |
| 配送状態 | runner内の一時生成のみ。Artifact/Release asset/Driveには保存・配送していない |

このPR CI内のAPKを完成main版や取得可能な配送物と扱わない。社長はマージとRelease配送を承認済み。実機検収より前に、完成mainから署名Releaseを作成してAPKを取得可能にする必要がある。今回のマージは `[release-test]` 付きで、Release workflowの起動条件を満たしているが、実際のrun結果・Asset・ハッシュ・署名は要確認。

## 残工程と再開点

- PR #39のコードは最終head・CI・レビュー確認後にmainへマージ済み。次に完成mainの署名Releaseを取得し、実機でOFF表示中の双方向本文/ファイル、他端末からの探索、ホーム/消灯後の不受信、復帰後の再探索/再送、通知一時停止、ONの背景受信、Wi-Fi復帰を確認する。手順は上記ライフサイクル文書を参照。
- 2026-11-22、PR #39をReadyへ変更し、`[release-test] 常駐受信OFFでも画面表示中のLAN通信を有効化 (#39)` としてsquash merge成功。完成main SHA `29dd3337bdb4bc3e2ff2f74605a025d9a4e502bb`。社長のマージ・Release配送承認に従う。Release workflowは `[release-test]` main pushで起動する設計だが、run成功・Release公開・署名APK取得はツール上未確認。確認できるまでは再配送せず、run ID・Asset・SHA-256・署名を照合する。文書更新だけで新しいReleaseを起動しない。Google Drive固定ファイル更新は別途許可が必要。
- 通常git pushの認証が使えず、接続済みGitHub APIで反映した。APIではAuthor/Committerを指定できないためGitHubプロフィールの自動名義になっている（noreplyメール）。ローカルのxiaqui名義の履歴とリモートの内容一致はtree比較で確認した。

---

# M6-2 device acceptance follow-up (2026-10-24 JST)

- Basic operation was confirmed on the Android 6–10 test-device range. Android-to-Android file transfer and multi-file transfer succeeded in practical use. This does not constitute acceptance of every Android version or transfer condition.
- Windows ↔ Android 7 file transfer succeeded in both directions on the tested devices. Other Windows/device combinations remain separate acceptance items.
- Android's system document picker exited once while receiving a file with a Japanese filename. This was not confirmed as an IP Messenger process crash and has not been reproduced reliably.
- With a local VPN/firewall enabled, peer discovery could still succeed while message/file delivery failed. Treat UDP discovery and TCP delivery as separate paths; the root cause remains unconfirmed.
- PR #32 suppressed duplicate notifications caused by repeated FILE_OFFER delivery. Device acceptance of a build containing that fix was not established by this observation alone.
- One JPEG transfer produced destination-specific WAITING_ACCEPT / QUEUED / IO_ERROR states, then later succeeded without changing the file bytes. The failure is currently non-reproducible; do not infer corrupt image content or a permanent JPEG-specific defect.
- Current assessment: basic send/receive and multi-select transfer are usable. Intermittent IO_ERROR, the one-off document-picker exit, and VPN/firewall constraints remain investigation items. Preserve the working transfer path unless a reproducible failure identifies a concrete defect.

---

# M6-2 レビュー修正・統合記録（2026-10-23 JST）

- 実装PR [#29](https://github.com/xiaqui/ipmsg/pull/29) はコードレビューP1 4件／P2 2件を修正し、最終HEAD `1ef1dc694a16aae67fa77ea60cb80f80bb137a9c` に対するAndroid CI [39832824891](https://github.com/xiaqui/ipmsg/actions/runs/39832824891) とWindows CI [39832824599](https://github.com/xiaqui/ipmsg/actions/runs/39832824599) はどちらも成功。6件のレビューコメントに修正内容を返信し、6つのスレッドを解決済み。
- 主なレビュー対応：受信テンポラリファイルのSHA-256実体再検証、AndroidのFINALIZING再起動復旧、キャンセル状態への遅延応答上書き防止、Android送信チャンクのSAFデスクリプタseek、最終ACK消失後のFILE_COMPLETE再送、Windowsの成功チャンクの最大128件連続処理。
- Windows回帰試験に、同じ長さの受信一時ファイル破損拒否、CAPS中キャンセルの永続化、最終ACK喪失後再起動を追加。レビュー修正前のCI合格をレビュー修正後の完了根拠にしない。
- PR #29マージ済み。完成main実装SHAは `c41111f1c8adab97fd0263f4ebfbb5ef4f78a979`。
- Release名のM5表記をM6-2に修正したPR [#30](https://github.com/xiaqui/ipmsg/pull/30) もマージ済み。両プラットフォーム同一ビルドソースへの配送を意図し、`[release-test]`付き最終main SHA `8e8738e77418cfb19d10c180530e14272a3aebee` でWindows/Android配布ワークフローが発火する構成とした。**本記録時点では今回のmain pushワークフローのrun ID、Release asset、再取得SHA/署名はツール上で未確認のため、配送完了とは扱わない。**
- Android同士・Android↔Windows実機ファイル転送、SAFの非seek provider、Wi-Fi切断復帰、2GiBの実機転送、Windows SmartScreen等の現物検収は未実施。受信承諾、保存先、失敗・取消、同報、履歴、旧TEXT/ACKを実機で回帰する。
- 最新実機検収および配送の証跡が得られたら本節へ追補する。Google Drive固定APKは更新していない。

---

# M6-1 完了記録（2026-10-22 JST）

- 実装・テスト・独立レビュー/P1/P2修正・PR #26マージ・Android/Windows Release配送は完了。**今回の新版の実機検収は未実施**。
- 完成main実装SHA: `43fe2e48a49cf54de3c82b8602e6ed6f3ed64131`。最終PR HEAD: `143dc5bf5fb8eb80f013b1daebee45d9ff3c911b`。PR: https://github.com/xiaqui/ipmsg/pull/26
- Android詳細画面/Windows個別履歴の本文コピー・確認付き1件削除、Android重複閉じる解消、Windows自端末ONLINE行/全端末・自分選択とrefresh保持を実装。
- 保留削除と本文writeを直列化。UI削除はworkerで実行。受信削除は本文を削除し、SHA256 digestと重複キーだけをtombstone保存して再送復活/改変を拒否。削除後のACKは履歴を再作成しない。相手履歴の遠隔削除/既送信本文の取消はしない。
- Android DB v1→v2は既存peer/letterを保持。Windowsも既存DBにtombstone表を追加。
- 共通ファイル転送: FILE_TRANSFER_V1_CONTRACT_JA.mdを正本とし、OFFER/ACCEPT/CHUNK/COMPLETE例、異常seq/offset/hash/能力と不正metadataの共通fixtureをAndroid/Pythonで検査。**ファイル送受信本体はM6-2未実装**。

## 品質証跡

- Android最終PR CI [39734884725](https://github.com/xiaqui/ipmsg/actions/runs/39734884725): SDK23/28/34含む77件、失敗0/skip0、Lint/assemble/署名/package/minSdk検査成功。
- Windows最終PR CI [39734884720](https://github.com/xiaqui/ipmsg/actions/runs/39734884720): core18件成功（Android生成hello/TEXT/ACKの逆方向試験含む）、Ruff成功、Windows17件成功/逆方向vector1件はLinux coreで実行、PyInstallerとEXE --version成功。
- ローカルPython17件成功/CI生成vector1件skip、Ruff/compileall成功。GUIはoffscreen自端末/全端末/refresh/名前/本文clipboard、削除はclaimed pending/進行中write競合/受信再送復活防止を検査。
- 独立エージェントレビューでP1なし。P2のGUI thread待ち、GUI試験不足、契約サンプル不足を修正。GitHub CodexのUTF8指摘も修正・thread解決。最終HEAD再確認でP1/P2なし。
- CIで検出したWindows locale/テストDBclose、Linux Qt runtime不足、Android能力試験のJSON escape依存を修正。最終CIのみを合格根拠とする。

## 同一完成main SHAからのRelease配送

両方ともprivate repository内prerelease。Actions Artifactは不使用。ビルド元は上記完成main SHA（PR merge refではない）。

| 対象 | Android | Windows |
|---|---|---|
| run ID | 39735284828 | 39735284783 |
| Release ID | 420384351 | 420383996 |
| tag | ipmsg-test-43fe2e48a49c-run-39735284828-1 | m5-windows-43fe2e48a49c-run-39735284783-1 |
| 実配布asset ID | 664934502 | 664932815 |
| ファイル | ipmsg-debug.apk | ipmsg-windows-43fe2e48a49c.zip |
| bytes | 2,135,652 | 53,016,914 |
| SHA-256 | 30d878234ae546438b786b889b077abef14526f52839e01717e74e6c77b1c3ac | 6a28f55aa73c25b766aa3e0605c9505826e9790e9d02d53d54ea3e32c0186e18 |

- Android: https://github.com/xiaqui/ipmsg/releases/tag/ipmsg-test-43fe2e48a49c-run-39735284828-1
- Windows: https://github.com/xiaqui/ipmsg/releases/tag/m5-windows-43fe2e48a49c-run-39735284783-1
- 両jobでdraft直添付→認証再取得→サイズ/SHA一致→prerelease公開成功。Release API asset digestとも一致。Windowsは既存workflowのM5命名を継承しているが、このsource SHAにはM6-1実装を含む。
- Android Release jobも77件/失敗0/skip0、Lint/assemble成功。v1/v2署名true、証明書SHA256 `dcfd2c8122274ec4148473c96b1853989c8d22e58e445d6ec4889ad5b34dffb2`、再取得APKの証明書も一致。package=com.xiaqui.ipmsg/minSdk23。
- Windowsは既存方式同様Authenticode未署名。ZIP再取得hash/サイズとRelease ID照合、EXE build/--versionは成功。実機起動/Defender/SmartScreenは今回未検証。
- **Google Drive固定ファイルは変更していない**。今回要求のRelease配送を完了。将来Drive更新時はこのRelease APKだけを取得し、固定ID/署名/サイズ/SHAを照合してから内容更新・再取得検証する。

## 再生成と残る実機検収

- Android: main refのrelease-android-apk.ymlを実行（接続経路にdispatchがない場合、既存条件の一度だけの[release-test]付きmain push）。同一jobのテスト/Lint/署名/再取得照合を成功させ新run/assetを追跡。
- Windows: main refのwindows-release.yml。固定依存、unittest/Ruff、PyInstaller、SHA256SUMS/PROVENANCE、draft直添付と再取得照合。Artifactを追加しない。
- 詳細検収: HANDOFF_M6_1_2026-10-22_JA.md。Android6/8/14とWindowsで本文コピー、1件削除、保留削除後再送停止、受信削除後復活防止、返信ボタン、自分/全端末/複数選択、既存双方向TEXT/ACK/保留復帰を実機確認する。今回の自動試験を実機合格と扱わない。
- 以降のM5/Android記録は履歴。旧「Windows未実装」「実機すべて未検証」等の現状判定は、最新TASKとHANDOFF_2026-10-18_JA.md追補/本節を優先。

---
# M5 Windows版 進捗（2026-10-19 UTC）

- 状態: 実装ブランチ作成中。PR、独立レビュー、CI、mainマージ、Release配送は未完了。
- 基準main: `55d1d353535211a60c93f0aecb9f77cc4746221c`。
- 選定: Python 3.12 + PySide6。通信/保存/暗号コアをGUIから分離し、Windows秘密鍵はユーザー単位DPAPIで保護する。
- 実装: Android v1互換の署名UDP探索、RSA鍵指紋、双方承認、RSA-OAEP(SHA-1/MGF1)+AES-256-GCM、署名TCP、保存後ACK、SQLite履歴、重複排除、10秒〜5分の指数バックオフ、既知IP再送、全端末（自分含む）/自分宛て/個別/複数、トレイ通知、任意自動起動。
- ローカル確認: Python unittest 7件成功、compileall成功、diff check成功。手元の旧チェックアウトにはGradle Wrapperがなく、Android共有ベクトル試験とWindows EXEビルドはCI待ち。
- 配送: `actions/upload-artifact` は新規workflowに不使用。同一Windows jobで試験→PyInstaller→draft Release直添付→再取得SHA-256/サイズ一致→prerelease公開する。
- 未検証: Windows 11実機起動、VAIO↔AndroidのUDP/TCP/ACK、Firewall案内、SmartScreen、ログイン自動起動。M6ファイル転送、M7重要便、iOSは対象外。
- 再開点: PR CIを通し、独立レビューのP1/P2を修正後にmainへマージ。main runのsource SHA/run ID/Release tag・ID/asset ID/サイズ/SHA-256を本書に追記する。

---

# Work進捗・再開手順

更新: 2026-10-17 JST（最新CI記録は2026-10-17 UTC）
状態: **LAN探索・オンライン判定の第2段階修正と復帰後再送の追補はPR #9・#11でmainへマージ済み。コード、63件テスト、Lint、assemble、署名検査、独立レビューは完了。3端末での実機再検証と、この完成main SHAからのRelease APK生成・Drive配送は未実施。Windows/iOS版は開始していない。**

## 追加修正 PR #11（2026-10-17 JST）

- [PR #11](https://github.com/xiaqui/ipmsg/pull/11) をマージ。完成main SHA: `2d032dec5221ae60846ad71abf65bc1f747ddc32`。第2段階修正の復帰後再送に対する追加対応。
- NetworkのIPv4構成変更時、同一prefix内での実IPv4アドレス変更も検知して、該当する承認済みpeerの保留メッセージ再試行を最大10秒以内に短縮する。試行回数と指数バックオフの履歴は維持。
- 署名検証済みHELLOで端末を発見した時も、当該peerの保留を再試行対象とする。他peerのバックオフは短縮しない。
- CodexレビューのP2「prefixが同じ場合にアドレス変更を見逃す」を追加commit `d264b3cc2a30398b0b38bd429ad8225928fa197c` で修正、レビューthread返信・解決済み。
- 追加修正最終CI: [39015098756](https://github.com/xiaqui/ipmsg/actions/runs/39015098756) 成功。実機検証とこの完成main SHA以降のAPK Release/Drive配送は未実施。

## Android LAN探索・オンライン判定 第2段階（2026-10-17 JST）

- 実装PR: [#9](https://github.com/xiaqui/ipmsg/pull/9)
- PR最終HEAD: `e3667d690f67dc5bb3899d730ef7e77884449f8c`
- 完成main実装SHA（squash merge）: `bc4ec6127c65ae75654d967d222f8669597357a2`
- 最終PR CI: [39014364854](https://github.com/xiaqui/ipmsg/actions/runs/39014364854)、job `117343285124`。Robolectric 63件、失敗/エラー0、未実行0。Lint、assembleDebug、package=`com.xiaqui.ipmsg`、minSdk=23、共有署名のv1/v2と証明書SHA-256照合に成功。
- PR merge ref用の一時APKは2,129,971 bytes、SHA-256 `6a3222386c926abe9efb6556ad77ad993365a4a15a8499213508e37180bb48b8`。`source_sha=1994d48d1ea75a98f2d58cb0c051387931cb7fb3` はPR merge refであり完成main SHAではない。保存・Release添付・配送しておらず、修正版配送物として使用禁止。

### 実機データから確認済みの事実と未確定の仮説

- 確認済み: Hand ↔ Ace III、Hand → XZ1、XZ1 → Hand（ACKあり）には成功例がある。したがって「XZ1/Android 8はUDP/TCP通信不能」とは扱わない。
- 確認済み: 最新診断のXZ1はUDP送信48/受信48、探索検証成功0、直近受信元192.168.1.25（自端末IP）。ただし48件すべてが自己受信だった証拠ではない。過去のTCP成功もUDP探索成功の証拠ではない。
- コードで確認済み: 保留送信は従来ONLINE端末だけに絞られ、OFFLINE表示のAce IIIにはTCP試行が入らなかった。サービス開始/終了や回線状態処理で最終発見時刻を広く消す経路もあった。
- 仮説: NoRoot Firewall、端末固有の省電力、Wi-Fi再接続、callback順序がUDP受信継続へ影響する可能性はある。停止後に改善した事実はあるが、単独原因とは未確定。

### 局所修正

- UDP受信を送信元IP、時刻、`自己HELLO` / `他端末HELLO` / `破棄`、破棄理由で分類。署名成功/拒否と分け、本文・公開鍵・秘密鍵は記録しない。
- 既存のUDPブロードキャスト探索を維持し、承認済み端末の現在LAN内の既知IPv4へ署名HELLOをユニキャストする。
- OFFLINE表示でも、承認済みかつ現在LAN内の既知IPへ1端末1件/周期でTCP配送を試す。試行前に永続化し、10秒から最大5分の指数バックオフ、3秒接続/5秒読取/8秒総時間制限を維持する。
- callbackごとに全peerを即時OFFLINE化しない。現在の非VPN Wi-Fi/Ethernetを遅延再照合し、空状態を再確認した場合だけ全失効する。世代番号で古い確認予約とTOCTOUを無効化し、別prefixのpeerだけ選択失効する。
- UDPのタイムアウト以外のI/O障害は握りつぶさず、待受ソケットを診断記録付きで再生成する。短いサービス再起動では35秒以内の署名済み最終発見を保持し、受信機能を明示OFFにした場合は失効する。
- 診断画面をAndroid 8の小画面でスクロール・文字選択可能にし、絶対時刻と経過時間を併記した。コピー機能を維持。
- 公開鍵ID、HELLO署名検証、本文暗号化/署名、認証ACK、message ID照合、重複排除は変更していない。古いIPが別端末へ再割当てされても、意図した公開鍵で検証できるACKなしに配送済みにならない。

### レビューと残る実機確認

- 独立レビューで、API 23の`onAvailable(null LinkProperties) → old onLost`、古い空確認予約、世代検査後のTOCTOUをP2として検出し、遅延二段確認・世代無効化・同期副作用・回帰テストで解消。最終HEADの残存P1/P2なし。
- GitHub CodexレビューのP2「UDPソケットI/O障害を内側で握りつぶす」を修正し、inline threadを解決。全レビューthread解決済み。
- **未検証**: XZ1でのUDP内訳（48件の自己/他端末/破棄分類）、XZ1 ↔ Hand回帰、Hand ↔ Ace III回帰、XZ1 → Ace IIIのOFFLINE既知IP TCP試行・ACK、Wi-Fi OFF/ON、アプリ/サービス再起動、ネットワーク切替、消灯/省電力、NoRoot Firewall ON/OFF。実機で成功するまで「不具合修正確認済み」と報告しない。

### 完成main SHAからのAPK再生成・固定Drive配送（容量回復後）

1. mainが `bc4ec6127c65ae75654d967d222f8669597357a2` 以上であることを確認し、main refの `release-android-apk.yml` を手動実行する。PR run、一時APK、既存Release、古いArtifactを流用しない。
2. 同一job内のunit test、Lint、assembleDebug、alias、v1/v2署名、証明書SHA-256、package、minSdk、SHA256SUMS、provenance検査が全て成功し、非公開draftへ添付したAPKを再取得・再照合後にprerelease公開したrunだけを採用する。
3. run ID、main source SHA、Release ID/tag、APK asset ID、APKサイズ/SHA-256/証明書を本書へ追記する。Releaseの`ipmsg-debug.apk`以外を配送しない。
4. 検証済みAPKでDrive固定ID `<repository-configured-id>` の内容を上書きし、固定URLと共有権限を維持する。rename/フォルダ移動は固定IDが変わらない範囲だけ可。
5. Driveから再取得し、Release assetとサイズ、SHA-256、byte-for-byte一致を確認してから配送完了とする。

現在のDrive固定IDは、2026-10-17 13:10:25 JSTにテストRelease asset `649374811`（source `a0da626b412b0224acdc6ddf47368f0e1ed975d6`、2,118,069 bytes、SHA-256 `a1a4de64fbfb65bdebd618b407d928540f8b56c078da36cd62b6c3471dcdb342`）で上書きし、再取得一致まで確認済み。ただしこれは第2段階修正前のAPKであり、今回の修正版として扱わない。

## GitHub Releases直接添付の実証実験（2026-10-17 JST）

- 結果: **成功**。Actions Artifactを使用せず、同一Release jobでテスト・Lint・ビルド・署名検査・draft添付・再取得検査・prerelease公開まで完結した。
- 実装PR: [#6](https://github.com/xiaqui/ipmsg/pull/6)（main `06f81c5142426a5e2d75897355a2f29dee6cbc5a`）、draft一覧反映遅延の修正PR: [#7](https://github.com/xiaqui/ipmsg/pull/7)（完成main SHA `a0da626b412b0224acdc6ddf47368f0e1ed975d6`）。
- 成功run: [38997429136](https://github.com/xiaqui/ipmsg/actions/runs/38997429136)、job `117292936850`。通常read-only build run [38997429134](https://github.com/xiaqui/ipmsg/actions/runs/38997429134) も成功。
- テスト: 57件、失敗0、未実行0。Lint／assembleDebug／package=`com.xiaqui.ipmsg`／minSdk=23が成功。
- 署名: v1/v2成功。証明書SHA-256 `dcfd2c8122274ec4148473c96b1853989c8d22e58e445d6ec4889ad5b34dffb2`。Releaseから再取得したAPKにも同じ証明書を再照合。
- Test prerelease: [ipmsg-test-a0da626b412b-run-38997429136-1](https://github.com/xiaqui/ipmsg/releases/tag/ipmsg-test-a0da626b412b-run-38997429136-1)
  - Release ID: `415550940`
  - APK asset ID: `649374811`
  - source SHA: `a0da626b412b0224acdc6ddf47368f0e1ed975d6`
  - APK: `ipmsg-debug.apk`、2,118,069 bytes
  - SHA-256: `a1a4de64fbfb65bdebd618b407d928540f8b56c078da36cd62b6c3471dcdb342`
  - Release APIのasset digestも同じ `sha256:a1a4de64fbfb65bdebd618b407d928540f8b56c078da36cd62b6c3471dcdb342`。
- 安全境界: PR／通常build workflowは `contents: read`。Release専用workflowだけ `contents: write` で、main ref以外の手動実行を拒否。APKはdraftのまま再取得検査し、全検査成功後だけprereleaseとして公開。
- 初回run [38996973493](https://github.com/xiaqui/ipmsg/actions/runs/38996973493) はdraft作成直後の一覧反映遅延で停止。Release ID `415548211`／APK asset ID `649359200` はdraftのまま非公開で、本番・配布物として扱わない。
- 独立レビュー: PR #6でPR書込権限、main外dispatch、公開前検査、旧Artifact手順をP1/P2として修正。PR #7で有界リトライと完全tag一致を再レビューし、最終残存P1/P2なし。全inline thread解決済み。
- Google Drive固定ID `<repository-configured-id>` は後続作業でこのRelease assetへ上書き済み。サイズ・SHA-256・byte-for-byte一致を再取得確認した。固定IDとURLは維持。Windows版開発は開始していない。
- 共通手順: [GITHUB_RELEASE_APK_DELIVERY_JA.md](GITHUB_RELEASE_APK_DELIVERY_JA.md)

## Android LAN探索・オンライン判定修正（2026-10-17 JST）

- PR: https://github.com/xiaqui/ipmsg/pull/4
- 作業ブランチ: `fix/android-lan-diagnostics`
- PR最終HEAD: `e31475abf2143b970592cb8764bcd8885608547a`
- 完成main実装SHA（squash merge）: `38e5c831c2ab03ab44fb1ab412f69b673a528c57`
- PRマージ日時: 2026-10-17 JST（2026-10-16 UTC）
- 実機観測: Xperia XZ1 CompactはONLINE判定が不安定。Rakuten Handとの通信成功例あり。Ace III宛ては保留0回のままで、TCP失敗ではなくONLINE判定前で止まっている可能性が高い。
- Nearby GamesのNSD修正と比較。両者ともMulticastLockを必要とするが、ipmsgはNSDではなく署名付きUDPブロードキャストを使用する。
- 原因: `ConnectivityManager.NetworkCallback` の利用可能／LinkProperties変更のたびに全peerの `seen` を0にしており、実機のcallback churnでONLINEがちらついた。
- 局所修正: 通常callbackでは最終発見を保持し、全LAN消失または有効IPv4 prefix membership喪失時だけoffline化。callback時は即時hello／保留再評価。MulticastLock取得失敗は可視化して探索サービスを継続。
- LAN診断: UDP送受信、helloの検証成功／拒否段階、端末別最終発見時刻、TCP送信試行／接続／接続失敗、TCP受信、ACK送受信／送信・ACK段階失敗、VPN、LAN prefix、受信ポート、保留／オンライン待ちを表示。本文・公開鍵・秘密鍵は含めない。
- 独立レビュー: TCP/ACK段階未分離、prefix変更／複数LAN／IPv4消失、テスト期待値、Unicode制御文字による診断行偽装を検出し、全て実装／回帰テストへ反映。最終HEAD `e31475a` の再レビューは残存P1/P2なし。
- GitHub自動レビューのP1「Android実装は旧フェーズ範囲外」は、今回のユーザー明示指示とTASK.md先頭の現行指示で非該当。P2の診断端末名制御文字はASCII／Unicode区切り／bidi FORMATをコードポイント単位で可視エスケープして解決。2つのinline threadは返信・解決済み。
- 最終PR CI: https://github.com/xiaqui/ipmsg/actions/runs/38925651415 （job `117056381967`）。57件、失敗0、未実行0。Lint／assembleDebug／署名検査／package／minSdk検査は成功。job全体のfailureはArtifact upload 2件だけ。
- CIが一時生成した未配送APK: 2,118,074 bytes、SHA-256 `e217dde615650ae910dcd0dd69b0004843c6bee916bed2f3f734f817bbfbe138`。Artifact作成前に容量上限で失敗したため、このAPKは取得・配送可能な完成物として扱わない。
- Windows版開発は未着手。この修正ではAndroidコードと関連文書以外を変更しない。
- 詳細な実機採取項目: [ANDROID_DEVICE_ACCEPTANCE_JA.md](ANDROID_DEVICE_ACCEPTANCE_JA.md)

### Artifact容量制限中の扱い

GitHub ActionsのArtifactストレージ容量制限によるupload失敗は既知の環境要因であり、開発停止条件にしない。unit test、Lint、assembleDebug、署名／badging／SHA検査までの結果を合否判断し、artifact uploadだけの失敗は分離して記録する。容量回復前に古いAPKを修正版として再配送しない。 最終run `38925651415` では `ipmsg-debug` と `ipmsg-checks` の両uploadが `Artifact storage quota has been hit. Usage is recalculated every 6-12 hours.` で失敗した。

### 修正版APK生成・固定URL配送再開（Release経路）

1. 本節の完成main SHAを確認し、必ずmain refの `release-android-apk.yml` をworkflow_dispatchする。古いReleaseや過去artifactを流用しない。
2. 同一jobでunit test（SDK 23/28/34）、Lint、assembleDebug、署名alias／証明書SHA-256、package=`com.xiaqui.ipmsg`、minSdk=23が成功したrun IDを確定する。
3. workflowがdraftへ添付したAPKを再取得し、サイズ、SHA-256、署名証明書を再照合してからprerelease公開したことを確認する。source SHA、run ID、Release ID/tag、APK asset IDを記録する。
4. Releaseの `ipmsg-debug.apk` を取得し、同時添付の `SHA256SUMS`、`provenance.txt`、`signing.txt`、`badging.txt`と照合する。Source code ZIPをAPKとして扱わない。
5. APKのサイズ／SHA-256を記録し、Drive固定ID `<repository-configured-id>` の内容を実APKで更新する。Drive上のrenameやフォルダ移動は固定IDが変わらない限り可。共有権限とURLを再確認する。
6. Driveから再取得し、Release assetとのサイズ、SHA-256、byte-for-byte一致を検証する。run／Release／asset／APK／Driveの値を本書へ追記する。
7. XZ1 Compact、Rakuten Hand、Ace IIIへ導入し、双方向UDP探索、署名、最終発見、TCP、ACK、VPNを診断画面で採取する。実機成功前に「実機修正済み」と断定しない。


## 実装／コミット／PR

- PR: https://github.com/xiaqui/ipmsg/pull/2 （squash merge済み）
- APKを生成したmain実装SHA: `57e627dd03edde76f53be10f178be74088ada38f`
- PR最終HEAD: `a5238ccd498781ba5399c572532e3c68a18a7986`
- この進捗／TASK更新は後続の文書変更。APKのソースSHAは上記実装SHAを参照する。
- 既存android由来の構成を使用。applicationId/namespace=`com.xiaqui.ipmsg`、表示名IP Messenger、minSdk23、target/compileSdk35、versionCode3／0.3.0。

| 範囲 | 実装 |
| --- | --- |
| M0 | 専用ID／表示名、Android6互換、CIのテスト・Lint・署名検査・来歴出力 |
| M1 | 署名付きIPv4 LAN発見、公開鍵指紋の双方照合／承認、暗号化個別テキスト |
| M2 | 全端末（承認済み＋自分）／複数／個別、自分宛て、SQLite送受信履歴、保存後の認証ACK |
| M3 | ユーザーONのconnectedDevice常駐受信、通知、Wi-Fi復帰、永続保留・再送・重複排除、承認解除 |

全画面封書・開封確認・ファイル・音声・時限封書・Nearby Games連携は未実装。要件はTASK.mdに保持。

## 検査／独立レビュー

- PR最終CI: https://github.com/xiaqui/ipmsg/actions/runs/38760905745 （成功）
- main配送用CI: https://github.com/xiaqui/ipmsg/actions/runs/38761412863 （成功）
- main build job ID: `116513346927`
- SDK23/28/34のRobolectricで **48件、失敗0、未実行0**。Lint／assembleDebug成功。
- 16項目を3 SDKで実行。署名付き発見、なりすまし／改ざん拒否、暗号化TCP実フレーム往復、独立同報と自分宛て、DB再オープン、保存失敗ロールバック、ACK欠落再受信、承認解除、再送バックオフ、UTF-8／JSON境界、通知PendingIntent分離、候補枠占有を検査。
- Android実サービスの常駐／Wi-Fi無線／Android Keystore実装／消灯を実機で確認した結果ではない。
- Codex独立レビュー対象: `6379e71626`。
- Copilot独立レビューを4回実施。対象SHA: `6379e71626`、`8803e16bf9`、`a34e396d2c`、`82323b78bb`。
- P1（別Store間の承認解除と探索の競合）は、探索更新から既存trusted列の書き戻しをなくして修正。
- P2: JSON最大エスケープ、LAN prefix、未知接続のワーカー占有／総時間制限、探索と配送分離、ACK失敗時通知、保留SQL検索、送信直前の承認再確認、常駐スイッチ、通知ルーティング、未承認候補の枠占有を修正。
- レビュー本文のPreviously missedも確認。「0 open findings」表示だけを合格と判断していない。12のinline threadは全て解決済み、本文にだけ記載された3項目にも対応済み。
- 最終の候補枠修正（be4393f）とCI条件更新は自己点検と回帰検査で検証。**この最終差分に対する独立再レビュー／人による暗号・サービス設計の承認を得た、とは扱わない。**
- 未承認候補はhostごと1件・全体16件。満杯時は古い未承認のみ入替、承認済みpeerは削除しない。64個の有効な署名付きIDを同一hostから投入しても、別hostの正規端末が登録・承認できることを検査。
- 実機手順: [TESTING.md](TESTING.md)

## 署名

main CIで4 Secretsの読み込み、alias照合、apksigner検証、キーストア証明書とのSHA-256一致を確認。
Secretsの値／秘密鍵は取得・記録していない。

- APK signature v1 / v2: 検証成功（min-sdk-version23）
- 証明書SHA-256: `dcfd2c8122274ec4148473c96b1853989c8d22e58e445d6ec4889ad5b34dffb2`
- package=`com.xiaqui.ipmsg`、minSdk23をaapt badgingで照合。

## APK／配布

必ず以下の鎖で取得する。古いPR用APKと混同しない。

| 項目 | 値 |
| --- | --- |
| mainソースSHA | 57e627dd03edde76f53be10f178be74088ada38f |
| Actions run ID | 38761412863 |
| artifact名／ID | ipmsg-debug / 11986061803 |
| artifact ZIPサイズ | 2,034,838 bytes |
| artifact ZIP SHA-256 | f7cea44afbbbdea41c2c438f3e79cff389ec932050a5f0e48327fc0d278a16bf |
| ZIP内のAPK | ipmsg-debug.apk |
| 実APKサイズ（CIで確認） | 2,105,118 bytes |
| 実APK SHA-256（CI／Drive再取得で確認） | 6ffef378b2d11152aed6eaedd2af7979aca41ec2125cc198c95ceb8d88421a0f |
| Driveファイル名／固定ID | ipmsg-debug.apk / <repository-configured-id> |
| Drive URL | <repository-configured delivery URL> |
| Drive配送日時 | 2026-10-16 02:44 JST（2026-10-15 17:44 UTC） |
| 検査artifact | ipmsg-checks / 11986371376 |

配布リンク: https://github.com/xiaqui/ipmsg/actions/runs/38761412863/artifacts/11986061803

ZIPにはAPKのほかSHA256SUMS、provenance.txt、signing.txt、badging.txtを収録。
2026-10-16 JSTにartifact ZIPを再取得・展開し、ZIP内の実APKをDriveへ新規配送した。Drive上に同名 `ipmsg-debug.apk` が存在しないことを事前確認し、wolf-chess等の他アプリ用固定ファイルは上書きしていない。
Driveから再取得したAPKは **2,105,118 bytes**、SHA-256 `6ffef378b2d11152aed6eaedd2af7979aca41ec2125cc198c95ceb8d88421a0f` で、展開元とbyte-for-byte一致した。今後は上記固定IDを更新して同じURLを維持する。

### 前回配送が止まった環境上の理由（解消済み）

1. 初期Windows環境でgit cloneは `getaddrinfo() thread failed to start`、gh認証はinvalid。接続済みGitHub APIで実装・PR・CIを完走。
2. artifact取得URLをWindowsで取得しようとして名前解決に失敗。Node／ブラウザの実行系もTransport closed。
3. 途中でクラウドLinux環境に切替後も、権限設定に旧Windowsパスが残り、`workdir=/tmp, shell=/bin/bash`でもコマンド開始前に次のエラー：
   `invalid sandbox permission path URI: <redacted local Windows path> is invalid on linux`
4. 権限の迂回や鍵・トークンの取り出しは行っていない。GitHub APIでのAPK完成と記録までは進めた。
5. 2026-10-16 JSTの再開時にはLinux実行が正常化し、取得・展開・照合・Drive配送・Drive再取得照合を完了した。

### 次回以降の固定URL配送

1. 対象main SHAと成功run、Release ID/tag、APK asset IDを確定し、Releaseの `ipmsg-debug.apk` を取得。
2. Release assetを同時添付のSHA／署名／provenance記録と照合。Source code ZIPをAPK名にしない。
3. Drive固定ID `<repository-configured-id>` の現在メタデータとファイル名 `ipmsg-debug.apk` を確認。
4. MIME `application/vnd.android.package-archive` の実APKで同じ固定IDを更新し、URLを維持。
5. Driveから再取得し、Release assetとのサイズ・SHA-256・byte-for-byte一致を確認して本書を更新。

wolf-chessの配送正本・事故例・完走ループ・自走配送資料の4本は参照済み。新しいツール定義を優先する。

## 実機／次の作業

Android6 Z3TC、Android7 Z4T、Android8 XZ1 Compact、Android14 Ace IIIでの導入・Keystore・相互発見・通信・消灯・再起動は**全て未検証**。
初回は同じWi-Fiで、双方の設定の「常駐受信を有効にする」をON、端末名を設定し、相手の設定にある指紋全桁を直接比較して双方で承認する。
詳細はTESTING.md。ゲストWi-Fiの端末間分離、IPv6専用LAN、時計の大きなずれ、OS省電力の制約に注意する。
M3の実装はここで停止。配送／実機検収以外でM4以降に進むには別の明示指示を待つ。





