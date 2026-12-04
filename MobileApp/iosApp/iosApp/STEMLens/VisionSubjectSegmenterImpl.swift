import CoreImage
import Foundation
import Shared
import UIKit
import Vision

final class VisionSubjectSegmenterImpl: NSObject, IosVisionSegmenterBridge {

    private let ciContext = CIContext()

    func segmentSubject(
        sourceImagePath: String,
        outputCutoutPath: String,
        onComplete: @escaping (KotlinBoolean, String?) -> Void
    ) {
        DispatchQueue.global(qos: .userInitiated).async {
            if #available(iOS 17.0, *) {
                guard let image = UIImage(contentsOfFile: sourceImagePath),
                      let cgImage = image.cgImage else {
                    DispatchQueue.main.async {
                        onComplete(KotlinBoolean(value: false), "Unable to load captured image.")
                    }
                    return
                }

                let request = VNGenerateForegroundInstanceMaskRequest()
                let handler = VNImageRequestHandler(cgImage: cgImage, options: [:])
                do {
                    try handler.perform([request])
                    guard let observation = request.results?.first else {
                        DispatchQueue.main.async {
                            onComplete(KotlinBoolean(value: false), "No foreground subject detected.")
                        }
                        return
                    }
                    let maskedBuffer = try observation.generateMaskedImage(
                        ofInstances: observation.allInstances,
                        from: handler,
                        croppedToInstancesExtent: true
                    )
                    let ciImage = CIImage(cvPixelBuffer: maskedBuffer)
                    guard let outputCg = self.ciContext.createCGImage(ciImage, from: ciImage.extent),
                          let pngData = UIImage(cgImage: outputCg).pngData() else {
                        DispatchQueue.main.async {
                            onComplete(KotlinBoolean(value: false), "Could not encode PNG cutout.")
                        }
                        return
                    }
                    let outUrl = URL(fileURLWithPath: outputCutoutPath)
                    try FileManager.default.createDirectory(
                        at: outUrl.deletingLastPathComponent(),
                        withIntermediateDirectories: true
                    )
                    try pngData.write(to: outUrl, options: .atomic)
                    DispatchQueue.main.async {
                        onComplete(KotlinBoolean(value: true), nil)
                    }
                } catch {
                    DispatchQueue.main.async {
                        onComplete(KotlinBoolean(value: false), error.localizedDescription)
                    }
                }
            } else {
                DispatchQueue.main.async {
                    onComplete(KotlinBoolean(value: false), "Foreground mask requires iOS 17 or newer.")
                }
            }
        }
    }
}
