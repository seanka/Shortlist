import SwiftUI
import Shared

struct ContentView: View {
    // Smoke test: calls into the KMP shared module. `sharedModuleGreeting()` is
    // a top-level function in Platform.kt, exposed to Swift as PlatformKt.
    private let greeting = PlatformKt.sharedModuleGreeting()

    var body: some View {
        VStack(spacing: 12) {
            Text("Shortlist")
                .font(.largeTitle)
                .bold()
            Text(greeting)
                .multilineTextAlignment(.center)
                .foregroundStyle(.secondary)
        }
        .padding()
    }
}

#Preview {
    ContentView()
}
