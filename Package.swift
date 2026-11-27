// swift-tools-version: 5.9
//
// Swift Package for native iOS apps that consume the shared Kotlin/Compose code.
// The url and checksum lines are rewritten by `scripts/release-xcframework.sh`,
// which builds the XCFramework, attaches it to a GitHub Release and tags this manifest.
// Until the first release is published the placeholder values below do not resolve.
import PackageDescription

let package = Package(
    name: "WeatherdriveKit",
    platforms: [.iOS(.v15)],
    products: [
        .library(name: "WeatherdriveKit", targets: ["WeatherdriveKit"])
    ],
    targets: [
        .binaryTarget(
            name: "WeatherdriveKit",
            url: "https://github.com/markst/weatherdrive-app/releases/download/v0.0.0/WeatherdriveKit.xcframework.zip", // release:url
            checksum: "0000000000000000000000000000000000000000000000000000000000000000" // release:checksum
        )
    ]
)
