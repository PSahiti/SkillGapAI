# SkillGap AI

AI-powered career skill gap analyzer for students.

## Features
- Student profile
- Resume (PDF) skill extraction
- Skill gap analysis with match percentage
- AI roadmap, interview questions and project ideas
- Progress tracker
- Career comparison with radar chart

## Built with
Core Java (HttpServer), HTML, CSS, JavaScript, Gemini API, PDFBox, Gson

## How to run (Windows)
1. Set your API key, then reopen the terminal:
   `setx GEMINI_API_KEY "your-key"`
2. Create the output folder if it is missing:
   `mkdir out`
3. Compile and run:

```
javac -d out -cp "lib/*" src/*.java
java -cp "out;lib/*" Main
```

4. Open http://localhost:8080

## Future improvements
- Learning milestones
- A detailed career switch simulator