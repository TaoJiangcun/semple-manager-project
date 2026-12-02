[CmdletBinding(DefaultParameterSetName = 'Release')]
param(
    [Parameter(Mandatory, ParameterSetName = 'PackageOnly')]
    [switch]$PackageOnly,
    [Parameter(Mandatory, ParameterSetName = 'DeployOnly')]
    [switch]$DeployOnly
)

$ErrorActionPreference = 'Stop'
$destination = 'root@10.1.3.33'
# The test server is directly reachable from the release workstation.
$sshOptions = @('-o', 'ProxyCommand=none')
$projectDir = Join-Path $PSScriptRoot '../..'
$targetDir = Join-Path $projectDir 'semple-manager-out/target'
$archiveName = 'semple-manager-out.tar.gz'
$archivePath = Join-Path $targetDir $archiveName

Push-Location $projectDir
try {
    if ($DeployOnly) {
        if (-not (Test-Path -LiteralPath $archivePath -PathType Leaf)) {
            throw "Package not found at $archivePath. Run with -PackageOnly first."
        }
    } else {
        Write-Host 'Building semple-manager-out and its dependencies'
        & mvn -B -pl semple-manager-out -am clean package
        if ($LASTEXITCODE -ne 0) { throw 'Maven build failed.' }

        & tar.exe -czf $archivePath -C $targetDir semple-manager-out.jar lib
        if ($LASTEXITCODE -ne 0) { throw 'Unable to archive the JAR and lib directory.' }
    }

    $checksum = (Get-FileHash -Algorithm SHA256 -LiteralPath $archivePath).Hash.ToLowerInvariant()
    Write-Host "Package $((Resolve-Path -LiteralPath $archivePath).Path)"
    Write-Host "SHA256 $checksum"
    if ($PackageOnly) { return }

    # Normalize line endings for Windows checkouts before sending the Bash script.
    $deploySource = Get-Content -Raw -LiteralPath (Join-Path $PSScriptRoot 'release-out.sh')
    [IO.File]::WriteAllText((Join-Path (Resolve-Path -LiteralPath $targetDir).Path 'release-out.sh'), ($deploySource -replace "`r`n", "`n"))

    $stage = & ssh @sshOptions $destination 'mktemp -d /tmp/semple-manager.XXXXXX'
    if ($LASTEXITCODE -ne 0) {
        throw "SSH staging command failed on $destination (exit $LASTEXITCODE)."
    }
    if ($stage -isnot [string] -or $stage -cnotmatch '^/tmp/semple-manager\.[A-Za-z0-9]{6}$') {
        throw 'The server did not return a valid staging directory.'
    }

    Write-Host "Uploading to ${destination}:$stage"
    Push-Location $targetDir
    try {
        & scp @sshOptions "./$archiveName" './release-out.sh' "${destination}:$stage/"
        if ($LASTEXITCODE -ne 0) { throw "Upload failed. Server staging directory is $stage." }
    } finally {
        Pop-Location
    }

    & ssh @sshOptions $destination "bash '$stage/release-out.sh' '$stage' '$checksum'"
    if ($LASTEXITCODE -ne 0) { throw 'Deployment failed. Check the server output for the rollback result.' }
} finally {
    Pop-Location
}
