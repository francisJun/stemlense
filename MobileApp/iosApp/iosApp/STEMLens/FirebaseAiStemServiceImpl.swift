import Foundation
import Shared
import UIKit
#if canImport(FirebaseAI)
import FirebaseAI
#endif

final class FirebaseAiStemServiceImpl: NSObject, IosStemAiBridge {

    func generateContent(
        modelName: String,
        prompt: String,
        systemInstruction: String?,
        responseMimeType: String?,
        imageBase64: String?,
        onResult: @escaping (String?, String?) -> Void
    ) {
        #if canImport(FirebaseAI)
        Task {
            do {
                let ai = FirebaseAI.firebaseAI(backend: .googleAI())
                let config = GenerationConfig(
                    temperature: responseMimeType == "application/json" ? 0.25 : 0.45,
                    responseMIMEType: responseMimeType
                )
                let sysContent: ModelContent? = systemInstruction.map { ModelContent(parts: $0) }
                let model = ai.generativeModel(
                    modelName: modelName,
                    generationConfig: config,
                    systemInstruction: sysContent
                )

                let response: GenerateContentResponse
                if let b64 = imageBase64,
                   let data = Data(base64Encoded: b64),
                   let image = UIImage(data: data) {
                    response = try await model.generateContent(image, prompt)
                } else {
                    response = try await model.generateContent(prompt)
                }

                DispatchQueue.main.async {
                    onResult(response.text, nil)
                }
            } catch {
                DispatchQueue.main.async {
                    onResult(nil, error.localizedDescription)
                }
            }
        }
        #else
        onResult(
            nil,
            "FirebaseAI Swift package is not yet linked in Xcode. Add FirebaseAI from firebase-ios-sdk and include your GoogleService-Info.plist."
        )
        #endif
    }
}
