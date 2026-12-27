# Capturing call audio on Android and iOS

An assistant can only transcribe a call if it can get the audio. This compares the options. Platform rules were checked in December 2026 and may change.

## Conclusion

An ordinary app can't reliably record both sides of a mobile call. The two practical routes are **calls that pass through a server you control**, and **importing a recording made by the phone's own dialler**.

## Options

| Route | Android | iOS | Main drawback |
|---|---|---|---|
| Server-side recording through a phone provider | Yes | Yes | The user must set up forwarding or call through the service |
| Calls made inside the assistant's own internet calling app | Yes | Yes | Doesn't cover normal mobile calls |
| Importing the phone's own recording | Some phones | From iOS 18.1 | The user has to export or share the file |
| Speakerphone and microphone | Yes | Needs a second device | Poor audio, and the call must be on speaker |
| Rooted phone | Yes | No | Not suitable for ordinary users |

## Why an app can't just record the call

**Android**

- Capturing call audio needs the `CAPTURE_AUDIO_OUTPUT` permission, which is [only for privileged, pre-installed apps](https://developer.android.com/media/platform/sharing-audio-input).
- Playback capture, used by screen recorders, [covers only media, game and unknown audio](https://developer.android.com/media/platform/av-capture), so it doesn't include calls.
- Google Play has [barred the Accessibility API for call recording](https://9to5google.com/2022/04/21/google-will-block-all-third-party-call-recording-apps-on-play-store-from-may-11/) since May 2022.

**iOS**

- We found no public API that gives an app the audio of a normal phone call. CallKit provides the calling screens for internet calls.

## Built-in recording

- **Google Phone app:** available on [Pixel 6 and later with Android 14, and other phones with Android 9 or later](https://support.google.com/phoneapp/answer/9803950), in supported countries. Participants are told the call is being recorded.
- **iPhone:** calls can be recorded [from iOS 18.1](https://support.apple.com/en-us/121583), and the recording and transcript are saved in Notes.

## Consent

Consent rules differ by country and state. Tell everyone on the call, get their agreement, store recordings encrypted, and let users delete them.
