$ErrorActionPreference = 'Stop'

$projectDirectory = Split-Path -Parent $PSScriptRoot
$sourceDirectory = Join-Path $projectDirectory 'build/upstream/kubejs-26.3-source'
$runtimeDirectory = Join-Path $projectDirectory 'build/kubejs-runtime'
$sourceCommit = '5bc30427c41de5c885c7be1178d3745b7b1b06fa'

if (-not (Test-Path -LiteralPath (Join-Path $sourceDirectory '.git'))) {
    New-Item -ItemType Directory -Path $sourceDirectory -Force | Out-Null
    git -C $sourceDirectory init --quiet
    if ($LASTEXITCODE -ne 0) { throw 'Could not initialize the KubeJS checkout' }
    git -C $sourceDirectory fetch --depth 1 https://github.com/Kube-Mods/KubeJS.git $sourceCommit
    if ($LASTEXITCODE -ne 0) { throw 'Could not fetch the KubeJS 26.3 port' }
    git -C $sourceDirectory checkout --quiet --detach FETCH_HEAD
    if ($LASTEXITCODE -ne 0) { throw 'Could not check out the KubeJS 26.3 port' }
}

$headCommit = git -C $sourceDirectory rev-parse HEAD
if ($LASTEXITCODE -ne 0 -or $headCommit -ne $sourceCommit) {
    throw "Expected KubeJS commit $sourceCommit in $sourceDirectory"
}

$settingsPath = Join-Path $sourceDirectory 'settings.gradle.kts'
$settings = [IO.File]::ReadAllText($settingsPath)
if (-not $settings.Contains('pluginManagement {')) {
    $repositories = @"
pluginManagement {
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases")
    }
}

"@
    [IO.File]::WriteAllText($settingsPath, "$repositories`n$settings")
}

$buildPath = Join-Path $sourceDirectory 'build.gradle.kts'
$build = [IO.File]::ReadAllText($buildPath).Replace('id("net.neoforged.moddev") version "2.0.147"',
    'id("net.neoforged.moddev") version "2.0.148"')
[IO.File]::WriteAllText($buildPath, $build)

$propertiesPath = Join-Path $sourceDirectory 'gradle.properties'
$properties = [IO.File]::ReadAllText($propertiesPath).Replace('26.3.0.89', '26.3.0.118')
[IO.File]::WriteAllText($propertiesPath, $properties)

# The upstream PR's class names and mixin config agree, so rename the two source files.
$mixinDirectory = Join-Path $sourceDirectory 'src/main/java/dev/latvian/mods/kubejs/core/mixin'
foreach ($type in 'RegistryLoadTask', 'ResourceManagerRegistryLoadTask') {
    $oldFile = Join-Path $mixinDirectory "$type.java"
    $newFile = Join-Path $mixinDirectory "${type}Mixin.java"
    if (Test-Path -LiteralPath $oldFile) {
        Move-Item -LiteralPath $oldFile -Destination $newFile
    }
}

$registryMixinPath = Join-Path $mixinDirectory 'RegistryLoadTaskMixin.java'
$registryMixin = [IO.File]::ReadAllText($registryMixinPath)
$loaderImport = 'import dev.latvian.mods.kubejs.recipe.RecipeResourceLoader;'
if (-not $registryMixin.Contains($loaderImport)) {
    $registryMixin = $registryMixin.Replace('import net.minecraft.core.WritableRegistry;',
        "$loaderImport`nimport net.minecraft.core.WritableRegistry;")
    [IO.File]::WriteAllText($registryMixinPath, $registryMixin)
}

Push-Location $sourceDirectory
try {
    & .\gradlew.bat jar --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'The KubeJS 26.3 runtime build failed' }
} finally {
    Pop-Location
}

New-Item -ItemType Directory -Path $runtimeDirectory -Force | Out-Null
Copy-Item -LiteralPath (Join-Path $sourceDirectory 'build/libs/kubejs-neoforge-26.3-8.1.0.jar') -Destination $runtimeDirectory

$runtimeDependencies = @(
    @{ Name = 'rhino'; Version = '2101.2.8-build.91'; Sha256 = '1D53D962AA4DAC54BCBB4F998C1845980CF194318F1D6B1580EA6AC15CCE5EF3' }
    @{ Name = 'better-advanced-tooltips'; Version = '2603.1.1-build.13'; Sha256 = '850BC376EEE93BC866C9DA84DB41798E3F67AF84DA992A7B9BD08B114F7FD36C' }
)
foreach ($dependency in $runtimeDependencies) {
    $name = $dependency.Name
    $version = $dependency.Version
    $jarName = "$name-$version.jar"
    $destination = Join-Path $runtimeDirectory $jarName
    if (-not (Test-Path -LiteralPath $destination)) {
        Invoke-WebRequest "https://maven.latvian.dev/releases/dev/latvian/mods/$name/$version/$jarName" -OutFile $destination
    }
    if ((Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash -ne $dependency.Sha256) {
        throw "Unexpected SHA-256 for $destination"
    }
}

Write-Output "KubeJS 26.3 runtime files are in $runtimeDirectory"
