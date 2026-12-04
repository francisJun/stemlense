import AVFoundation
import UIKit

final class IosCameraViewController: UIViewController, AVCapturePhotoCaptureDelegate {

    private let session = AVCaptureSession()
    private let photoOutput = AVCapturePhotoOutput()
    private var previewLayer: AVCaptureVideoPreviewLayer?
    private var flashEnabled = false

    private let onImageCaptured: (String) -> Void
    private let onCameraError: (String) -> Void

    init(
        onImageCaptured: @escaping (String) -> Void,
        onCameraError: @escaping (String) -> Void
    ) {
        self.onImageCaptured = onImageCaptured
        self.onCameraError = onCameraError
        super.init(nibName: nil, bundle: nil)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black
        configureSession()
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        previewLayer?.frame = view.bounds
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        if session.isRunning {
            DispatchQueue.global(qos: .userInitiated).async {
                self.session.stopRunning()
            }
        }
    }

    func setFlash(enabled: Bool) {
        flashEnabled = enabled
    }

    func capturePhoto() {
        let settings = AVCapturePhotoSettings()
        if photoOutput.supportedFlashModes.contains(.on) {
            settings.flashMode = flashEnabled ? .on : .off
        }
        photoOutput.capturePhoto(with: settings, delegate: self)
    }

    private func configureSession() {
        guard let device = AVCaptureDevice.default(.builtInWideAngleCamera, for: .video, position: .back),
              let input = try? AVCaptureDeviceInput(device: device),
              session.canAddInput(input),
              session.canAddOutput(photoOutput) else {
            onCameraError("Camera hardware is unavailable on this device.")
            return
        }

        session.beginConfiguration()
        session.sessionPreset = .photo
        session.addInput(input)
        session.addOutput(photoOutput)
        session.commitConfiguration()

        let layer = AVCaptureVideoPreviewLayer(session: session)
        layer.videoGravity = .resizeAspectFill
        layer.frame = view.bounds
        view.layer.addSublayer(layer)
        previewLayer = layer

        DispatchQueue.global(qos: .userInitiated).async {
            self.session.startRunning()
        }
    }

    func photoOutput(
        _ output: AVCapturePhotoOutput,
        didFinishProcessingPhoto photo: AVCapturePhoto,
        error: Error?
    ) {
        if let error {
            onCameraError(error.localizedDescription)
            return
        }
        guard let data = photo.fileDataRepresentation(),
              let rawImage = UIImage(data: data) else {
            onCameraError("Failed to read captured image bytes.")
            return
        }

        // Normalize orientation upright, crop to centered guide-box square (74%), and cap at 1024px
        let normalized = normalizeAndCropToGuideBox(image: rawImage)
        guard let jpegData = normalized.jpegData(compressionQuality: 0.88) else {
            onCameraError("Failed to encode cropped JPEG.")
            return
        }

        let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first!
        let fileUrl = dir.appendingPathComponent("stem_capture_\(UUID().uuidString).jpg")
        do {
            try jpegData.write(to: fileUrl, options: .atomic)
            onImageCaptured(fileUrl.path)
        } catch {
            onCameraError(error.localizedDescription)
        }
    }

    private func normalizeAndCropToGuideBox(image: UIImage) -> UIImage {
        let uprightSize = image.size
        let uprightRenderer = UIGraphicsImageRenderer(size: uprightSize)
        let upright = uprightRenderer.image { _ in
            image.draw(in: CGRect(origin: .zero, size: uprightSize))
        }

        guard let cg = upright.cgImage else { return upright }
        let minSide = CGFloat(min(cg.width, cg.height))
        let guideSize = minSide * 0.74
        let originX = (CGFloat(cg.width) - guideSize) / 2.0
        let originY = (CGFloat(cg.height) - guideSize) / 2.0
        let cropRect = CGRect(x: originX, y: originY, width: guideSize, height: guideSize)
        guard let croppedCg = cg.cropping(to: cropRect) else { return upright }

        let targetDimension = min(guideSize, 1024.0)
        let targetSize = CGSize(width: targetDimension, height: targetDimension)
        let scaleRenderer = UIGraphicsImageRenderer(size: targetSize)
        return scaleRenderer.image { _ in
            UIImage(cgImage: croppedCg).draw(in: CGRect(origin: .zero, size: targetSize))
        }
    }
}
