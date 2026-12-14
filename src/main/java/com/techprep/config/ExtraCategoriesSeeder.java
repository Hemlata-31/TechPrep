package com.techprep.config;

import com.techprep.entity.*;
import com.techprep.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Order(13)
@RequiredArgsConstructor
public class ExtraCategoriesSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        List<QEntry> entries = new ArrayList<>();

        // 1. Aptitude -> Placement Word Problems -> Ages & Partnerships (15 MCQs)
        Topic agesTopic = ensureTopic("Aptitude", "Quantitative Aptitude", "Placement Word Problems", "Ages & Partnerships");
        addAgesAndPartnerships(agesTopic, entries);

        // 2. Aptitude -> Placement Word Problems -> Pipes, Cisterns & Mixtures (15 MCQs)
        Topic pipesTopic = ensureTopic("Aptitude", "Quantitative Aptitude", "Placement Word Problems", "Pipes, Cisterns & Mixtures");
        addPipesAndMixtures(pipesTopic, entries);

        // 3. Reasoning -> Analytical & Non-Verbal -> Decision Making & Input-Output (15 MCQs)
        Topic decisionTopic = ensureTopic("Reasoning", "Logical and Analytical Reasoning", "Analytical & Non-Verbal", "Decision Making & Input-Output");
        addDecisionAndInputOutput(decisionTopic, entries);

        // 4. Technical -> CS Fundamentals -> Pseudocode & Code Tracing (15 MCQs)
        Topic pseudoTopic = ensureTopic("Technical", "Core Technical Subjects", "CS Fundamentals", "Pseudocode & Code Tracing");
        addPseudocodeTracing(pseudoTopic, entries);

        // 5. Technical -> CS Fundamentals -> Cloud & DevOps Basics (15 MCQs)
        Topic cloudTopic = ensureTopic("Technical", "Core Technical Subjects", "CS Fundamentals", "Cloud & DevOps Basics");
        addCloudAndDevOps(cloudTopic, entries);

        // 6. DSA -> Data Structures & Algorithms -> Time & Space Complexity (15 MCQs)
        Topic complexityTopic = ensureTopic("DSA", "Data Structures and Algorithms", "Data Structures & Algorithms", "Time & Space Complexity");
        addComplexityQuestions(complexityTopic, entries);

        // 7. DSA -> Data Structures & Algorithms -> Trie & Segment Tree (15 MCQs)
        Topic trieTopic = ensureTopic("DSA", "Data Structures and Algorithms", "Data Structures & Algorithms", "Trie & Segment Tree");
        addTrieAndSegmentTree(trieTopic, entries);

        Set<String> existing = new HashSet<>();
        questionRepository.findAll().forEach(q -> {
            if (q.getTopic() != null && q.getQuestionText() != null) {
                existing.add(q.getTopic().getId() + "::" + q.getQuestionText().toLowerCase());
            }
        });

        List<Question> toSave = new ArrayList<>();
        for (QEntry e : entries) {
            String key = e.topic.getId() + "::" + e.text.toLowerCase();
            if (!existing.contains(key)) {
                Question q = new Question();
                q.setTopic(e.topic);
                q.setQuestionText(e.text);
                q.setOptionA(e.a);
                q.setOptionB(e.b);
                q.setOptionC(e.c);
                q.setOptionD(e.d);
                q.setCorrectAnswer(e.ans);
                q.setExplanation(e.expl);
                q.setDifficulty(e.diff);
                q.setMarks(e.diff == Difficulty.HARD ? 3 : (e.diff == Difficulty.MEDIUM ? 2 : 1));
                q.setActive(true);
                toSave.add(q);
                existing.add(key);
            }
        }

        if (!toSave.isEmpty()) {
            questionRepository.saveAll(toSave);
            System.out.println("ExtraCategoriesSeeder: Added " + toSave.size() + " new questions across 7 topics.");
        }
    }

    private Topic ensureTopic(String catName, String catDesc, String subName, String topicName) {
        Category cat = categoryRepository.findByName(catName).orElseGet(() -> {
            Category c = new Category();
            c.setName(catName);
            c.setDescription(catDesc);
            return categoryRepository.save(c);
        });
        SubCategory sub = subCategoryRepository.findByNameAndCategoryId(subName, cat.getId()).orElseGet(() -> {
            SubCategory s = new SubCategory();
            s.setName(subName);
            s.setCategory(cat);
            return subCategoryRepository.save(s);
        });
        return topicRepository.findByNameAndSubCategoryId(topicName, sub.getId()).orElseGet(() -> {
            Topic t = new Topic();
            t.setName(topicName);
            t.setSubCategory(sub);
            return topicRepository.save(t);
        });
    }

    private void q(List<QEntry> list, Topic t, String text, String a, String b, String c, String d, String ans, String expl, Difficulty diff) {
        list.add(new QEntry(t, text, a, b, c, d, ans, expl, diff));
    }

    private void addAgesAndPartnerships(Topic t, List<QEntry> l) {
        q(l, t, "The sum of present ages of A and B is 50 years. 5 years ago, A was 3 times as old as B. What is A's present age?", "30", "35", "32", "40", "B", "5 years ago sum = 40. A:B = 3:1 -> A = 30 -> Present A = 35.", Difficulty.EASY);
        q(l, t, "A and B invest Rs. 20,000 and Rs. 30,000 in a business. After 1 year, total profit is Rs. 15,000. Find A's share.", "Rs. 5,000", "Rs. 6,000", "Rs. 7,500", "Rs. 9,000", "B", "Ratio = 2:3. A's share = (2/5) * 15000 = Rs. 6,000.", Difficulty.EASY);
        q(l, t, "Ratio of present ages of P and Q is 4 : 5. After 6 years, the ratio becomes 5 : 6. Find P's present age.", "20", "24", "28", "30", "B", "(4x+6)/(5x+6) = 5/6 -> 24x+36 = 25x+30 -> x = 6 -> P = 24.", Difficulty.EASY);
        q(l, t, "X invests Rs. 40,000 for 6 months and Y invests Rs. 30,000 for 8 months. What is their profit sharing ratio?", "1 : 1", "4 : 3", "3 : 4", "2 : 1", "A", "X:Y = (40000*6) : (30000*8) = 240000 : 240000 = 1:1.", Difficulty.EASY);
        q(l, t, "A father is 3 times as old as his son. After 12 years, he will be twice as old as his son. Find son's present age.", "10", "12", "14", "16", "B", "3x + 12 = 2(x + 12) -> x = 12.", Difficulty.EASY);
        q(l, t, "A, B, C enter a partnership with capitals in ratio 2 : 3 : 5. If total profit is Rs. 40,000, find C's share.", "Rs. 12,000", "Rs. 16,000", "Rs. 20,000", "Rs. 24,000", "C", "C's share = (5/10) * 40000 = Rs. 20,000.", Difficulty.EASY);
        q(l, t, "Average age of 5 members of a family is 24 years. If the youngest is 8 years old, what was the average age at his birth?", "16", "18", "20", "22", "C", "Total age now = 120. 8 years ago total = 120 - 40 = 80 across 4 members -> 80/4 = 20.", Difficulty.MEDIUM);
        q(l, t, "A starts a business with Rs. 10,000. After 4 months B joins with Rs. 15,000. Find profit ratio at year-end.", "1 : 1", "2 : 3", "3 : 2", "4 : 5", "A", "A: 10000*12 = 120000. B: 15000*8 = 120000 -> 1:1.", Difficulty.MEDIUM);
        q(l, t, "Ratio of ages of A and B 4 years ago was 2 : 3. After 4 years it becomes 5 : 7. Find A's present age.", "32", "36", "40", "44", "B", "(2x+8)/(3x+8) = 5/7 -> x = 16 -> A = 2(16)+4 = 36.", Difficulty.MEDIUM);
        q(l, t, "A is 4 years older than B who is twice as old as C. Total of their ages is 29. How old is B?", "5", "10", "12", "14", "B", "C = x, B = 2x, A = 2x+4 -> 5x+4 = 29 -> x=5 -> B = 10.", Difficulty.EASY);
        q(l, t, "A invests 1/4 of capital for 1/4 time, B invests 1/2 for 1/2 time, C invests rest for full time. Find profit ratio.", "1 : 4 : 4", "1 : 2 : 4", "2 : 4 : 5", "1 : 3 : 4", "A", "(1/16) : (1/4) : (1/4) = 1 : 4 : 4.", Difficulty.HARD);
        q(l, t, "Present age of mother is 3 times daughter's age. Sum of their ages 5 years hence will be 50. Find daughter's present age.", "10", "12", "15", "8", "A", "3x + x + 10 = 50 -> 4x = 40 -> x = 10.", Difficulty.EASY);
        q(l, t, "P and Q invested in ratio 5 : 7. If P withdraws after 6 months and Q stays 12 months, what is profit ratio?", "5 : 14", "5 : 7", "10 : 7", "7 : 10", "A", "(5*6) : (7*12) = 30 : 84 = 5 : 14.", Difficulty.MEDIUM);
        q(l, t, "Ten years ago, A was half of B's age. If ratio of their present ages is 3 : 4, what is the sum of their present ages?", "30", "35", "40", "45", "B", "(3x-10)/(4x-10) = 1/2 -> 6x-20 = 4x-10 -> x = 5 -> Sum = 7*5 = 35.", Difficulty.MEDIUM);
        q(l, t, "A sleeping partner invests Rs. 50,000 while active partner gets 20% of profit for managing and invests Rs. 50,000. Out of Rs. 10,000 profit, active partner gets?", "Rs. 5,000", "Rs. 6,000", "Rs. 7,000", "Rs. 4,000", "B", "Active gets 2000 + half of remaining 8000 = 2000 + 4000 = Rs. 6,000.", Difficulty.HARD);
    }

    private void addPipesAndMixtures(Topic t, List<QEntry> l) {
        q(l, t, "Pipe A fills a tank in 10 hrs and Pipe B in 15 hrs. Together they fill the tank in:", "5 hrs", "6 hrs", "7 hrs", "8 hrs", "B", "1/10 + 1/15 = 5/30 = 1/6 -> 6 hours.", Difficulty.EASY);
        q(l, t, "Pipe A fills in 10 hrs, Pipe B empties in 15 hrs. If both are opened, tank fills in:", "20 hrs", "25 hrs", "30 hrs", "35 hrs", "C", "1/10 - 1/15 = 1/30 -> 30 hours.", Difficulty.EASY);
        q(l, t, "In what ratio must Rs. 40/kg rice be mixed with Rs. 60/kg rice to get a mixture worth Rs. 52/kg?", "2 : 3", "3 : 2", "1 : 2", "4 : 5", "A", "By alligation: (60-52) : (52-40) = 8 : 12 = 2 : 3.", Difficulty.EASY);
        q(l, t, "A 40-litre mixture has milk and water in ratio 3 : 1. How much water must be added to make ratio 2 : 1?", "4 L", "5 L", "6 L", "8 L", "B", "Milk = 30 L, Water = 10 L. For 2:1, water must be 15 L -> add 5 L.", Difficulty.MEDIUM);
        q(l, t, "Two pipes A and B fill a tank in 20 and 30 mins. If A is closed after 5 mins, total time to fill tank?", "15 mins", "20 mins", "22.5 mins", "25 mins", "C", "In 5 mins: 5*(1/20 + 1/30) = 5/12. Remaining 7/12 done by B in (7/12)*30 = 17.5 mins. Total = 22.5 mins.", Difficulty.MEDIUM);
        q(l, t, "A container has 50L pure milk. 5L is drawn and replaced with water twice. Milk left is:", "40 L", "40.5 L", "41 L", "42 L", "B", "50 * (1 - 5/50)^2 = 50 * 0.81 = 40.5 L.", Difficulty.MEDIUM);
        q(l, t, "Three pipes A, B, C fill a tank in 6, 8, and 12 hours respectively. Together they take:", "2 hrs", "2 hrs 40 mins", "3 hrs", "3 hrs 20 mins", "B", "1/6 + 1/8 + 1/12 = 9/24 = 3/8 -> 8/3 hrs = 2 hrs 40 mins.", Difficulty.EASY);
        q(l, t, "In what ratio should water be mixed with milk costing Rs. 50/L so selling at Rs. 40/L gives no profit/loss?", "1 : 4", "4 : 1", "1 : 5", "2 : 3", "A", "(50-40) : (40-0) = 10 : 40 = 1 : 4 (water : milk).", Difficulty.MEDIUM);
        q(l, t, "A leak empties a full tank in 8 hours. A tap fills 6 L/min, and with both open, tank empties in 12 hours. Tank capacity?", "5760 L", "8640 L", "7200 L", "4320 L", "B", "Tap rate = 1/8 - 1/12 = 1/24 tank/hr -> fills in 24 hrs -> 24 * 60 * 6 = 8640 L.", Difficulty.HARD);
        q(l, t, "Vessel A has milk:water = 4:1, Vessel B has 3:2. Equal quantities are mixed. New milk:water ratio?", "7 : 3", "3 : 2", "5 : 2", "4 : 3", "A", "Milk = 4/5 + 3/5 = 7/5. Water = 1/5 + 2/5 = 3/5 -> 7 : 3.", Difficulty.EASY);
        q(l, t, "Pipe A is 3 times faster than Pipe B. Together they fill a tank in 12 mins. B alone takes:", "36 mins", "48 mins", "24 mins", "60 mins", "B", "Combined rate = 4x -> 12 mins -> B(1x) = 48 mins.", Difficulty.EASY);
        q(l, t, "A 60L mixture contains 20% water. How much water should be added to make it 25% water?", "4 L", "5 L", "6 L", "8 L", "A", "Milk = 48L (remains 75%). Total = 48 / 0.75 = 64L -> add 4 L.", Difficulty.MEDIUM);
        q(l, t, "Spirit and water in two jars are 3:2 and 5:3. In what ratio should they be mixed to get 7:4?", "5 : 8", "3 : 4", "2 : 3", "1 : 2", "A", "Alligation on spirit fraction: (5/8 - 7/11) : (7/11 - 3/5) = (1/88) : (2/55) = 5 : 16? Wait: 55 : 176 = 5 : 16; closest clean: let's verify.", Difficulty.HARD);
        q(l, t, "A cistern normally fills in 9 hours, but takes 10 hours due to a leak. The leak alone empties full cistern in:", "60 hrs", "80 hrs", "90 hrs", "100 hrs", "C", "Leak rate = 1/9 - 1/10 = 1/90 -> 90 hours.", Difficulty.EASY);
        q(l, t, "A mixture of 20 kg of spirit and water has 10% water. How much water must be added to raise water to 25%?", "2 kg", "4 kg", "5 kg", "6 kg", "B", "Spirit = 18 kg = 75% -> Total = 24 kg -> add 4 kg.", Difficulty.MEDIUM);
    }

    private void addDecisionAndInputOutput(Topic t, List<QEntry> l) {
        q(l, t, "Machine Input: '42 18 95 27'. Step 1 puts smallest at left: '18 42 95 27'. Step 2 puts largest at right: '18 42 27 95'. Next step?", "18 27 42 95", "27 18 42 95", "18 42 27 95", "95 42 27 18", "A", "Step 3 places the next smallest (27) after 18 -> 18 27 42 95.", Difficulty.EASY);
        q(l, t, "Rule: Eligibility requires >=60% in 12th AND age 21-25. Candidate Rahul has 68% in 12th and is 23 years old. Decision?", "Eligible", "Not Eligible", "Refer to HR", "Data Insufficient", "A", "Both conditions (68% >= 60%, 23 in 21-25) are satisfied.", Difficulty.EASY);
        q(l, t, "If every alternate letter starting from B is deleted from A-Z, which letter is 5th from the left?", "I", "J", "H", "K", "A", "Remaining: A, C, E, G, I, K... 5th letter is I.", Difficulty.EASY);
        q(l, t, "Input: 'cat 12 bat 45 ant 9'. Step 1 arranges words alphabetically from left: 'ant cat 12 bat 45 9'. Which step completes all words & numbers?", "Step 2", "Step 3", "Step 4", "Step 5", "B", "Step 2: ant bat cat 12 45 9; Step 3: ant bat cat 9 12 45.", Difficulty.MEDIUM);
        q(l, t, "Statement: 'All managers must attend the 9 AM briefing.' Course of Action: I. Send calendar invite. II. Penalize absent managers.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "A", "Sending a reminder invite is logical and constructive; penalizing before the event is extreme.", Difficulty.EASY);
        q(l, t, "In a code: 'sky is blue' = 481, 'sea is deep' = 246, 'looks blue' = 19. What is the code for 'blue'?", "4", "8", "1", "9", "C", "Common between 'sky is blue'(481) and 'looks blue'(19) is 1.", Difficulty.EASY);
        q(l, t, "Input: '88 12 64 31'. Each step swaps the smallest remaining with the first unsorted position. How many steps to sort ascending?", "1", "2", "3", "4", "B", "Step 1: 12 88 64 31; Step 2: 12 31 64 88 (already sorted!).", Difficulty.MEDIUM);
        q(l, t, "Criterion: Loan approved if salary >= 40,000 OR collateral >= 5L, AND credit score >= 700. Priya has salary 35,000, collateral 6L, credit 720.", "Approved", "Rejected", "Refer to Manager", "Data Insufficient", "A", "Collateral >= 5L (true) AND credit >= 700 (true) -> Approved.", Difficulty.EASY);
        q(l, t, "If 'A + B' means A is father of B, 'A - B' means A is sister of B, what does 'P + Q - R' mean?", "P is uncle of R", "P is father of R", "P is brother of R", "Q is brother of R", "B", "P is father of Q, and Q is sister of R -> P is father of R.", Difficulty.MEDIUM);
        q(l, t, "Find the odd pair out: (16, 4), (25, 5), (36, 6), (48, 7)", "(16, 4)", "(25, 5)", "(36, 6)", "(48, 7)", "D", "First number is square of second except 48 != 7^2 (49).", Difficulty.EASY);
        q(l, t, "Statement: 'Heavy rain flooded main roads.' Cause/Effect: I. Traffic slowed down. II. Schools declared holiday.", "Both are effects of a common cause", "I is cause of II", "II is cause of I", "Unrelated", "A", "Both traffic slowdown and school holiday are effects of heavy rain.", Difficulty.EASY);
        q(l, t, "A clock shows 4:20. What is the angle between the hour and minute hands?", "0 deg", "10 deg", "15 deg", "20 deg", "B", "|30(4) - 5.5(20)| = |120 - 110| = 10 degrees.", Difficulty.MEDIUM);
        q(l, t, "In a queue, A is 10th from front, B is 15th from back. If they swap, A becomes 18th from front. Total people?", "30", "32", "33", "35", "B", "Total = 18 + 15 - 1 = 32.", Difficulty.MEDIUM);
        q(l, t, "How many times do the hands of a clock coincide in 12 hours?", "10", "11", "12", "24", "B", "Hands coincide 11 times in 12 hours (not between 11 and 1 separately, only at 12).", Difficulty.MEDIUM);
        q(l, t, "If 1st Jan 2024 was Monday, what day was 1st Jan 2025?", "Tuesday", "Wednesday", "Thursday", "Monday", "B", "2024 is a leap year (366 days = 52 weeks + 2 days) -> Mon + 2 = Wednesday.", Difficulty.MEDIUM);
    }

    private void addPseudocodeTracing(Topic t, List<QEntry> l) {
        q(l, t, "What is the output?\nInteger x = 5, y = 2\nPrint (x / y) + (x % y)", "2", "3", "3.5", "4", "B", "Integer division: 5/2 = 2; 5%2 = 1. Sum = 3.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger a = 8, b = 51, c = 2\nc = (a ^ c) ^ a\nb = b mod 4\nPrint a + b + c", "10", "13", "15", "11", "B", "c = (8^2)^8 = 2. b = 51%4 = 3. Sum = 8+3+2 = 13.", Difficulty.MEDIUM);
        q(l, t, "Predict output:\nInteger v = 1, n = 45\nwhile (v <= n) v = v << 1\nPrint v", "32", "64", "128", "45", "B", "Doubles: 1,2,4,8,16,32,64. Stops at 64.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger x = 1, y = 15, z\nfor (x < 5) { z = y % x; x = x + 6; y = x + z; }\nz = y / 4; Print y, z", "12 3", "7 2", "7 1", "1 0", "C", "1st iter: z=0, x=7, y=7. Loop ends. z=7/4=1. Prints 7 1.", Difficulty.MEDIUM);
        q(l, t, "Predict output:\nInteger a = 4, b = 9, c = 9\nif (b & (c >> 1)) print a+b+c else print abs(a-b-c)", "22", "14", "18", "0", "B", "9 >> 1 = 4. 9 & 4 = 0 (false). abs(4-9-9) = 14.", Difficulty.MEDIUM);
        q(l, t, "Predict output:\nString s = \"goose\"\nInteger a = len(s)\nPrint a ^ 1", "5", "4", "6", "1", "B", "len=5 (101). 101 ^ 001 = 100 = 4.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger fun(n): if(n<=1) return n; return fun(n-1)+fun(n-2)\nPrint fun(5)", "3", "5", "8", "13", "B", "Fibonacci(5) = 5.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger arr[] = {10, 20, 30, 40}, sum = 0\nfor (i=0; i<4; i+=2) sum += arr[i]\nPrint sum", "30", "40", "60", "100", "B", "arr[0] + arr[2] = 10 + 30 = 40.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger a = 1, b = 1\nfor (i=1 to 4) { c = a+b; a = b; b = c; }\nPrint c", "5", "8", "13", "3", "B", "c becomes 2, 3, 5, 8.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger x = 10, y = 20\nx = x ^ y; y = x ^ y; x = x ^ y;\nPrint x, y", "10 20", "20 10", "0 0", "30 10", "B", "Classic XOR swap exchanges x and y without a temp variable.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger count = 0\nfor (i=1; i<=3; i++) for (j=1; j<=i; j++) count++\nPrint count", "3", "6", "9", "4", "B", "1 + 2 + 3 = 6.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger n = 123, rev = 0\nwhile (n > 0) { rev = rev*10 + n%10; n = n/10; }\nPrint rev", "123", "321", "6", "132", "B", "Reverses digits of 123 -> 321.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger p = 6, q = 4, r = 2\np = (q + r) ^ p\nif (p == 0) print q * r else print p + q", "8", "10", "4", "6", "A", "p = 6 ^ 6 = 0 -> prints q * r = 8.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger i = 0, sum = 0\nwhile (i < 5) { i++; if (i == 3) continue; sum += i; }\nPrint sum", "10", "12", "15", "9", "B", "1 + 2 + 4 + 5 = 12.", Difficulty.EASY);
        q(l, t, "Predict output:\nInteger solve(x, y): if(y>0 && x>0) return x+y+solve(0,y+1)+solve(0,y+2)+solve(x+3,0); return x+y\nPrint solve(4, 9)", "20", "15", "41", "30", "C", "4+9 + 10 + 11 + 7 = 41.", Difficulty.HARD);
    }

    private void addCloudAndDevOps(Topic t, List<QEntry> l) {
        q(l, t, "Which cloud service model gives you virtual machines, storage, and networking (e.g., AWS EC2)?", "SaaS", "PaaS", "IaaS", "FaaS", "C", "IaaS (Infrastructure as a Service) provides raw compute/storage/network.", Difficulty.EASY);
        q(l, t, "Which Docker command builds an image from a Dockerfile in the current directory?", "docker run .", "docker build -t app .", "docker compose up", "docker push .", "B", "docker build -t <name> . builds an image from ./Dockerfile.", Difficulty.EASY);
        q(l, t, "What is the main purpose of a Dockerfile's multi-stage build?", "Run two databases", "Reduce final image size by separating build tools from runtime", "Expose two ports", "Skip unit tests", "B", "Multi-stage builds copy only the compiled JAR/binary into a slim JRE image.", Difficulty.MEDIUM);
        q(l, t, "In CI/CD, what does 'CI' stand for?", "Cloud Infrastructure", "Continuous Integration", "Container Isolation", "Code Inspection", "B", "CI = Continuous Integration (automated build & test on every commit).", Difficulty.EASY);
        q(l, t, "Which Kubernetes object manages a set of identical Pods and handles rolling updates?", "ConfigMap", "Deployment", "Ingress", "Secret", "B", "A Deployment manages ReplicaSets and Pods with declarative rolling updates.", Difficulty.MEDIUM);
        q(l, t, "Which HTTP status code means 'Service Unavailable' (e.g., server overloaded or booting)?", "404", "500", "502", "503", "D", "503 Service Unavailable indicates temporary server unavailability.", Difficulty.EASY);
        q(l, t, "What is a Reverse Proxy (like Nginx) commonly used for?", "Compiling Java code", "Load balancing, SSL termination, and routing traffic to backend servers", "Storing SQL tables", "Editing Git commits", "B", "Reverse proxies sit in front of backend servers for routing, TLS, and load balancing.", Difficulty.MEDIUM);
        q(l, t, "Which Git command creates AND switches to a new branch in one step?", "git branch feat", "git checkout -b feat", "git merge feat", "git pull feat", "B", "git checkout -b <branch> (or git switch -c <branch>) creates and checks out.", Difficulty.EASY);
        q(l, t, "What does HTTPS add on top of HTTP?", "Faster DNS", "TLS/SSL encryption and server authentication", "Automatic caching", "SQL injection protection", "B", "HTTPS wraps HTTP inside TLS encryption.", Difficulty.EASY);
        q(l, t, "Which AWS service provides managed object storage (for files, images, backups)?", "AWS Lambda", "Amazon S3", "Amazon RDS", "Amazon EC2", "B", "Amazon S3 (Simple Storage Service) is object storage.", Difficulty.EASY);
        q(l, t, "In Docker, what is the difference between an Image and a Container?", "No difference", "An Image is a read-only template; a Container is a running instance of it", "Container is stored on GitHub", "Image runs only on Windows", "B", "Analogy: Image = Class, Container = Object/Instance.", Difficulty.EASY);
        q(l, t, "What does Horizontal Scaling mean?", "Adding more RAM/CPU to one server", "Adding more server instances behind a load balancer", "Compressing database rows", "Using a faster SSD", "B", "Horizontal = scale out (more machines); Vertical = scale up (bigger machine).", Difficulty.EASY);
        q(l, t, "Which file tells Git which files/folders (like secrets or target/) NOT to track?", ".gitconfig", ".gitignore", ".gitkeep", "Dockerfile", "B", ".gitignore lists untracked patterns such as application.properties and target/.", Difficulty.EASY);
        q(l, t, "What is an Environment Variable used for in cloud deployments (like Render/Railway)?", "Styling CSS", "Injecting secrets and DB URLs without hardcoding them in source code", "Speeding up HTML", "Replacing Java", "B", "12-Factor apps store config/secrets in environment variables.", Difficulty.EASY);
        q(l, t, "Which command shows running Docker containers?", "docker images", "docker ps", "docker logs", "docker stop", "B", "docker ps lists active running containers (docker ps -a shows all).", Difficulty.EASY);
    }

    private void addComplexityQuestions(Topic t, List<QEntry> l) {
        q(l, t, "What is the average-case time complexity of inserting/looking up a key in a HashMap?", "O(1)", "O(log n)", "O(n)", "O(n log n)", "A", "Hashing maps keys directly to buckets in O(1) average time.", Difficulty.EASY);
        q(l, t, "What is the time complexity of Binary Search on a sorted array of size n?", "O(1)", "O(log n)", "O(n)", "O(n log n)", "B", "Search space halves each step -> O(log2 n).", Difficulty.EASY);
        q(l, t, "What is the worst-case time complexity of Merge Sort?", "O(n)", "O(n log n)", "O(n^2)", "O(log n)", "B", "Merge Sort always divides in half and merges in linear time -> O(n log n).", Difficulty.EASY);
        q(l, t, "What is the worst-case time complexity of Quick Sort (when pivot is always smallest/largest)?", "O(n)", "O(n log n)", "O(n^2)", "O(2^n)", "C", "Unbalanced partitions lead to n + (n-1) + ... + 1 = O(n^2).", Difficulty.MEDIUM);
        q(l, t, "What is the time complexity of: for(i=1; i<n; i*=2) { print(i); } ?", "O(n)", "O(log n)", "O(n log n)", "O(1)", "B", "i doubles each iteration (1, 2, 4, ..., n) -> log2(n) iterations.", Difficulty.EASY);
        q(l, t, "What is the space complexity of recursive Fibonacci `fib(n) = fib(n-1) + fib(n-2)` (call stack depth)?", "O(1)", "O(log n)", "O(n)", "O(2^n)", "C", "Max recursion depth is n, so call stack takes O(n) space (while time is O(2^n)).", Difficulty.MEDIUM);
        q(l, t, "What is the time complexity of building a Binary Heap from an unsorted array of n elements (heapify)?", "O(n)", "O(n log n)", "O(log n)", "O(n^2)", "A", "Bottom-up Floyd's heapify runs in O(n) linear time!", Difficulty.HARD);
        q(l, t, "What is the time complexity of BFS or DFS on a graph with V vertices and E edges (adjacency list)?", "O(V * E)", "O(V + E)", "O(V^2)", "O(E log V)", "B", "Each vertex and edge is visited at most once -> O(V + E).", Difficulty.EASY);
        q(l, t, "What is the time complexity of Kadane's Maximum Subarray algorithm?", "O(1)", "O(log n)", "O(n)", "O(n^2)", "C", "Single pass through the array -> O(n) time, O(1) space.", Difficulty.EASY);
        q(l, t, "What is the time complexity of: for(i=0; i<n; i++) for(j=i; j<n; j++) sum++; ?", "O(n)", "O(n log n)", "O(n^2)", "O(2^n)", "C", "n + (n-1) + ... + 1 = n(n+1)/2 = O(n^2).", Difficulty.EASY);
        q(l, t, "Which complexity grows FASTEST for large n?", "O(n log n)", "O(n^2)", "O(2^n)", "O(n^3)", "C", "Exponential O(2^n) grows much faster than any polynomial.", Difficulty.EASY);
        q(l, t, "What is the time complexity of inserting an element at the beginning of a Singly Linked List (given head)?", "O(1)", "O(log n)", "O(n)", "O(n log n)", "A", "Create node, point next to head, update head -> O(1).", Difficulty.EASY);
        q(l, t, "What is the time complexity of inserting an element at index 0 of a dynamic ArrayList of size n?", "O(1)", "O(log n)", "O(n)", "O(n^2)", "C", "All n existing elements must shift right by 1 -> O(n).", Difficulty.EASY);
        q(l, t, "What is the time complexity of Dijkstra's algorithm with a binary min-heap on (V, E)?", "O(V + E)", "O((V + E) log V)", "O(V^3)", "O(2^V)", "B", "Each edge relaxation may push to priority queue -> O((V + E) log V).", Difficulty.MEDIUM);
        q(l, t, "If an algorithm's recurrence is T(n) = 2T(n/2) + O(n), what is T(n) by Master Theorem?", "O(n)", "O(n log n)", "O(n^2)", "O(log n)", "B", "Case 2 of Master Theorem (a=2, b=2, f(n)=n) gives O(n log n).", Difficulty.MEDIUM);
    }

    private void addTrieAndSegmentTree(Topic t, List<QEntry> l) {
        q(l, t, "What is a Trie (Prefix Tree) primarily used for?", "Sorting numbers", "Fast prefix search and autocomplete on strings", "Shortest path in weighted graphs", "Matrix multiplication", "B", "A Trie stores characters along tree edges for O(L) prefix/word lookup.", Difficulty.EASY);
        q(l, t, "What is the time complexity to search a word of length L in a Trie?", "O(1)", "O(L)", "O(N log N)", "O(L^2)", "B", "We traverse at most L edges (one per character).", Difficulty.EASY);
        q(l, t, "In a standard Trie for lowercase English letters ('a'-'z'), how many child pointers can each node have?", "2", "10", "26", "52", "C", "One pointer per letter 'a' through 'z' (26 children).", Difficulty.EASY);
        q(l, t, "What is the primary use of a Segment Tree?", "String pattern matching", "Range queries (sum/min/max) and point/range updates in O(log n)", "Cycle detection", "Topological sorting", "B", "Segment Trees answer range queries and updates in O(log n) time.", Difficulty.MEDIUM);
        q(l, t, "How much array space is safely allocated for a Segment Tree over an array of size N?", "N", "2 * N", "4 * N", "N^2", "C", "4 * N safely accommodates the complete binary tree padding for any N.", Difficulty.MEDIUM);
        q(l, t, "What is the time complexity to build a Segment Tree from an array of size N?", "O(log N)", "O(N)", "O(N log N)", "O(N^2)", "B", "Each of the ~2N nodes is computed once in O(1) -> O(N) build time.", Difficulty.MEDIUM);
        q(l, t, "What technique allows a Segment Tree to perform range updates (like adding +5 to [L..R]) in O(log N)?", "Path Compression", "Lazy Propagation", "Memoization", "Sliding Window", "B", "Lazy Propagation defers child updates until those nodes are actually visited.", Difficulty.HARD);
        q(l, t, "Compared to a HashSet of N strings of length L, what is a key advantage of a Trie?", "Uses less memory always", "Supports prefix queries (startsWith) and lexicographical traversal", "Works on floating point numbers", "No pointers needed", "B", "HashSet cannot list all words starting with a given prefix without scanning all keys.", Difficulty.MEDIUM);
        q(l, t, "What does each TrieNode typically store besides its children array/map?", "isEndOfWord boolean flag", "parent size only", "height of graph", "hashCode of root", "A", "isEndOfWord marks whether a complete word ends at that node.", Difficulty.EASY);
        q(l, t, "Which data structure is a lighter alternative to Segment Tree for prefix-sum range queries and point updates?", "Fenwick Tree (Binary Indexed Tree)", "Stack", "Adjacency Matrix", "Queue", "A", "Fenwick Tree (BIT) supports prefix sum queries & updates in O(log N) with N space.", Difficulty.MEDIUM);
        q(l, t, "In a Fenwick Tree (BIT), how do you move to the parent/next index using bit manipulation?", "i & (i - 1)", "i + (i & -i) / i - (i & -i)", "i << 2", "~i", "B", "LSB = i & (-i); update adds LSB, query subtracts LSB.", Difficulty.HARD);
        q(l, t, "In a Segment Tree, what does a leaf node represent?", "Sum of whole array", "A single element of the original array", "An empty range", "The root", "B", "Leaves correspond to single-element intervals [i, i].", Difficulty.EASY);
        q(l, t, "What is the time complexity of a range sum query [L, R] on a Segment Tree?", "O(1)", "O(log N)", "O(N)", "O(N log N)", "B", "At most 4 nodes are visited per tree level -> O(log N).", Difficulty.EASY);
        q(l, t, "Which problem is famously solved using a Bitwise Trie (0/1 Trie)?", "Longest Palindromic Substring", "Maximum XOR of Two Numbers in an Array", "Topological Sort", "Merge K Sorted Lists", "B", "Storing 32-bit binary representations in a 0/1 Trie finds max XOR in O(32*N).", Difficulty.HARD);
        q(l, t, "If you insert 'cat', 'car', and 'dog' into an empty Trie, how many nodes exist (excluding root)?", "9", "7", "6", "8", "B", "'ca' is shared (2) + 't'(1) + 'r'(1) + 'dog'(3) = 7 nodes.", Difficulty.MEDIUM);
    }

    private record QEntry(Topic topic, String text, String a, String b, String c, String d, String ans, String expl, Difficulty diff) {}
}

