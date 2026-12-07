param(
	[switch]$Launch,
	[string[]]$Versions = @("1.21.11", "26.1.1", "26.1.2", "26.2", "26.3")
)

$ErrorActionPreference = "Stop"
$root = (Resolve-Path -LiteralPath $PSScriptRoot).Path
$supportedVersions = @("1.21.11", "26.1.1", "26.1.2", "26.2", "26.3")
$workRoot = Join-Path $env:SystemDrive ("tb" + [guid]::NewGuid().ToString("N").Substring(0, 8))
$outputRoot = Join-Path $root "dist"
$javaVersionLine = (& java -version 2>&1 | Select-Object -First 1)
$javaVersionMatch = [regex]::Match($javaVersionLine, 'version "(?<version>\d+)')

if (-not $javaVersionMatch.Success -or [int]$javaVersionMatch.Groups["version"].Value -lt 25) {
	throw "Install JDK 25 or newer and make it available through JAVA_HOME or PATH."
}

if ($Versions.Count -eq 0 -or @($Versions | Where-Object { $_ -notin $supportedVersions }).Count -gt 0) {
	throw "Choose one or more supported versions: $($supportedVersions -join ', ')."
}

New-Item -ItemType Directory -Path $workRoot | Out-Null
New-Item -ItemType Directory -Path $outputRoot -Force | Out-Null

try {
	foreach ($version in $Versions) {
		$worktree = Join-Path $workRoot $version
		$output = Join-Path $outputRoot $version
		& git -C $root worktree add --detach $worktree $version
		if ($LASTEXITCODE -ne 0) {
			throw "Could not check out branch $version. Fetch or create all version branches first."
		}

		Push-Location $worktree
		try {
			& .\gradlew.bat build
			if ($LASTEXITCODE -ne 0) {
				throw "Build failed for Minecraft $version."
			}

			New-Item -ItemType Directory -Path $output -Force | Out-Null
			Get-ChildItem -LiteralPath (Join-Path $worktree "build\libs") -Filter "*.jar" |
				Where-Object { $_.Name -notlike "*-sources.jar" } |
				Copy-Item -Destination $output -Force

			if ($Launch) {
				& .\gradlew.bat runClient
				if ($LASTEXITCODE -ne 0) {
					throw "Minecraft $version did not launch successfully."
				}
			}
		} finally {
			Pop-Location
			& git -C $root worktree remove --force $worktree
		}
	}
} finally {
	if (Test-Path -LiteralPath $workRoot) {
		[System.IO.Directory]::Delete($workRoot, $false)
	}
}

Get-ChildItem -LiteralPath $outputRoot -Recurse -Filter "*.jar" | Select-Object -ExpandProperty FullName
