// Test-only macOS helper: locate the SDL window belonging to the launched process.
import CoreGraphics
import Foundation
let pid = Int(CommandLine.arguments[1])!
let windows = CGWindowListCopyWindowInfo([.optionOnScreenOnly, .excludeDesktopElements], kCGNullWindowID) as! [[String: Any]]
for window in windows {
    if window[kCGWindowOwnerPID as String] as? Int == pid,
       window[kCGWindowLayer as String] as? Int == 0,
       let bounds = window[kCGWindowBounds as String] as? [String: Any],
       let x = bounds["X"] as? Int, let y = bounds["Y"] as? Int,
       let width = bounds["Width"] as? Int, let height = bounds["Height"] as? Int {
        print("\(x) \(y) \(width) \(height)")
        exit(0)
    }
}
exit(1)
