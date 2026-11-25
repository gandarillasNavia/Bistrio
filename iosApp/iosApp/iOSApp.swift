import SwiftUI
import Shared

@main
struct iOSApp: App {
    init() { KoinModules_iosKt.doInitKoinIos() }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}