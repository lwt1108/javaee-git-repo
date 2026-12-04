# VCT CN Manager - One-click demo launcher
# Double-click 启动演示.bat in the same folder

$ErrorActionPreference = 'Continue'
$project = $PSScriptRoot
$backend = Join-Path $project 'backend'
$jar = Join-Path $backend 'target\vct-cn-manager-1.0.0.jar'
$logOut = 'C:\Users\Public\Documents\vct-cn-manager-demo-out.log'
$logErr = 'C:\Users\Public\Documents\vct-cn-manager-demo-err.log'
$url = 'http://localhost:8080/login'

function Write-Step($msg) { Write-Host "[DEMO] $msg" -ForegroundColor Cyan }
function Test-Port($port) {
    $c = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    return [bool]$c
}

# 0. Already running: just open browser
if (Test-Port 8080) {
    Write-Step 'Service already running, opening browser...'
    Start-Process $url
    exit 0
}

Write-Step 'Preparing demo environment...'

# 1. Locate Java
$javaExe = $null
if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $javaExe = "$env:JAVA_HOME\bin\java.exe"
} elseif (Get-Command java -ErrorAction SilentlyContinue) {
    $javaExe = (Get-Command java).Source
} elseif (Test-Path 'C:\Program Files\Java\jdk-21.0.13+9\bin\java.exe') {
    $javaExe = 'C:\Program Files\Java\jdk-21.0.13+9\bin\java.exe'
}
if (-not $javaExe) {
    Write-Host 'ERROR: Java not found. Please install JDK 17+.' -ForegroundColor Red
    exit 1
}
Write-Step "Java: $javaExe"
$env:JAVA_HOME = Split-Path (Split-Path $javaExe)

# 2. Build if jar missing or sources are newer
$sourceDir = Join-Path $backend 'src'
$sourceNewer = $false
if (Test-Path $jar) {
    $jarTime = (Get-Item $jar).LastWriteTimeUtc
    $sourceNewer = [bool](Get-ChildItem $sourceDir -Recurse -File -ErrorAction SilentlyContinue |
                          Where-Object { $_.LastWriteTimeUtc -gt $jarTime } | Select-Object -First 1)
}
if ((-not (Test-Path $jar)) -or $sourceNewer) {
    if (Test-Path $jar) { Write-Step 'Sources changed, rebuilding with Maven...' }
    else { Write-Step 'Jar not found, building with Maven...' }
    if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
        Write-Host 'ERROR: Maven not found. Run mvn clean package first.' -ForegroundColor Red
        exit 1
    }
    & mvn -f (Join-Path $backend 'pom.xml') -DskipTests clean package
    if (-not (Test-Path $jar)) {
        Write-Host 'ERROR: Maven build failed, see output above.' -ForegroundColor Red
        exit 1
    }
}

# 3. Read datasource credentials from application.yml
$ymlPath = Join-Path $backend 'src\main\resources\application.yml'
$yml = Get-Content $ymlPath -Raw
$dbUser = [regex]::Match($yml, 'username:\s*(.+)').Groups[1].Value.Trim()
$dbPass = [regex]::Match($yml, 'password:\s*(.+)').Groups[1].Value.Trim()
if (-not $dbUser) { $dbUser = 'root' }
if (-not $dbPass) { $dbPass = '123456' }

# 4. Locate MySQL binaries
$mysqld = Get-ChildItem 'C:\Program Files\MySQL' -Recurse -Filter 'mysqld.exe' -ErrorAction SilentlyContinue |
          Sort-Object LastWriteTime -Descending | Select-Object -First 1 -ExpandProperty FullName
if (-not $mysqld) {
    Write-Host 'ERROR: MySQL server not found. Please install MySQL 8.' -ForegroundColor Red
    exit 1
}
$mysql = Join-Path (Split-Path $mysqld) 'mysql.exe'
if (-not (Test-Path $mysql)) {
    $mysql = Get-ChildItem 'C:\Program Files\MySQL' -Recurse -Filter 'mysql.exe' -ErrorAction SilentlyContinue |
             Select-Object -First 1 -ExpandProperty FullName
}

# 5. Try configured MySQL on 3306
& $mysql -h '127.0.0.1' -P 3306 -u $dbUser "-p$dbPass" -e 'SELECT 1;' 2>$null | Out-Null
$usePrivateMysql = ($LASTEXITCODE -ne 0)
$dbArgs = @()

