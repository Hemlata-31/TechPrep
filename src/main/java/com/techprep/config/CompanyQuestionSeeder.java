package com.techprep.config;

import com.techprep.entity.CompanyQuestion;
import com.techprep.entity.Difficulty;
import com.techprep.repository.CompanyQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Order(12)
@RequiredArgsConstructor
public class CompanyQuestionSeeder implements CommandLineRunner {

    private final CompanyQuestionRepository repo;

    @Override
    @Transactional
    public void run(String... args) {
        if (repo.count() >= 50) {
            return;
        }
        seedTCS();
        seedAccenture();
        seedInfosys();
        seedWipro();
        seedCapgemini();
        System.out.println("Seeded 50 real company placement questions (TCS, Accenture, Infosys, Wipro, Capgemini).");
    }

    private void add(String company, String section, String yearTag, Difficulty diff,
                     String qText, String a, String b, String c, String d, String ans, String expl) {
        if (repo.existsByCompanyNameIgnoreCaseAndQuestionText(company, qText)) {
            return;
        }
        repo.save(CompanyQuestion.builder()
                .companyName(company)
                .section(section)
                .yearTag(yearTag)
                .difficulty(diff)
                .questionText(qText)
                .optionA(a).optionB(b).optionC(c).optionD(d)
                .correctAnswer(ans)
                .explanation(expl)
                .build());
    }

    private void seedTCS() {
        add("TCS", "Pseudocode", "TCS NQT PYQ", Difficulty.MEDIUM,
                "Predict the output of the recursive pseudocode for solve(4, 9):\nInteger solve(Integer x, Integer y)\n  if (y > 0)\n    if (x > 0)\n      return x + y + solve(0, y + 1) + solve(0, y + 2) + solve(x + 3, 0)\n    end if\n  end if\n  return x + y",
                "20", "15", "41", "30", "C",
                "solve(4,9) = 4 + 9 + solve(0,10) + solve(0,11) + solve(7,0) = 13 + 10 + 11 + 7 = 41.");
        add("TCS", "Pseudocode", "TCS NQT PYQ", Difficulty.EASY,
                "What will be the output of this pseudocode?\nInteger x = 10, y = 16, z = 3\nif (x > y) x = y else y = x\nif (z > y) z = y else y = z\nPrint x + y + z",
                "13", "12", "16", "20", "C",
                "First if: 10 > 16 is false -> y = 10. Second if: 3 > 10 is false -> y = 3. Sum = 10 + 3 + 3 = 16.");
        add("TCS", "Aptitude", "TCS NQT PYQ", Difficulty.MEDIUM,
                "A sum of Rs. 12,500 amounts to Rs. 15,500 in 4 years at a certain rate of simple interest. What is the rate of interest per annum?",
                "4%", "5%", "6%", "8%", "C",
                "SI = 15500 - 12500 = 3000. Rate = (3000 * 100) / (12500 * 4) = 6% p.a.");
        add("TCS", "Aptitude", "TCS NQT PYQ", Difficulty.MEDIUM,
                "In an election between two candidates, the winner gets 58% of the total valid votes and wins by a majority of 320 votes. Find the total number of valid votes.",
                "1800", "2000", "2400", "2500", "B",
                "Loser gets 42%. Margin = 58% - 42% = 16%. 16% of Total = 320 -> Total = 2000.");
        add("TCS", "Aptitude", "TCS NQT PYQ", Difficulty.MEDIUM,
                "Find the remainder when 2^31 is divided by 5.",
                "1", "2", "3", "4", "C",
                "2^2 = 4 = -1 (mod 5). 2^31 = (2^2)^15 * 2 = (-1)^15 * 2 = -2 = 3 (mod 5).");
        add("TCS", "Aptitude", "TCS NQT PYQ", Difficulty.EASY,
                "A and B can complete a piece of work in 12 days and 18 days respectively. Working together, in how many days will they finish the work?",
                "6.2 days", "7.2 days", "8 days", "9 days", "B",
                "LCM(12, 18) = 36 units. A = 3 u/day, B = 2 u/day. Together = 36 / 5 = 7.2 days.");
        add("TCS", "Reasoning", "TCS NQT PYQ", Difficulty.MEDIUM,
                "Find the next number in the series: 3, 7, 16, 35, 74, ?",
                "148", "151", "153", "155", "C",
                "Pattern: *2+1, *2+2, *2+3, *2+4 -> 74*2 + 5 = 153.");
        add("TCS", "Reasoning", "TCS NQT PYQ", Difficulty.EASY,
                "Pointing to a photograph, a man said, 'I have no brother or sister, but that man's father is my father's son.' Whose photograph was it?",
                "His own", "His son's", "His father's", "His nephew's", "B",
                "'My father's son' (with no brother) = the speaker himself. So that man's father is the speaker -> it is his son's photo.");
        add("TCS", "Technical", "TCS NQT PYQ", Difficulty.EASY,
                "In C, what does `sizeof(void*)` typically return on a 64-bit operating system?",
                "2 bytes", "4 bytes", "8 bytes", "Compilation error", "C",
                "All pointers on a 64-bit architecture store 64-bit memory addresses, which take 8 bytes.");
        add("TCS", "Verbal", "TCS NQT PYQ", Difficulty.EASY,
                "Choose the correct option to complete the sentence: 'Neither the manager nor the employees ___ aware of the new policy.'",
                "was", "is", "were", "has been", "C",
                "With 'neither...nor', the verb agrees with the nearest subject ('employees' -> plural -> 'were').");
    }

