# JARVIS AI — Phase 1

Android app (Kotlin). Package: com.alita.ai

## Phase 1 mein kya hai
- Home screen: ALITA AI title, MIC button (speech to text), CHAT aur SETTINGS buttons
- RGB side glow: screen ke kinaron par rang khud badalte hain (sirf app khuli ho tab)
- Settings: owner naam, language (English / Urdu / Saraiki), Gemini aur ElevenLabs API keys
  (encrypted save, poori key kabhi nahi dikhti), permissions ka status aur Kholo button

## Abhi kya nahi hai (agle phases mein)
- ALITA ki awaaz ka jawab (Gemini chat), ElevenLabs voice, WhatsApp/Telegram, YouTube, Play Store,
  coding, video editing, Quotex analysis, background service (app band hone par glow chalna)

## Termux se build (GitHub Actions ke zariye)
Phone par poora Android SDK chalana mushkil hai, isliye Termux se code GitHub par bhejein,
GitHub khud APK banayega.

1. Termux kholen aur chalayen:
   pkg update -y && pkg upgrade -y
   pkg install -y git unzip
   termux-setup-storage
2. ZIP ko unzip karein:
   cd ~/storage/downloads
   unzip ALITA-AI-Termux.zip -d ~/ALITA-AI
   cd ~/ALITA-AI
3. Git repo banayein:
   git init
   git add .
   git commit -m "ALITA AI phase 1"
   git branch -M main
4. github.com par naya repository banayein (naam: alita-ai, khali rakhein).
   Phir Termux mein (USERNAME apna GitHub username likhein):
   git remote add origin https://github.com/USERNAME/alita-ai.git
   git push -u origin main
   Password ki jagah GitHub ka Personal Access Token dein.
5. GitHub repo > Actions > "Build ALITA APK" > run hogi. Green tick aane par
   neeche Artifacts mein ALITA-AI-debug-apk download karein.
6. ZIP/APK khol kar install karein (Install from unknown sources allow karein).

## Agar build fail ho
Actions ka error log copy karke bhejein. Usi ke hisaab se fix hoga.

## Permissions
Mic aur Contacts ki permission app ke andar se mangi jaegi. Display over other apps aur
Accessibility Settings se manually on karni hongi.
