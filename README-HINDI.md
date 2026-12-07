# HOME CALENDAR – Android Project

यह Google AI Studio से मिला मूल Android प्रोजेक्ट है। मौजूदा ऐप का नाम **Home Calendar** रखा गया है और मूल ऐप कोड/डिजाइन को यथावत रखा गया है। GitHub Actions workflow जोड़ा गया है जिससे Debug APK बनाया जा सके।

## GitHub पर APK बनाना

1. इस ZIP को Extract करें।
2. Extract किए गए सभी project files और folders को अपने GitHub repository के root में upload करें। `.github` folder भी upload होना चाहिए।
3. GitHub repository में **Actions** tab खोलें।
4. `Android APK Build` workflow चुनें और **Run workflow** दबाएँ। पहली बार `main` या `master` branch पर push करने से भी workflow चल सकता है।
5. सफल build के बाद workflow run के नीचे **Artifacts** में `home-calendar-debug-apk` डाउनलोड करें।

## जरूरी जानकारी

- यह workflow अभी **Debug APK** बनाता है, जो परीक्षण/इंस्टॉल के लिए है।
- Uptodown पर प्रकाशित करने के लिए सामान्यतः **Release APK** को अपनी निजी upload keystore से sign करना चाहिए। Keystore और passwords को GitHub Secrets में सुरक्षित रखकर अलग release workflow बनाना होगा। अपनी keystore/password किसी को सार्वजनिक रूप से न दें और keystore का backup रखें।
- ऐप का वर्तमान Android application ID `com.aistudio.utsav3dwidget.kqxmvp` ही रखा गया है। भविष्य के updates में यही ID और वही signing key इस्तेमाल करें।
- मूल ZIP में Gradle Wrapper scripts/jar शामिल नहीं थे, इसलिए GitHub workflow में Gradle 9.3.1 install करके build किया जाता है।
- Build की सफलता GitHub Actions पर dependencies और Android SDK setup के बाद ही confirm होगी; इस ZIP को यहां Android build करके test नहीं किया गया है।