    private void seedAccenture() {
        add("Accenture", "Pseudocode", "Accenture PYQ", Difficulty.MEDIUM,
                "What will be the output of the following pseudocode?\nInteger x = 1, y = 15, z\nfor (each x < 5)\n  z = y mod x\n  x = x + 6\n  y = x + z\nend for\nz = y / 4\nPrint y, z",
                "12 3", "1 0", "7 2", "7 1", "D",
                "Iteration 1: z = 15%1 = 0, x = 7, y = 7. Next check 7 < 5 is false. z = 7/4 = 1 (integer div). Prints 7 1.");
        add("Accenture", "Pseudocode", "Accenture PYQ", Difficulty.MEDIUM,
                "What is the output of this pseudocode?\nInteger a = 4, b = 9, c = 9\nif (b & (c >> 1))\n  print a + b + c\nelse\n  print abs(a - b - c)",
                "22", "14", "18", "0", "B",
                "c >> 1 = 4 (0100). b = 9 (1001). 9 & 4 = 0 (false). Else runs: abs(4 - 9 - 9) = abs(-14) = 14.");
        add("Accenture", "Pseudocode", "Accenture PYQ", Difficulty.EASY,
                "What will be printed?\nInteger p = 6, q = 4, r = 2\np = (q + r) ^ p\nif (p == 0) print q * r else print p + q",
                "8", "10", "4", "6", "A",
                "q + r = 6. p = 6 ^ 6 = 0. Since p == 0 is true, prints q * r = 4 * 2 = 8.");
        add("Accenture", "Pseudocode", "Accenture PYQ", Difficulty.MEDIUM,
                "What does this function return for fun(5)?\nInteger fun(Integer n)\n  if (n <= 1) return n\n  return fun(n - 1) + fun(n - 2)",
                "3", "5", "8", "13", "B",
                "Fibonacci sequence: fun(0)=0, fun(1)=1, fun(2)=1, fun(3)=2, fun(4)=3, fun(5)=5.");
        add("Accenture", "Technical", "Accenture PYQ", Difficulty.EASY,
                "Which normal form eliminates transitive functional dependencies (non-prime attribute depending on another non-prime attribute)?",
                "1NF", "2NF", "3NF", "UNF", "C",
                "3NF requires the table to be in 2NF and have no transitive dependencies among non-prime attributes.");
        add("Accenture", "Technical", "Accenture PYQ", Difficulty.EASY,
                "Which protocol operates at the Transport Layer and provides connectionless, fast, best-effort delivery?",
                "TCP", "UDP", "HTTP", "ICMP", "B",
                "UDP (User Datagram Protocol) is connectionless and lightweight without TCP's handshake/retransmission overhead.");
        add("Accenture", "Technical", "Accenture PYQ", Difficulty.EASY,
                "In MS Excel, which function is used to find the largest value in a range of cells A1 to A20?",
                "=LARGE(A1:A20)", "=HIGH(A1:A20)", "=MAX(A1:A20)", "=TOP(A1:A20)", "C",
                "Accenture's Common Applications section tests MS Office: =MAX(range) returns the maximum value.");
        add("Accenture", "Aptitude", "Accenture PYQ", Difficulty.EASY,
                "If the price of sugar increases by 25%, by what percentage must a family reduce consumption so expenditure stays the same?",
                "20%", "25%", "16.67%", "30%", "A",
                "Reduction = [R / (100 + R)] * 100 = (25 / 125) * 100 = 20%.");
        add("Accenture", "Reasoning", "Accenture PYQ", Difficulty.MEDIUM,
                "If CAT = 24 and DOG = 26, what is the code for TIGER (using A=1, B=2, ..., Z=26)?",
                "54", "59", "61", "63", "B",
                "T(20) + I(9) + G(7) + E(5) + R(18) = 59.");
        add("Accenture", "Verbal", "Accenture PYQ", Difficulty.EASY,
                "Choose the synonym of 'METICULOUS':",
                "Careless", "Thorough", "Hasty", "Vague", "B",
                "'Meticulous' means showing great attention to detail; very careful and thorough.");
    }

