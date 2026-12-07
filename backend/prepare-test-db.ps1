$sql = @'
CREATE DATABASE IF NOT EXISTS bandflow_test;
GRANT ALL PRIVILEGES ON `bandflow\_test`.* TO 'bandflow'@'%';
'@

docker compose exec mysql mysql -u root -p -e $sql

if ($LASTEXITCODE -ne 0) {
    throw "Test database preparation failed"
}

Write-Host "Test database is ready" -ForegroundColor Green