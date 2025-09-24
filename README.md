# ML Kit GenAI APIs Quickstart

* [Read more about ML Kit GenAI APIs](https://developers.google.com/ml-kit/genai)

## Introduction

This sample app demonstrates how to use the following GenAI APIs:

- [Image Description](https://developers.google.com/ml-kit/genai/image-description/android) - Provides short descriptions for images.

- [Proofreading](https://developers.google.com/ml-kit/genai/proofreading/android) - Polishes short content by refining grammar and fixing spelling errors.

- [Rewriting](https://developers.google.com/ml-kit/genai/rewriting/android) - Rewords content in different styles, such as formally, concise, or even with emojis.

- [Summarization](https://developers.google.com/ml-kit/genai/summarization/android) - Summarizes articles and chat conversations into 1-3 bullet points.

## Prerequisites

- Android Studio (latest version recommended)
- Android SDK with minimum API level 31
- Java 17
- Device or emulator running Android API 31 or higher

## Setup Instructions

1. **Clone the repository:**
   ```bash
   git clone <your-repo-url>
   cd GeminiNano_MLKit
   ```

2. **Configure Android SDK:**
   - Create a `local.properties` file in the project root
   - Add your Android SDK path:
   ```
   sdk.dir=/path/to/your/android/sdk
   ```
   - On macOS/Linux, typically: `/Users/username/Library/Android/sdk`
   - On Windows, typically: `C:\Users\username\AppData\Local\Android\sdk`

3. **Open in Android Studio:**
   - Open Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to and select the cloned project folder

4. **Build and run:**
   - Allow Android Studio to sync and download dependencies
   - Connect an Android device (API 31+) or start an emulator
   - Click the "Run" button or press `Shift + F10`

## Important Notes

- **Minimum API Level:** This app requires Android API 31 or higher due to ML Kit GenAI API requirements
- **Device Requirements:** ML Kit GenAI APIs may require specific device capabilities or Google Play Services
- **Internet Connection:** Some features may require an active internet connection
- **First Run:** The app may need to download ML models on first use, which requires an internet connection

## Troubleshooting

- If you encounter build errors, ensure your Android SDK is up to date
- Make sure you have Java 17 configured in your development environment
- If ML Kit features don't work, check that Google Play Services is updated on your device
- Some GenAI features may not be available on all devices or regions

## Support

* [Documentation](https://developers.google.com/ml-kit/genai)
* [Stack Overflow](https://stackoverflow.com/questions/tagged/mlkit)

## License

Copyright 2025 Google, Inc.

Licensed to the Apache Software Foundation (ASF) under one or more contributor
license agreements. See the NOTICE file distributed with this work for
additional information regarding copyright ownership. The ASF licenses this
file to you under the Apache License, Version 2.0 (the "License"); you may not
use this file except in compliance with the License. You may obtain a copy of
the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
License for the specific language governing permissions and limitations under
the License.