    private void seedInfosys() {
        add("Infosys", "Pseudocode", "Infosys PYQ", Difficulty.MEDIUM,
                "Predict the output:\nInteger a = 8, b = 51, c = 2\nc = (a ^ c) ^ a\nb = b mod 4\nPrint a + b + c",
                "10", "13", "15", "11", "B",
                "(8 ^ 2) ^ 8 = 2 (XOR cancellation). b = 51 % 4 = 3. Sum = 8 + 3 + 2 = 13.");
        add("Infosys", "Pseudocode", "Infosys PYQ", Difficulty.EASY,
                "What will be printed?\nInteger value = 1, n = 45\nwhile (value <= n)\n  value = value << 1\nend loop\nPrint value",
                "32", "64", "128", "45", "B",
                "value doubles each step: 1 -> 2 -> 4 -> 8 -> 16 -> 32 -> 64 (stops since 64 > 45).");
        add("Infosys", "Aptitude", "Infosys PYQ", Difficulty.MEDIUM,
                "A train running at 60 km/h crosses a pole in 30 seconds. What is the length of the train?",
                "400 meters", "500 meters", "600 meters", "700 meters", "B",
                "Speed = 60 * 5/18 = 50/3 m/s. Length = (50/3) * 30 = 500 meters.");
        add("Infosys", "Aptitude", "Infosys PYQ", Difficulty.MEDIUM,
                "If an article is sold at a 20% profit instead of a 10% loss, the seller gets Rs. 150 more. Find the Cost Price.",
                "Rs. 300", "Rs. 400", "Rs. 500", "Rs. 600", "C",
                "Difference = 1.20 CP - 0.90 CP = 0.30 CP = 150 -> CP = 150 / 0.30 = Rs. 500.");
        add("Infosys", "Reasoning", "Infosys PYQ", Difficulty.MEDIUM,
                "Cryptarithmetic: If SEND + MORE = MONEY (distinct digits 0-9, S!=0, M!=0), what is the value of M?",
                "0", "1", "2", "9", "B",
                "Adding two 4-digit numbers gives a 5-digit number, so the carry M must be 1.");
        add("Infosys", "Reasoning", "Infosys PYQ", Difficulty.MEDIUM,
                "Statements: All pens are books. Some books are pencils. Conclusions: I. Some pens are pencils. II. Some pencils are books.",
                "Only I follows", "Only II follows", "Both follow", "Neither follows", "B",
                "'Some books are pencils' directly implies 'Some pencils are books' (II). Pen-pencil overlap is not guaranteed.");
        add("Infosys", "Aptitude", "Infosys PYQ", Difficulty.MEDIUM,
                "In how many different ways can the letters of the word 'LEADER' be arranged?",
                "120", "360", "720", "180", "B",
                "LEADER has 6 letters with E repeated twice: 6! / 2! = 720 / 2 = 360.");
        add("Infosys", "Technical", "Infosys PYQ", Difficulty.EASY,
                "What is the worst-case time complexity of Binary Search on a sorted array of N elements?",
                "O(1)", "O(log N)", "O(N)", "O(N log N)", "B",
                "Binary search halves the search space each step, taking at most O(log2 N) comparisons.");
        add("Infosys", "Technical", "Infosys PYQ", Difficulty.MEDIUM,
                "Which SQL clause is used to filter grouped records after a GROUP BY operation?",
                "WHERE", "ORDER BY", "HAVING", "DISTINCT", "C",
                "WHERE filters individual rows before grouping; HAVING filters aggregated groups after GROUP BY.");
        add("Infosys", "Aptitude", "Infosys PYQ", Difficulty.EASY,
                "Find the number of trailing zeroes in 100! (100 factorial).",
                "20", "22", "24", "25", "C",
                "floor(100/5) + floor(100/25) = 20 + 4 = 24 trailing zeroes.");
    }

