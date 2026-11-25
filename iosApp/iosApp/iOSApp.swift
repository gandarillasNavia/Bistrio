import SwiftUI
import FirebaseCore
import Shared

@main
struct iOSApp: App {
    init() {
        FirebaseApp.configure()
        KoinModules_iosKt.doInitKoinIos()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}