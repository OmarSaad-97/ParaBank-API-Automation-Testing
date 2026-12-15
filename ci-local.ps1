$base = "http://localhost:8080/parabank"

# 1. Wait for ParaBank
for ($i = 0; $i -lt 30; $i++) {
    try {
        Invoke-WebRequest -Uri "$base/index.htm" -UseBasicParsing | Out-Null
        Write-Host "ParaBank is up"; break
    } catch { Start-Sleep -Seconds 5 }
}

# 2. Reset test data (use the endpoint from the admin page's Initialize button)
Invoke-WebRequest -Uri "$base/<initialize-endpoint>" -UseBasicParsing | Out-Null

# 3. Run the tests and remember the result
mvn -B clean test -Dgroups=AccountServices
$testExit = $LASTEXITCODE

# 4. Build the report even if tests failed
mvn -B allure:report

# 5. Return the test result so a CI system would see the failure
exit $testExit