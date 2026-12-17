package com.techprep.config;

import com.techprep.entity.CompanyQuestion;
import com.techprep.entity.Difficulty;
import com.techprep.repository.CompanyQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Order(14)
@RequiredArgsConstructor
public class CompanyQuestionExpansionSeeder implements CommandLineRunner {

    private final CompanyQuestionRepository repo;

    @Override
    @Transactional
    public void run(String... args) {
        if (repo.count() >= 250) {
            return;
        }

        Set<String> existing = new HashSet<>();
        repo.findAll().forEach(q -> existing.add(
                (q.getCompanyName() + "::" + q.getQuestionText()).toLowerCase()
        ));

        List<CompanyQuestion> batch = new ArrayList<>();
        seedTcsExtra(batch, existing);
        seedAccentureExtra(batch, existing);
        seedInfosysExtra(batch, existing);
        seedWiproExtra(batch, existing);
        seedCapgeminiExtra(batch, existing);

        if (!batch.isEmpty()) {
            repo.saveAll(batch);
            System.out.println("CompanyQuestionExpansionSeeder: Added " + batch.size() + " questions (Total: " + repo.count() + ").");
        }
    }

    private void add(List<CompanyQuestion> batch, Set<String> existing,
                     String company, String section, String tag, Difficulty diff,
                     String qText, String a, String b, String c, String d, String ans, String expl) {
        String key = (company + "::" + qText).toLowerCase();
        if (existing.contains(key)) return;
        existing.add(key);
        batch.add(CompanyQuestion.builder()
                .companyName(company).section(section).yearTag(tag).difficulty(diff)
                .questionText(qText).optionA(a).optionB(b).optionC(c).optionD(d)
                .correctAnswer(ans).explanation(expl).build());
    }

