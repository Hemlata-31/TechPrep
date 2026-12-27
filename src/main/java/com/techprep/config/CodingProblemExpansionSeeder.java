package com.techprep.config;

import com.techprep.entity.CodingProblem;
import com.techprep.entity.CodingTestCase;
import com.techprep.entity.Difficulty;
import com.techprep.repository.CodingProblemRepository;
import com.techprep.repository.CodingTestCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Order(16)
@RequiredArgsConstructor
public class CodingProblemExpansionSeeder implements CommandLineRunner {

    private final CodingProblemRepository problemRepository;
    private final CodingTestCaseRepository testCaseRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (problemRepository.count() >= 40) {
            return;
        }
        seedRotateArray();
        seedSpiralMatrix();
        seedMergeIntervals();
        seedKthLargestElement();
        seedTopKFrequent();
        seedNumberOfIslands();
        seedUniquePaths();
        seedGroupAnagrams();
        seedLongestPalindromicSubstring();
        seedNextPermutation();
        System.out.println("CodingProblemExpansionSeeder: Verified/Added coding problems 31-40.");
    }

    private void saveProblem(CodingProblem problem, List<CodingTestCase> cases) {
        if (problemRepository.existsBySlug(problem.getSlug())) {
            return;
        }
        CodingProblem saved = problemRepository.save(problem);
        cases.forEach(c -> c.setProblem(saved));
        testCaseRepository.saveAll(cases);
    }

    private CodingTestCase tc(String input, String expected, String displayInput, String explanation, boolean sample) {
        return CodingTestCase.builder()
                .input(input)
                .expectedOutput(expected)
                .displayInput(displayInput)
                .explanation(explanation)
                .sample(sample)
                .build();
    }

    private void seedRotateArray() {
        saveProblem(CodingProblem.builder()
                .title("31. Rotate Array")
                .slug("rotate-array")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Array")
                .description("""
                        Given an integer array `nums`, rotate the array to the right by `k` steps, where `k` is non-negative.

                        Try to solve it in-place with `O(1)` extra space using the three-step array reversal technique.""")
                .constraintsText("1 <= nums.length <= 10^5\n0 <= k <= 10^5")
                .starterCodeJava("""
                        class Solution {
                            public void rotate(int[] nums, int k) {
                                // Write your code here
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def rotate(self, nums: List[int], k: int) -> None:
                                # Modify nums in-place
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            void rotate(vector<int>& nums, int k) {
                                // Write your code here
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int n = sc.nextInt();
                                int[] nums = new int[n];
                                for (int i = 0; i < n; i++) nums[i] = sc.nextInt();
                                int k = sc.nextInt();
                                new Solution().rotate(nums, k);
                                StringBuilder sb = new StringBuilder();
                                for (int i = 0; i < n; i++) {
                                    if (i > 0) sb.append(" ");
                                    sb.append(nums[i]);
                                }
                                System.out.println(sb.toString());
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            data = list(map(int, sys.stdin.read().split()))
                            n = data[0]
                            nums = data[1:1+n]
                            k = data[1+n]
                            Solution().rotate(nums, k)
                            print(" ".join(map(str, nums)))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int n; cin >> n;
                            vector<int> nums(n);
                            for (int i = 0; i < n; i++) cin >> nums[i];
                            int k; cin >> k;
                            Solution().rotate(nums, k);
                            for (int i = 0; i < n; i++) cout << (i ? " " : "") << nums[i];
                            cout << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("7\n1 2 3 4 5 6 7\n3", "5 6 7 1 2 3 4", "nums = [1,2,3,4,5,6,7], k = 3", "Rotate right 3 steps: [5,6,7,1,2,3,4].", true),
                tc("4\n-1 -100 3 99\n2", "3 99 -1 -100", "nums = [-1,-100,3,99], k = 2", "Rotate right 2 steps.", true),
                tc("3\n1 2 3\n4", "3 1 2", "nums = [1,2,3], k = 4", "k % n = 1.", false)
        ));
    }

    private void seedSpiralMatrix() {
        saveProblem(CodingProblem.builder()
                .title("32. Spiral Matrix")
                .slug("spiral-matrix")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Matrix")
                .description("""
                        Given an `m x n` matrix, return all elements of the matrix in spiral order (clockwise from top-left).""")
                .constraintsText("1 <= m, n <= 10\n-100 <= matrix[i][j] <= 100")
                .starterCodeJava("""
                        class Solution {
                            public List<Integer> spiralOrder(int[][] matrix) {
                                // Write your code here
                                return new ArrayList<>();
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def spiralOrder(self, matrix: List[List[int]]) -> List[int]:
                                # Write your code here
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            vector<int> spiralOrder(vector<vector<int>>& matrix) {
                                // Write your code here
                                return {};
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int m = sc.nextInt(), n = sc.nextInt();
                                int[][] mat = new int[m][n];
                                for (int i = 0; i < m; i++)
                                    for (int j = 0; j < n; j++) mat[i][j] = sc.nextInt();
                                List<Integer> res = new Solution().spiralOrder(mat);
                                StringBuilder sb = new StringBuilder();
                                for (int i = 0; i < res.size(); i++) {
                                    if (i > 0) sb.append(" ");
                                    sb.append(res.get(i));
                                }
                                System.out.println(sb.toString());
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            data = list(map(int, sys.stdin.read().split()))
                            m, n = data[0], data[1]
                            mat = []
                            idx = 2
                            for _ in range(m):
                                mat.append(data[idx:idx+n])
                                idx += n
                            res = Solution().spiralOrder(mat)
                            print(" ".join(map(str, res)))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int m, n; cin >> m >> n;
                            vector<vector<int>> mat(m, vector<int>(n));
                            for (int i = 0; i < m; i++)
                                for (int j = 0; j < n; j++) cin >> mat[i][j];
                            vector<int> res = Solution().spiralOrder(mat);
                            for (int i = 0; i < (int)res.size(); i++) cout << (i ? " " : "") << res[i];
                            cout << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("3 3\n1 2 3\n4 5 6\n7 8 9", "1 2 3 6 9 8 7 4 5", "matrix = [[1,2,3],[4,5,6],[7,8,9]]", "Clockwise spiral traversal.", true),
                tc("3 4\n1 2 3 4\n5 6 7 8\n9 10 11 12", "1 2 3 4 8 12 11 10 9 5 6 7", "matrix = [[1,2,3,4],[5,6,7,8],[9,10,11,12]]", "Rectangular spiral.", true),
                tc("1 3\n10 20 30", "10 20 30", "matrix = [[10,20,30]]", "Single row.", false)
        ));
    }

    private void seedMergeIntervals() {
        saveProblem(CodingProblem.builder()
                .title("33. Merge Intervals")
                .slug("merge-intervals")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Array")
                .description("""
                        Given an array of `intervals` where `intervals[i] = [start_i, end_i]`, merge all overlapping intervals and return an array of the non-overlapping intervals that cover all the intervals in the input.""")
                .constraintsText("1 <= intervals.length <= 10^4\n0 <= start_i <= end_i <= 10^4")
                .starterCodeJava("""
                        class Solution {
                            public int[][] merge(int[][] intervals) {
                                // Write your code here
                                return new int[][]{};
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def merge(self, intervals: List[List[int]]) -> List[List[int]]:
                                # Write your code here
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            vector<vector<int>> merge(vector<vector<int>>& intervals) {
                                // Write your code here
                                return {};
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int n = sc.nextInt();
                                int[][] arr = new int[n][2];
                                for (int i = 0; i < n; i++) {
                                    arr[i][0] = sc.nextInt();
                                    arr[i][1] = sc.nextInt();
                                }
                                int[][] res = new Solution().merge(arr);
                                StringBuilder sb = new StringBuilder();
                                for (int i = 0; i < res.length; i++) {
                                    if (i > 0) sb.append(" ");
                                    sb.append(res[i][0]).append(",").append(res[i][1]);
                                }
                                System.out.println(sb.toString());
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            data = list(map(int, sys.stdin.read().split()))
                            n = data[0]
                            arr = [[data[1+2*i], data[2+2*i]] for i in range(n)]
                            res = Solution().merge(arr)
                            print(" ".join(f"{x[0]},{x[1]}" for x in res))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int n; cin >> n;
                            vector<vector<int>> arr(n, vector<int>(2));
                            for (int i = 0; i < n; i++) cin >> arr[i][0] >> arr[i][1];
                            auto res = Solution().merge(arr);
                            for (int i = 0; i < (int)res.size(); i++)
                                cout << (i ? " " : "") << res[i][0] << "," << res[i][1];
                            cout << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("4\n1 3\n2 6\n8 10\n15 18", "1,6 8,10 15,18", "intervals = [[1,3],[2,6],[8,10],[15,18]]", "[1,3] and [2,6] merge into [1,6].", true),
                tc("2\n1 4\n4 5", "1,5", "intervals = [[1,4],[4,5]]", "Touching endpoints merge into [1,5].", true),
                tc("3\n6 8\n1 9\n2 4", "1,9", "intervals = [[6,8],[1,9],[2,4]]", "Unsorted intervals.", false)
        ));
    }

    private void seedKthLargestElement() {
        saveProblem(CodingProblem.builder()
                .title("34. Kth Largest Element in an Array")
                .slug("kth-largest-element")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Heap")
                .description("""
                        Given an integer array `nums` and an integer `k`, return the `k`-th largest element in the array.

                        Note that it is the `k`-th largest element in sorted order, not the `k`-th distinct element.""")
                .constraintsText("1 <= k <= nums.length <= 10^5\n-10^4 <= nums[i] <= 10^4")
                .starterCodeJava("""
                        class Solution {
                            public int findKthLargest(int[] nums, int k) {
                                // Write your code here
                                return 0;
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def findKthLargest(self, nums: List[int], k: int) -> int:
                                # Write your code here
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            int findKthLargest(vector<int>& nums, int k) {
                                // Write your code here
                                return 0;
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int n = sc.nextInt();
                                int[] nums = new int[n];
                                for (int i = 0; i < n; i++) nums[i] = sc.nextInt();
                                int k = sc.nextInt();
                                System.out.println(new Solution().findKthLargest(nums, k));
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            data = list(map(int, sys.stdin.read().split()))
                            n = data[0]
                            nums = data[1:1+n]
                            k = data[1+n]
                            print(Solution().findKthLargest(nums, k))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int n; cin >> n;
                            vector<int> nums(n);
                            for (int i = 0; i < n; i++) cin >> nums[i];
                            int k; cin >> k;
                            cout << Solution().findKthLargest(nums, k) << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("6\n3 2 1 5 6 4\n2", "5", "nums = [3,2,1,5,6,4], k = 2", "Sorted descending: [6,5,4,3,2,1] -> 2nd is 5.", true),
                tc("9\n3 2 3 1 2 4 5 5 6\n4", "4", "nums = [3,2,3,1,2,4,5,5,6], k = 4", "4th largest is 4.", true),
                tc("1\n42\n1", "42", "nums = [42], k = 1", "Single element.", false)
        ));
    }

    private void seedTopKFrequent() {
        saveProblem(CodingProblem.builder()
                .title("35. Top K Frequent Elements")
                .slug("top-k-frequent-elements")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Heap")
                .description("""
                        Given an integer array `nums` and an integer `k`, return the `k` most frequent elements.

                        Return the result sorted in ascending order for deterministic comparison.""")
                .constraintsText("1 <= nums.length <= 10^5\n1 <= k <= number of unique elements")
                .starterCodeJava("""
                        class Solution {
                            public int[] topKFrequent(int[] nums, int k) {
                                // Write your code here
                                return new int[]{};
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def topKFrequent(self, nums: List[int], k: int) -> List[int]:
                                # Write your code here
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            vector<int> topKFrequent(vector<int>& nums, int k) {
                                // Write your code here
                                return {};
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int n = sc.nextInt();
                                int[] nums = new int[n];
                                for (int i = 0; i < n; i++) nums[i] = sc.nextInt();
                                int k = sc.nextInt();
                                int[] res = new Solution().topKFrequent(nums, k);
                                Arrays.sort(res);
                                StringBuilder sb = new StringBuilder();
                                for (int i = 0; i < res.length; i++) {
                                    if (i > 0) sb.append(" ");
                                    sb.append(res[i]);
                                }
                                System.out.println(sb.toString());
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            data = list(map(int, sys.stdin.read().split()))
                            n = data[0]
                            nums = data[1:1+n]
                            k = data[1+n]
                            res = sorted(Solution().topKFrequent(nums, k))
                            print(" ".join(map(str, res)))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int n; cin >> n;
                            vector<int> nums(n);
                            for (int i = 0; i < n; i++) cin >> nums[i];
                            int k; cin >> k;
                            auto res = Solution().topKFrequent(nums, k);
                            sort(res.begin(), res.end());
                            for (int i = 0; i < (int)res.size(); i++) cout << (i ? " " : "") << res[i];
                            cout << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("6\n1 1 1 2 2 3\n2", "1 2", "nums = [1,1,1,2,2,3], k = 2", "1 appears 3 times, 2 appears 2 times.", true),
                tc("1\n1\n1", "1", "nums = [1], k = 1", "Only 1 element.", true),
                tc("6\n4 4 4 6 6 2\n2", "4 6", "nums = [4,4,4,6,6,2], k = 2", "4 appears 3 times, 6 appears 2 times.", false)
        ));
    }

    private void seedNumberOfIslands() {
        saveProblem(CodingProblem.builder()
                .title("36. Number of Islands")
                .slug("number-of-islands")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Graph")
                .description("""
                        Given an `m x n` 2D binary grid `grid` which represents a map of `'1'`s (land) and `'0'`s (water), return the number of islands.

                        An island is surrounded by water and is formed by connecting adjacent lands horizontally or vertically.""")
                .constraintsText("1 <= m, n <= 300\ngrid[i][j] is '0' or '1'")
                .starterCodeJava("""
                        class Solution {
                            public int numIslands(char[][] grid) {
                                // Write your code here
                                return 0;
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def numIslands(self, grid: List[List[str]]) -> int:
                                # Write your code here
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            int numIslands(vector<vector<char>>& grid) {
                                // Write your code here
                                return 0;
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int m = sc.nextInt(), n = sc.nextInt();
                                char[][] grid = new char[m][n];
                                for (int i = 0; i < m; i++) {
                                    String row = sc.next();
                                    grid[i] = row.toCharArray();
                                }
                                System.out.println(new Solution().numIslands(grid));
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            tokens = sys.stdin.read().split()
                            m, n = int(tokens[0]), int(tokens[1])
                            grid = [list(tokens[2+i]) for i in range(m)]
                            print(Solution().numIslands(grid))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int m, n; cin >> m >> n;
                            vector<vector<char>> grid(m, vector<char>(n));
                            for (int i = 0; i < m; i++) {
                                string s; cin >> s;
                                for (int j = 0; j < n; j++) grid[i][j] = s[j];
                            }
                            cout << Solution().numIslands(grid) << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("4 5\n11110\n11010\n11000\n00000", "1", "grid = 4x5 (1 large island)", "All '1's are connected.", true),
                tc("4 5\n11000\n11000\n00100\n00011", "3", "grid = 4x5 (3 islands)", "Three disconnected land regions.", true),
                tc("2 2\n00\n00", "0", "grid = 2x2 all water", "No islands.", false)
        ));
    }

    private void seedUniquePaths() {
        saveProblem(CodingProblem.builder()
                .title("37. Unique Paths")
                .slug("unique-paths")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Dynamic Programming")
                .description("""
                        A robot is located at the top-left corner of an `m x n` grid. The robot can only move either **down** or **right** at any point in time.

                        Return the number of possible unique paths to reach the bottom-right corner.""")
                .constraintsText("1 <= m, n <= 100")
                .starterCodeJava("""
                        class Solution {
                            public int uniquePaths(int m, int n) {
                                // Write your code here
                                return 0;
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def uniquePaths(self, m: int, n: int) -> int:
                                # Write your code here
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            int uniquePaths(int m, int n) {
                                // Write your code here
                                return 0;
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int m = sc.nextInt(), n = sc.nextInt();
                                System.out.println(new Solution().uniquePaths(m, n));
                            }
                        }""")
                .driverCodePython("""
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            m, n = map(int, sys.stdin.read().split())
                            print(Solution().uniquePaths(m, n))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int m, n; cin >> m >> n;
                            cout << Solution().uniquePaths(m, n) << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("3 7", "28", "m = 3, n = 7", "28 unique paths.", true),
                tc("3 2", "3", "m = 3, n = 2", "R-D-D, D-R-D, D-D-R.", true),
                tc("3 3", "6", "m = 3, n = 3", "6 unique paths.", false)
        ));
    }

    private void seedGroupAnagrams() {
        saveProblem(CodingProblem.builder()
                .title("38. Group Anagrams")
                .slug("group-anagrams")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("String")
                .description("""
                        Given an array of strings `strs`, group the anagrams together. Return the count of distinct anagram groups.""")
                .constraintsText("1 <= strs.length <= 10^4\n0 <= strs[i].length <= 100")
                .starterCodeJava("""
                        class Solution {
                            public int countAnagramGroups(String[] strs) {
                                // Return the number of distinct anagram groups
                                return 0;
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def countAnagramGroups(self, strs: List[str]) -> int:
                                # Return the number of distinct anagram groups
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            int countAnagramGroups(vector<string>& strs) {
                                // Return the number of distinct anagram groups
                                return 0;
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int n = sc.nextInt();
                                String[] strs = new String[n];
                                for (int i = 0; i < n; i++) strs[i] = sc.next();
                                System.out.println(new Solution().countAnagramGroups(strs));
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            tokens = sys.stdin.read().split()
                            n = int(tokens[0])
                            strs = tokens[1:1+n]
                            print(Solution().countAnagramGroups(strs))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int n; cin >> n;
                            vector<string> strs(n);
                            for (int i = 0; i < n; i++) cin >> strs[i];
                            cout << Solution().countAnagramGroups(strs) << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("6\neat tea tan ate nat bat", "3", "strs = [\"eat\",\"tea\",\"tan\",\"ate\",\"nat\",\"bat\"]", "Groups: [eat,tea,ate], [tan,nat], [bat] -> 3.", true),
                tc("1\na", "1", "strs = [\"a\"]", "1 group.", true),
                tc("4\nab ba abc cba", "2", "strs = [\"ab\",\"ba\",\"abc\",\"cba\"]", "2 groups.", false)
        ));
    }

    private void seedLongestPalindromicSubstring() {
        saveProblem(CodingProblem.builder()
                .title("39. Longest Palindromic Substring Length")
                .slug("longest-palindromic-substring-length")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("String")
                .description("""
                        Given a string `s`, return the **length** of the longest palindromic substring in `s`.""")
                .constraintsText("1 <= s.length <= 1000\ns consists of only digits and English letters.")
                .starterCodeJava("""
                        class Solution {
                            public int longestPalindromeLength(String s) {
                                // Write your code here
                                return 0;
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def longestPalindromeLength(self, s: str) -> int:
                                # Write your code here
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            int longestPalindromeLength(string s) {
                                // Write your code here
                                return 0;
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                String s = sc.next();
                                System.out.println(new Solution().longestPalindromeLength(s));
                            }
                        }""")
                .driverCodePython("""
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            s = sys.stdin.read().strip()
                            print(Solution().longestPalindromeLength(s))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            string s; cin >> s;
                            cout << Solution().longestPalindromeLength(s) << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("babad", "3", "s = \"babad\"", "\"bab\" or \"aba\" has length 3.", true),
                tc("cbbd", "2", "s = \"cbbd\"", "\"bb\" has length 2.", true),
                tc("racecar", "7", "s = \"racecar\"", "Entire string is a palindrome.", false)
        ));
    }

    private void seedNextPermutation() {
        saveProblem(CodingProblem.builder()
                .title("40. Next Permutation")
                .slug("next-permutation")
                .difficulty(Difficulty.MEDIUM)
                .categoryTag("Array")
                .description("""
                        Given an array of integers `nums`, rearrange its numbers into the lexicographically next greater permutation of numbers.

                        If such an arrangement is not possible, rearrange it as the lowest possible order (sorted in ascending order). The replacement must be in-place.""")
                .constraintsText("1 <= nums.length <= 100\n0 <= nums[i] <= 100")
                .starterCodeJava("""
                        class Solution {
                            public void nextPermutation(int[] nums) {
                                // Modify nums in-place
                            }
                        }""")
                .starterCodePython("""
                        class Solution:
                            def nextPermutation(self, nums: List[int]) -> None:
                                # Modify nums in-place
                                pass""")
                .starterCodeCpp("""
                        class Solution {
                        public:
                            void nextPermutation(vector<int>& nums) {
                                // Write your code here
                            }
                        };""")
                .driverCodeJava("""
                        import java.util.*;
                        // {{SOLUTION}}
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int n = sc.nextInt();
                                int[] nums = new int[n];
                                for (int i = 0; i < n; i++) nums[i] = sc.nextInt();
                                new Solution().nextPermutation(nums);
                                StringBuilder sb = new StringBuilder();
                                for (int i = 0; i < n; i++) {
                                    if (i > 0) sb.append(" ");
                                    sb.append(nums[i]);
                                }
                                System.out.println(sb.toString());
                            }
                        }""")
                .driverCodePython("""
                        from typing import List
                        import sys
                        # {{SOLUTION}}
                        if __name__ == "__main__":
                            data = list(map(int, sys.stdin.read().split()))
                            n = data[0]
                            nums = data[1:1+n]
                            Solution().nextPermutation(nums)
                            print(" ".join(map(str, nums)))""")
                .driverCodeCpp("""
                        #include <bits/stdc++.h>
                        using namespace std;
                        // {{SOLUTION}}
                        int main() {
                            int n; cin >> n;
                            vector<int> nums(n);
                            for (int i = 0; i < n; i++) cin >> nums[i];
                            Solution().nextPermutation(nums);
                            for (int i = 0; i < n; i++) cout << (i ? " " : "") << nums[i];
                            cout << endl;
                            return 0;
                        }""")
                .build(), List.of(
                tc("3\n1 2 3", "1 3 2", "nums = [1,2,3]", "Next permutation is [1,3,2].", true),
                tc("3\n3 2 1", "1 2 3", "nums = [3,2,1]", "Largest permutation wraps to [1,2,3].", true),
                tc("3\n1 1 5", "1 5 1", "nums = [1,1,5]", "Next permutation is [1,5,1].", false)
        ));
    }
}
