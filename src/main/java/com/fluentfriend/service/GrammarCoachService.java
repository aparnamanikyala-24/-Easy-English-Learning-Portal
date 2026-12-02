package com.fluentfriend.service;

import com.fluentfriend.model.ChatModels.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GrammarCoachService {

    private record UserRecord(String name, String email, String password) {}
    private final Map<String, UserRecord> users = new ConcurrentHashMap<>();

    public GrammarCoachService() {
        users.put("demo@fluentfriend.com", new UserRecord("Alex", "demo@fluentfriend.com", "123456"));
    }

    public AuthResponse signup(AuthRequest req) {
        if (req.name() == null || req.name().isBlank() ||
            req.email() == null || req.email().isBlank() ||
            req.password() == null || req.password().length() < 4) {
            return new AuthResponse(false, "Please enter your name, email, and a password (at least 4 characters).", null, null);
        }
        String email = req.email().trim().toLowerCase();
        if (users.containsKey(email)) {
            return new AuthResponse(false, "An account with this email already exists. Please log in instead!", null, null);
        }
        String name = req.name().trim();
        users.put(email, new UserRecord(name, email, req.password()));
        return new AuthResponse(true, "Account created! Welcome to FluentFriend.", name, email);
    }

    public AuthResponse login(AuthRequest req) {
        if (req.email() == null || req.email().isBlank() || req.password() == null) {
            return new AuthResponse(false, "Please enter your email and password.", null, null);
        }
        String email = req.email().trim().toLowerCase();
        UserRecord user = users.get(email);
        if (user == null || !user.password().equals(req.password())) {
            return new AuthResponse(false, "Invalid email or password. Try signing up if you are new!", null, null);
        }
        return new AuthResponse(true, "Welcome back, " + user.name() + "!", user.name(), user.email());
    }

    private record GrammarRule(
            Pattern pattern,
            Function<Matcher, String> replacement,
            String tip,
            boolean requiresPastContext
    ) {}

    private static final List<GrammarRule> RULES = List.of(
            new GrammarRule(Pattern.compile("\\b(didn't|did not)\\s+went\\b", Pattern.CASE_INSENSITIVE),
                    m -> m.group(1) + " go", "After 'didn't' or 'did not', use the base verb 'go' instead of 'went'.", false),
            new GrammarRule(Pattern.compile("\\b(didn't|did not)\\s+ate\\b", Pattern.CASE_INSENSITIVE),
                    m -> m.group(1) + " eat", "After 'didn't', use the base verb 'eat' instead of 'ate'.", false),
            new GrammarRule(Pattern.compile("\\b(didn't|did not)\\s+saw\\b", Pattern.CASE_INSENSITIVE),
                    m -> m.group(1) + " see", "After 'didn't', use the base verb 'see' instead of 'saw'.", false),
            new GrammarRule(Pattern.compile("\\b(didn't|did not)\\s+came\\b", Pattern.CASE_INSENSITIVE),
                    m -> m.group(1) + " come", "After 'didn't', use the base verb 'come' instead of 'came'.", false),
            new GrammarRule(Pattern.compile("\\bhobbies\\s+to\\s+do\\b", Pattern.CASE_INSENSITIVE),
                    m -> "hobbies are", "Use 'my hobbies are...' or 'my favorite hobby is...' instead of 'hobbies to do'.", false),
            new GrammarRule(Pattern.compile("\\bhobby\\s+to\\s+do\\b", Pattern.CASE_INSENSITIVE),
                    m -> "hobby is", "Use 'my hobby is...' instead of 'hobby to do'.", false),
            new GrammarRule(Pattern.compile("\\bstucking\\b", Pattern.CASE_INSENSITIVE),
                    m -> "stuck", "'Stuck' is already the right form—we don't add '-ing' to 'stuck'.", false),
            new GrammarRule(Pattern.compile("\\bI\\s+am\\s+agree\\b", Pattern.CASE_INSENSITIVE),
                    m -> "I agree", "'Agree' is a verb on its own, so just say 'I agree' without 'am'.", false),
            new GrammarRule(Pattern.compile("\\bI\\s+am\\s+boring\\b", Pattern.CASE_INSENSITIVE),
                    m -> "I am bored", "Say 'I am bored' when you feel bored. ('I am boring' means you make others bored!)", false),
            new GrammarRule(Pattern.compile("\\bmy\\s+friend\\s+(he|she)\\b", Pattern.CASE_INSENSITIVE),
                    m -> "my friend", "You don't need both 'my friend' and 'he/she'—just use 'my friend'!", false),
            new GrammarRule(Pattern.compile("\\b(he|she|it|my friend)\\s+go\\b", Pattern.CASE_INSENSITIVE),
                    m -> m.group(1) + " goes", "With 'he', 'she', 'it', or one person ('my friend'), add '-es' to 'go' -> 'goes'.", false),
            new GrammarRule(Pattern.compile("\\b(in|at)\\s+(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday)\\b", Pattern.CASE_INSENSITIVE),
                    m -> "on " + m.group(2), "Always use 'on' before days of the week (e.g., 'on Monday').", false),
            new GrammarRule(Pattern.compile("\\bI\\s+have\\s+(\\d+)\\s+years(\\s+old)?\\b", Pattern.CASE_INSENSITIVE),
                    m -> "I am " + m.group(1) + " years old", "In English, use 'I am [number] years old' to talk about age.", false),
            new GrammarRule(Pattern.compile("\\bmore\\s+better\\b", Pattern.CASE_INSENSITIVE),
                    m -> "better", "'Better' already means 'more good', so you don't need 'more'.", false),
            new GrammarRule(Pattern.compile("\\bmore\\s+easier\\b", Pattern.CASE_INSENSITIVE),
                    m -> "easier", "'Easier' already means 'more easy', so drop 'more'.", false),
            new GrammarRule(Pattern.compile("\\blisten\\s+music\\b", Pattern.CASE_INSENSITIVE),
                    m -> "listen to music", "Always say 'listen to' before music, a song, or a person.", false),
            new GrammarRule(Pattern.compile("\\bexplain\\s+me\\b", Pattern.CASE_INSENSITIVE),
                    m -> "explain to me", "Say 'explain to me' (or 'explain it to me').", false),
            new GrammarRule(Pattern.compile("\\bdiscuss\\s+about\\b", Pattern.CASE_INSENSITIVE),
                    m -> "discuss", "'Discuss' already includes 'about', so just say 'discuss [topic]'.", false),
            new GrammarRule(Pattern.compile("\\breturn\\s+back\\b", Pattern.CASE_INSENSITIVE),
                    m -> "return", "'Return' already means 'go/come back', so you don't need 'back'.", false),
            new GrammarRule(Pattern.compile("\\bpeoples\\b", Pattern.CASE_INSENSITIVE),
                    m -> "people", "'People' is already plural—no 's' needed!", false),
            new GrammarRule(Pattern.compile("\\binformations\\b", Pattern.CASE_INSENSITIVE),
                    m -> "information", "'Information' is uncountable in English, so it never takes an 's'.", false),
            new GrammarRule(Pattern.compile("\\bchilds\\b", Pattern.CASE_INSENSITIVE),
                    m -> "children", "The plural of 'child' is 'children', not 'childs'.", false),
            new GrammarRule(Pattern.compile("\\bYesterday\\s+I\\s+am\\b", Pattern.CASE_INSENSITIVE),
                    m -> "Yesterday I was", "Since 'yesterday' is in the past, use 'was' instead of 'am'.", false),
            new GrammarRule(Pattern.compile("\\b(because|and)\\s+I\\s+am\\s+sick\\b", Pattern.CASE_INSENSITIVE),
                    m -> m.group(1) + " I was sick", "When talking about yesterday or the past, switch 'I am' to 'I was'.", true),
            new GrammarRule(Pattern.compile("\\bdoes\\s+not\\s+learns\\b", Pattern.CASE_INSENSITIVE),
                    m -> "does not learn", "After 'does not', keep the verb simple: 'learn' without '-s'.", false),
            new GrammarRule(Pattern.compile("\\bi\\b"),
                    m -> "I", "Always capitalize 'I' when referring to yourself.", false)
    );

    public ChatResponse analyzeAndReply(String rawMessage, int turnCount) {
        String original = rawMessage == null ? "" : rawMessage.trim();
        String corrected = original;
        List<String> tips = new ArrayList<>();

        boolean hasPastContext = Pattern.compile("\\byesterday\\b|\\blast\\s+(week|night|month|year)\\b", Pattern.CASE_INSENSITIVE)
                .matcher(corrected)
                .find();

        for (GrammarRule rule : RULES) {
            if (rule.requiresPastContext() && !hasPastContext) continue;
            Matcher matcher = rule.pattern().matcher(corrected);
            if (matcher.find()) {
                matcher.reset();
                StringBuilder sb = new StringBuilder();
                while (matcher.find()) {
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(rule.replacement().apply(matcher)));
                }
                matcher.appendTail(sb);
                corrected = sb.toString();
                tips.add(rule.tip());
            }
        }

        if (!corrected.isEmpty() && Character.isLowerCase(corrected.charAt(0))) {
            corrected = Character.toUpperCase(corrected.charAt(0)) + corrected.substring(1);
            if (tips.isEmpty() && !corrected.equals(original)) {
                tips.add("Start sentences with a capital letter.");
            }
        }
        if (corrected.length() > 2 && !corrected.matches(".*[.!?]$")) {
            corrected = corrected + ".";
        }

        boolean hasFix = !tips.isEmpty();
        String buddyReply = buildBuddyReply(original, turnCount);

        return new ChatResponse(original, corrected, hasFix, tips, buddyReply, false);
    }

    private String buildBuddyReply(String userText, int turnCount) {
        String lower = userText.toLowerCase();
        if (lower.matches(".*\\b(hi|hello|hey)\\b.*")) {
            return "Hey! Good to talk with you. How's your day going? What would you like to chat about today?";
        }
        if (lower.matches(".*\\b(coding|code|java|programming|project|app|website|developer)\\b.*")) {
            return "That's awesome! Coding is such a fun skill. What kind of project are you working on right now?";
        }
        if (lower.matches(".*\\b(hobby|hobbies|favourite|favorite|free time|enjoy|enjoyed)\\b.*")) {
            return "Nice! Having a hobby you enjoy is the best way to relax. How often do you get time for it?";
        }
        if (lower.matches(".*\\b(interview|resume|job|work|office)\\b.*")) {
            return "Sounds like you're preparing well! What kind of role or company are you aiming for?";
        }
        if (lower.matches(".*\\b(sick|tired|bored|sad|stuck|hard|difficult)\\b.*")) {
            return "I hear you—some days feel like that. Take it easy! What's one thing that usually cheers you up?";
        }
        if (lower.matches(".*\\b(movie|music|song|game|cricket|food|coffee|pizza)\\b.*")) {
            return "Haha, I like that too! What's your all-time favorite one?";
        }
        if (lower.matches(".*\\b(gym|walk|morning|weekend|saturday|sunday|monday)\\b.*")) {
            return "That sounds like a solid routine. What else do you usually do on weekends?";
        }
        List<String> naturalFollowUps = List.of(
                "Oh really? Tell me a bit more about that!",
                "That's interesting—what happened after that?",
                "I get what you mean! How did you feel about it?",
                "Nice! What are your plans for the rest of the day?"
        );
        return naturalFollowUps.get(Math.abs(turnCount) % naturalFollowUps.size());
    }

    public List<JamTopic> getJams() {
        return List.of(
                new JamTopic("hobby", "🎨 My Favorite Hobby", "Beginner",
                        "Speak for 1 minute about what you love doing in your free time and why.",
                        List.of("What is your hobby?", "When did you start?", "How does it make you feel?")),
                new JamTopic("phone", "📱 A Day Without My Phone", "Everyday",
                        "Imagine spending 24 hours without your smartphone. What would you do?",
                        List.of("How would you feel?", "What activities would you do?", "Would it be good or hard?")),
                new JamTopic("project", "💻 Why I Built This Project", "Career",
                        "Explain your English-learning Java project in 1 minute as if in an interview.",
                        List.of("What problem does it solve?", "Which tech did you use?", "What did you learn?")),
                new JamTopic("trip", "✈️ A Memorable Trip", "Beginner",
                        "Talk about a place you visited with friends or family that you really enjoyed.",
                        List.of("Where did you go?", "Who went with you?", "What was the best moment?")),
                new JamTopic("learning", "🏫 Online Learning vs. Classroom", "Career",
                        "Share your thoughts on learning online compared to sitting in a physical classroom.",
                        List.of("Which one do you prefer?", "What are the benefits?", "What are the challenges?")),
                new JamTopic("morning", "☀️ My Ideal Morning Routine", "Everyday",
                        "Describe how you would like to start a productive and happy day.",
                        List.of("What time do you wake up?", "What do you eat or drink?", "How do you plan your day?"))
        );
    }

    public List<GdTopic> getGdTopics() {
        return List.of(
                new GdTopic(
                        "ai-education",
                        "🤖 AI in Education: Helpful or Harmful?",
                        "Common placement GD topic on whether AI helps students or reduces critical thinking.",
                        List.of(
                                new GdMessage("Maya", "Panelist 1", "Good afternoon everyone. I feel AI is a great learning companion—it explains tough concepts instantly and helps students practice English."),
                                new GdMessage("Arjun", "Panelist 2", "I see your point, Maya, but over-reliance on AI can hurt problem-solving skills if students copy answers blindly."),
                                new GdMessage("Priya", "Panelist 3", "True, Arjun. That is why schools should teach how to use AI ethically as a tutor rather than a shortcut.")
                        ),
                        List.of(
                                "I agree with Priya—AI is useful when used as a guide, not a shortcut.",
                                "In my view, AI saves time for beginners who want daily speaking practice.",
                                "We should balance AI tools with strong fundamentals and independent thinking."
                        )
                ),
                new GdTopic(
                        "skills-vs-degree",
                        "🎓 Skills vs. College Degrees",
                        "Interview GD topic on what matters more for freshers getting hired today.",
                        List.of(
                                new GdMessage("Maya", "Panelist 1", "In today's tech industry, companies hire people who can actually build projects, even beyond marks on a marksheet."),
                                new GdMessage("Arjun", "Panelist 2", "That's fair, yet a college degree still gives structured fundamentals, discipline, and teamwork experience."),
                                new GdMessage("Priya", "Panelist 3", "Both work together—a degree opens the interview door, while real-world skills and projects help you clear it.")
                        ),
                        List.of(
                                "I believe practical skills and live projects matter most in interviews.",
                                "A degree gives a strong foundation, and projects prove we can apply it.",
                                "Companies today look for problem-solving skills along with communication."
                        )
                ),
                new GdTopic(
                        "remote-work",
                        "💻 Work From Home vs. Office",
                        "Classic HR & corporate GD topic on productivity, teamwork, and work-life balance.",
                        List.of(
                                new GdMessage("Maya", "Panelist 1", "Working from home saves hours of daily traffic and lets employees focus deeply in a comfortable environment."),
                                new GdMessage("Arjun", "Panelist 2", "However, freshers often miss out on quick mentorship and team bonding when everyone works remotely."),
                                new GdMessage("Priya", "Panelist 3", "A hybrid model solves both—collaborating in the office twice a week and doing focused work from home.")
                        ),
                        List.of(
                                "For freshers, working from the office helps us learn faster from seniors.",
                                "I support a hybrid model because it gives both flexibility and teamwork.",
                                "Remote work is great for productivity if communication is clear."
                        )
                ),
                new GdTopic(
                        "startups-vs-mnc",
                        "🚀 Startups vs. Big MNCs for Freshers",
                        "Debate where a graduate learns and grows faster at the start of their career.",
                        List.of(
                                new GdMessage("Maya", "Panelist 1", "Startups give freshers huge ownership—you get to build real features from day one and learn fast."),
                                new GdMessage("Arjun", "Panelist 2", "On the other hand, big MNCs offer structured training, job stability, and established engineering processes."),
                                new GdMessage("Priya", "Panelist 3", "It depends on your goal: startups accelerate hands-on learning, while MNCs build strong process discipline.")
                        ),
                        List.of(
                                "I prefer startups because freshers get hands-on experience quickly.",
                                "MNCs are great for structured training and long-term stability.",
                                "Both paths are good as long as we keep learning new technologies."
                        )
                ),
                new GdTopic(
                        "social-media",
                        "📱 Social Media: Career Tool or Distraction?",
                        "Discuss how social media impacts focus, networking, and student productivity.",
                        List.of(
                                new GdMessage("Maya", "Panelist 1", "Platforms like LinkedIn and GitHub help students showcase projects, network with recruiters, and learn for free."),
                                new GdMessage("Arjun", "Panelist 2", "Yes, but short-form reels and constant notifications easily steal hours of study time every day."),
                                new GdMessage("Priya", "Panelist 3", "The platform isn't the problem—setting daily screen limits turns social media into a career asset.")
                        ),
                        List.of(
                                "Used wisely, social media helps us network and find job opportunities.",
                                "I agree with Arjun that endless scrolling hurts concentration.",
                                "Setting a daily time limit helps us get the benefits without distraction."
                        )
                )
        );
    }

    public GdResponse respondInGd(GdRequest req) {
        ChatResponse analysis = analyzeAndReply(req.message(), req.round());
        String lower = analysis.original().toLowerCase();
        int round = Math.max(1, req.round());

        String mayaReply;
        String arjunReply;
        String priyaReply;

        if (round == 1) {
            if (lower.contains("agree") || lower.contains("support") || lower.contains("hybrid") || lower.contains("balance")) {
                mayaReply = "I'm glad you brought up that balance! Adding a real example makes that point stand out in an interview.";
                arjunReply = "Good point. Still, what challenge do you think people face when trying to apply that in real life?";
                priyaReply = "Nice start! Let's hear one more practical reason why your approach works well.";
            } else {
                mayaReply = "That's a strong opening perspective! You stated your view clearly.";
                arjunReply = "Interesting angle—could there be any downside to that if a whole team adopts it?";
                priyaReply = "Building on both points, how would you summarize the biggest benefit for freshers?";
            }
        } else if (round == 2) {
            mayaReply = "That example explains it really well! In a real GD, backing up your point like that scores extra marks.";
            arjunReply = "Fair enough—I actually agree with that part when there are clear guidelines in place.";
            priyaReply = "We're wrapping up the round—what is your final 1-sentence conclusion for the panel?";
        } else {
            List<String> mayaPool = List.of(
                    "Well put! Your point ties the whole discussion together nicely.",
                    "Great closing thought—clear, polite, and confident!"
            );
            List<String> arjunPool = List.of(
                    "I appreciate how you addressed both sides before concluding.",
                    "Strong summary! That sounded just like a real placement GD."
            );
            List<String> priyaPool = List.of(
                    "Thank you everyone! That was a productive discussion.",
                    "Great teamwork—try another random topic whenever you're ready!"
            );
            int idx = round % 2;
            mayaReply = mayaPool.get(idx);
            arjunReply = arjunPool.get(idx);
            priyaReply = priyaPool.get(idx);
        }

        List<GdMessage> replies = List.of(
                new GdMessage("Maya", "Panelist 1", mayaReply),
                new GdMessage("Arjun", "Panelist 2", arjunReply),
                new GdMessage("Priya", "Panelist 3", priyaReply)
        );

        return new GdResponse(analysis.original(), analysis.corrected(), analysis.hasFix(), analysis.tips(), replies);
    }
}
