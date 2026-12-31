import GalleryKit
import SwiftUI

// The bars and the list are iOS's own, which is where their Liquid Glass comes from. Compose draws each page.
@main
struct GalleryApp: App {
    private let groups = IosGalleryKt.galleryGroups()

    @AppStorage("plainList") private var plain = false

    var body: some Scene {
        WindowGroup {
            if plain {
                plainList
            } else {
                ShellView(onPlainList: { plain = true })
                    .ignoresSafeArea()
            }
        }
    }

    private var plainList: some View {
        NavigationStack {
            List {
                ForEach(groups, id: \.name) { group in
                    Section(group.name) {
                        ForEach(group.pages, id: \.self) { page in
                            NavigationLink(page, value: page)
                        }
                    }
                }
            }
            .navigationTitle("rui")
            .toolbar {
                Button("App shell") { plain = false }
            }
            .navigationDestination(for: String.self) { page in
                PageView(name: page)
                    .ignoresSafeArea()
                    .navigationTitle(page)
                    .navigationBarTitleDisplayMode(.inline)
            }
        }
    }
}

private struct ShellView: UIViewControllerRepresentable {
    let onPlainList: () -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        IosGalleryKt.galleryShell(onPlainList: onPlainList)
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}

private struct PageView: UIViewControllerRepresentable {
    let name: String

    func makeUIViewController(context: Context) -> UIViewController {
        IosGalleryKt.galleryPage(name: name)
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
