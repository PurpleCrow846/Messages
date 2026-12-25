> **Unofficial Fork Notice:** This is an unofficial fork of [Fossify Messages](https://github.com/FossifyOrg/Messages) by [Fossify](https://www.fossify.org), licensed under GPLv3. All credit for the original app goes to Fossify and its contributors.  
> **Modifications by PurpleCrow ([PurpleCrow846](https://github.com/PurpleCrow846)):**
> - **Nov 27, 2026:** auto-scroll to bottom on new incoming messages; global + per-thread auto-download media to phone (per-thread overrides global); a thread Media gallery button in thread settings; bold names in the main conversation list; a WhatsApp-style white circle unread message count badge.
> - **Dec 11, 2026:** fix for conversations from bulk-imported SMS (for example from SMS Import / Export) missing from the conversation list: the date and snippet are taken from the newest real message instead of the telephony provider's `threads` row (which is overwritten with the import time), threads that have messages but cannot be listed from the `threads` table are recovered, one malformed thread no longer aborts the list, and Settings gets a "Rebuild conversation list" diagnostic.
> - **Dec 11, 2026:** a contact page, opened by tapping the contact name in a conversation (modelled on the GrapheneOS Messaging contact page), with Make a call, Contact info and Media buttons, snooze chat (1 hour, 8 hours or 1 day), notification settings, archive/unarchive and block/unblock, plus the member list for group chats.
> - **Dec 20, 2026:** tapping the contact name at the top of a conversation now opens the conversation details (the same screen as the overflow menu's "Conversation details"), replacing the contact page added on Dec 11, 2026; restored the upstream font weight of contact names in the conversation list, so names are bold only for unread conversations again (the unread count badge is unchanged).
> - **Dec 25, 2026:** added opt-in `RELEASE_APP_ID_SUFFIX` Gradle property support for publishing R8-optimized, non-debuggable release APKs, and changed the debug build's launcher name from `Messages_debug` to `Messages`.

# Fossify Messages
<img alt="Logo" src="graphics/icon.webp" width="120" />

<a href='https://play.google.com/store/apps/details?id=org.fossify.messages'><img alt='Get it on Google Play' src='https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png' height=80/></a> <a href="https://f-droid.org/packages/org.fossify.messages/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on-en.svg" alt="Get it on F-Droid" height=80/></a> <a href="https://apt.izzysoft.de/fdroid/index/apk/org.fossify.messages"><img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png" alt="Get it on IzzyOnDroid" height=80/></a>

Fossify Messages is your trusted messaging companion, designed to enhance your messaging experience in various ways.

**📱 STAY CONNECTED WITH EASE:**  
With Fossify Messages, you can effortlessly send SMS and MMS messages to stay connected with your loved ones. Enjoy SMS/MMS based group messaging and express yourself with photos, emojis, and quick greetings.

**🚫 BLOCK UNWANTED MESSAGES:**  
Take control of your messaging experience with a robust blocking feature, easily preventing unwanted messages, even from unknown contacts. You can also export and import blocked numbers for hassle-free backup. Additionally, customize your experience by preventing messages with specific words or phrases from reaching your inbox.

**🔒 EFFORTLESS SMS BACKUP:**  
Say goodbye to worries about losing important messages. Fossify Messages offers convenient SMS backup functionality by allowing you to export and import your messages. This feature ensures that you can easily switch devices without losing your valuable conversations.

**🚀 LIGHTNING-FAST AND LIGHTWEIGHT:**  
Despite its powerful features, Fossify Messages boasts a remarkably small app size, making it quick and easy to download and install. Experience speed and efficiency while enjoying the peace of mind that comes with SMS backup.

**🔐 ENHANCED PRIVACY:**  
Customize what appears on your lock screen for added privacy. Choose to display only the sender, message content, or nothing at all. Your messages are in your control.

**🔍 EFFICIENT MESSAGE SEARCH:**  
Say goodbye to endless scrolling through conversations. Fossify Messages simplifies message retrieval with a quick and efficient search feature. Find what you need, when you need it.

**🌈 MODERN DESIGN & USER-FRIENDLY INTERFACE:**  
Enjoy a clean, modern design with a user-friendly interface. The app features a material design and a dark theme option, providing a visually appealing and comfortable user experience.

**🌐 OPEN-SOURCE TRANSPARENCY:**  
Your privacy is a top priority. Fossify Messages operates without requiring an internet connection, guaranteeing message security and stability. Our app is completely free of ads and does not request unnecessary permissions. Moreover, it is fully open-source, providing you with peace of mind, as you have access to the source code for security and privacy audits.

Make the switch to Fossify Messages and experience messaging the way it should be – private, efficient, and user-friendly. Download now and join our community committed to safeguarding your messaging experience.

➡️ Explore more Fossify apps: https://www.fossify.org<br>
➡️ Open-Source Code: https://www.github.com/FossifyOrg<br>
➡️ Join the community on Reddit: https://www.reddit.com/r/Fossify<br>
➡️ Connect on Telegram: https://t.me/Fossify

<div align="center">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_en-US.png" width="30%">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_en-US.png" width="30%">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_en-US.png" width="30%">
</div>