    private void seedWipro() {
        add("Wipro", "Technical", "Wipro NLTH PYQ", Difficulty.EASY,
                "Which data structure is dynamically sized and allows insertion at the rear end and deletion from the front end?",
                "Stack", "Queue", "Tree", "Graph", "B",
                "A Queue follows FIFO (First In, First Out): enqueue at rear, dequeue from front.");
        add("Wipro", "Technical", "Wipro NLTH PYQ", Difficulty.EASY,
                "What is the OOP mechanism that binds data and methods together into a single unit and restricts direct external access?",
                "Polymorphism", "Inheritance", "Encapsulation", "Abstraction", "C",
                "Encapsulation bundles variables and methods inside a class using access modifiers (like private).");
        add("Wipro", "Technical", "Wipro NLTH PYQ", Difficulty.MEDIUM,
                "Which of the following is NOT one of the 4 Coffman conditions required for a Deadlock?",
                "Mutual Exclusion", "Hold and Wait", "Preemption", "Circular Wait", "C",
                "The 4 Coffman conditions are Mutual Exclusion, Hold & Wait, NO Preemption, and Circular Wait.");
        add("Wipro", "Technical", "Wipro NLTH PYQ", Difficulty.EASY,
                "In Java, what is the key difference between `==` and `.equals()` for String objects?",
                "Both compare content", "== compares references; .equals() compares content", ".equals() compares references", "No difference", "B",
                "== checks if two references point to the same object in memory; .equals() compares character contents.");
        add("Wipro", "Pseudocode", "Wipro NLTH PYQ", Difficulty.EASY,
                "What will be the output of the following C-style loop?\nint i = 0, sum = 0;\nwhile (i < 5) { i++; if (i == 3) continue; sum += i; }\nprintf(\"%d\", sum);",
                "10", "12", "15", "9", "B",
                "i takes values 1, 2, 3 (skipped), 4, 5. Sum = 1 + 2 + 4 + 5 = 12.");
        add("Wipro", "Aptitude", "Wipro NLTH PYQ", Difficulty.EASY,
                "A car travels from A to B at 40 km/h and returns from B to A at 60 km/h. What is the average speed for the entire journey?",
                "45 km/h", "48 km/h", "50 km/h", "52 km/h", "B",
                "Average speed for equal distances = 2xy / (x + y) = (2 * 40 * 60) / 100 = 48 km/h.");
        add("Wipro", "Aptitude", "Wipro NLTH PYQ", Difficulty.MEDIUM,
                "Two numbers are in the ratio 3 : 5. If 9 is subtracted from each, the new numbers are in the ratio 12 : 23. Find the smaller number.",
                "27", "33", "49", "55", "B",
                "(3x - 9)/(5x - 9) = 12/23 -> 69x - 207 = 60x - 108 -> 9x = 99 -> x = 11. Smaller = 3*11 = 33.");
        add("Wipro", "Aptitude", "Wipro NLTH PYQ", Difficulty.EASY,
                "What is the unit digit of 7^105?",
                "1", "3", "7", "9", "C",
                "Cyclicity of 7 is 4. 105 mod 4 = 1 -> unit digit = 7^1 = 7.");
        add("Wipro", "Reasoning", "Wipro NLTH PYQ", Difficulty.EASY,
                "Three bells ring at intervals of 6, 8, and 12 seconds respectively. If they ring together now, after how many seconds will they next ring together?",
                "18 seconds", "24 seconds", "36 seconds", "48 seconds", "B",
                "LCM(6, 8, 12) = 24 seconds.");
        add("Wipro", "Verbal", "Wipro NLTH PYQ", Difficulty.EASY,
                "Spot the error: 'He has been working in this company (A) / since three years (B) / without any promotion (C) / No error (D).'",
                "A", "B", "C", "D", "B",
                "'Three years' is a duration, so it should be 'for three years' (since is used for a point in time).");
    }