if ($usePrivateMysql) {
    Write-Step 'Configured MySQL login failed, starting private MySQL on port 3307...'

    $demoData = 'C:\Users\Public\Documents\vct-cn-mysql-demo-data'
    $ini = 'C:\Users\Public\Documents\vct-cn-mysql-demo.ini'
    if ((Test-Path $demoData) -and (-not (Test-Path (Join-Path $demoData 'mysql')))) {
        Remove-Item -Recurse -Force $demoData
    }
    New-Item -ItemType Directory -Force -Path $demoData | Out-Null

    $base = $mysqld.Replace('\','/').Replace('/bin/mysqld.exe','')
    $data = $demoData.Replace('\','/')
    $iniContent = @"
[mysqld]
basedir=$base
datadir=$data
log-error=$data/mysql.err
pid-file=$data/mysql.pid
port=3307
bind-address=127.0.0.1
enable-named-pipe=1
socket=MYSQL
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
default_authentication_plugin=mysql_native_password
lower_case_table_names=2
"@
    [IO.File]::WriteAllText($ini, $iniContent, [Text.Encoding]::ASCII)

    if (-not (Test-Path (Join-Path $demoData 'mysql'))) {
        Write-Step 'First run: initializing private database, about 10-30 seconds...'
        & $mysqld "--defaults-file=$ini" --initialize-insecure 2>$null | Out-Null
    }

    if (-not (Test-Port 3307)) {
        Start-Process -FilePath $mysqld -ArgumentList @("--defaults-file=$ini") -WindowStyle Hidden | Out-Null
        for ($i = 0; $i -lt 30; $i++) {
            Start-Sleep -Seconds 1
            if (Test-Port 3307) { break }
        }
    }

    $setUserSql = "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '123456'; CREATE USER IF NOT EXISTS 'root'@'127.0.0.1' IDENTIFIED WITH mysql_native_password BY '123456'; GRANT ALL PRIVILEGES ON *.* TO 'root'@'127.0.0.1' WITH GRANT OPTION; FLUSH PRIVILEGES;"
    & $mysql --pipe --socket=MYSQL -uroot -e $setUserSql 2>$null | Out-Null

    $sqlSource = Join-Path $project 'sql\vct_cn.sql'
    $versionSource = Join-Path $project 'sql\demo-data.version'
    $dataVersion = if (Test-Path $versionSource) { (Get-Content $versionSource -Raw).Trim() } else { '1' }
    $dataMarker = 'C:\Users\Public\Documents\vct-cn-manager-data-version.txt'
    $lastVersion = if (Test-Path $dataMarker) { (Get-Content $dataMarker -Raw).Trim() } else { '' }

    & $mysql -h '127.0.0.1' -P 3307 -uroot -p123456 -e "SELECT COUNT(*) FROM vct_cn_manager.user;" 2>$null | Out-Null
    $dbReady = ($LASTEXITCODE -eq 0)
    if ((-not $dbReady) -or ($lastVersion -ne $dataVersion)) {
        Write-Step 'Importing SQL schema and sample data...'
        $sqlCopy = 'C:\Users\Public\Documents\vct-cn-mysql-demo.sql'
        Copy-Item $sqlSource $sqlCopy -Force
        & $mysql -h '127.0.0.1' -P 3307 -uroot -p123456 -e "source $($sqlCopy.Replace('\','/'))" 2>$null | Out-Null
        if ($LASTEXITCODE -eq 0) { Set-Content -Path $dataMarker -Value $dataVersion -Encoding ASCII }
    }

    $jdbc = 'jdbc:mysql://127.0.0.1:3307/vct_cn_manager?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
    $dbArgs = @("-Dspring.datasource.url=$jdbc")
    Write-Step 'Private database ready.'
} else {
    Write-Step 'Connected to existing MySQL on port 3306.'
}

# 6. Start Spring Boot app
Write-Step 'Starting application, please wait...'
Start-Process -FilePath $javaExe -ArgumentList ($dbArgs + @('-jar', $jar)) -WindowStyle Hidden `
              -RedirectStandardOutput $logOut -RedirectStandardError $logErr | Out-Null

$started = $false
for ($i = 0; $i -lt 60; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Port 8080) { $started = $true; break }
}
if (-not $started) {
    Write-Host 'ERROR: Application failed to start. Log tail:' -ForegroundColor Red
    Get-Content $logErr -Tail 30 -ErrorAction SilentlyContinue
    exit 1
}

Write-Step 'Application started, opening browser...'
Start-Process $url
Write-Step 'Demo URL: http://localhost:8080/login'
Write-Step 'Admin: admin/admin123 | Normal user: user/user123'
exit 0