    private void seedTcsExtra(List<CompanyQuestion> l, Set<String> ex) {
        String c = "TCS", t = "TCS NQT PYQ";
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "What is 37.5% of 640?", "220", "240", "260", "280", "B", "37.5% = 3/8. (3/8)*640 = 240.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A shopkeeper marks goods 40% above CP and gives 20% discount. Find profit %.", "10%", "12%", "15%", "20%", "B", "Net = 40 - 20 - (40*20)/100 = 12%.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "Two numbers are in ratio 5:7. Their HCF is 6. Find their LCM.", "180", "210", "240", "420", "B", "Numbers = 30 and 42. LCM(30, 42) = 210.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "If 12 men can complete a job in 15 days, how many men are needed to finish it in 10 days?", "16", "18", "20", "24", "B", "12 * 15 = M * 10 -> M = 18.");
        add(l, ex, c, "Aptitude", t, Difficulty.HARD, "Compound Interest on Rs. 10,000 at 10% p.a. for 3 years compounded annually is:", "Rs. 3,000", "Rs. 3,310", "Rs. 3,100", "Rs. 3,210", "B", "10000 * (1.1^3 - 1) = 10000 * 0.331 = Rs. 3,310.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "Average of 7 consecutive numbers is 20. What is the largest of these numbers?", "22", "23", "24", "26", "B", "Middle (4th) = 20 -> largest (7th) = 20 + 3 = 23.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "In a 100m race, A beats B by 10m and B beats C by 10m. By how many meters does A beat C?", "19m", "20m", "18m", "21m", "A", "When A runs 100, B runs 90. C runs 0.9 * 90 = 81 -> A beats C by 19m.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "What is the remainder when (17^200) is divided by 18?", "1", "17", "0", "9", "A", "17 = -1 (mod 18). (-1)^200 = 1.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "How many diagonals does a hexagon (6 sides) have?", "6", "9", "12", "15", "B", "n(n-3)/2 = 6*3/2 = 9.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A man sells two watches for Rs. 990 each, gaining 10% on one and losing 10% on the other. Net % gain or loss?", "No profit no loss", "1% loss", "1% gain", "2% loss", "B", "Same SP with +x% and -x% always gives (x^2/100)% loss = 1% loss.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Find the missing number: 5, 11, 23, 47, 95, ?", "190", "191", "189", "192", "B", "Pattern: *2 + 1 -> 95*2 + 1 = 191.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "If 'FRIEND' is coded as 'HUMJTK', how is 'CANDLE' coded?", "EDRIRL", "DCQHQK", "ESJFME", "DEQJQM", "A", "Shifts +2, +3, +4, +5, +6, +7: C+2=E, A+3=D, N+4=R, D+5=I, L+6=R, E+7=L.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "A man walks 5 km North, turns right and walks 3 km, turns right and walks 5 km. How far is he from start?", "3 km", "5 km", "8 km", "13 km", "A", "North 5 and South 5 cancel; he is 3 km East of start.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "Statements: No dog is cat. All cats are rats. Conclusions: I. No dog is rat. II. Some rats are cats.", "Only I", "Only II", "Both", "Neither", "B", "All cats are rats implies Some rats are cats (II).");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Odd one out: Copper, Iron, Brass, Aluminum", "Copper", "Iron", "Brass", "Aluminum", "C", "Brass is an alloy; the others are pure metals/elements.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "In a class of 45, Amit is 18th from top. What is his rank from the bottom?", "27th", "28th", "29th", "26th", "B", "45 - 18 + 1 = 28th.");
        add(l, ex, c, "Pseudocode", t, Difficulty.EASY, "What is the output?\nint a = 7, b = 3;\nprintf(\"%d\", a & b);", "1", "3", "4", "7", "B", "7 (111) & 3 (011) = 011 = 3.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nint x = 1;\nfor(int i=1; i<=4; i++) x = x * i;\nprint(x);", "10", "16", "24", "120", "C", "Computes 4! = 24.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger f(n): if(n<=0) return 0; return n + f(n-2)\nPrint f(6)", "6", "12", "9", "15", "B", "6 + 4 + 2 + 0 = 12.");
        add(l, ex, c, "Pseudocode", t, Difficulty.EASY, "Output of:\nint a = 4; a += a++ + ++a;\n(in standard left-to-right Java evaluation)", "14", "15", "16", "12", "A", "4 + 4 (post, a becomes 5) + 6 (pre, a becomes 6) = 14.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which data structure works on LIFO (Last In First Out)?", "Queue", "Stack", "Heap", "Graph", "B", "Stack follows LIFO.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which normal form removes partial functional dependency?", "1NF", "2NF", "3NF", "BCNF", "B", "2NF eliminates partial dependencies.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "In Java, which keyword prevents a class from being inherited?", "static", "final", "abstract", "private", "B", "A final class cannot be subclassed.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "What is the time complexity of searching an element in a balanced BST (AVL / Red-Black Tree)?", "O(1)", "O(log n)", "O(n)", "O(n log n)", "B", "Balanced BST height is O(log n).");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which layer of OSI model does HTTP belong to?", "Network", "Transport", "Session", "Application", "D", "HTTP is an Application Layer (Layer 7) protocol.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Synonym of 'BENEVOLENT':", "Cruel", "Kind", "Greedy", "Hostile", "B", "Benevolent means well-meaning and kindly.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Antonym of 'OBSOLETE':", "Outdated", "Modern", "Ancient", "Rare", "B", "Obsolete means out of date; opposite is Modern.");
        add(l, ex, c, "Verbal", t, Difficulty.MEDIUM, "Choose the correct spelling:", "Accomodate", "Accommodate", "Acommodate", "Accommadate", "B", "Accommodate has double 'c' and double 'm'.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Fill in the blank: 'She is good ___ mathematics.'", "in", "at", "on", "with", "B", "Correct idiom: 'good at' a subject.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "One word for 'One who cannot make a mistake':", "Infallible", "Invincible", "Incorrigible", "Inevitable", "A", "Infallible = incapable of making mistakes.");
    }

    private void seedAccentureExtra(List<CompanyQuestion> l, Set<String> ex) {
        String c = "Accenture", t = "Accenture PYQ";
        add(l, ex, c, "Pseudocode", t, Difficulty.EASY, "Output of:\nInteger a = 12, b = 5\nPrint (a % b) + (a / b)", "4", "5", "6", "7", "A", "12%5 = 2, 12/5 = 2 -> 2 + 2 = 4.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger x = 3, y = 7\nif (x > 2 && y < 10) x = x ^ y\nPrint x", "3", "4", "7", "10", "B", "Condition true: 3 ^ 7 = 011 ^ 111 = 100 = 4.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger sum = 0\nfor (i = 1; i <= 10; i = i + 3) sum = sum + i\nPrint sum", "22", "18", "12", "25", "A", "i = 1, 4, 7, 10 -> sum = 1 + 4 + 7 + 10 = 22.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger a = 10, b = 20\nPrint (a > b ? a : b) * 2", "20", "40", "10", "30", "B", "Ternary picks 20; 20 * 2 = 40.");
        add(l, ex, c, "Pseudocode", t, Difficulty.HARD, "Output of:\nInteger rec(n): if(n == 1) return 1; return n * rec(n - 1)\nPrint rec(4) + rec(3)", "24", "30", "18", "27", "B", "4! + 3! = 24 + 6 = 30.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "In MS Excel, which symbol must every formula start with?", "#", "=", "$", "@", "B", "All Excel formulas start with '='.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "In MS PowerPoint, which key starts the slideshow from the beginning?", "F1", "F5", "F7", "F11", "B", "F5 starts slideshow from slide 1 (Shift+F5 from current slide).");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which shortcut copies selected text/cells in Windows?", "Ctrl + X", "Ctrl + C", "Ctrl + V", "Ctrl + Z", "B", "Ctrl + C copies; Ctrl + X cuts.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which Excel function counts only numeric cells in a range?", "COUNTIF", "COUNTA", "COUNT", "SUM", "C", "COUNT counts numeric cells; COUNTA counts all non-empty cells.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "What does DNS stand for?", "Data Network Service", "Domain Name System", "Digital Node Server", "Dynamic Net Security", "B", "DNS translates domain names to IP addresses.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which port number is used by SSH (Secure Shell)?", "21", "22", "23", "25", "B", "SSH uses port 22.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "What is Phishing?", "Speeding up CPU", "Deceptive attempt to steal sensitive data via fake emails/links", "Encrypting a database", "Compressing files", "B", "Phishing tricks users into revealing credentials.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which topology connects every device to a central hub/switch?", "Bus", "Ring", "Star", "Mesh", "C", "Star topology uses a central switch/hub.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which SQL keyword sorts query results?", "GROUP BY", "ORDER BY", "SORT BY", "ALIGN BY", "B", "ORDER BY sorts ascending (ASC) or descending (DESC).");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "In Cloud, SaaS stands for:", "System as a Service", "Software as a Service", "Storage as a Service", "Server as a Service", "B", "SaaS delivers ready-to-use software over the internet.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "If 20% of a number is 45, what is 60% of that number?", "90", "120", "135", "150", "C", "60% = 3 * 20% = 3 * 45 = 135.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "Average of 5 numbers is 30. If one number is excluded, average becomes 28. Excluded number is:", "36", "38", "40", "34", "B", "5*30 - 4*28 = 150 - 112 = 38.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "Speed of 90 km/h in m/s is:", "20 m/s", "25 m/s", "30 m/s", "15 m/s", "B", "90 * 5/18 = 25 m/s.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A can do work in 15 days, B in 20 days. Working together for 4 days, fraction of work left?", "8/15", "7/15", "1/3", "2/5", "A", "4*(1/15 + 1/20) = 4*(7/60) = 7/15 done -> 8/15 left.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "Find the simple interest on Rs. 5,000 at 8% p.a. for 3 years.", "Rs. 1,000", "Rs. 1,200", "Rs. 1,400", "Rs. 800", "B", "SI = (5000 * 8 * 3) / 100 = Rs. 1,200.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Complete the series: AZ, BY, CX, DW, ?", "EV", "EU", "FV", "EW", "A", "First letter +1 (E), second letter -1 (V) -> EV.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "Pointing to a lady, Arun said, 'She is the daughter of my grandfather's only son.' How is she related to Arun?", "Mother", "Sister", "Aunt", "Cousin", "B", "Grandfather's only son = Arun's father -> daughter = Sister.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Doctor : Hospital :: Teacher : ?", "Office", "School", "Court", "Lab", "B", "Workplace analogy: Teacher works in a School.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "Find missing number: 4, 9, 19, 39, 79, ?", "159", "149", "169", "158", "A", "*2 + 1 -> 79*2 + 1 = 159.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "If North becomes East, what does South become?", "North", "West", "East", "South-West", "B", "90 degrees clockwise rotation: South -> West.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Antonym of 'OPTIMISTIC':", "Hopeful", "Pessimistic", "Cheerful", "Confident", "B", "Pessimistic is the opposite of Optimistic.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Idiom 'Once in a blue moon' means:", "Often", "Very rarely", "Every month", "At night", "B", "Happens very rarely.");
        add(l, ex, c, "Verbal", t, Difficulty.MEDIUM, "Identify correct sentence:", "He don't like coffee.", "He doesn't likes coffee.", "He doesn't like coffee.", "He not like coffee.", "C", "Singular 3rd person uses 'doesn't + base verb'.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Synonym of 'ABUNDANT':", "Scarce", "Plentiful", "Tiny", "Empty", "B", "Abundant = existing in large quantities (Plentiful).");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Fill in the blank: 'I prefer tea ___ coffee.'", "than", "over", "to", "from", "C", "'prefer' takes the preposition 'to'.");
    }

    private void seedInfosysExtra(List<CompanyQuestion> l, Set<String> ex) {
        String c = "Infosys", t = "Infosys PYQ";
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger x = 5, y = 10\nx = x + y; y = x - y; x = x - y;\nPrint x, y", "5 10", "10 5", "15 5", "10 10", "B", "Swaps x and y using arithmetic -> prints 10 5.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger a = 2, b = 3\nPrint (a << b)", "6", "8", "16", "32", "C", "2 << 3 = 2 * 2^3 = 16.");
        add(l, ex, c, "Pseudocode", t, Difficulty.EASY, "Output of:\nInteger i, s = 0\nfor(i=2; i<=8; i+=2) s += i\nPrint s", "12", "18", "20", "30", "C", "2 + 4 + 6 + 8 = 20.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger f(x): if(x <= 1) return 1; return x + f(x - 1)\nPrint f(4)", "10", "9", "24", "7", "A", "4 + 3 + 2 + 1 = 10.");
        add(l, ex, c, "Pseudocode", t, Difficulty.HARD, "Output of:\nInteger a = 15, b = 25\nwhile (a != b) { if (a > b) a -= b; else b -= a; }\nPrint a", "1", "5", "10", "15", "B", "Euclidean subtraction GCD(15, 25) = 5.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "Cryptarithmetic: If A + A + A = BA (A, B non-zero digits), what is A + B?", "6", "7", "8", "9", "A", "3 * A ends in A -> A = 5 (3*5 = 15 -> B=1, A=5). A + B = 6.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "Cryptarithmetic: TWO + TWO = FOUR. What is the maximum possible value of F?", "0", "1", "2", "3", "B", "Sum of two 3-digit numbers is at most 1998, so carry F = 1.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Statements: All apples are fruits. All fruits are sweet. Conclusion: I. All apples are sweet. II. Some sweet things are apples.", "Only I", "Only II", "Both I and II", "Neither", "C", "Both follow directly from transitive inclusion.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "Data Sufficiency: What is X? I. X^2 = 16. II. X > 0.", "I alone", "II alone", "Both I and II together", "Neither", "C", "I gives +-4, II picks +4 -> both together needed.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Find next term: 1, 4, 9, 16, 25, ?", "30", "35", "36", "49", "C", "Squares: 6^2 = 36.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "In how many ways can 4 boys and 3 girls sit in a row if all girls sit together?", "120", "720", "5040", "144", "B", "Treat 3 girls as 1 unit -> 5! * 3! = 120 * 6 = 720.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "Probability of getting a sum >= 10 when throwing two dice?", "1/6", "1/12", "5/36", "1/9", "A", "Pairs: (4,6),(5,5),(5,6),(6,4),(6,5),(6,6) = 6/36 = 1/6.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "Ratio of A:B = 2:3, B:C = 4:5. Find A:B:C.", "8:12:15", "2:3:5", "6:12:15", "8:10:15", "A", "Multiply first by 4 (8:12) and second by 3 (12:15) -> 8:12:15.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A sum doubles in 5 years at CI. In how many years will it become 8 times itself?", "10", "15", "20", "25", "B", "2^3 = 8 -> 3 * 5 = 15 years.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "What is the HCF of 24, 36, and 60?", "6", "12", "18", "24", "B", "12 is the greatest common divisor.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A mixture of 30L has milk:water = 7:3. How much water to add for 1:1 ratio?", "10 L", "12 L", "14 L", "15 L", "B", "Milk=21, Water=9 -> add 12L water so both are 21.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which key uniquely identifies every row in a relational table and cannot be NULL?", "Foreign Key", "Primary Key", "Super Key", "Alternate Key", "B", "Primary Key is UNIQUE and NOT NULL.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which data structure is best suited for implementing LRU Cache in O(1)?", "Array only", "HashMap + Doubly Linked List", "Binary Tree", "Stack", "B", "HashMap gives O(1) lookup; Doubly Linked List gives O(1) move-to-front/evict.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which OOP feature allows a child class to provide a specific implementation of a parent method?", "Overloading", "Overriding", "Encapsulation", "Abstraction", "B", "Method Overriding.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "In SQL, what does `COUNT(*)` return compared to `COUNT(column)`?", "Same always", "COUNT(*) includes NULLs; COUNT(col) ignores NULLs", "COUNT(col) includes NULLs", "Error on NULL", "B", "COUNT(*) counts all rows; COUNT(col) skips NULL values.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which sorting algorithm is NOT comparison-based and runs in O(n + k)?", "Merge Sort", "Quick Sort", "Counting Sort", "Heap Sort", "C", "Counting Sort uses frequency buckets.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "What is a Deadlock?", "Infinite loop in main", "Two or more processes waiting indefinitely for resources held by each other", "Memory leak", "CPU overheating", "B", "Circular wait on locked resources.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "In Java, can an interface have `default` methods with a body?", "No", "Yes (since Java 8)", "Only static", "Only private", "B", "Java 8 introduced default and static methods in interfaces.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "What is the space complexity of DFS on a tree of height H?", "O(1)", "O(H)", "O(2^H)", "O(N^2)", "B", "Recursion stack holds at most H nodes.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Synonym of 'CANDID':", "Secretive", "Frank / Honest", "Rude", "Shy", "B", "Candid means truthful and straightforward.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Antonym of 'TRANSPARENT':", "Clear", "Opaque", "Bright", "Visible", "B", "Opaque = not able to be seen through.");
        add(l, ex, c, "Verbal", t, Difficulty.MEDIUM, "Idiom 'A piece of cake' means:", "Delicious food", "Very easy task", "Expensive gift", "Small share", "B", "Something very easy to do.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Fill in the blank: 'Neither Ram nor his brothers ___ guilty.'", "is", "was", "are", "has", "C", "Nearest subject 'brothers' is plural -> 'are'.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "One word for 'A person who loves mankind':", "Misanthrope", "Philanthropist", "Egoist", "Pessimist", "B", "Philanthropist = lover of humanity.");
        add(l, ex, c, "Verbal", t, Difficulty.MEDIUM, "Identify the error: 'One of my friend (A) / lives in (B) / Bangalore (C) / No error (D).'", "A", "B", "C", "D", "A", "'One of my friends' (plural noun after 'one of').");
    }

    private void seedWiproExtra(List<CompanyQuestion> l, Set<String> ex) {
        String c = "Wipro", t = "Wipro NLTH PYQ";
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which C storage class preserves a local variable's value between function calls?", "auto", "register", "static", "extern", "C", "static local variables persist across function calls.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "In OS, which CPU scheduling algorithm can suffer from the 'Convoy Effect'?", "SJF", "Round Robin", "FCFS", "Priority", "C", "Long CPU-bound process at front delays short processes in FCFS.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which Java collection does NOT allow duplicate elements?", "ArrayList", "LinkedList", "HashSet", "Vector", "C", "Set implementations like HashSet disallow duplicates.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "What is Thrashing in Operating Systems?", "Fast CPU execution", "Excessive paging where OS spends more time swapping than executing", "Disk formatting", "Deadlock resolution", "B", "Occurs when working set exceeds available physical RAM frames.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which keyword is used in Java to handle an exception block that ALWAYS executes?", "catch", "throw", "finally", "final", "C", "finally always executes (except System.exit).");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which HTTP method is idempotent and used to replace an existing resource?", "POST", "PUT", "PATCH", "CONNECT", "B", "PUT is idempotent; POST creates new resources and is not idempotent.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "In SQL, what does `DDL` stand for?", "Data Design Language", "Data Definition Language", "Database Deletion Logic", "Dynamic Data Link", "B", "DDL includes CREATE, ALTER, DROP, TRUNCATE.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "How many edges does a Tree with N vertices have?", "N", "N - 1", "N + 1", "2N", "B", "A connected acyclic graph (tree) on N vertices always has N - 1 edges.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which data structure is used for level-order traversal of a binary tree?", "Stack", "Queue", "Heap", "Set", "B", "Level-order (BFS) uses a Queue.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "What is Polymorphism?", "Hiding data", "Ability of an object/method to take many forms", "Deleting memory", "Copying objects", "B", "Compile-time (overloading) & Runtime (overriding).");
        add(l, ex, c, "Pseudocode", t, Difficulty.EASY, "Output of:\nint a = 5;\nwhile(a > 0) { printf(\"%d \", a); a -= 2; }", "5 3 1", "5 4 3 2 1", "5 3", "3 1", "A", "Prints 5, 3, 1.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nint arr[] = {1, 2, 3, 4};\nprintf(\"%d\", arr[1] + arr[3]);", "4", "5", "6", "7", "C", "2 + 4 = 6.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nint x = 0;\nfor(int i=0; i<3; i++) for(int j=0; j<3; j++) if(i==j) x++;\nprint(x);", "3", "6", "9", "0", "A", "Diagonal pairs (0,0), (1,1), (2,2) -> 3.");
        add(l, ex, c, "Pseudocode", t, Difficulty.EASY, "Output of:\nint a = 8, b = 3;\nprint(a / b * b);", "8", "6", "9", "2", "B", "8 / 3 = 2 (int), 2 * 3 = 6.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nint n = 16; int c = 0;\nwhile(n > 1) { n /= 2; c++; }\nprint(c);", "3", "4", "5", "8", "B", "16 -> 8 -> 4 -> 2 -> 1 (4 steps = log2(16)).");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "If CP = Rs. 400 and SP = Rs. 460, find profit %.", "12%", "15%", "18%", "20%", "B", "(60 / 400) * 100 = 15%.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A sum of money at CI becomes Rs. 2420 in 2 years and Rs. 2662 in 3 years. Rate % p.a.?", "8%", "10%", "12%", "15%", "B", "(2662 - 2420) / 2420 * 100 = 242 / 2420 * 100 = 10%.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "Find the missing number: 12, 24, 36, 48, ?", "54", "60", "64", "72", "B", "+12 each step -> 60.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A man rows 18 km downstream in 3 hrs and 12 km upstream in 3 hrs. Boat speed in still water?", "4 km/h", "5 km/h", "6 km/h", "4.5 km/h", "B", "Down=6, Up=4 -> Boat = (6+4)/2 = 5 km/h.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "What is 15% of 200 + 25% of 400?", "120", "130", "140", "150", "B", "30 + 100 = 130.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A and B can do a job in 8 days, B alone in 12 days. A alone takes:", "20 days", "24 days", "16 days", "18 days", "B", "1/8 - 1/12 = 1/24 -> 24 days.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Find odd one out: 8, 27, 64, 100, 125", "8", "27", "100", "125", "C", "100 is a square (10^2); all others are cubes.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "A is B's sister. C is B's mother. D is C's father. How is A related to D?", "Grandmother", "Granddaughter", "Daughter", "Aunt", "B", "D is A's maternal grandfather -> A is Granddaughter.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Book : Author :: Painting : ?", "Brush", "Painter", "Canvas", "Gallery", "B", "Creator analogy.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "If 1st March is Sunday, what day is 25th March?", "Tuesday", "Wednesday", "Thursday", "Friday", "B", "25 - 1 = 24 days = 3 weeks + 3 days -> Sun + 3 = Wednesday.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Synonym of 'FRAGILE':", "Strong", "Delicate / Brittle", "Heavy", "Rigid", "B", "Fragile means easily broken.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Antonym of 'EXPAND':", "Grow", "Contract", "Enlarge", "Spread", "B", "Contract = shrink/become smaller.");
        add(l, ex, c, "Verbal", t, Difficulty.MEDIUM, "Fill in the blank: 'The train arrived ___ time.'", "in", "on", "at", "by", "B", "'on time' means punctual/according to schedule.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Choose the passive voice of: 'Ram wrote a letter.'", "A letter is written by Ram.", "A letter was written by Ram.", "A letter has been written by Ram.", "Ram was writing a letter.", "B", "Simple past active -> was/were + V3.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Idiom 'Hit the sack' means:", "Start fighting", "Go to sleep", "Quit a job", "Win a prize", "B", "Means going to bed to sleep.");
    }

    private void seedCapgeminiExtra(List<CompanyQuestion> l, Set<String> ex) {
        String c = "Capgemini", t = "Capgemini PYQ";
        add(l, ex, c, "Pseudocode", t, Difficulty.EASY, "Output of:\nInteger x = 9, y = 4\nPrint (x ^ y)", "12", "13", "5", "1", "B", "9 (1001) ^ 4 (0100) = 1101 = 13.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger a = 1, b = 2, c = 3\nif (a < b && b < c) c = a + b + c\nPrint c", "3", "5", "6", "9", "C", "1 < 2 && 2 < 3 is true -> c = 1 + 2 + 3 = 6.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger n = 5, res = 0\nfor (i = 1; i <= n; i++) if (i % 2 == 1) res += i\nPrint res", "6", "9", "15", "4", "B", "Odd numbers 1 + 3 + 5 = 9.");
        add(l, ex, c, "Pseudocode", t, Difficulty.MEDIUM, "Output of:\nInteger fun(a, b): if(b == 0) return a; return fun(b, a % b)\nPrint fun(18, 12)", "3", "6", "12", "18", "B", "Euclidean GCD(18, 12) = 6.");
        add(l, ex, c, "Pseudocode", t, Difficulty.HARD, "Output of:\nInteger x = 2, count = 0\nwhile (x < 50) { x = x * 2; count++; }\nPrint count", "4", "5", "6", "7", "B", "2 -> 4 -> 8 -> 16 -> 32 -> 64 (5 steps).");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which data structure uses Priority Queue internally in Java?", "Array", "Binary Heap", "Stack", "Linked List", "B", "PriorityQueue uses a binary min-heap.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which graph algorithm detects negative weight cycles?", "Dijkstra", "Bellman-Ford", "Prim's", "BFS", "B", "Bellman-Ford relaxes all edges V-1 times and checks on the V-th pass.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "What is the time complexity to access an element by index in an array?", "O(1)", "O(log n)", "O(n)", "O(n^2)", "A", "Contiguous memory allows O(1) random access.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "In Git, what does `git pull` do?", "Only downloads commits", "Fetches from remote and merges into current branch", "Pushes local commits", "Deletes branch", "B", "git pull = git fetch + git merge.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "Which protocol resolves an IP address to a MAC address on a LAN?", "DNS", "ARP", "DHCP", "FTP", "B", "ARP (Address Resolution Protocol) maps IP -> MAC.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "In REST APIs, which status code means 'Unauthorized' (missing/invalid auth token)?", "400", "401", "404", "500", "B", "401 Unauthorized.");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "What does `B+ Tree` indexing provide in MySQL?", "O(n) full scan only", "Fast O(log n) lookup and range queries", "Only string hashing", "No sorting", "B", "B+ Trees keep sorted leaf pointers for fast range scans.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which OOP concept achieves code reusability by deriving a new class from an existing class?", "Encapsulation", "Inheritance", "Abstraction", "Overloading", "B", "Inheritance (extends).");
        add(l, ex, c, "Technical", t, Difficulty.EASY, "In Docker, what command runs a container from an image?", "docker build", "docker run", "docker pull", "docker ps", "B", "docker run <image> starts a new container.");
        add(l, ex, c, "Technical", t, Difficulty.MEDIUM, "Which traversal visits nodes in order: Left -> Right -> Root?", "Preorder", "Inorder", "Postorder", "Level Order", "C", "Postorder visits Root last.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "What is 25% of 320 + 10% of 150?", "85", "95", "105", "75", "B", "80 + 15 = 95.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "A train 200m long crosses a pole in 10 seconds. Speed in km/h?", "54 km/h", "60 km/h", "72 km/h", "80 km/h", "C", "200/10 = 20 m/s = 20 * 18/5 = 72 km/h.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "Find the average of first 10 natural numbers.", "5", "5.5", "6", "4.5", "B", "(10 * 11 / 2) / 10 = 5.5.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "If A:B = 3:4 and B:C = 8:9, find A:C.", "2 : 3", "1 : 3", "3 : 4", "4 : 9", "A", "A/C = (3/4)*(8/9) = 24/36 = 2/3.");
        add(l, ex, c, "Aptitude", t, Difficulty.EASY, "A vendor buys 6 bananas for Rs. 10 and sells 4 for Rs. 10. Profit %?", "25%", "40%", "50%", "60%", "C", "CP of 12 = 20, SP of 12 = 30 -> (10/20)*100 = 50%.");
        add(l, ex, c, "Aptitude", t, Difficulty.MEDIUM, "How many 3-letter words (with or without meaning) can be formed from 'LOGARITHM' without repetition?", "504", "720", "336", "120", "A", "9 distinct letters: 9 * 8 * 7 = 504.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Find missing term: 3, 9, 27, 81, ?", "162", "243", "324", "216", "B", "Multiply by 3 -> 81 * 3 = 243.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "If 'MIND' is coded as 'KGLB', how is 'ARGUE' coded?", "YPESC", "ZQFDT", "YPESC", "BQHVF", "A", "Each letter shifted -2: A->Y, R->P, G->E, U->S, E->C -> YPESC.");
        add(l, ex, c, "Reasoning", t, Difficulty.EASY, "Pen : Ink :: Pencil : ?", "Wood", "Lead / Graphite", "Paper", "Eraser", "B", "Writing medium analogy.");
        add(l, ex, c, "Reasoning", t, Difficulty.MEDIUM, "In a row, Vijay is 14th from left and 17th from right. Total students?", "30", "31", "32", "29", "A", "14 + 17 - 1 = 30.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Synonym of 'DILIGENT':", "Lazy", "Hardworking", "Careless", "Slow", "B", "Diligent = showing care and conscientiousness in work.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Antonym of 'CONCISE':", "Brief", "Verbose / Lengthy", "Short", "Clear", "B", "Verbose = using more words than needed.");
        add(l, ex, c, "Verbal", t, Difficulty.MEDIUM, "Idiom 'Bite the bullet' means:", "Get angry", "Face a difficult situation bravely", "Eat fast", "Give up", "B", "Endure hardship with courage.");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "Fill in the blank: 'He is senior ___ me by two years.'", "than", "to", "from", "over", "B", "'senior', 'junior', 'prefer' take 'to' (not than).");
        add(l, ex, c, "Verbal", t, Difficulty.EASY, "One word for 'A person who speaks many languages':", "Orator", "Polyglot", "Linguist", "Critic", "B", "Polyglot = speaks multiple languages.");
    }
}

