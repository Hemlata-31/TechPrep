package com.techprep.config;

import com.techprep.entity.StudyNote;
import com.techprep.repository.StudyNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(11)
@RequiredArgsConstructor
public class StudyNoteSeeder implements CommandLineRunner {

    private final StudyNoteRepository studyNoteRepository;

    @Override
    public void run(String... args) {
        List<StudyNote> builtIn = List.of(
                StudyNote.builder()
                        .title("Percentage — Formulas & Question Types")
                        .category("Aptitude")
                        .description("Fraction-to-percentage table, successive % change, price-consumption, population growth, and 5 solved placement question types.")
                        .highlights("Net % = a + b + (ab)/100 | Same +x% & -x% = Loss (x^2/100)% | 1/8 = 12.5%, 1/7 = 14.28%")
                        .pdfUrl("/notes/aptitude-percentage.pdf")
                        .fileName("aptitude-percentage.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Number System — Divisibility, Unit Digit & Remainders")
                        .category("Aptitude")
                        .description("Divisibility rules (2 to 11), unit digit cyclicity, remainder theorem, trailing zeroes in n!, and HCF/LCM formulas.")
                        .highlights("HCF x LCM = a x b | Cyclicity of 2,3,7,8 is 4 | Zeroes in n! = [n/5] + [n/25] + ...")
                        .pdfUrl("/notes/aptitude-number-system.pdf")
                        .fileName("aptitude-number-system.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Profit, Loss & Discount")
                        .category("Aptitude")
                        .description("CP/SP/MP formulas, successive discounts, dishonest dealer shortcut, and same-SP gain/loss problems.")
                        .highlights("CP/MP = (100 - D%) / (100 + P%) | Dishonest Gain% = ((True - Used)/Used) x 100")
                        .pdfUrl("/notes/aptitude-profit-loss.pdf")
                        .fileName("aptitude-profit-loss.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Time, Speed & Distance")
                        .category("Aptitude")
                        .description("km/h to m/s conversions, average speed, relative speed, trains crossing platforms, and boats & streams.")
                        .highlights("1 km/h = 5/18 m/s | Avg Speed = 2xy/(x+y) | Boat = (Down + Up)/2")
                        .pdfUrl("/notes/aptitude-time-speed-distance.pdf")
                        .fileName("aptitude-time-speed-distance.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Time & Work + Pipes & Cisterns")
                        .category("Aptitude")
                        .description("LCM method, efficiency ratios, chain rule formula, and inlet/outlet pipe shortcuts.")
                        .highlights("Together = xy/(x+y) | (M1*D1*H1)/W1 = (M2*D2*H2)/W2")
                        .pdfUrl("/notes/aptitude-time-work.pdf")
                        .fileName("aptitude-time-work.pdf")
                        .build(),
                StudyNote.builder()
                        .title("DSA — Big-O Complexity & Array Patterns")
                        .category("DSA")
                        .description("Time complexity reference, HashMap O(1) lookup, Two Pointers, Kadane's Algorithm, and Stack patterns.")
                        .highlights("HashMap: O(1) avg | Binary Search: O(log n) | Kadane's: O(n)")
                        .pdfUrl("/notes/dsa-arrays-complexity.pdf")
                        .fileName("dsa-arrays-complexity.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Logical Reasoning — Series, Syllogisms & Puzzles")
                        .category("Reasoning")
                        .description("Number series patterns, Venn rules for syllogisms, blood relation trees, and direction sense shadow shortcuts.")
                        .highlights("All A are B + All B are C => All A are C | Morning shadow = West, Evening = East")
                        .pdfUrl("/notes/reasoning-syllogisms-series.pdf")
                        .fileName("reasoning-syllogisms-series.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Verbal Ability — Grammar & Para-Jumbles")
                        .category("Verbal")
                        .description("Subject-verb agreement, confused prepositions, conditional tenses, and para-jumble opening sentence tricks.")
                        .highlights("Either/Neither -> Nearest subject | Along with/As well as -> First subject | Since vs For")
                        .pdfUrl("/notes/verbal-grammar-shortcuts.pdf")
                        .fileName("verbal-grammar-shortcuts.pdf")
                        .build(),
                StudyNote.builder()
                        .title("DBMS & SQL — Normalization, ACID & Queries")
                        .category("Technical")
                        .description("ACID properties, 1NF to BCNF, SQL joins, and must-know interview queries like Nth highest salary and duplicates.")
                        .highlights("BCNF: X -> Y means X is Super Key | WHERE before GROUP BY, HAVING after")
                        .pdfUrl("/notes/technical-dbms-sql.pdf")
                        .fileName("technical-dbms-sql.pdf")
                        .build(),
                StudyNote.builder()
                        .title("OS & OOPs — Scheduling, Deadlocks & Java")
                        .category("Technical")
                        .description("Process vs Thread, CPU scheduling, 4 Coffman deadlock conditions, paging, OOPs 4 pillars, and Java quick hits.")
                        .highlights("Deadlock: Mutual Exclusion, Hold & Wait, No Preemption, Circular Wait | == vs .equals()")
                        .pdfUrl("/notes/technical-os-oops.pdf")
                        .fileName("technical-os-oops.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Company-Wise Prep & Pseudocode Guide")
                        .category("Company Prep")
                        .description("TCS NQT, Accenture, Infosys, Wipro NLTH, and Capgemini exam patterns plus top XOR, bitwise shift, and recursion traps.")
                        .highlights("(a^b)^a = b | x<<1 = 2x | Integer div drops decimals")
                        .pdfUrl("/notes/company-prep-cheatsheet.pdf")
                        .fileName("company-prep-cheatsheet.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Algorithms — Greedy, DP & Graph Shortest Paths")
                        .category("Algorithms")
                        .description("Greedy vs DP, Dutch National Flag, Dijkstra, Bellman-Ford, Floyd-Warshall, Kruskal/Prim MST, and Topological Sort.")
                        .highlights("Dijkstra: O((V+E) log V) | Bellman-Ford: negative edges | Kruskal: DSU")
                        .pdfUrl("/notes/algorithms-greedy-dp-graphs.pdf")
                        .fileName("algorithms-greedy-dp-graphs.pdf")
                        .build(),
                StudyNote.builder()
                        .title("Computer Networks, Cloud & Docker")
                        .category("Technical")
                        .description("OSI 7 layers, TCP vs UDP, common port numbers, HTTP status codes, IaaS/PaaS/SaaS, and Docker multi-stage builds.")
                        .highlights("HTTP:80 | HTTPS:443 | SSH:22 | DNS:53 | Image = blueprint, Container = instance")
                        .pdfUrl("/notes/technical-cn-cloud.pdf")
                        .fileName("technical-cn-cloud.pdf")
                        .build(),
                StudyNote.builder()
                        .title("PnC, Probability & Ages Formulas")
                        .category("Aptitude")
                        .description("Permutations, Combinations, circular seating (n-1)!, polygon diagonals, dice/cards probability, and age difference rules.")
                        .highlights("Circular = (n-1)! | Diagonals = n(n-3)/2 | 2 Dice sum 7 = 1/6")
                        .pdfUrl("/notes/aptitude-pnc-probability-ages.pdf")
                        .fileName("aptitude-pnc-probability-ages.pdf")
                        .build(),
                StudyNote.builder()
                        .title("DSA — Trees, Heap, Trie & Segment Tree")
                        .category("DSA")
                        .description("BST traversals, O(n) bottom-up heapify, Trie O(L) prefix search, 0/1 Bitwise Trie, Segment Tree, and Fenwick BIT.")
                        .highlights("BST Inorder = Sorted | Heapify = O(n) | SegTree = 4N space, O(log N) query")
                        .pdfUrl("/notes/dsa-trees-trie-segtree.pdf")
                        .fileName("dsa-trees-trie-segtree.pdf")
                        .build()
        );

        int added = 0;
        for (StudyNote note : builtIn) {
            if (!studyNoteRepository.existsByPdfUrl(note.getPdfUrl())) {
                studyNoteRepository.save(note);
                added++;
            }
        }
        if (added > 0) {
            System.out.println("Seeded " + added + " Study Guide PDFs.");
        }
    }
}