    private void seedCapgemini() {
        add("Capgemini", "Pseudocode", "Capgemini PYQ", Difficulty.EASY,
                "Predict the output:\nInteger a\nString str1 = \"goose\"\na = stringLength(str1)\nPrint (a ^ 1)",
                "5", "4", "6", "1", "B",
                "stringLength(\"goose\") = 5 (binary 101). 5 ^ 1 = 101 ^ 001 = 100 = 4.");
        add("Capgemini", "Pseudocode", "Capgemini PYQ", Difficulty.MEDIUM,
                "What will be printed?\nInteger p = 4, q = 6, r = 5\nif ((p + q) > (r + p) || (q ^ r) < 4)\n  p = q + r\nelse\n  q = p + r\nPrint p + q + r",
                "22", "15", "20", "18", "A",
                "(4+6) > (5+4) -> 10 > 9 is true! So p = 6 + 5 = 11. Print 11 + 6 + 5 = 22.");
        add("Capgemini", "Pseudocode", "Capgemini PYQ", Difficulty.MEDIUM,
                "Predict the output:\nInteger arr[] = {10, 20, 30, 40}\nInteger i, sum = 0\nfor (i = 0; i < 4; i = i + 2)\n  sum = sum + arr[i]\nend for\nPrint sum",
                "30", "40", "60", "100", "B",
                "i = 0 -> arr[0]=10; i = 2 -> arr[2]=30. Loop ends at i=4. Sum = 10 + 30 = 40.");
        add("Capgemini", "Technical", "Capgemini PYQ", Difficulty.EASY,
                "Which traversal of a Binary Search Tree (BST) always produces the elements in sorted ascending order?",
                "Preorder", "Inorder", "Postorder", "Level Order", "B",
                "Inorder traversal visits Left -> Root -> Right, yielding sorted ascending output for a BST.");
        add("Capgemini", "Technical", "Capgemini PYQ", Difficulty.EASY,
                "In Cloud Computing, which service model provides virtualized computing resources (VMs, storage, networks) over the internet (e.g., AWS EC2)?",
                "SaaS", "PaaS", "IaaS", "FaaS", "C",
                "IaaS (Infrastructure as a Service) provides raw compute/storage/network infrastructure like AWS EC2.");
        add("Capgemini", "Technical", "Capgemini PYQ", Difficulty.MEDIUM,
                "What is the minimum number of stacks required to implement a Queue?",
                "1", "2", "3", "4", "B",
                "A Queue (FIFO) can be implemented using 2 Stacks (one for enqueue, one for dequeue reversal).");
        add("Capgemini", "Aptitude", "Capgemini PYQ", Difficulty.EASY,
                "A dishonest shopkeeper professes to sell goods at cost price, but uses a false weight of 800 grams instead of 1 kg. Find his gain percentage.",
                "20%", "22.5%", "25%", "30%", "C",
                "Gain % = ((1000 - 800) / 800) * 100 = (200 / 800) * 100 = 25%.");
        add("Capgemini", "Aptitude", "Capgemini PYQ", Difficulty.EASY,
                "Two successive discounts of 20% and 10% are equivalent to a single discount of:",
                "28%", "30%", "27%", "29%", "A",
                "Net discount = 20 + 10 - (20 * 10) / 100 = 30 - 2 = 28%.");
        add("Capgemini", "Reasoning", "Capgemini PYQ", Difficulty.EASY,
                "One morning after sunrise, Suresh was standing facing a pole. The shadow of the pole fell exactly to his right. Which direction was he facing?",
                "North", "South", "East", "West", "B",
                "Morning sun is in the East, so shadows fall West. If West is to his right, Suresh is facing South.");
        add("Capgemini", "Technical", "Capgemini PYQ", Difficulty.EASY,
                "Which sorting algorithm has the best average-case time complexity among the following?",
                "Bubble Sort", "Insertion Sort", "Merge Sort", "Selection Sort", "C",
                "Merge Sort guarantees O(N log N) in best, average, and worst cases.");
    }
}

