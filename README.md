# FluentFriend — Java Spring Boot Website

A Duolingo-inspired English learning & speaking coach website built with **Java 17**, **Spring Boot 3**, **Tailwind CSS**, and the **Web Speech API**.

## Features
- **Java Grammar Coach REST API (`POST /api/chat`)**: Analyzes learner sentences in Java, detects common ESL grammar mistakes, and returns friendly explanations + natural corrections.
- **Voice Input & Speaker Output**: Uses browser SpeechRecognition (mic) and SpeechSynthesis (speaker with 1.0x / 0.75x beginner speed).
- **Speaking Jams (`GET /api/jams`)**: 6 guided 3-step real-life roleplays (Coffee Shop, Job Interview / Resume Pitch, Directions, etc.).
- **Practice & Mistake Notebook (`GET /api/quizzes`)**: Bite-sized grammar quizzes and a saved Mistake Notebook.

## 1. Run Locally in VS Code
1. Install **Java 17+** and the **Extension Pack for Java** in VS Code (plus Maven, or use VS Code's Java runner).
2. Unzip `fluentfriend-java.zip` and open the `fluentfriend-java` folder in VS Code.
3. Open a terminal in VS Code and run:
   ```bash
   mvn spring-boot:run
   ```
   *(Or open `src/main/java/com/fluentfriend/FluentFriendApplication.java` and click **Run**).*
4. Open **http://localhost:8080** in Google Chrome or Microsoft Edge.

## 2. Push to GitHub & Deploy Live (Free on Render)
1. Push this `fluentfriend-java` folder to a public GitHub repository.
2. Go to **https://render.com**, click **New + -> Web Service**, and connect your GitHub repo.
3. Choose **Docker** as the Environment (the included `Dockerfile` builds and runs your Java 17 Spring Boot app automatically).
4. Click **Deploy Web Service** to get your live HTTPS URL for your resume!
