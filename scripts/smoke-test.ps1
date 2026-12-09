$ErrorActionPreference='Stop'
function Call($method,$url,$body=$null,$headers=@{}) {
  $params=@{Method=$method;Uri=$url;Headers=$headers;ContentType='application/json'}
  if($null -ne $body){$params.Body=($body|ConvertTo-Json -Depth 10 -Compress)}
  Invoke-RestMethod @params
}
function Login($name){$r=Call POST 'http://127.0.0.1:8180/api/auth/login' @{username=$name;password='Demo@12345'};return @{Authorization="Bearer $($r.accessToken)"}}
function Check($ok,$label){if(-not $ok){throw "FAIL: $label"};Write-Host "PASS: $label"}
foreach($p in @(8180,8181,8182,8183,8184,8185,8186,8187,8188,8189,8190,8191,8192)){ $h=Call GET "http://127.0.0.1:$p/actuator/health";Check ($h.status -eq 'UP') "service $p health" }
$core='http://127.0.0.1:8180/api';$sim='http://127.0.0.1:8180/simulator';$t=Login 'teller';$mgr=Login 'manager';$a=Login 'auditor';$key=@{'X-Simulator-Key'='local-demo-simulator-secret-change-me'}
# Use a fresh isolated customer/account so this smoke test is repeatable.
$id=[guid]::NewGuid().ToString('N').Substring(0,12);$cust="SMC-$id";$acc="SMA-$id"
Call POST "$core/customers" @{id=$cust;fullName='Smoke Test Customer'} $t | Out-Null
Call POST "$core/kyc/$cust/verify" @{} $mgr | Out-Null
Call POST "$core/accounts" @{id=$acc;customerId=$cust;type='SAVINGS'} $t | Out-Null
function Branch($ref,$operation,$amount){return @{reference=$ref;accountNumber=$acc;operation=$operation;channel='BRANCH';amount=$amount;recognizedDevice=$true}}
function Balance(){return [decimal]((Call GET "$core/accounts" $null $t)|Where-Object {$_.id -eq $acc}).balance}
$deposit=Branch "D-$id" 'DEPOSIT' 60000
$r=Call POST "$core/deposits" @{reference=$deposit.reference;accountNumber=$acc;amount=$deposit.amount} $t;Check ($r.status -eq 'PENDING_APPROVAL') 'high amount maker-checker'
$r=Call POST "$core/transactions/$($deposit.reference)/approval" @{approve=$true} $mgr;Check ($r.status -eq 'POSTED') 'checker posts deposit'
Check ((Balance) -eq 60000) 'deposit balance'
$r=Call POST "$core/deposits" @{reference=$deposit.reference;accountNumber=$acc;amount=$deposit.amount} $t;Check ($r.status -eq 'POSTED' -and (Balance) -eq 60000) 'duplicate does not post again'
$upi=@{reference="U-$id";accountNumber=$acc;amount=5000;recognizedDevice=$true}
$r=Call POST "$sim/UPI" $upi $key;Check ($r.status -eq 'POSTED' -and (Balance) -eq 55000) 'simulated UPI debit';Check ($r.sagaState -eq 'COMPLETED') 'Saga confirmed'
Call POST "$core/cards" @{id="CC-$id";accountNumber=$acc;type='CREDIT';creditLimit=10000} $mgr | Out-Null
$credit=@{reference="C-$id";accountNumber=$acc;cardId="CC-$id";amount=3000;recognizedDevice=$true}
$r=Call POST "$sim/CREDIT_CARD" $credit $key;Check ($r.status -eq 'POSTED' -and (Balance) -eq 55000) 'credit card does not debit savings'
$bad=@{reference="B-$id";accountNumber=$acc;amount=1000;newBeneficiary=$true;unusualLocation=$true;recognizedDevice=$false}
$r=Call POST "$sim/UPI" $bad $key;Check ($r.status -eq 'BLOCKED' -and (Balance) -eq 55000) 'fraud block leaves balance unchanged';Check ($r.sagaState -eq 'COMPENSATED') 'Saga cancellation'
$j=@(Call GET "$core/transactions/$($upi.reference)/ledger" $null $a);Check ($j.Count -eq 2 -and ($j|Where-Object {$_.side -eq 'DEBIT'}).amount -eq ($j|Where-Object {$_.side -eq 'CREDIT'}).amount) 'balanced journal'
$eventFound=$false
for($i=0;$i -lt 20;$i++){ $events=Call GET "$core/notifications" $null $a; if($events|Where-Object {$_.reference -eq $upi.reference -and $_.status -eq 'POSTED'}){$eventFound=$true;break};Start-Sleep -Seconds 2 }
Check $eventFound 'Kafka outbox to notification inbox'
$ledgerFound=$false
for($i=0;$i -lt 20;$i++){try{$lines=@(Call GET "$core/ledger/$($upi.reference)" $null $a);if($lines.Count -eq 2 -and ($lines|Where-Object {$_.side -eq 'DEBIT'}).amount -eq ($lines|Where-Object {$_.side -eq 'CREDIT'}).amount){$ledgerFound=$true;break}}catch{};Start-Sleep -Seconds 2}
Check $ledgerFound 'Kafka ledger projection is balanced'
$wd=@{reference="W-$id";accountNumber=$acc;amount=1000}
$r=Call POST "$core/withdrawals" $wd $t;Check ($r.status -eq 'POSTED' -and (Balance) -eq 54000) 'withdrawal service posts once' 
Write-Host "Smoke test completed for account $acc. Records remain for inspection."
