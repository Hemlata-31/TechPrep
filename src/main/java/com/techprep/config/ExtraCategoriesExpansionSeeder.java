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
@Order(15)
@RequiredArgsConstructor
public class ExtraCategoriesExpansionSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        List<QEntry> entries = new ArrayList<>();

        // 1. Aptitude -> Placement Word Problems -> Boats, Streams & Trains (15 MCQs)
        Topic boatsTopic = ensureTopic("Aptitude", "Quantitative Aptitude", "Placement Word Problems", "Boats, Streams & Trains");
        addBoatsStreamsTrains(boatsTopic, entries);

        // 2. Aptitude -> Quantitative Aptitude -> Surds, Indices & Logarithms (15 MCQs)
        Topic surdsTopic = ensureTopic("Aptitude", "Quantitative Aptitude", "Quantitative Aptitude", "Surds, Indices & Logarithms");
        addSurdsIndicesLogs(surdsTopic, entries);

        // 3. Reasoning -> Analytical & Non-Verbal -> Syllogisms & Statement Conclusions (15 MCQs)
        Topic syllogismTopic = ensureTopic("Reasoning", "Logical and Analytical Reasoning", "Analytical & Non-Verbal", "Syllogisms & Statement Conclusions");
        addSyllogismsAndConclusions(syllogismTopic, entries);

        // 4. Reasoning -> Analytical & Non-Verbal -> Data Sufficiency & Odd-One-Out (15 MCQs)
        Topic dsTopic = ensureTopic("Reasoning", "Logical and Analytical Reasoning", "Analytical & Non-Verbal", "Data Sufficiency & Odd-One-Out");
        addDataSufficiency(dsTopic, entries);

        // 5. Technical -> CS Fundamentals -> Operating Systems & Deadlocks (15 MCQs)
        Topic osTopic = ensureTopic("Technical", "Core Technical Subjects", "CS Fundamentals", "Operating Systems & Deadlocks");
        addOsAndDeadlocks(osTopic, entries);

        // 6. Technical -> CS Fundamentals -> Computer Networks & Security (15 MCQs)
        Topic cnTopic = ensureTopic("Technical", "Core Technical Subjects", "CS Fundamentals", "Computer Networks & Security");
        addCnAndSecurity(cnTopic, entries);

        // 7. Technical -> CS Fundamentals -> OOPs & Design Patterns (15 MCQs)
        Topic oopsTopic = ensureTopic("Technical", "Core Technical Subjects", "CS Fundamentals", "OOPs & Design Patterns");
        addOopsAndDesignPatterns(oopsTopic, entries);

        // 8. DSA -> Data Structures & Algorithms -> Dynamic Programming & Recursion (15 MCQs)
        Topic dpTopic = ensureTopic("DSA", "Data Structures and Algorithms", "Data Structures & Algorithms", "Dynamic Programming & Recursion");
        addDpAndRecursion(dpTopic, entries);

        // 9. DSA -> Data Structures & Algorithms -> Graphs, BFS & DFS (15 MCQs)
        Topic graphTopic = ensureTopic("DSA", "Data Structures and Algorithms", "Data Structures & Algorithms", "Graphs, BFS & DFS");
        addGraphsBfsDfs(graphTopic, entries);

        // 10. Verbal Ability -> Grammar & Vocabulary -> Active-Passive, Direct-Indirect & Para Jumbles (15 MCQs)
        Topic voiceTopic = ensureTopic("Verbal Ability", "English language skills", "Grammar & Vocabulary", "Active-Passive, Direct-Indirect & Para Jumbles");
        addVoiceAndNarration(voiceTopic, entries);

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
            System.out.println("ExtraCategoriesExpansionSeeder: Added " + toSave.size() + " new questions across 10 topics.");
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

    private void addBoatsStreamsTrains(Topic t, List<QEntry> l) {
        q(l, t, "A boat's speed in still water is 12 km/h and stream speed is 3 km/h. Time taken to go 45 km downstream?", "2 hrs", "3 hrs", "4 hrs", "5 hrs", "B", "Downstream = 12 + 3 = 15 km/h. Time = 45/15 = 3 hrs.", Difficulty.EASY);
        q(l, t, "A boat goes 24 km upstream in 4 hours and 36 km downstream in 3 hours. Find the speed of the stream.", "2 km/h", "3 km/h", "4 km/h", "5 km/h", "B", "Up = 6, Down = 12. Stream = (12 - 6)/2 = 3 km/h.", Difficulty.EASY);
        q(l, t, "A train 150 m long passes a pole in 15 seconds. What is its speed in km/h?", "32 km/h", "36 km/h", "40 km/h", "45 km/h", "B", "Speed = 150/15 = 10 m/s = 10 * 18/5 = 36 km/h.", Difficulty.EASY);
        q(l, t, "A 200 m train crosses a 300 m platform in 25 seconds. Find the speed of the train.", "54 km/h", "60 km/h", "72 km/h", "80 km/h", "C", "Total dist = 500 m. Speed = 500/25 = 20 m/s = 72 km/h.", Difficulty.EASY);
        q(l, t, "Two trains 120 m and 180 m long run in opposite directions at 40 km/h and 50 km/h. Time to cross each other?", "10 sec", "12 sec", "15 sec", "18 sec", "B", "Relative speed = 90 km/h = 25 m/s. Dist = 300 m -> 300/25 = 12 sec.", Difficulty.MEDIUM);
        q(l, t, "A man rows downstream 32 km and upstream 14 km, taking 6 hours each. Speed of man in still water?", "3.5 km/h", "3.83 km/h", "4.0 km/h", "4.5 km/h", "B", "Down = 32/6 = 5.33, Up = 14/6 = 2.33. Still water = (5.33 + 2.33)/2 = 3.83 km/h.", Difficulty.MEDIUM);
        q(l, t, "A train 100 m long running at 72 km/h crosses a man walking in the same direction at 12 km/h in:", "4 sec", "5 sec", "6 sec", "8 sec", "C", "Rel speed = 60 km/h = 50/3 m/s. Time = 100 / (50/3) = 6 sec.", Difficulty.MEDIUM);
        q(l, t, "A boat takes twice as long to row upstream as downstream. If stream speed is 4 km/h, boat speed in still water?", "8 km/h", "10 km/h", "12 km/h", "16 km/h", "C", "(b+4) = 2(b-4) -> b = 12 km/h.", Difficulty.MEDIUM);
        q(l, t, "A train passes a station platform in 36 sec and a man standing on it in 20 sec. If train speed is 54 km/h, platform length is:", "180 m", "210 m", "240 m", "300 m", "C", "Speed = 15 m/s. Platform length = 15 * (36 - 20) = 240 m.", Difficulty.MEDIUM);
        q(l, t, "Two trains of equal length take 10 sec and 15 sec to pass a pole. Moving in same direction, time to cross each other?", "40 sec", "50 sec", "60 sec", "70 sec", "C", "Let L=30m -> speeds 3 and 2 m/s. Rel speed = 1 m/s, total dist = 60 m -> 60 sec.", Difficulty.HARD);
        q(l, t, "A boat covers a round trip of 24 km each way in 5 hours. If still water speed is 10 km/h, stream speed is:", "2 km/h", "3 km/h", "4 km/h", "5 km/h", "A", "24/(10+s) + 24/(10-s) = 5 -> s = 2 km/h.", Difficulty.HARD);
        q(l, t, "A 240 m train crosses a pole in 24 sec. How long will it take to pass a 650 m platform?", "65 sec", "80 sec", "89 sec", "95 sec", "C", "Speed = 10 m/s. Total = 890 m -> 89 sec.", Difficulty.EASY);
        q(l, t, "Speed of a boat upstream is 8 km/h and downstream is 14 km/h. Find still water speed.", "10 km/h", "11 km/h", "12 km/h", "13 km/h", "B", "(8 + 14)/2 = 11 km/h.", Difficulty.EASY);
        q(l, t, "Two trains 140 m and 160 m long run in the same direction at 60 km/h and 42 km/h. Time for faster to cross slower?", "45 sec", "50 sec", "60 sec", "75 sec", "C", "Rel speed = 18 km/h = 5 m/s. Dist = 300 m -> 60 sec.", Difficulty.MEDIUM);
        q(l, t, "A swimmer swims 1 km against the current in 10 min and with the current in 6 min. Speed of current?", "1 km/h", "1.5 km/h", "2 km/h", "2.5 km/h", "C", "Up = 6 km/h, Down = 10 km/h. Current = (10-6)/2 = 2 km/h.", Difficulty.MEDIUM);
    }

    private void addSurdsIndicesLogs(Topic t, List<QEntry> l) {
        q(l, t, "Find the value of (27)^(2/3).", "3", "6", "9", "18", "C", "(3^3)^(2/3) = 3^2 = 9.", Difficulty.EASY);
        q(l, t, "If 2^(x+3) = 32, what is the value of x?", "1", "2", "3", "4", "B", "2^(x+3) = 2^5 -> x+3 = 5 -> x = 2.", Difficulty.EASY);
        q(l, t, "What is the value of log10(1000)?", "2", "3", "4", "10", "B", "10^3 = 1000 -> log10(1000) = 3.", Difficulty.EASY);
        q(l, t, "Simplify: (a^m)^n * a^(-mn)", "0", "1", "a", "a^2", "B", "a^(mn) * a^(-mn) = a^0 = 1.", Difficulty.EASY);
        q(l, t, "If log2(x) = 5, then x equals:", "10", "16", "25", "32", "D", "x = 2^5 = 32.", Difficulty.EASY);
        q(l, t, "What is the value of log(2) + log(5) (base 10)?", "0", "1", "2", "10", "B", "log(2*5) = log10(10) = 1.", Difficulty.EASY);
        q(l, t, "If 3^(x-y) = 27 and 3^(x+y) = 243, find x.", "2", "3", "4", "5", "C", "x-y=3, x+y=5 -> 2x=8 -> x=4.", Difficulty.MEDIUM);
        q(l, t, "Find the value of (16)^(-3/4).", "1/4", "1/8", "1/16", "8", "B", "(2^4)^(-3/4) = 2^(-3) = 1/8.", Difficulty.MEDIUM);
        q(l, t, "If log10(2) = 0.3010, what is log10(8)?", "0.6020", "0.9030", "1.2040", "0.4515", "B", "log(2^3) = 3 * 0.3010 = 0.9030.", Difficulty.MEDIUM);
        q(l, t, "Rationalize the denominator of 1 / (sqrt(5) - sqrt(3)).", "(sqrt(5)+sqrt(3))/2", "(sqrt(5)-sqrt(3))/2", "sqrt(5)+sqrt(3)", "(sqrt(5)+sqrt(3))/8", "A", "Multiply top & bottom by (sqrt(5)+sqrt(3)); denom = 5-3 = 2.", Difficulty.MEDIUM);
        q(l, t, "Which is largest: 2^(1/2), 3^(1/3), 4^(1/4), 6^(1/6)?", "2^(1/2)", "3^(1/3)", "4^(1/4)", "6^(1/6)", "B", "Raise all to 12th power: 2^6=64, 3^4=81, 4^3=64, 6^2=36. Largest is 3^(1/3).", Difficulty.HARD);
        q(l, t, "If log_a(b) * log_b(c) * log_c(a) = ?", "0", "1", "abc", "a+b+c", "B", "By change of base, product telescopes to 1.", Difficulty.MEDIUM);
        q(l, t, "If 5^x = 125^y, then x : y is:", "1 : 3", "3 : 1", "5 : 1", "1 : 5", "B", "5^x = 5^(3y) -> x = 3y -> x:y = 3:1.", Difficulty.EASY);
        q(l, t, "Evaluate: sqrt(6 + sqrt(6 + sqrt(6 + ... infinity))).", "2", "3", "4", "6", "B", "x = sqrt(6+x) -> x^2 - x - 6 = 0 -> x = 3.", Difficulty.HARD);
        q(l, t, "If log2(log3(x)) = 1, find x.", "3", "6", "9", "27", "C", "log3(x) = 2^1 = 2 -> x = 3^2 = 9.", Difficulty.MEDIUM);
    }

    private void addSyllogismsAndConclusions(Topic t, List<QEntry> l) {
        q(l, t, "Statements: All cats are dogs. All dogs are birds. Conclusions: I. All cats are birds. II. All birds are cats.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "A", "Cats subset of Dogs subset of Birds -> All cats are birds.", Difficulty.EASY);
        q(l, t, "Statements: Some pens are books. All books are papers. Conclusions: I. Some pens are papers. II. All papers are pens.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "A", "Overlap between pens & books implies pens & papers overlap.", Difficulty.EASY);
        q(l, t, "Statements: No apple is a mango. Some mangoes are oranges. Conclusions: I. No orange is an apple. II. Some oranges are not apples.", "Only I follows", "Only II follows", "Either I or II", "Neither follows", "B", "Oranges that are mangoes cannot be apples -> Some oranges are not apples.", Difficulty.MEDIUM);
        q(l, t, "Statements: Some cars are buses. No bus is a train. Conclusions: I. Some cars are not trains. II. All trains are cars.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "A", "Cars that are buses are not trains.", Difficulty.MEDIUM);
        q(l, t, "Statements: All A are B. No B is C. Conclusions: I. No A is C. II. Some B are A.", "Only I follows", "Only II follows", "Both I and II follow", "Neither follows", "C", "Since A is inside B and B is disjoint from C, no A is C; also some B are A.", Difficulty.EASY);
        q(l, t, "Statements: Some keys are locks. Some locks are doors. Conclusions: I. Some keys are doors. II. No key is a door.", "Only I follows", "Only II follows", "Either I or II follows", "Neither follows", "C", "Complementary pair (Some + No) with uncertain relation -> Either I or II.", Difficulty.MEDIUM);
        q(l, t, "Statements: All roses are flowers. Some flowers are red. Conclusions: I. Some roses are red. II. All flowers are roses.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "D", "Neither conclusion is definite from the given statements.", Difficulty.EASY);
        q(l, t, "Statements: Only a few coders are testers. All testers are leads. Conclusions: I. Some coders are leads. II. All coders being leads is a possibility.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "C", "Some coders are testers -> leads. Remaining coders can also be leads.", Difficulty.HARD);
        q(l, t, "Statements: All laptops are devices. All phones are devices. Conclusions: I. Some laptops are phones. II. No laptop is a phone.", "Only I follows", "Only II follows", "Either I or II follows", "Neither follows", "C", "Laptops and phones are inside devices, complementary Some/No pair.", Difficulty.MEDIUM);
        q(l, t, "Statements: No pen is pencil. All pencils are erasers. Conclusions: I. Some erasers are not pens. II. No eraser is pen.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "A", "Erasers that are pencils cannot be pens -> Some erasers are not pens.", Difficulty.MEDIUM);
        q(l, t, "Statements: Some trees are plants. All plants are green. Conclusions: I. Some trees are green. II. Some green are plants.", "Only I follows", "Only II follows", "Both I and II follow", "Neither follows", "C", "Both directly follow.", Difficulty.EASY);
        q(l, t, "Statements: All metals are solids. Mercury is a metal. Conclusion: Mercury is a solid.", "Definitely true", "Probably true", "Definitely false", "Data inadequate", "A", "Syllogism logically guarantees Mercury is a solid.", Difficulty.EASY);
        q(l, t, "Statements: No student is lazy. Ram is a student. Conclusions: I. Ram is not lazy. II. Some lazy are students.", "Only I follows", "Only II follows", "Both follow", "Neither follows", "A", "Ram is a student, and no student is lazy.", Difficulty.EASY);
        q(l, t, "Statements: Some doctors are teachers. All teachers are engineers. All engineers are scientists. Conclusion: Some doctors are scientists.", "Definitely true", "Probably true", "Definitely false", "Cannot be determined", "A", "Doctors -> Teachers -> Engineers -> Scientists overlap.", Difficulty.MEDIUM);
        q(l, t, "Statements: All squares are rectangles. All rectangles are polygons. Conclusion: Some polygons are not squares.", "Definitely true", "Possibly true", "Definitely false", "Follows", "B", "Only a possibility, not guaranteed.", Difficulty.HARD);
    }

    private void addDataSufficiency(Topic t, List<QEntry> l) {
        q(l, t, "What is X's age? I. X is 5 years older than Y. II. Y's age is 20 years.", "I alone sufficient", "II alone sufficient", "Both I and II together sufficient", "Neither sufficient", "C", "Combining I and II gives X = 25.", Difficulty.EASY);
        q(l, t, "Find the area of a rectangle. I. Perimeter is 30 cm. II. Length is 10 cm.", "I alone sufficient", "II alone sufficient", "Both I and II together sufficient", "Neither sufficient", "C", "2(L+B)=30 and L=10 gives B=5, Area=50.", Difficulty.EASY);
        q(l, t, "Is x > 0? I. x^2 = 16. II. x^3 = 64.", "I alone sufficient", "II alone sufficient", "Both needed", "Neither sufficient", "B", "I gives x=4 or -4. II gives x=4 only (>0).", Difficulty.MEDIUM);
        q(l, t, "Odd one out: 121, 144, 169, 196, 220", "121", "144", "196", "220", "D", "All others are perfect squares (11^2, 12^2, 13^2, 14^2).", Difficulty.EASY);
        q(l, t, "Odd one out: Copper, Iron, Brass, Zinc", "Copper", "Iron", "Brass", "Zinc", "C", "Brass is an alloy; others are pure elements/metals.", Difficulty.EASY);
        q(l, t, "Odd one out: Python, Java, C++, HTML", "Python", "Java", "C++", "HTML", "D", "HTML is a markup language; others are programming languages.", Difficulty.EASY);
        q(l, t, "How is P related to Q? I. P is brother of R. II. R is sister of Q.", "I alone sufficient", "II alone sufficient", "Both I and II together sufficient", "Neither sufficient", "C", "P is brother of R and R is sister of Q -> P is Q's brother.", Difficulty.EASY);
        q(l, t, "What is the two-digit number? I. Sum of digits is 9. II. Difference of digits is 3.", "I alone sufficient", "II alone sufficient", "Both together sufficient", "Even both together not sufficient", "D", "Number could be 63 or 36.", Difficulty.MEDIUM);
        q(l, t, "Odd one out: 27, 64, 125, 144, 216", "27", "64", "144", "216", "C", "144 is a square (12^2), others are cubes (3^3, 4^3, 5^3, 6^3).", Difficulty.EASY);
        q(l, t, "In a row of students, what is Aman's rank from right? I. There are 30 students. II. Aman is 10th from left.", "I alone sufficient", "II alone sufficient", "Both I and II together sufficient", "Neither sufficient", "C", "Rank from right = 30 - 10 + 1 = 21st.", Difficulty.EASY);
        q(l, t, "Find speed of train. I. Train crosses a pole in 10 sec. II. Length of train is 200 m.", "I alone sufficient", "II alone sufficient", "Both I and II together sufficient", "Neither sufficient", "C", "Speed = 200/10 = 20 m/s.", Difficulty.EASY);
        q(l, t, "Odd one out: ACE, GIK, MOQ, SUW, VXZ", "ACE", "GIK", "MOQ", "VXZ", "D", "Wait: V(22)+2=X(24)+2=Z(26) also +2! Let's check: A(1)C(3)E(5), G(7)I(9)K(11), M(13)O(15)Q(17), S(19)U(21)W(23). VXZ starts with even (22) whereas others start with odd positions.", Difficulty.HARD);
        q(l, t, "What is the profit %? I. Cost price is Rs. 400. II. Selling price is Rs. 500.", "I alone sufficient", "II alone sufficient", "Both I and II together sufficient", "Neither sufficient", "C", "Profit % = (100/400)*100 = 25%.", Difficulty.EASY);
        q(l, t, "Is integer N divisible by 6? I. N is divisible by 2. II. N is divisible by 3.", "I alone sufficient", "II alone sufficient", "Both I and II together sufficient", "Neither sufficient", "C", "Divisible by both 2 and 3 -> divisible by 6.", Difficulty.EASY);
        q(l, t, "Odd one out: 3-9, 4-16, 5-25, 6-30", "3-9", "4-16", "5-25", "6-30", "D", "6^2 = 36, not 30.", Difficulty.EASY);
    }

    private void addOsAndDeadlocks(Topic t, List<QEntry> l) {
        q(l, t, "Which of the following is NOT one of the 4 Coffman conditions for deadlock?", "Mutual Exclusion", "Hold and Wait", "Preemption", "Circular Wait", "C", "The 4th condition is NO Preemption, not Preemption.", Difficulty.EASY);
        q(l, t, "Which CPU scheduling algorithm can cause starvation of long processes?", "FCFS", "Round Robin", "Shortest Job First (SJF)", "FIFO", "C", "Continuous arrival of short jobs can starve long jobs in SJF.", Difficulty.EASY);
        q(l, t, "Thrashing in an operating system occurs when:", "CPU utilization is 100%", "System spends more time paging than executing", "Deadlock occurs", "Disk is full", "B", "Excessive page faults cause continuous swapping (thrashing).", Difficulty.EASY);
        q(l, t, "Which algorithm is used for deadlock avoidance?", "Banker's Algorithm", "Round Robin", "LRU", "Belady's Algorithm", "A", "Dijkstra's Banker's Algorithm checks for safe state before allocation.", Difficulty.EASY);
        q(l, t, "Belady's anomaly is observed in which page replacement algorithm?", "LRU", "Optimal", "FIFO", "LFU", "C", "In FIFO, increasing page frames can paradoxically increase page faults.", Difficulty.MEDIUM);
        q(l, t, "What is a context switch?", "Switching from user mode to kernel mode only", "Saving state of current process and loading state of next process", "Swapping memory to disk", "Terminating a process", "B", "Context switch saves/restores PCB registers and program counter.", Difficulty.EASY);
        q(l, t, "Which memory allocation suffers from external fragmentation?", "Paging", "Variable-size partitioning (Segmentation)", "Virtual memory", "Cache mapping", "B", "Variable-sized contiguous blocks leave unusable small holes (external fragmentation).", Difficulty.MEDIUM);
        q(l, t, "A binary semaphore can take values:", "0 and 1", "-1 and 1", "Any integer", "0 to 255", "A", "Binary semaphore (mutex-like) is restricted to 0 and 1.", Difficulty.EASY);
        q(l, t, "What does TLB stand for in virtual memory?", "Translation Lookaside Buffer", "Total Logic Block", "Transfer Load Buffer", "Table Lookup Byte", "A", "TLB caches recent virtual-to-physical page translations.", Difficulty.EASY);
        q(l, t, "Which process state transition happens when a running process requests I/O?", "Running -> Ready", "Running -> Waiting (Blocked)", "Ready -> Terminated", "Waiting -> Running", "B", "Process blocks in Waiting state until I/O completes.", Difficulty.EASY);
        q(l, t, "In Round Robin scheduling, if time quantum is very large, it behaves like:", "SJF", "FCFS", "Priority", "SRTF", "B", "Each process finishes within one quantum, matching FCFS.", Difficulty.MEDIUM);
        q(l, t, "What is a zombie process in Unix/Linux?", "A process currently executing", "A terminated process whose entry still exists in the process table", "A process waiting for I/O", "A daemon process", "B", "Child finished execution, waiting for parent to call wait().", Difficulty.MEDIUM);
        q(l, t, "Which system call creates a new child process in Unix?", "exec()", "fork()", "wait()", "exit()", "B", "fork() duplicates the calling process to create a child.", Difficulty.EASY);
        q(l, t, "Optimal page replacement algorithm replaces the page that:", "Was least recently used", "Entered memory first", "Will not be used for the longest time in the future", "Has highest frequency", "C", "Optimal (MIN) looks ahead to evict the farthest-future page.", Difficulty.MEDIUM);
        q(l, t, "If a system has 3 processes each needing max 4 resources, minimum resources needed to guarantee NO deadlock?", "9", "10", "11", "12", "B", "Formula: sum(max_i - 1) + 1 = 3*(4-1) + 1 = 10.", Difficulty.HARD);
    }

    private void addCnAndSecurity(Topic t, List<QEntry> l) {
        q(l, t, "How many layers are in the OSI model?", "4", "5", "7", "6", "C", "Physical, Data Link, Network, Transport, Session, Presentation, Application.", Difficulty.EASY);
        q(l, t, "Which protocol operates at the Transport layer and guarantees reliable delivery?", "UDP", "TCP", "IP", "ICMP", "B", "TCP provides reliable, ordered, connection-oriented delivery.", Difficulty.EASY);
        q(l, t, "Default port number for HTTPS is:", "21", "80", "443", "8080", "C", "HTTP uses 80; HTTPS uses 443.", Difficulty.EASY);
        q(l, t, "Which device operates at Layer 2 (Data Link Layer) using MAC addresses?", "Hub", "Switch", "Router", "Repeater", "B", "Switches forward frames using MAC addresses at Layer 2.", Difficulty.EASY);
        q(l, t, "What is the purpose of DNS?", "Encrypt traffic", "Translate domain names to IP addresses", "Assign MAC addresses", "Route packets", "B", "Domain Name System resolves human-readable hostnames to IPs.", Difficulty.EASY);
        q(l, t, "Which protocol is used by the `ping` command?", "TCP", "UDP", "ICMP", "ARP", "C", "Ping uses ICMP Echo Request and Echo Reply.", Difficulty.EASY);
        q(l, t, "ARP is used to map:", "IP address to MAC address", "MAC address to IP address", "Domain name to IP", "Port to IP", "A", "Address Resolution Protocol resolves IPv4 to MAC.", Difficulty.MEDIUM);
        q(l, t, "In TCP 3-way handshake, what is the sequence of flags?", "SYN, ACK, FIN", "SYN, SYN-ACK, ACK", "ACK, SYN, RST", "FIN, ACK, SYN", "B", "Client sends SYN, server replies SYN-ACK, client sends ACK.", Difficulty.EASY);
        q(l, t, "What is the subnet mask for a /24 IPv4 network?", "255.255.0.0", "255.255.255.0", "255.255.255.128", "255.0.0.0", "B", "24 leading 1-bits = 255.255.255.0.", Difficulty.MEDIUM);
        q(l, t, "Which HTTP status code indicates 'Unauthorized'?", "400", "401", "403", "404", "B", "401 = Unauthorized, 403 = Forbidden, 404 = Not Found.", Difficulty.EASY);
        q(l, t, "Which encryption uses a public key and a private key?", "Symmetric encryption", "Asymmetric encryption", "Hashing", "Base64 encoding", "B", "RSA/ECC are asymmetric (public/private key pair).", Difficulty.EASY);
        q(l, t, "What does CORS stand for in web security?", "Cross-Origin Resource Sharing", "Core Object Request Service", "Cross-Origin Routing System", "Client Origin Response Standard", "A", "CORS controls how browsers allow cross-origin HTTP requests.", Difficulty.MEDIUM);
        q(l, t, "Which attack injects malicious SQL into input fields?", "XSS", "CSRF", "SQL Injection", "DDoS", "C", "SQL Injection manipulates backend database queries.", Difficulty.EASY);
        q(l, t, "What is the difference between HTTPS and HTTP?", "HTTPS uses TLS/SSL encryption", "HTTPS is faster without TCP", "HTTPS uses UDP", "HTTPS does not use headers", "A", "HTTPS layers HTTP over TLS/SSL.", Difficulty.EASY);
        q(l, t, "How many usable host IP addresses are in a /26 subnet?", "30", "62", "64", "126", "B", "Host bits = 32 - 26 = 6 -> 2^6 - 2 = 62 usable hosts.", Difficulty.HARD);
    }

    private void addOopsAndDesignPatterns(Topic t, List<QEntry> l) {
        q(l, t, "Which OOP pillar allows a child class to provide a specific implementation of a parent method?", "Encapsulation", "Abstraction", "Polymorphism (Method Overriding)", "Composition", "C", "Runtime polymorphism via method overriding.", Difficulty.EASY);
        q(l, t, "Method overloading is an example of:", "Compile-time polymorphism", "Runtime polymorphism", "Multiple inheritance", "Encapsulation", "A", "Resolved at compile time based on parameter signatures.", Difficulty.EASY);
        q(l, t, "Which keyword in Java prevents a class from being inherited?", "static", "abstract", "final", "private", "C", "`final class` cannot be subclassed.", Difficulty.EASY);
        q(l, t, "Which design pattern ensures a class has only ONE instance globally?", "Factory", "Singleton", "Observer", "Builder", "B", "Singleton restricts instantiation to a single object.", Difficulty.EASY);
        q(l, t, "In SOLID principles, what does 'S' stand for?", "Static Typing", "Single Responsibility Principle", "Sequential Execution", "Subtyping", "B", "A class should have only one reason to change.", Difficulty.EASY);
        q(l, t, "What is the difference between an abstract class and an interface in Java (pre-Java 8)?", "Abstract class can have concrete methods and state; interface has only abstract methods/constants", "Interfaces can be instantiated", "Abstract classes cannot have constructors", "No difference", "A", "Abstract classes can hold instance fields and constructors.", Difficulty.MEDIUM);
        q(l, t, "Which relationship represents 'HAS-A'?", "Inheritance", "Composition / Aggregation", "Polymorphism", "Abstraction", "B", "IS-A is inheritance; HAS-A is composition/aggregation.", Difficulty.EASY);
        q(l, t, "What happens if a subclass does not override an abstract method of its abstract parent?", "Compiles normally", "Compilation error unless subclass is also abstract", "Runtime exception", "Method is ignored", "B", "Concrete subclasses must implement all inherited abstract methods.", Difficulty.MEDIUM);
        q(l, t, "Which design pattern is best for constructing complex objects step-by-step?", "Singleton", "Builder", "Adapter", "Proxy", "B", "Builder separates object construction from representation.", Difficulty.MEDIUM);
        q(l, t, "What is a virtual function in C++?", "A function that cannot be called", "A member function expected to be redefined in derived classes for runtime dispatch", "A static function", "An inline function", "B", "Enables dynamic binding via vtable/vptr.", Difficulty.MEDIUM);
        q(l, t, "Can a constructor be `static` in Java?", "Yes", "No", "Only in abstract classes", "Only if private", "B", "Constructors initialize instance state and cannot be static.", Difficulty.EASY);
        q(l, t, "What is the Diamond Problem in OOP?", "Memory leak in heap", "Ambiguity in multiple inheritance when two parents inherit from the same grandparent", "Null pointer exception", "Stack overflow", "B", "Solved in C++ via virtual inheritance and in Java via interfaces.", Difficulty.MEDIUM);
        q(l, t, "Which design pattern notifies multiple dependents automatically when state changes?", "Observer", "Decorator", "Singleton", "Facade", "A", "Observer defines a one-to-many dependency for event notification.", Difficulty.MEDIUM);
        q(l, t, "In Java, `==` compares what for objects?", "Object contents", "Memory references", "Hash codes", "Class names", "B", "`==` checks reference equality; `.equals()` checks logical equality.", Difficulty.EASY);
        q(l, t, "Which SOLID principle states 'derived classes must be substitutable for their base classes'?", "Open/Closed", "Liskov Substitution Principle", "Interface Segregation", "Dependency Inversion", "B", "L in SOLID stands for Liskov Substitution Principle.", Difficulty.HARD);
    }

    private void addDpAndRecursion(Topic t, List<QEntry> l) {
        q(l, t, "What are the two key properties required for Dynamic Programming?", "Greedy choice and Sorting", "Optimal substructure and Overlapping subproblems", "Divide and Conquer only", "Recursion and Hashing", "B", "DP caches overlapping subproblems built from optimal substructures.", Difficulty.EASY);
        q(l, t, "Time complexity of naive recursive Fibonacci fib(n) is:", "O(n)", "O(n log n)", "O(2^n)", "O(n^2)", "C", "Each call branches into two recursive calls -> exponential O(2^n).", Difficulty.EASY);
        q(l, t, "Time complexity of 0/1 Knapsack using DP with N items and capacity W is:", "O(N + W)", "O(N * W)", "O(2^N)", "O(N log W)", "B", "DP table has dimensions N x W.", Difficulty.EASY);
        q(l, t, "Difference between Memoization and Tabulation?", "Memoization is top-down; Tabulation is bottom-up", "Memoization is iterative; Tabulation is recursive", "Tabulation uses more stack space", "No difference", "A", "Memoization caches recursive calls; tabulation fills DP table iteratively.", Difficulty.EASY);
        q(l, t, "How many ways can you climb n stairs taking 1 or 2 steps at a time (n = 5)?", "5", "8", "10", "13", "B", "Fibonacci sequence: 1, 2, 3, 5, 8.", Difficulty.EASY);
        q(l, t, "Longest Common Subsequence (LCS) of 'ABCD' and 'AEBD' has length:", "2", "3", "4", "1", "B", "LCS is 'ABD', length 3.", Difficulty.MEDIUM);
        q(l, t, "Which problem is solved using Kadane's Algorithm?", "Longest Increasing Subsequence", "Maximum Subarray Sum", "Edit Distance", "Coin Change", "B", "Kadane's runs in O(n) time and O(1) space for max subarray sum.", Difficulty.EASY);
        q(l, t, "Minimum number of coins to make 11 using {1, 5, 6} is:", "2", "3", "4", "5", "A", "5 + 6 = 11 (2 coins). Greedy (6+1+1+1+1+1) fails here!", Difficulty.MEDIUM);
        q(l, t, "Time complexity of Longest Increasing Subsequence (LIS) using DP + Binary Search?", "O(n^2)", "O(n log n)", "O(n)", "O(2^n)", "B", "Patience sorting / binary search optimizes LIS to O(n log n).", Difficulty.MEDIUM);
        q(l, t, "What is the base case for recursive factorial(n)?", "n == 0 returns 1", "n == 0 returns 0", "n == 1 returns 0", "n < 0 returns 1", "A", "0! = 1.", Difficulty.EASY);
        q(l, t, "In Edit Distance (Levenshtein), allowed operations are:", "Insert, Delete, Replace", "Insert, Delete only", "Swap, Reverse", "Copy, Paste", "A", "Standard edit distance allows insert, delete, and replace.", Difficulty.MEDIUM);
        q(l, t, "Number of unique paths in a 3x3 grid moving only right or down from top-left to bottom-right?", "4", "6", "8", "12", "B", "C(4, 2) = 6.", Difficulty.MEDIUM);
        q(l, t, "Which data structure holds function call frames during recursion?", "Queue", "Call Stack", "Heap", "Hash Map", "B", "Each recursive call pushes a stack frame onto the Call Stack.", Difficulty.EASY);
        q(l, t, "What is tail recursion?", "Recursion with 2 base cases", "Recursive call is the very last operation in the function", "Recursion using a queue", "Infinite recursion", "B", "Tail call can be optimized by compilers to O(1) stack space.", Difficulty.MEDIUM);
        q(l, t, "Matrix Chain Multiplication DP time complexity for N matrices is:", "O(N^2)", "O(N^3)", "O(N log N)", "O(2^N)", "B", "Three nested loops over length, start, and split point -> O(N^3).", Difficulty.HARD);
    }

    private void addGraphsBfsDfs(Topic t, List<QEntry> l) {
        q(l, t, "Which data structure is used by Breadth-First Search (BFS)?", "Stack", "Queue", "Priority Queue", "Trie", "B", "BFS explores level by level using a FIFO Queue.", Difficulty.EASY);
        q(l, t, "Time complexity of BFS/DFS on a graph with V vertices and E edges (adjacency list)?", "O(V * E)", "O(V + E)", "O(V^2)", "O(E log V)", "B", "Visits each vertex and edge once -> O(V + E).", Difficulty.EASY);
        q(l, t, "Which algorithm finds shortest paths from a single source when all edge weights are non-negative?", "Bellman-Ford", "Dijkstra's Algorithm", "Kruskal's Algorithm", "Prim's Algorithm", "B", "Dijkstra's works for non-negative edge weights.", Difficulty.EASY);
        q(l, t, "Which graph traversal is ideal for Topological Sorting of a DAG?", "BFS (Kahn's) or DFS", "Binary Search", "Two Pointers", "Sliding Window", "A", "Both Kahn's (BFS in-degree) and post-order DFS produce topological order.", Difficulty.MEDIUM);
        q(l, t, "A tree with N vertices always has how many edges?", "N", "N - 1", "N + 1", "2N", "B", "Connected acyclic graph with N nodes has N - 1 edges.", Difficulty.EASY);
        q(l, t, "Which algorithm detects negative weight cycles in a graph?", "Dijkstra", "Bellman-Ford", "Prim's", "BFS", "B", "Bellman-Ford relaxes edges V-1 times; a V-th relaxation indicates a negative cycle.", Difficulty.MEDIUM);
        q(l, t, "Kruskal's algorithm uses which data structure to efficiently detect cycles?", "Stack", "Disjoint Set Union (Union-Find)", "Min Heap only", "Linked List", "B", "DSU checks if endpoints belong to the same connected component.", Difficulty.MEDIUM);
        q(l, t, "What is a bipartite graph?", "Graph with 2 edges", "Graph whose vertices can be 2-colored with no adjacent vertices sharing a color", "Graph with self-loops", "Complete graph", "B", "Equivalent to having no odd-length cycles.", Difficulty.MEDIUM);
        q(l, t, "Time complexity of Floyd-Warshall all-pairs shortest path algorithm is:", "O(V^2)", "O(V^3)", "O(E log V)", "O(V + E)", "B", "Triple nested loop over V vertices -> O(V^3).", Difficulty.EASY);
        q(l, t, "In an undirected graph, the sum of degrees of all vertices equals:", "E", "2E", "V", "V + E", "B", "Handshaking lemma: each edge contributes 2 to total degree.", Difficulty.EASY);
        q(l, t, "Which algorithm finds a Minimum Spanning Tree (MST)?", "Dijkstra's", "Prim's and Kruskal's", "Floyd-Warshall", "Topological Sort", "B", "Prim's and Kruskal's both compute MSTs.", Difficulty.EASY);
        q(l, t, "Topological sorting is possible ONLY on:", "Undirected graphs", "Directed Acyclic Graphs (DAGs)", "Complete graphs", "Bipartite graphs", "B", "Graphs with cycles have no valid linear dependency order.", Difficulty.EASY);
        q(l, t, "BFS guarantees the shortest path (minimum edges) in:", "Weighted graphs with negative edges", "Unweighted graphs", "DAGs only", "Trees only", "B", "Each BFS level adds 1 edge, finding minimum-hop paths.", Difficulty.EASY);
        q(l, t, "Space complexity of an adjacency matrix for V vertices is:", "O(V)", "O(V + E)", "O(V^2)", "O(E)", "C", "Matrix requires V x V entries.", Difficulty.EASY);
        q(l, t, "Tarjan's and Kosaraju's algorithms are used to find:", "Minimum Spanning Tree", "Strongly Connected Components (SCC)", "Shortest Path", "Articulation Points only", "B", "Both find SCCs in O(V + E) time.", Difficulty.HARD);
    }

    private void addVoiceAndNarration(Topic t, List<QEntry> l) {
        q(l, t, "Change to Passive Voice: 'The chef cooked a delicious meal.'", "A delicious meal was cooked by the chef.", "A delicious meal is cooked by the chef.", "A delicious meal had cooked by the chef.", "The chef was cooked a delicious meal.", "A", "Simple past active -> was/were + past participle.", Difficulty.EASY);
        q(l, t, "Change to Passive Voice: 'She is writing a letter.'", "A letter is written by her.", "A letter is being written by her.", "A letter was being written by her.", "A letter has been written by her.", "B", "Present continuous active -> is/are + being + V3.", Difficulty.EASY);
        q(l, t, "Change to Indirect Speech: He said, 'I am busy now.'", "He said that he is busy now.", "He said that he was busy then.", "He said he will be busy then.", "He told he was busy now.", "B", "'am' -> 'was', 'now' -> 'then'.", Difficulty.EASY);
        q(l, t, "Change to Indirect Speech: She said to me, 'Where do you live?'", "She asked me where did I live.", "She asked me where I lived.", "She asked me where I live.", "She told me where do I live.", "B", "Interrogative reported speech uses statement word order (subject before verb).", Difficulty.MEDIUM);
        q(l, t, "Change to Active Voice: 'The project will be completed by the team.'", "The team completed the project.", "The team will complete the project.", "The team is completing the project.", "The team has completed the project.", "B", "Future simple passive ('will be + V3') -> 'will + V1'.", Difficulty.EASY);
        q(l, t, "Para Jumble: P: However, consistency matters most. Q: Many students start coding enthusiastically. R: Soon they lose motivation. S: Daily small practice brings mastery. Correct order?", "QRPS", "PQRS", "SQPR", "RQPS", "A", "Q introduces enthusiasm -> R shows drop -> P contrasts -> S concludes.", Difficulty.MEDIUM);
        q(l, t, "Change to Passive: 'Open the door.'", "Let the door be opened.", "The door is opened.", "Let the door open.", "Door should open.", "A", "Imperative passive uses 'Let + object + be + V3'.", Difficulty.EASY);
        q(l, t, "Change to Indirect Speech: The teacher said, 'The Earth revolves around the Sun.'", "The teacher said that the Earth revolved around the Sun.", "The teacher said that the Earth revolves around the Sun.", "The teacher asked if the Earth revolves around the Sun.", "The teacher said the Earth had revolved around the Sun.", "B", "Universal truths remain in simple present tense.", Difficulty.MEDIUM);
        q(l, t, "Change to Passive: 'Who broke this glass?'", "By whom was this glass broken?", "Who was this glass broken?", "By whom is this glass broken?", "This glass was broken by who?", "A", "'Who' becomes 'By whom' in passive questions.", Difficulty.MEDIUM);
        q(l, t, "Change to Indirect: He said, 'Hurrah! We won the match.'", "He exclaimed with joy that they had won the match.", "He said with joy that we won the match.", "He exclaimed that they win the match.", "He asked if they had won the match.", "A", "Exclamatory 'Hurrah!' -> 'exclaimed with joy'; simple past -> past perfect.", Difficulty.MEDIUM);
        q(l, t, "Spot the error: 'Neither of the two boys (A) / were present (B) / in the class yesterday. (C) / No error (D)'", "A", "B", "C", "D", "B", "'Neither of' takes a singular verb -> 'was present'.", Difficulty.EASY);
        q(l, t, "Spot the error: 'Scarcely had he reached the station (A) / than the train (B) / left the platform. (C) / No error (D)'", "A", "B", "C", "D", "B", "'Scarcely/Hardly' pairs with 'when', not 'than'.", Difficulty.MEDIUM);
        q(l, t, "Choose the correctly punctuated sentence:", "Its a great day, isn't it?", "It's a great day, isn't it?", "Its' a great day, isnt it?", "It's a great day isn't it.", "B", "'It's' = 'It is'; question tag needs comma and '?'.", Difficulty.EASY);
        q(l, t, "Change to Passive: 'Someone has stolen my wallet.'", "My wallet has been stolen.", "My wallet was stolen by someone.", "My wallet is stolen.", "Someone had stolen my wallet.", "A", "Present perfect active -> has/have + been + V3 (vague agent 'someone' omitted).", Difficulty.EASY);
        q(l, t, "Para Jumble: P: It saves both time and effort. Q: Automation is transforming modern software testing. R: Manual testing alone cannot keep up with rapid releases. S: Therefore, teams adopt CI/CD pipelines. Correct order?", "QRPS", "PQRS", "RQPS", "SRQP", "A", "Q introduces automation -> R explains why manual lags -> P gives benefit -> S concludes.", Difficulty.MEDIUM);
    }

    private record QEntry(Topic topic, String text, String a, String b, String c, String d, String ans, String expl, Difficulty diff) {}
}

