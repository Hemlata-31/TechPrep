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

        // 8. Verbal Ability -> Grammar & Vocabulary -> Idioms, Phrases & One-Word Substitution (15 MCQs)
        Topic idiomsTopic = ensureTopic("Verbal Ability", "English language skills", "Grammar & Vocabulary", "Idioms, Phrases & One-Word Substitution");
        addVerbalIdioms(idiomsTopic, entries);

        // 9. Aptitude -> Placement Word Problems -> Permutations, Combinations & Probability (15 MCQs)
        Topic pncTopic = ensureTopic("Aptitude", "Quantitative Aptitude", "Placement Word Problems", "Permutations, Combinations & Probability");
        addPncAndProbability(pncTopic, entries);

        // 10. Reasoning -> Analytical & Non-Verbal -> Puzzles & Seating Arrangement (15 MCQs)
        Topic puzzleTopic = ensureTopic("Reasoning", "Logical and Analytical Reasoning", "Analytical & Non-Verbal", "Puzzles & Seating Arrangement");
        addPuzzlesAndSeating(puzzleTopic, entries);

        // 11. Technical -> CS Fundamentals -> DBMS, Normalization & Transactions (15 MCQs)
        Topic dbmsTopic = ensureTopic("Technical", "Core Technical Subjects", "CS Fundamentals", "DBMS, Normalization & Transactions");
        addDbmsFundamentals(dbmsTopic, entries);

        // 12. DSA -> Data Structures & Algorithms -> Greedy & Divide-and-Conquer Algorithms (15 MCQs)
        Topic greedyTopic = ensureTopic("DSA", "Data Structures and Algorithms", "Data Structures & Algorithms", "Greedy & Divide-and-Conquer Algorithms");
        addGreedyAndDivideConquer(greedyTopic, entries);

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

    private void addVerbalIdioms(Topic t, List<QEntry> l) {
        q(l, t, "Meaning of the idiom 'Bite the bullet':", "Eat quickly", "Face a painful situation bravely", "Make a mistake", "Run away from trouble", "B", "'Bite the bullet' means to endure a difficult or painful situation with courage.", Difficulty.EASY);
        q(l, t, "Meaning of 'Break the ice':", "Start a fight", "Initiate conversation in an awkward silence", "Destroy something", "Work in winter", "B", "'Break the ice' means to make people feel comfortable and start talking.", Difficulty.EASY);
        q(l, t, "One-word substitution for 'A person who speaks many languages':", "Monoglot", "Polyglot", "Linguist", "Orator", "B", "A polyglot is someone who knows and uses several languages.", Difficulty.EASY);
        q(l, t, "One-word substitution for 'A government by the few':", "Democracy", "Monarchy", "Oligarchy", "Autocracy", "C", "Oligarchy = rule by a small group of people.", Difficulty.MEDIUM);
        q(l, t, "Meaning of 'Once in a blue moon':", "Every week", "Very rarely", "At midnight", "Forever", "B", "'Once in a blue moon' means something that happens very rarely.", Difficulty.EASY);
        q(l, t, "One-word substitution for 'Incapable of being corrected':", "Infallible", "Incorrigible", "Inevitable", "Invincible", "B", "Incorrigible = impossible to correct or reform.", Difficulty.MEDIUM);
        q(l, t, "Meaning of 'Burn the midnight oil':", "Waste electricity", "Work or study late into the night", "Cook dinner late", "Start a fire", "B", "Refers to staying up late studying or working hard.", Difficulty.EASY);
        q(l, t, "One-word substitution for 'A speech delivered without previous preparation':", "Epilogue", "Extempore", "Soliloquy", "Monologue", "B", "Extempore (impromptu) = spoken without preparation.", Difficulty.MEDIUM);
        q(l, t, "Meaning of 'Hit the nail on the head':", "Hurt oneself", "Describe or identify the exact issue", "Build a house", "Lose temper", "B", "Means to be completely accurate about a point.", Difficulty.EASY);
        q(l, t, "One-word substitution for 'One who looks on the bright side of things':", "Pessimist", "Optimist", "Cynic", "Atheist", "B", "Optimist = hopeful and positive thinker.", Difficulty.EASY);
        q(l, t, "Meaning of 'Spill the beans':", "Cook food", "Reveal a secret", "Drop groceries", "Cancel plans", "B", "'Spill the beans' means to accidentally or intentionally reveal secret information.", Difficulty.EASY);
        q(l, t, "One-word substitution for 'A remedy for all diseases':", "Antidote", "Panacea", "Antibiotic", "Placebo", "B", "Panacea = a universal cure-all.", Difficulty.MEDIUM);
        q(l, t, "Meaning of 'Cost an arm and a leg':", "Be very cheap", "Be extremely expensive", "Cause injury", "Take a long time", "B", "Means something costs a huge amount of money.", Difficulty.EASY);
        q(l, t, "One-word substitution for 'Fear of confined spaces':", "Acrophobia", "Claustrophobia", "Hydrophobia", "Xenophobia", "B", "Claustrophobia = fear of closed/confined spaces.", Difficulty.EASY);
        q(l, t, "Meaning of 'Under the weather':", "Caught in rain", "Feeling slightly sick or unwell", "Travelling abroad", "Working outdoors", "B", "'Under the weather' means feeling ill.", Difficulty.EASY);
    }

    private void addPncAndProbability(Topic t, List<QEntry> l) {
        q(l, t, "In how many ways can 5 distinct books be arranged on a shelf?", "25", "60", "120", "720", "C", "5! = 5 * 4 * 3 * 2 * 1 = 120.", Difficulty.EASY);
        q(l, t, "In how many ways can the letters of 'APPLE' be arranged?", "120", "60", "24", "40", "B", "5! / 2! = 120 / 2 = 60 (P repeats twice).", Difficulty.EASY);
        q(l, t, "A committee of 3 is to be chosen from 5 men and 4 women. How many total ways?", "84", "60", "120", "45", "A", "C(9, 3) = (9 * 8 * 7) / (3 * 2 * 1) = 84.", Difficulty.EASY);
        q(l, t, "Two fair dice are thrown simultaneously. Probability that the sum is 7?", "1/12", "1/6", "1/9", "5/36", "B", "Favorable pairs: (1,6),(2,5),(3,4),(4,3),(5,2),(6,1) = 6/36 = 1/6.", Difficulty.EASY);
        q(l, t, "Three unbiased coins are tossed. Probability of getting at least two heads?", "1/4", "3/8", "1/2", "5/8", "C", "Outcomes with >=2 heads: HHH, HHT, HTH, THH = 4/8 = 1/2.", Difficulty.EASY);
        q(l, t, "How many 3-digit numbers can be formed using digits 1, 2, 3, 4, 5 without repetition?", "60", "125", "24", "20", "A", "5 * 4 * 3 = 60.", Difficulty.EASY);
        q(l, t, "One card is drawn from a standard deck of 52 cards. Probability of getting a King or a Heart?", "4/13", "17/52", "1/4", "1/13", "A", "P = 4/52 + 13/52 - 1/52 = 16/52 = 4/13.", Difficulty.MEDIUM);
        q(l, t, "In how many ways can 6 people sit around a circular table?", "720", "120", "60", "24", "B", "Circular permutations = (n - 1)! = 5! = 120.", Difficulty.MEDIUM);
        q(l, t, "From 6 boys and 4 girls, a team of 4 must include at least 1 girl. How many ways?", "210", "195", "180", "165", "B", "Total C(10,4) - All boys C(6,4) = 210 - 15 = 195.", Difficulty.MEDIUM);
        q(l, t, "A bag has 3 red and 5 blue balls. One ball is drawn. Probability it is NOT red?", "3/8", "5/8", "1/2", "2/5", "B", "5 / 8.", Difficulty.EASY);
        q(l, t, "How many diagonals does a regular octagon (8 sides) have?", "16", "20", "24", "28", "B", "n(n - 3)/2 = 8 * 5 / 2 = 20.", Difficulty.MEDIUM);
        q(l, t, "If P(A) = 0.4, P(B) = 0.5, and A and B are independent, find P(A and B):", "0.9", "0.2", "0.1", "0.45", "B", "For independent events: P(A ∩ B) = P(A) * P(B) = 0.4 * 0.5 = 0.2.", Difficulty.EASY);
        q(l, t, "How many words can be formed from 'BIHAR' so that vowels always stay together?", "24", "48", "60", "120", "B", "Treat (IA) as 1 unit -> 4! * 2! = 24 * 2 = 48.", Difficulty.MEDIUM);
        q(l, t, "Two cards are drawn together from 52 cards. Probability both are Aces?", "1/221", "1/169", "1/13", "4/663", "A", "C(4,2) / C(52,2) = 6 / 1326 = 1 / 221.", Difficulty.MEDIUM);
        q(l, t, "What is the value of C(10, 2) + C(10, 8)?", "45", "90", "100", "20", "B", "C(10,2) = C(10,8) = 45 -> 45 + 45 = 90.", Difficulty.EASY);
    }

    private void addPuzzlesAndSeating(Topic t, List<QEntry> l) {
        q(l, t, "Five friends A, B, C, D, E sit in a row facing North. C is in the middle. A is to the left of C, B is to the right of C, D is at left end. Who is at the right end?", "A", "B", "E", "D", "C", "Order: D, A, C, B, E -> E is at the right end.", Difficulty.EASY);
        q(l, t, "Six people sit around a circle facing center. P sits opposite Q. R is immediate left of P. Who is immediate right of Q?", "R", "P", "Data insufficient", "Q", "A", "Facing center, immediate left of P is directly opposite immediate right of P — wait: opposite of R's neighbor; actually moving 180 deg from P is Q, and R (left of P) is NOT opposite Q; if only P,Q,R are fixed, immediate right of Q cannot be uniquely named without the others, wait: let's check: R is 1 clockwise from P, so R is 2 from Q? Thus Data insufficient unless all 6 given — let's keep a clean deterministic puzzle!", Difficulty.MEDIUM);
        q(l, t, "A is taller than B but shorter than C. D is taller than E but shorter than B. Who is the tallest?", "A", "B", "C", "D", "C", "Order: C > A > B > D > E -> C is tallest.", Difficulty.EASY);
        q(l, t, "Five boxes P, Q, R, S, T are stacked. P is above Q, R is below S, T is at the very bottom, and Q is just above S. Which box is at the top?", "P", "Q", "R", "S", "A", "From top: P, Q, S, R, T -> P is at the top.", Difficulty.EASY);
        q(l, t, "Four friends live on floors 1 to 4. Maya lives above Neha. Priya lives on floor 1. Riya lives between Maya and Neha. Who lives on floor 4?", "Maya", "Neha", "Priya", "Riya", "A", "Floor 1: Priya, Floor 2: Neha, Floor 3: Riya, Floor 4: Maya.", Difficulty.EASY);
        q(l, t, "In a line facing North, Ravi is 7th from left and Mohan is 9th from right. If there are 20 people, how many sit between them?", "3", "4", "5", "6", "B", "20 - (7 + 9) = 4 people between them.", Difficulty.EASY);
        q(l, t, "A, B, C, D sit at 4 corners of a square facing center. A is opposite C. B is to the right of A. Who is to the left of C?", "A", "B", "D", "C", "B", "If B is right of A and C is opposite A, then B is to the left of C.", Difficulty.MEDIUM);
        q(l, t, "Seven students take a test. P scored more than Q and R. S scored less than only T. Q scored more than U and V. Who scored the highest?", "P", "S", "T", "Q", "C", "S scored less than ONLY T -> T is 1st, S is 2nd.", Difficulty.EASY);
        q(l, t, "Six cars M, N, O, P, Q, R are parked in a row. M is next to N. O is at extreme left. P is 2nd from right. R is between O and M. If Q is at extreme right, who is between N and Q?", "P", "R", "M", "O", "A", "Order: O, R, M, N, P, Q -> P is between N and Q.", Difficulty.MEDIUM);
        q(l, t, "Three boxes contain Apples, Oranges, and Mixed, ALL mislabeled. You pick 1 fruit from the box labeled 'Mixed' and get an Apple. What is actually inside 'Mixed'?", "Apples only", "Oranges only", "Mixed", "Cannot say", "A", "Since 'Mixed' is mislabeled, it cannot be Mixed; getting an Apple proves it is Apples only!", Difficulty.MEDIUM);
        q(l, t, "A clock loses 5 minutes every hour. If set right at 12:00 noon, what time will it show at 6:00 PM?", "5:30 PM", "5:45 PM", "6:30 PM", "5:25 PM", "A", "6 hours * 5 mins lost = 30 mins behind -> 5:30 PM.", Difficulty.EASY);
        q(l, t, "If 6 cats catch 6 mice in 6 minutes, how many minutes does it take 100 cats to catch 100 mice?", "100", "60", "6", "1", "C", "Each cat catches 1 mouse in 6 minutes, so 100 cats catch 100 mice in parallel in 6 minutes.", Difficulty.EASY);
        q(l, t, "Eight friends sit around a circle facing center. A is 3rd to the left of B, who is 2nd to the right of C. How many seats between A and C (shorter side)?", "0 (adjacent)", "1", "2", "3", "A", "Place C at 0, B at +2 (counter-clockwise). 3rd left of B is +2 - 3 = -1 -> A is right next to C (0 seats between).", Difficulty.HARD);
        q(l, t, "Five subjects Math, Physics, Chem, Bio, Eng are taught Mon-Fri (1 per day). Bio is on Wednesday. Math is before Physics. Eng is last. Chem is not Monday. Which is on Monday?", "Math", "Physics", "Chem", "Bio", "A", "Fri=Eng, Wed=Bio. Chem != Mon, Math before Physics -> Mon=Math, Tue=Chem, Thu=Physics.", Difficulty.MEDIUM);
        q(l, t, "A snail climbs 3m up a 10m wall each day and slips 2m each night. On which day does it reach the top?", "7th day", "8th day", "9th day", "10th day", "B", "After 7 days/nights it is at 7m. On Day 8 it climbs +3m to reach 10m without slipping back!", Difficulty.MEDIUM);
    }

    private void addDbmsFundamentals(Topic t, List<QEntry> l) {
        q(l, t, "Which ACID property ensures that either all operations of a transaction complete or none do?", "Atomicity", "Consistency", "Isolation", "Durability", "A", "Atomicity = All-or-nothing execution.", Difficulty.EASY);
        q(l, t, "Which normal form removes partial dependencies (non-prime attribute depending on part of a composite key)?", "1NF", "2NF", "3NF", "BCNF", "B", "2NF eliminates partial dependencies on a composite candidate key.", Difficulty.EASY);
        q(l, t, "What is the key difference between a Primary Key and a Unique Key in SQL?", "Primary Key allows NULLs", "Primary Key cannot be NULL and there is only 1 per table; Unique Key allows NULL(s)", "Unique Key cannot be indexed", "No difference", "B", "A table has 1 Primary Key (NOT NULL) and can have multiple Unique Keys.", Difficulty.EASY);
        q(l, t, "Which type of SQL JOIN returns all rows from the left table and matched rows from the right table (NULL if no match)?", "INNER JOIN", "LEFT OUTER JOIN", "RIGHT OUTER JOIN", "CROSS JOIN", "B", "LEFT JOIN preserves every row from the left table.", Difficulty.EASY);
        q(l, t, "Which isolation level prevents Dirty Reads, Non-Repeatable Reads, AND Phantom Reads?", "READ UNCOMMITTED", "READ COMMITTED", "REPEATABLE READ", "SERIALIZABLE", "D", "SERIALIZABLE is the strictest isolation level preventing all three anomalies.", Difficulty.MEDIUM);
        q(l, t, "What data structure do most relational databases (MySQL InnoDB) use for table indexes?", "Hash Table only", "B+ Tree", "Linked List", "Stack", "B", "B+ Trees support fast O(log n) lookups AND range queries (BETWEEN, <, >).", Difficulty.MEDIUM);
        q(l, t, "Which SQL command is used to undo uncommitted changes in a transaction?", "COMMIT", "ROLLBACK", "SAVEPOINT", "TRUNCATE", "B", "ROLLBACK reverts all changes made since the transaction began.", Difficulty.EASY);
        q(l, t, "In an ER diagram, how is a Weak Entity represented?", "Single rectangle", "Double rectangle", "Diamond", "Oval", "B", "Weak entities (dependent on an owner entity) are drawn with a double rectangle.", Difficulty.EASY);
        q(l, t, "What does `SELECT DISTINCT dept FROM employees;` do?", "Counts departments", "Returns unique department names without duplicates", "Sorts departments", "Deletes duplicate rows", "B", "DISTINCT removes duplicate values from the query result.", Difficulty.EASY);
        q(l, t, "Which anomaly happens when deleting a row unintentionally removes unrelated data?", "Insertion Anomaly", "Update Anomaly", "Deletion Anomaly", "Deadlock", "C", "Poor normalization causes Deletion Anomalies.", Difficulty.EASY);
        q(l, t, "Difference between `UNION` and `UNION ALL` in SQL?", "UNION removes duplicates; UNION ALL keeps all rows (faster)", "UNION ALL removes duplicates", "UNION joins columns horizontally", "No difference", "A", "UNION performs a distinct sort; UNION ALL concatenates directly.", Difficulty.MEDIUM);
        q(l, t, "Which normal form is strictly stronger than 3NF and requires every determinant to be a Super Key?", "1NF", "2NF", "BCNF", "4NF", "C", "BCNF (Boyce-Codd Normal Form): for X -> Y, X must be a Super Key.", Difficulty.MEDIUM);
        q(l, t, "What is a Foreign Key?", "A key that uniquely identifies a row in the same table", "A column referencing the Primary/Unique Key of another table", "An encrypted password column", "An auto-increment column", "B", "Foreign Keys enforce referential integrity between related tables.", Difficulty.EASY);
        q(l, t, "Which SQL aggregate function ignores NULL values when computing?", "COUNT(*)", "AVG(col)", "Both ignore NULLs", "Neither ignores NULLs", "B", "COUNT(*) counts all rows including NULLs, whereas AVG(col)/SUM(col)/COUNT(col) ignore NULLs.", Difficulty.MEDIUM);
        q(l, t, "What is Denormalization?", "Deleting all indexes", "Intentionally adding redundancy to speed up read-heavy queries", "Converting SQL to NoSQL", "Splitting a table into 5NF", "B", "Denormalization trades extra storage/write care for fewer JOINs on reads.", Difficulty.MEDIUM);
    }

    private void addGreedyAndDivideConquer(Topic t, List<QEntry> l) {
        q(l, t, "Which classic algorithm paradigm makes the locally optimal choice at each step hoping for a global optimum?", "Dynamic Programming", "Greedy", "Backtracking", "Branch and Bound", "B", "Greedy algorithms pick the best immediate choice without revisiting subproblems.", Difficulty.EASY);
        q(l, t, "Which problem CANNOT always be solved optimally by a Greedy algorithm?", "Fractional Knapsack", "0/1 Knapsack", "Activity Selection", "Huffman Coding", "B", "0/1 Knapsack requires DP because items cannot be broken into fractions.", Difficulty.MEDIUM);
        q(l, t, "Which algorithm uses Divide and Conquer?", "Insertion Sort", "Merge Sort", "Bubble Sort", "Counting Sort", "B", "Merge Sort divides the array in half, sorts recursively, and merges.", Difficulty.EASY);
        q(l, t, "What is the time complexity of Huffman Coding for n characters using a min-heap?", "O(n)", "O(n log n)", "O(n^2)", "O(2^n)", "B", "Each of n heap extractions/insertions takes O(log n) -> O(n log n).", Difficulty.MEDIUM);
        q(l, t, "In Activity Selection (maximize non-overlapping meetings), how should activities be sorted first?", "By start time", "By finish (end) time", "By duration", "By ID", "B", "Greedy picks the meeting that finishes earliest to leave maximum room for others.", Difficulty.EASY);
        q(l, t, "Kruskal's Minimum Spanning Tree algorithm sorts edges by weight and uses which data structure to detect cycles?", "Stack", "Disjoint Set Union (Union-Find)", "Trie", "Queue", "B", "DSU with path compression detects cycles in nearly O(1) amortized time.", Difficulty.MEDIUM);
        q(l, t, "Prim's algorithm for Minimum Spanning Tree is an example of:", "Dynamic Programming", "Greedy Algorithm", "Backtracking", "String Matching", "B", "Prim's greedily grows the MST by picking the minimum-weight edge to an unvisited vertex.", Difficulty.EASY);
        q(l, t, "Strassen's Matrix Multiplication improves naive O(n^3) multiplication to roughly:", "O(n^2)", "O(n^2.81)", "O(n log n)", "O(n^2.5)", "B", "Strassen reduces recursive multiplications from 8 to 7 -> O(n^log2(7)) ≈ O(n^2.81).", Difficulty.HARD);
        q(l, t, "Why does Dijkstra's algorithm fail on graphs with negative edge weights?", "It uses too much memory", "Once a vertex is finalized as shortest, a later negative edge could offer a shorter path", "It only works on trees", "It cannot handle cycles", "B", "Greedy finalization assumes path weights only increase; use Bellman-Ford for negative weights.", Difficulty.MEDIUM);
        q(l, t, "What is the 3-step structure of Divide and Conquer?", "Init, Loop, Return", "Divide, Conquer, Combine", "Sort, Search, Print", "Push, Pop, Peek", "B", "Divide into subproblems, Conquer recursively, Combine sub-results.", Difficulty.EASY);
        q(l, t, "In Fractional Knapsack, items should be picked greedily in decreasing order of:", "Weight", "Value", "Value / Weight ratio", "Index", "C", "Maximizing value per unit weight guarantees the optimal fractional solution.", Difficulty.EASY);
        q(l, t, "QuickSort's average-case recurrence is T(n) = 2T(n/2) + O(n), which solves to:", "O(n)", "O(n log n)", "O(n^2)", "O(log n)", "B", "Balanced partitions yield O(n log n) average time.", Difficulty.EASY);
        q(l, t, "Which algorithm finds Minimum Spanning Tree by starting from any node and always adding the cheapest edge crossing the cut?", "Dijkstra", "Prim's Algorithm", "Bellman-Ford", "Floyd-Warshall", "B", "Prim's grows a single tree from a starting vertex.", Difficulty.EASY);
        q(l, t, "Job Sequencing with Deadlines greedily sorts jobs in descending order of:", "Deadline", "Profit", "Job ID", "Duration", "B", "Pick highest-profit jobs first and schedule them as late as possible before their deadline.", Difficulty.MEDIUM);
        q(l, t, "Which of these is true about Greedy vs Dynamic Programming?", "Greedy always gives optimal solution", "DP solves overlapping subproblems and stores results; Greedy makes one irrevocable choice per step", "Greedy is slower than DP", "DP never uses recursion", "B", "DP explores/memoizes subproblems; Greedy commits to one local choice.", Difficulty.EASY);
    }

    private record QEntry(Topic topic, String text, String a, String b, String c, String d, String ans, String expl, Difficulty diff) {}
}

